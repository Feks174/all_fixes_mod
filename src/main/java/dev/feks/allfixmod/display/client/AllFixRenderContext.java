package dev.feks.allfixmod.display.client;

import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import dev.feks.allfixmod.display.AllFixFlapDisplayAccess;

public final class AllFixRenderContext {
    private static final ThreadLocal<FlapDisplayBlockEntity> CURRENT = new ThreadLocal<>();

    private AllFixRenderContext() {
    }

    public static void set(FlapDisplayBlockEntity blockEntity) {
        CURRENT.set(blockEntity);
    }

    public static void clear() {
        CURRENT.remove();
    }

    public static float fontScale(int line) {
        FlapDisplayBlockEntity blockEntity = CURRENT.get();
        if (blockEntity instanceof AllFixFlapDisplayAccess access) {
            return access.allfix$getFontSize(line) / 12.0f;
        }
        return 1.0f;
    }

    public static boolean customColor(int line) {
        FlapDisplayBlockEntity blockEntity = CURRENT.get();
        return blockEntity instanceof AllFixFlapDisplayAccess access && access.allfix$getRgb(line) >= 0;
    }
}
