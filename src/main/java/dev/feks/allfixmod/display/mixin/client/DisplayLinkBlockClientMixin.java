package dev.feks.allfixmod.display.mixin.client;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DisplayLinkBlock.class, remap = false)
public abstract class DisplayLinkBlockClientMixin {
    @Inject(method = "displayScreen", at = @At("HEAD"), cancellable = true, require = 0)
    private void allfix$openUnconnectedScreen(DisplayLinkBlockEntity blockEntity, Player player, CallbackInfo ci) {
        if (!(player instanceof LocalPlayer) || !blockEntity.getTargetPosition().equals(blockEntity.getBlockPos())) {
            return;
        }
        Minecraft.getInstance().setScreen(new DisplayLinkScreen(blockEntity));
        ci.cancel();
    }
}
