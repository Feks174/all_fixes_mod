package dev.feks.allfixmod.chunk;

import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class AllFixWirelessConfig {
    public static final int DEFAULT_REDSTONE_LINK_RANGE = 64 * 16;
    private static final int LEGACY_DEFAULT_REDSTONE_LINK_RANGE = 500;
    private static final int PREVIOUS_DEFAULT_REDSTONE_LINK_RANGE = 32 * 16;

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.ConfigValue<Integer> REDSTONE_LINK_RANGE;
    private static final ModConfigSpec.ConfigValue<Boolean> LEGACY_DEFAULT_RANGE_MIGRATED;
    private static final ModConfigSpec.ConfigValue<Boolean> RANGE_64_MIGRATED;
    public static final ModConfigSpec SPEC;

    static {
        BUILDER.push("wireless");
        REDSTONE_LINK_RANGE = BUILDER.defineInRange(
                "redstoneLinkRange", DEFAULT_REDSTONE_LINK_RANGE, 1, 1_000_000, Integer.class);
        LEGACY_DEFAULT_RANGE_MIGRATED = BUILDER.define("legacyDefaultRangeMigrated", false);
        RANGE_64_MIGRATED = BUILDER.define("range64Migrated", false);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private AllFixWirelessConfig() {
    }

    public static void migrateLegacyDefaultRange() {
        if (!SPEC.isLoaded()) {
            return;
        }
        boolean changed = false;
        if (!LEGACY_DEFAULT_RANGE_MIGRATED.getRaw()) {
            if (REDSTONE_LINK_RANGE.getRaw() == LEGACY_DEFAULT_REDSTONE_LINK_RANGE) {
                REDSTONE_LINK_RANGE.set(PREVIOUS_DEFAULT_REDSTONE_LINK_RANGE);
                changed = true;
            }
            LEGACY_DEFAULT_RANGE_MIGRATED.set(true);
            changed = true;
        }
        if (!RANGE_64_MIGRATED.getRaw()) {
            if (REDSTONE_LINK_RANGE.getRaw() == PREVIOUS_DEFAULT_REDSTONE_LINK_RANGE) {
                REDSTONE_LINK_RANGE.set(DEFAULT_REDSTONE_LINK_RANGE);
                changed = true;
            }
            RANGE_64_MIGRATED.set(true);
            changed = true;
        }
        if (changed) {
            SPEC.save();
        }
    }

    public static int redstoneLinkRange() {
        try {
            return REDSTONE_LINK_RANGE.get();
        } catch (IllegalStateException ignored) {
            return DEFAULT_REDSTONE_LINK_RANGE;
        }
    }

    public static boolean isWithinRange(BlockPos from, BlockPos to) {
        double range = redstoneLinkRange();
        return from.distSqr(to) <= range * range;
    }
}
