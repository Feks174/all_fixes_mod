package dev.feks.allfixmod.display.mixin.client;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkScreen;
import com.simibubi.create.content.redstone.displayLink.target.DisplayBoardTarget;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import dev.feks.allfixmod.display.AllFixScreenAccess;
import dev.feks.allfixmod.display.AllFixSimiScreenAccess;
import dev.feks.allfixmod.display.client.AllFixDisplayBoardScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DisplayLinkScreen.class, remap = false)
public abstract class DisplayLinkScreenMixin {
    @Shadow
    DisplayLinkBlockEntity blockEntity;
    @Shadow
    DisplayTarget target;
    @Shadow
    ScrollInput targetLineSelector;

    @Unique
    private Button allfix$styleButton;

    @Inject(method = "initGathererOptions", at = @At("TAIL"), require = 0)
    private void allfix$addStyleButton(CallbackInfo ci) {
        if (!((Object) this instanceof AllFixScreenAccess screenAccess)
                || !((Object) this instanceof AllFixSimiScreenAccess simiAccess)) {
            return;
        }
        if (allfix$styleButton != null) {
            screenAccess.allfix$removeButton(allfix$styleButton);
            allfix$styleButton = null;
        }
        if (!(target instanceof DisplayBoardTarget)) {
            return;
        }
        allfix$styleButton = Button.builder(Component.translatable("allfix.display.open"), button -> {
            int line = targetLineSelector == null ? 0 : targetLineSelector.getState();
            Minecraft.getInstance().setScreen(new AllFixDisplayBoardScreen(
                    (DisplayLinkScreen) (Object) this, blockEntity, line));
        }).bounds(simiAccess.allfix$guiLeft() + 4, simiAccess.allfix$guiTop() + 4, 72, 14).build();
        screenAccess.allfix$addButton(allfix$styleButton);
    }
}
