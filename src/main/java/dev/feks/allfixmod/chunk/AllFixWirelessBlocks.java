package dev.feks.allfixmod.chunk;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlock;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlock;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;
import com.simibubi.create.content.redstone.link.controller.LecternControllerBlockEntity;
import com.simibubi.create.content.trains.observer.TrackObserverBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;

import java.util.ArrayList;
import java.util.List;

public final class AllFixWirelessBlocks {
    private static final String CHUNK_LOADER_NBT_KEY = "AllFixChunkLoader";

    private AllFixWirelessBlocks() {
    }

    public static boolean isTransmitter(RedstoneLinkBlockEntity link) {
        return !link.getBlockState().getValue(RedstoneLinkBlock.RECEIVER);
    }

    public static boolean isChunkLoaderEnabled(RedstoneLinkBlockEntity link) {
        CompoundTag data = ((IBlockEntityExtension) link).getPersistentData();
        return !data.contains(CHUNK_LOADER_NBT_KEY, Tag.TAG_BYTE) || data.getBoolean(CHUNK_LOADER_NBT_KEY);
    }

    public static void setChunkLoaderEnabled(RedstoneLinkBlockEntity link, boolean enabled) {
        ((IBlockEntityExtension) link).getPersistentData().putBoolean(CHUNK_LOADER_NBT_KEY, enabled);
        link.setChanged();
    }

    public static List<BlockPos> getPositions(BlockEntity blockEntity) {
        if (!isWireless(blockEntity)) {
            return List.of();
        }
        if (blockEntity instanceof RedstoneLinkBlockEntity link
                && isTransmitter(link) && !isChunkLoaderEnabled(link)) {
            return List.of();
        }

        List<BlockPos> positions = new ArrayList<>();
        positions.add(blockEntity.getBlockPos());
        if (blockEntity instanceof RedstoneLinkBlockEntity link) {
            positions.add(link.getBlockPos().relative(link.getBlockState()
                    .getValue(RedstoneLinkBlock.FACING).getOpposite()));
        }
        if (blockEntity instanceof PackagerBlockEntity packager) {
            positions.add(packager.getBlockPos().relative(packager.getBlockState()
                    .getValue(PackagerBlock.FACING).getOpposite()));
        }
        if (blockEntity instanceof PackagerLinkBlockEntity link) {
            positions.add(link.getBlockPos().relative(PackagerLinkBlock
                    .getConnectedDirection(link.getBlockState()).getOpposite()));
        }
        if (blockEntity instanceof FactoryPanelBlockEntity panel) {
            positions.add(panel.getBlockPos().relative(FactoryPanelBlock
                    .connectedDirection(panel.getBlockState()).getOpposite()));
        }
        if (blockEntity instanceof DisplayLinkBlockEntity link) {
            positions.add(link.getTargetPosition());
            positions.add(link.getSourcePosition());
        }
        return positions;
    }

    public static boolean isWireless(BlockEntity blockEntity) {
        return blockEntity instanceof RedstoneLinkBlockEntity
                || blockEntity instanceof LecternControllerBlockEntity
                || blockEntity instanceof PackagerLinkBlockEntity
                || blockEntity instanceof PackagerBlockEntity
                || blockEntity instanceof StockCheckingBlockEntity
                || blockEntity instanceof FactoryPanelBlockEntity
                || blockEntity instanceof DisplayLinkBlockEntity
                || blockEntity instanceof TrackObserverBlockEntity;
    }
}
