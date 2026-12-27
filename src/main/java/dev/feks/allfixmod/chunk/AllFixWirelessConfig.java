package dev.feks.allfixmod.chunk;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class AllFixWirelessConfig {
    public static final int DEFAULT_REDSTONE_LINK_RANGE = 500;

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.ConfigValue<Integer> REDSTONE_LINK_RANGE;
    public static final ModConfigSpec SPEC;

    static {
        BUILDER.push("wireless");
        REDSTONE_LINK_RANGE = BUILDER.defineInRange(
                "redstoneLinkRange", DEFAULT_REDSTONE_LINK_RANGE, 1, 1_000_000, Integer.class);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private AllFixWirelessConfig() {
    }

    public static int redstoneLinkRange() {
        try {
            return REDSTONE_LINK_RANGE.get();
        } catch (IllegalStateException ignored) {
            return DEFAULT_REDSTONE_LINK_RANGE;
        }
    }
}
