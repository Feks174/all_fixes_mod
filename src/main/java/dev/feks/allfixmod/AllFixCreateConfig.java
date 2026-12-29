package dev.feks.allfixmod;

import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.config.CServer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;

public final class AllFixCreateConfig {
    public static final int DISPLAY_LINK_RANGE = 256;

    private AllFixCreateConfig() {
    }

    public static int displayLinkRange() {
        CServer server = AllConfigs.server();
        if (server == null) {
            return DISPLAY_LINK_RANGE;
        }
        try {
            return Math.max(DISPLAY_LINK_RANGE, server.logistics.displayLinkRange.get());
        } catch (RuntimeException | AssertionError ignored) {
            return DISPLAY_LINK_RANGE;
        }
    }

    public static void onLoading(ModConfigEvent.Loading event) {
        apply(event.getConfig());
    }

    public static void onReloading(ModConfigEvent.Reloading event) {
        apply(event.getConfig());
    }

    private static void apply(ModConfig config) {
        if (!"create".equals(config.getModId()) || config.getType() != ModConfig.Type.SERVER) {
            return;
        }
        CServer server = AllConfigs.server();
        if (server == null || config.getSpec() != server.specification) {
            return;
        }
        try {
            if (server.logistics.displayLinkRange.get() < DISPLAY_LINK_RANGE) {
                server.logistics.displayLinkRange.set(DISPLAY_LINK_RANGE);
            }
        } catch (RuntimeException | AssertionError ignored) {
            return;
        }
    }
}
