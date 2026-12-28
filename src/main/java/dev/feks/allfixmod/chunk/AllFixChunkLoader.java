package dev.feks.allfixmod.chunk;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

public final class AllFixChunkLoader {
    public static final TicketController CONTROLLER = new TicketController(
            ResourceLocation.fromNamespaceAndPath("allfixmod", "wireless_chunks"));

    private static final Map<ServerLevel, Map<Long, ChunkEntry>> LEVELS = new IdentityHashMap<>();
    private static final Map<BlockEntity, Set<ChunkEntry>> BLOCK_ENTITIES = new IdentityHashMap<>();
    private static volatile boolean shuttingDown;

    private AllFixChunkLoader() {
    }

    public static synchronized void acquire(BlockEntity blockEntity, Collection<BlockPos> positions) {
        if (shuttingDown || !(blockEntity.getLevel() instanceof ServerLevel level)) {
            return;
        }

        Set<ChunkPos> desired = new HashSet<>();
        for (BlockPos position : positions) {
            if (position != null) {
                desired.add(new ChunkPos(position));
            }
        }
        if (desired.isEmpty()) {
            release(blockEntity);
            return;
        }

        Set<ChunkEntry> current = BLOCK_ENTITIES.get(blockEntity);
        if (current != null) {
            for (ChunkEntry entry : new ArrayList<>(current)) {
                if (entry.level != level || !desired.contains(entry.chunkPos)) {
                    releaseEntry(blockEntity, entry);
                }
            }
        }

        Set<ChunkEntry> acquired = BLOCK_ENTITIES.get(blockEntity);
        if (acquired == null) {
            acquired = Collections.newSetFromMap(new IdentityHashMap<>());
            BLOCK_ENTITIES.put(blockEntity, acquired);
        }
        Map<Long, ChunkEntry> chunks = LEVELS.computeIfAbsent(level, ignored -> new HashMap<>());
        for (ChunkPos chunkPos : desired) {
            long key = chunkPos.toLong();
            ChunkEntry entry = chunks.get(key);
            if (entry == null) {
                entry = new ChunkEntry(level, chunkPos);
                chunks.put(key, entry);
                boolean forced = CONTROLLER.forceChunk(level, entry.owner, chunkPos.x, chunkPos.z, true, true);
                AllFixDiagnostics.logOnce("ticket-acquire", "Wireless chunk ticket request: level={}, chunk={}, result={}",
                        level.dimension().location(), chunkPos.toLong(), forced);
            }
            if (acquired.add(entry)) {
                entry.blocks.add(blockEntity);
            }
        }
    }

    public static synchronized void release(BlockEntity blockEntity) {
        if (shuttingDown) {
            return;
        }
        Set<ChunkEntry> entries = BLOCK_ENTITIES.remove(blockEntity);
        if (entries == null) {
            return;
        }
        for (ChunkEntry entry : new ArrayList<>(entries)) {
            releaseEntry(blockEntity, entry);
        }
    }

    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            forgetChunk(level, event.getChunk().getPos());
        }
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            forgetLevel(level);
        }
    }

    public static void onServerStarting(ServerStartingEvent event) {
        shuttingDown = false;
    }

    public static void onServerStopping(ServerStoppingEvent event) {
        shuttingDown = true;
    }

    public static void onServerStopped(ServerStoppedEvent event) {
        clear();
    }

    private static synchronized void releaseEntry(BlockEntity blockEntity, ChunkEntry entry) {
        entry.blocks.remove(blockEntity);
        Set<ChunkEntry> entries = BLOCK_ENTITIES.get(blockEntity);
        if (entries != null) {
            entries.remove(entry);
        }
        if (!entry.blocks.isEmpty()) {
            return;
        }

        Map<Long, ChunkEntry> chunks = LEVELS.get(entry.level);
        if (chunks != null) {
            chunks.remove(entry.chunkPos.toLong());
            if (chunks.isEmpty()) {
                LEVELS.remove(entry.level);
            }
        }
        CONTROLLER.forceChunk(entry.level, entry.owner, entry.chunkPos.x, entry.chunkPos.z, false, true);
    }

    private static synchronized void forgetChunk(ServerLevel level, ChunkPos chunkPos) {
        Map<Long, ChunkEntry> chunks = LEVELS.get(level);
        if (chunks == null) {
            return;
        }
        ChunkEntry entry = chunks.remove(chunkPos.toLong());
        if (entry == null) {
            return;
        }
        if (chunks.isEmpty()) {
            LEVELS.remove(level);
        }
        for (BlockEntity blockEntity : entry.blocks) {
            Set<ChunkEntry> entries = BLOCK_ENTITIES.get(blockEntity);
            if (entries != null) {
                entries.remove(entry);
                if (entries.isEmpty()) {
                    BLOCK_ENTITIES.remove(blockEntity);
                }
            }
        }
    }

    private static synchronized void forgetLevel(ServerLevel level) {
        Map<Long, ChunkEntry> chunks = LEVELS.remove(level);
        if (chunks == null) {
            return;
        }
        for (ChunkEntry entry : chunks.values()) {
            for (BlockEntity blockEntity : entry.blocks) {
                Set<ChunkEntry> entries = BLOCK_ENTITIES.get(blockEntity);
                if (entries != null) {
                    entries.remove(entry);
                    if (entries.isEmpty()) {
                        BLOCK_ENTITIES.remove(blockEntity);
                    }
                }
            }
        }
    }

    private static synchronized void clear() {
        LEVELS.clear();
        BLOCK_ENTITIES.clear();
    }

    private static final class ChunkEntry {
        private final ServerLevel level;
        private final ChunkPos chunkPos;
        private final BlockPos owner;
        private final Set<BlockEntity> blocks = Collections.newSetFromMap(new IdentityHashMap<>());

        private ChunkEntry(ServerLevel level, ChunkPos chunkPos) {
            this.level = level;
            this.chunkPos = chunkPos;
            this.owner = new BlockPos(chunkPos.getMinBlockX(), 0, chunkPos.getMinBlockZ());
        }
    }
}
