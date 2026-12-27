package dev.feks.allfixmod.display.client;

import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.content.trains.display.FlapDisplaySection;
import dev.feks.allfixmod.display.AllFixFlapDisplayAccess;
import dev.feks.allfixmod.display.AllFixFlapDisplaySectionAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AllFixRenderContext {
    public static final String OVERFLOW_TEXT = "слишком крупно!";
    private static final long WARNING_LIFETIME_MS = 1000;
    private static final Map<BlockPos, Long> OVERFLOW_POSITIONS = new ConcurrentHashMap<>();
    private static final ThreadLocal<FlapDisplayBlockEntity> CURRENT = new ThreadLocal<>();
    private static final ThreadLocal<Integer> LINE = new ThreadLocal<>();
    private static final ThreadLocal<FlapDisplaySection> SECTION = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> OVERFLOW = new ThreadLocal<>();

    private AllFixRenderContext() {
    }

    public static void set(FlapDisplayBlockEntity blockEntity) {
        CURRENT.set(blockEntity);
        LINE.remove();
        SECTION.remove();
        OVERFLOW.remove();
        OVERFLOW_POSITIONS.remove(blockEntity.getBlockPos());
    }

    public static void setLine(int line) {
        LINE.set(line);
        SECTION.remove();
        OVERFLOW.remove();
    }

    public static void setSection(FlapDisplaySection section) {
        SECTION.set(section);
        OVERFLOW.remove();
    }

    public static void clear() {
        CURRENT.remove();
        LINE.remove();
        SECTION.remove();
        OVERFLOW.remove();
    }

    public static float fontScale(int line) {
        FlapDisplayBlockEntity blockEntity = CURRENT.get();
        if (blockEntity instanceof AllFixFlapDisplayAccess access) {
            return access.allfix$getFontSize(line) / 12.0f;
        }
        return 1.0f;
    }

    public static float currentScale(int line) {
        return fontScale(line);
    }

    public static boolean customColor(int line) {
        FlapDisplayBlockEntity blockEntity = CURRENT.get();
        return blockEntity instanceof AllFixFlapDisplayAccess access && access.allfix$getRgb(line) >= 0;
    }

    public static String fitText(String text) {
        FlapDisplayBlockEntity blockEntity = CURRENT.get();
        FlapDisplaySection section = SECTION.get();
        Integer line = LINE.get();
        if (blockEntity == null || section == null || line == null) {
            OVERFLOW.set(false);
            return text;
        }

        float scale = fontScale(line);
        float available = Math.max(1.0f, section.getSize());
        float textWidth = textWidth(section, text.trim(), scale);
        boolean overflow = textWidth > available + 0.01f;
        OVERFLOW.set(overflow);
        if (overflow) {
            OVERFLOW_POSITIONS.put(blockEntity.getBlockPos(), System.currentTimeMillis());
            return "";
        }
        return text;
    }

    public static boolean isOverflow() {
        return Boolean.TRUE.equals(OVERFLOW.get());
    }

    public static boolean hasOverflowWarning() {
        long now = System.currentTimeMillis();
        OVERFLOW_POSITIONS.entrySet().removeIf(entry -> now - entry.getValue() > WARNING_LIFETIME_MS);
        return !OVERFLOW_POSITIONS.isEmpty();
    }

    private static float textWidth(FlapDisplaySection section, String text, float scale) {
        if (section.renderCharsIndividually() && section instanceof AllFixFlapDisplaySectionAccess access) {
            float cellWidth = access.allfix$wideFlaps() ? FlapDisplaySection.WIDE_MONOSPACE
                    : FlapDisplaySection.MONOSPACE;
            float width = 0;
            for (int i = 0; i < text.length(); i++) {
                float glyphWidth = Minecraft.getInstance().font.width(String.valueOf(text.charAt(i))) * scale;
                width += Math.max(cellWidth, glyphWidth);
            }
            return width;
        }
        return Minecraft.getInstance().font.width(text) * scale;
    }
}
