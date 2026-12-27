package dev.feks.allfixmod.display.mixin.client;

import dev.feks.allfixmod.display.AllFixSimiScreenAccess;
import net.createmod.catnip.gui.AbstractSimiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = AbstractSimiScreen.class, remap = false)
public abstract class AbstractSimiScreenMixin implements AllFixSimiScreenAccess {
    @Shadow
    protected int guiLeft;
    @Shadow
    protected int guiTop;

    @Override
    public int allfix$guiLeft() {
        return guiLeft;
    }

    @Override
    public int allfix$guiTop() {
        return guiTop;
    }
}
