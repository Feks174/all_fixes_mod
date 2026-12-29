package dev.feks.allfixmod.display;

import net.minecraft.core.BlockPos;

import java.util.List;

public interface AllFixDisplayLinkAccess {
    int MAX_TARGETS = 10;

    List<BlockPos> allfix$getTargets();

    int allfix$getTargetCount();

    void allfix$setTargets(List<BlockPos> targets);
}
