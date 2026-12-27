package dev.feks.allfixmod.display.mixin;

import dev.feks.allfixmod.display.AllFixFlapDisplayAccess;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

@Mixin(value = FlapDisplayBlockEntity.class, remap = false)
public abstract class FlapDisplayBlockEntityMixin implements AllFixFlapDisplayAccess {
    @Shadow
    public int ySize;

    @Unique
    private Map<Integer, Integer> allfix$rgb;
    @Unique
    private Map<Integer, Integer> allfix$fontSizes;

    @Unique
    private Map<Integer, Integer> allfix$rgb() {
        if (allfix$rgb == null) {
            allfix$rgb = new HashMap<>();
        }
        return allfix$rgb;
    }

    @Unique
    private Map<Integer, Integer> allfix$fontSizes() {
        if (allfix$fontSizes == null) {
            allfix$fontSizes = new HashMap<>();
        }
        return allfix$fontSizes;
    }

    @Override
    public int allfix$getRgb(int line) {
        return allfix$rgb().getOrDefault(line, -1);
    }

    @Override
    public int allfix$getFontSize(int line) {
        return allfix$fontSizes().getOrDefault(line, 12);
    }

    @Override
    public void allfix$setRgb(int line, int rgb) {
        if (line < 0) {
            return;
        }
        int value = rgb < 0 ? -1 : rgb & 0xFFFFFF;
        if (value < 0) {
            allfix$rgb().remove(line);
        } else {
            allfix$rgb().put(line, value);
        }
        allfix$changed();
    }

    @Override
    public void allfix$setFontSize(int line, int fontSize) {
        if (line < 0) {
            return;
        }
        int value = Math.max(6, Math.min(64, fontSize));
        if (value == 12) {
            allfix$fontSizes().remove(line);
        } else {
            allfix$fontSizes().put(line, value);
        }
        allfix$changed();
    }

    @Unique
    private void allfix$changed() {
        ((FlapDisplayBlockEntity) (Object) this).notifyUpdate();
    }

    @Inject(method = "write", at = @At("TAIL"), require = 0)
    private void allfix$write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket,
                              CallbackInfo ci) {
        allfix$rgb().forEach((line, color) -> tag.putInt("AllFixRGB" + line, color));
        allfix$fontSizes().forEach((line, size) -> tag.putInt("AllFixFontSize" + line, size));
    }

    @Inject(method = "read", at = @At("TAIL"), require = 0)
    private void allfix$read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket,
                             CallbackInfo ci) {
        allfix$rgb().clear();
        allfix$fontSizes().clear();
        for (int line = 0; line < ySize * 2; line++) {
            if (tag.contains("AllFixRGB" + line)) {
                allfix$rgb().put(line, tag.getInt("AllFixRGB" + line) & 0xFFFFFF);
            }
            if (tag.contains("AllFixFontSize" + line)) {
                allfix$fontSizes().put(line, Math.max(6, Math.min(64, tag.getInt("AllFixFontSize" + line))));
            }
        }
    }

    @Inject(method = "getLineColor", at = @At("RETURN"), cancellable = true, require = 0)
    private void allfix$lineColor(int line, CallbackInfoReturnable<Integer> cir) {
        Integer color = allfix$rgb().get(line);
        if (color != null) {
            cir.setReturnValue(0xFF000000 | color);
        }
    }
}
