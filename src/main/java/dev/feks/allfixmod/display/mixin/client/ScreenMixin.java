package dev.feks.allfixmod.display.mixin.client;

import dev.feks.allfixmod.display.AllFixScreenAccess;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = Screen.class, remap = false)
public abstract class ScreenMixin implements AllFixScreenAccess {
    @Shadow
    protected abstract <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget);

    @Shadow
    protected abstract void removeWidget(GuiEventListener listener);

    @Override
    public void allfix$addButton(Button button) {
        addRenderableWidget(button);
    }

    @Override
    public void allfix$removeButton(GuiEventListener listener) {
        removeWidget(listener);
    }
}
