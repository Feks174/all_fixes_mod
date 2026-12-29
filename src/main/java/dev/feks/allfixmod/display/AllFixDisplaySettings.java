package dev.feks.allfixmod.display;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class AllFixDisplaySettings {
    public static final String LINE_KEY = "AllFixLine";
    public static final String RGB_KEY = "AllFixRGB";
    public static final String FONT_SIZE_KEY = "AllFixFontSize";

    private AllFixDisplaySettings() {
    }

    public static void apply(DisplayLinkBlockEntity link, CompoundTag data) {
        if (link == null || data == null || link.getLevel() == null || !data.contains(LINE_KEY)) {
            return;
        }
        BlockEntity target = link.getLevel().getBlockEntity(link.getTargetPosition());
        if (!(target instanceof FlapDisplayBlockEntity display)) {
            return;
        }
        FlapDisplayBlockEntity controller = display.getController();
        if (controller == null || !(controller instanceof AllFixFlapDisplayAccess access)) {
            return;
        }
        int line = data.getInt(LINE_KEY);
        if (line < 0 || line >= AllFixFlapDisplayAccess.MAX_LINES) {
            return;
        }
        if (data.contains(RGB_KEY)) {
            access.allfix$setRgb(line, data.getInt(RGB_KEY));
        }
        if (data.contains(FONT_SIZE_KEY)) {
            access.allfix$setFontSize(line, data.getInt(FONT_SIZE_KEY));
        }
    }
}
