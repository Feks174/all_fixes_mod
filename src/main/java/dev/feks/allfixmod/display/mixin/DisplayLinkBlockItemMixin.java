package dev.feks.allfixmod.display.mixin;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockItem;
import dev.feks.allfixmod.AllFixCreateConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DisplayLinkBlockItem.class, remap = false)
public abstract class DisplayLinkBlockItemMixin {
    @Inject(method = "getMaxDistanceFromSelection", at = @At("HEAD"), cancellable = true, require = 0)
    private void allfix$displayLinkRange(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(AllFixCreateConfig.displayLinkRange());
    }
}
