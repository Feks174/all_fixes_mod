package dev.feks.allfixmod.chunk.mixin;

import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import dev.feks.allfixmod.chunk.AllFixChunkLoader;
import dev.feks.allfixmod.chunk.AllFixDiagnostics;
import dev.feks.allfixmod.chunk.AllFixWirelessBlocks;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = SmartBlockEntity.class, remap = false)
public abstract class SmartBlockEntityMixin {
    @Inject(method = {"initialize", "lazyTick"}, at = @At("HEAD"), require = 0)
    private void allfix$updateChunkTicket(CallbackInfo ci) {
        SmartBlockEntity blockEntity = (SmartBlockEntity) (Object) this;
        if (AllFixWirelessBlocks.isWireless(blockEntity)) {
            List<BlockPos> positions = AllFixWirelessBlocks.getPositions(blockEntity);
            if (blockEntity instanceof RedstoneLinkBlockEntity && !positions.isEmpty() && blockEntity.getLevel() != null) {
                AllFixDiagnostics.logOnce("smart-block-acquisition",
                        "SmartBlockEntity wireless acquisition at {}", blockEntity.getBlockPos());
            }
            AllFixChunkLoader.acquire(blockEntity, positions);
        }
    }

    @Inject(method = "setRemoved", at = @At("HEAD"), require = 0)
    private void allfix$releaseChunkTicket(CallbackInfo ci) {
        SmartBlockEntity blockEntity = (SmartBlockEntity) (Object) this;
        if (!blockEntity.isChunkUnloaded()) {
            AllFixChunkLoader.release(blockEntity);
        }
    }
}
