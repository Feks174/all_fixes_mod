package dev.feks.allfixmod.chunk.mixin;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlock;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;
import dev.feks.allfixmod.chunk.AllFixChunkLoader;
import dev.feks.allfixmod.chunk.AllFixWirelessBlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RedstoneLinkBlock.class, remap = false)
public abstract class RedstoneLinkBlockMixin {
    @Inject(method = "onWrenched", at = @At("HEAD"), cancellable = true, require = 0)
    private void allfix$toggleChunkLoader(BlockState state, UseOnContext context,
            CallbackInfoReturnable<InteractionResult> cir) {
        if (state.getValue(RedstoneLinkBlock.RECEIVER) || !AllItems.WRENCH.isIn(context.getItemInHand())) {
            return;
        }
        Player player = context.getPlayer();
        if (player == null || !player.mayBuild()) {
            return;
        }
        Level level = context.getLevel();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof RedstoneLinkBlockEntity link)) {
            return;
        }
        if (!level.isClientSide) {
            boolean enabled = !AllFixWirelessBlocks.isChunkLoaderEnabled(link);
            AllFixWirelessBlocks.setChunkLoaderEnabled(link, enabled);
            if (enabled) {
                AllFixChunkLoader.acquire(link, AllFixWirelessBlocks.getPositions(link));
            } else {
                AllFixChunkLoader.release(link);
            }
            player.displayClientMessage(Component.literal(enabled ? "Chunk loader: ON" : "Chunk loader: OFF"), true);
        }
        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
