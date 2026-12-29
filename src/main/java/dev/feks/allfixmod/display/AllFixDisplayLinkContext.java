package dev.feks.allfixmod.display;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class AllFixDisplayLinkContext extends DisplayLinkContext {
    private final BlockPos targetPos;

    public AllFixDisplayLinkContext(Level level, DisplayLinkBlockEntity blockEntity, BlockPos targetPos) {
        super(level, blockEntity);
        this.targetPos = targetPos;
    }

    @Override
    public BlockPos getTargetPos() {
        return targetPos;
    }
}
