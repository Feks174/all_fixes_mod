package dev.feks.allfixmod.display.mixin.client;

import dev.feks.allfixmod.display.client.AllFixRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Gui.class, remap = false)
public abstract class GuiMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At("TAIL"), require = 0)
    private void allfix$renderOverflowWarning(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!AllFixRenderContext.hasOverflowWarning()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Component message = Component.literal(AllFixRenderContext.OVERFLOW_TEXT);
        int x = graphics.guiWidth() / 2 - minecraft.font.width(message.getString()) / 2;
        int y = graphics.guiHeight() - 59;
        graphics.drawString(minecraft.font, message, x, y, 0xFF0000, true);
    }
}
