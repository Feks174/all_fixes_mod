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
    private static final long WARNING_HOLD_MS = 5000;
    private static final long WARNING_FADE_MS = 500;
    private static final Map<BlockPos, WarningState> WARNINGS = new ConcurrentHashMap<>();
    private static final ThreadLocal<FlapDisplayBlockEntity> CURRENT = new ThreadLocal<>();
    private static final ThreadLocal<Integer> LINE = new ThreadLocal<>();
    private static final ThreadLocal<FlapDisplaySection> SECTION = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> OVERFLOW = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> RENDER_OVERFLOW = new ThreadLocal<>();

    private AllFixRenderContext() {
    }

    public static void set(FlapDisplayBlockEntity blockEntity) {
        CURRENT.set(blockEntity);
        LINE.remove();
        SECTION.remove();
        OVERFLOW.remove();
        RENDER_OVERFLOW.set(false);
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
        FlapDisplayBlockEntity blockEntity = CURRENT.get();
        if (blockEntity != null) {
            finishRender(blockEntity.getBlockPos(), Boolean.TRUE.equals(RENDER_OVERFLOW.get()));
        }
        CURRENT.remove();
        LINE.remove();
        SECTION.remove();
        OVERFLOW.remove();
        RENDER_OVERFLOW.remove();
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
        if (blockEntity == null || section == null || line == null || text == null) {
            OVERFLOW.set(false);
            return text == null ? "" : text;
        }

        float scale = fontScale(line);
        float available = Math.max(1.0f, section.getSize());
        String trimmed = text.trim();
        float textWidth = textWidth(section, trimmed, scale);
        boolean overflow = scale > 1.0f && textWidth > available + 0.01f;
        OVERFLOW.set(overflow);
        if (overflow) {
            RENDER_OVERFLOW.set(true);
            return "";
        }
        return text;
    }

    public static boolean isOverflow() {
        return Boolean.TRUE.equals(OVERFLOW.get());
    }

    public static void clearWarning(BlockPos pos) {
        if (pos != null) {
            WARNINGS.remove(pos);
        }
    }

    public static float overflowWarningAlpha() {
        long now = System.currentTimeMillis();
        float result = 0.0f;
        for (Map.Entry<BlockPos, WarningState> entry : WARNINGS.entrySet()) {
            WarningState state = entry.getValue();
            long fadeStart = state.fadeStartedAt;
            if (fadeStart < 0 && now - state.startedAt >= WARNING_HOLD_MS) {
                fadeStart = state.startedAt + WARNING_HOLD_MS;
            }
            if (fadeStart < 0) {
                result = 1.0f;
                continue;
            }
            float alpha = 1.0f - (now - fadeStart) / (float) WARNING_FADE_MS;
            if (alpha <= 0.0f) {
                if (!state.overflowing) {
                    WARNINGS.remove(entry.getKey(), state);
                }
                continue;
            }
            result = Math.max(result, alpha);
        }
        return result;
    }

    private static void finishRender(BlockPos pos, boolean overflow) {
        long now = System.currentTimeMillis();
        WARNINGS.compute(pos, (key, state) -> {
            if (overflow) {
                if (state == null || !state.overflowing) {
                    return new WarningState(now, -1, true);
                }
                return state;
            }
            if (state == null || !state.overflowing) {
                return state;
            }
            long holdEnd = state.startedAt + WARNING_HOLD_MS;
            if (state.fadeStartedAt < 0 && now >= holdEnd + WARNING_FADE_MS) {
                return null;
            }
            long fadeStart = state.fadeStartedAt >= 0 ? state.fadeStartedAt : Math.min(now, holdEnd);
            return new WarningState(state.startedAt, fadeStart, false);
        });
    }

    private static float textWidth(FlapDisplaySection section, String text, float scale) {
        if (section.renderCharsIndividually() && section instanceof AllFixFlapDisplaySectionAccess access) {
            float cellWidth = access.allfix$wideFlaps() ? FlapDisplaySection.WIDE_MONOSPACE
                    : FlapDisplaySection.MONOSPACE;
            return cellWidth * text.length() * scale;
        }
        return Minecraft.getInstance().font.width(text) * scale;
    }

    private static final class WarningState {
        private final long startedAt;
        private final long fadeStartedAt;
        private final boolean overflowing;

        private WarningState(long startedAt, long fadeStartedAt, boolean overflowing) {
            this.startedAt = startedAt;
            this.fadeStartedAt = fadeStartedAt;
            this.overflowing = overflowing;
        }
    }
}
