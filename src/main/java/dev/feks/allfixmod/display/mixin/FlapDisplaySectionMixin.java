package dev.feks.allfixmod.display.mixin;

import dev.feks.allfixmod.display.AllFixFlapDisplaySectionAccess;
import com.simibubi.create.content.trains.display.FlapDisplaySection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = FlapDisplaySection.class, remap = false)
public abstract class FlapDisplaySectionMixin implements AllFixFlapDisplaySectionAccess {
    @Shadow
    boolean[] spinning;
    @Shadow
    int spinningTicks;
    @Shadow
    String[] cyclingOptions;
    @Shadow
    boolean wideFlaps;

    @Override
    public boolean[] allfix$spinning() {
        return spinning;
    }

    @Override
    public int allfix$spinningTicks() {
        return spinningTicks;
    }

    @Override
    public String[] allfix$cyclingOptions() {
        return cyclingOptions;
    }

    @Override
    public boolean allfix$wideFlaps() {
        return wideFlaps;
    }
}
