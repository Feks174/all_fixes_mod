package dev.feks.allfixmod.display.mixin;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import dev.feks.allfixmod.display.AllFixDisplayLinkAccess;
import dev.feks.allfixmod.display.AllFixDisplayLinkContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = DisplayLinkBlockEntity.class, remap = false)
public abstract class DisplayLinkBlockEntityMixin implements AllFixDisplayLinkAccess {
    @Shadow
    protected BlockPos targetOffset;

    @Unique
    private List<BlockPos> allfix$targetOffsets;

    @Unique
    private DisplayLinkBlockEntity allfix$self() {
        return (DisplayLinkBlockEntity) (Object) this;
    }

    @Unique
    private List<BlockPos> allfix$offsets() {
        if (allfix$targetOffsets == null) {
            allfix$targetOffsets = new ArrayList<>();
            if (!targetOffset.equals(BlockPos.ZERO)) {
                allfix$targetOffsets.add(targetOffset);
            }
        }
        return allfix$targetOffsets;
    }

    @Override
    public List<BlockPos> allfix$getTargets() {
        List<BlockPos> offsets = allfix$offsets();
        if (offsets.isEmpty() && !targetOffset.equals(BlockPos.ZERO)) {
            offsets.add(targetOffset);
        }
        BlockPos base = allfix$self().getBlockPos();
        List<BlockPos> targets = new ArrayList<>(offsets.size());
        for (BlockPos offset : offsets) {
            targets.add(base.offset(offset));
        }
        return List.copyOf(targets);
    }

    @Override
    public int allfix$getTargetCount() {
        return allfix$getTargets().size();
    }

    @Override
    public void allfix$setTargets(List<BlockPos> targets) {
        if (targets == null || targets.size() > AllFixDisplayLinkAccess.MAX_TARGETS) {
            return;
        }
        BlockPos base = allfix$self().getBlockPos();
        List<BlockPos> offsets = new ArrayList<>(targets.size());
        for (BlockPos target : targets) {
            if (target == null) {
                return;
            }
            BlockPos offset = target.subtract(base);
            if (offset.equals(BlockPos.ZERO) || offsets.contains(offset)) {
                return;
            }
            offsets.add(offset);
        }
        allfix$targetOffsets = offsets;
        targetOffset = offsets.isEmpty() ? BlockPos.ZERO : offsets.get(0);
        allfix$self().activeTarget = null;
        allfix$self().notifyUpdate();
    }

    @Inject(method = "writeGatheredData", at = @At("RETURN"), require = 0)
    private void allfix$writeTargets(CompoundTag tag, CallbackInfo ci) {
        ListTag targets = new ListTag();
        BlockPos base = allfix$self().getBlockPos();
        for (BlockPos target : allfix$getTargets()) {
            targets.add(LongTag.valueOf(target.subtract(base).asLong()));
        }
        tag.put("AllFixTargets", targets);
    }

    @Inject(method = "read", at = @At("RETURN"), require = 0)
    private void allfix$readTargets(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket,
                                    CallbackInfo ci) {
        allfix$targetOffsets = new ArrayList<>();
        ListTag targets = tag.getList("AllFixTargets", Tag.TAG_LONG);
        int count = Math.min(targets.size(), AllFixDisplayLinkAccess.MAX_TARGETS);
        for (int i = 0; i < count; i++) {
            BlockPos offset = BlockPos.of(((LongTag) targets.get(i)).getAsLong());
            if (!offset.equals(BlockPos.ZERO) && !allfix$targetOffsets.contains(offset)) {
                allfix$targetOffsets.add(offset);
            }
        }
        if (allfix$targetOffsets.isEmpty() && !targetOffset.equals(BlockPos.ZERO)) {
            allfix$targetOffsets.add(targetOffset);
        }
        targetOffset = allfix$targetOffsets.isEmpty() ? BlockPos.ZERO : allfix$targetOffsets.get(0);
        if (clientPacket && !tag.contains("TargetType")) {
            allfix$self().activeTarget = null;
        }
    }

    @Inject(method = "target", at = @At("TAIL"), require = 0)
    private void allfix$target(BlockPos targetPosition, CallbackInfo ci) {
        List<BlockPos> offsets = allfix$offsets();
        if (targetOffset.equals(BlockPos.ZERO)) {
            offsets.clear();
        } else if (offsets.isEmpty()) {
            offsets.add(targetOffset);
        } else {
            offsets.set(0, targetOffset);
        }
    }

    @Inject(method = "transform", at = @At("TAIL"), require = 0)
    private void allfix$transformTargets(BlockEntity blockEntity, StructureTransform transform, CallbackInfo ci) {
        if (allfix$targetOffsets == null) {
            return;
        }
        List<BlockPos> transformed = new ArrayList<>(allfix$targetOffsets.size());
        for (BlockPos offset : allfix$targetOffsets) {
            transformed.add(transform.applyWithoutOffset(offset));
        }
        allfix$targetOffsets = transformed;
        targetOffset = transformed.isEmpty() ? BlockPos.ZERO : transformed.get(0);
    }

    @Inject(method = "updateGatheredData", at = @At("RETURN"), require = 0)
    private void allfix$updateAdditionalTargets(CallbackInfo ci) {
        DisplayLinkBlockEntity self = allfix$self();
        if (self.getLevel() == null || self.getLevel().isClientSide || self.activeSource == null) {
            return;
        }
        List<BlockPos> targets = allfix$getTargets();
        if (targets.size() < 2) {
            return;
        }
        BlockPos sourcePosition = self.getSourcePosition();
        DisplayTarget primaryTarget = self.activeTarget;
        try {
            for (BlockPos targetPosition : targets) {
                if (targetPosition.equals(self.getTargetPosition())
                        || !self.getLevel().isLoaded(targetPosition) || !self.getLevel().isLoaded(sourcePosition)) {
                    continue;
                }
                DisplayTarget target = DisplayTarget.get(self.getLevel(), targetPosition);
                if (target == null) {
                    continue;
                }
                self.activeTarget = target;
                self.activeSource.transferData(new AllFixDisplayLinkContext(self.getLevel(), self, targetPosition),
                        target, self.targetLine);
            }
        } finally {
            self.activeTarget = primaryTarget;
        }
    }

    @Inject(method = "onNoLongerPowered", at = @At("RETURN"), require = 0)
    private void allfix$resetAdditionalTargets(CallbackInfo ci) {
        DisplayLinkBlockEntity self = allfix$self();
        if (self.getLevel() == null || self.getLevel().isClientSide || self.activeSource == null) {
            return;
        }
        List<BlockPos> targets = allfix$getTargets();
        if (targets.size() < 2) {
            return;
        }
        BlockPos sourcePosition = self.getSourcePosition();
        DisplayTarget primaryTarget = self.activeTarget;
        try {
            for (BlockPos targetPosition : targets) {
                if (targetPosition.equals(self.getTargetPosition())
                        || !self.getLevel().isLoaded(targetPosition) || !self.getLevel().isLoaded(sourcePosition)) {
                    continue;
                }
                DisplayTarget target = DisplayTarget.get(self.getLevel(), targetPosition);
                if (target == null) {
                    continue;
                }
                self.activeTarget = target;
                self.activeSource.onSignalReset(new AllFixDisplayLinkContext(self.getLevel(), self, targetPosition));
            }
        } finally {
            self.activeTarget = primaryTarget;
        }
    }
}
