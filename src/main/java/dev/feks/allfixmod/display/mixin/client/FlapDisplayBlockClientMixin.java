package dev.feks.allfixmod.display.mixin.client;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.trains.display.FlapDisplayBlock;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import dev.feks.allfixmod.display.client.AllFixDisplayBoardScreenOpener;
import dev.feks.allfixmod.display.client.AllFixRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FlapDisplayBlock.class, remap = false)
public abstract class FlapDisplayBlockClientMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true, require = 0)
    private void allfix$openBoardEditor(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                        InteractionHand hand, BlockHitResult hitResult,
                                        CallbackInfoReturnable<ItemInteractionResult> cir) {
        if (!level.isClientSide || player == null || !player.mayBuild() || player.isShiftKeyDown()
                || !AllItems.WRENCH.isIn(stack)) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof FlapDisplayBlockEntity display)
                || display.getController() == null) {
            return;
        }
        AllFixDisplayBoardScreenOpener.open(level, pos);
        cir.setReturnValue(ItemInteractionResult.SUCCESS);
    }

    @Inject(method = "onRemove", at = @At("HEAD"), require = 0)
    private void allfix$clearOverflowWarning(BlockState state, Level level, BlockPos pos, BlockState newState,
                                             boolean moving, CallbackInfo ci) {
        if (level.isClientSide) {
            AllFixRenderContext.clearWarning(pos);
        }
    }
}
