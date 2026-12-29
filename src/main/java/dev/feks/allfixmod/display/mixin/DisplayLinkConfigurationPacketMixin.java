package dev.feks.allfixmod.display.mixin;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkConfigurationPacket;
import dev.feks.allfixmod.display.AllFixDisplaySettings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DisplayLinkConfigurationPacket.class, remap = false)
public abstract class DisplayLinkConfigurationPacketMixin {
    @Shadow
    @Final
    private CompoundTag configData;

    @Inject(method = "applySettings(Lnet/minecraft/server/level/ServerPlayer;Lcom/simibubi/create/content/redstone/displayLink/DisplayLinkBlockEntity;)V",
            at = @At("HEAD"), require = 0)
    private void allfix$applySettings(ServerPlayer player, DisplayLinkBlockEntity blockEntity, CallbackInfo ci) {
        AllFixDisplaySettings.apply(blockEntity, configData);
    }
}
