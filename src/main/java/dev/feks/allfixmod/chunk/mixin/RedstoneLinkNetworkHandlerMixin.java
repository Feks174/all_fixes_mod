package dev.feks.allfixmod.chunk.mixin;

import com.simibubi.create.content.redstone.link.IRedstoneLinkable;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;
import dev.feks.allfixmod.chunk.AllFixWirelessConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RedstoneLinkNetworkHandler.class, remap = false)
public abstract class RedstoneLinkNetworkHandlerMixin {
    @Inject(method = "withinRange", at = @At("HEAD"), cancellable = true, require = 0)
    private static void allfix$withinRange(IRedstoneLinkable from, IRedstoneLinkable to,
            CallbackInfoReturnable<Boolean> cir) {
        if (from == to) {
            cir.setReturnValue(true);
            return;
        }
        cir.setReturnValue(from.getLocation().closerThan(to.getLocation(),
                AllFixWirelessConfig.redstoneLinkRange()));
    }
}
