package dev.feks.allfixmod.display;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.foundation.utility.AdventureUtil;
import dev.feks.allfixmod.AllFixCreateConfig;
import dev.feks.allfixmod.AllFixMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = AllFixMod.MODID)
public final class AllFixDisplayLinkTargetPickPacket implements CustomPacketPayload {
    private static final long SESSION_TIMEOUT_MS = 300_000;
    private static final Map<UUID, Session> SESSIONS = new ConcurrentHashMap<>();

    public enum Action {
        START,
        ADD,
        STOP
    }

    public static final CustomPacketPayload.Type<AllFixDisplayLinkTargetPickPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("allfixmod", "display_link_target_pick"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AllFixDisplayLinkTargetPickPacket> STREAM_CODEC = StreamCodec.of(
            (buffer, packet) -> {
                buffer.writeVarInt(packet.action.ordinal());
                buffer.writeBlockPos(packet.linkPos);
                buffer.writeBlockPos(packet.targetPos);
            },
            buffer -> {
                int action = buffer.readVarInt();
                if (action < 0 || action >= Action.values().length) {
                    throw new IllegalArgumentException("Invalid Display Link pick action: " + action);
                }
                BlockPos linkPos = buffer.readBlockPos();
                BlockPos targetPos = buffer.readBlockPos();
                return new AllFixDisplayLinkTargetPickPacket(Action.values()[action], linkPos, targetPos);
            });

    public final Action action;
    public final BlockPos linkPos;
    public final BlockPos targetPos;

    private AllFixDisplayLinkTargetPickPacket(Action action, BlockPos linkPos, BlockPos targetPos) {
        this.action = action;
        this.linkPos = linkPos;
        this.targetPos = targetPos;
    }

    public static AllFixDisplayLinkTargetPickPacket start(BlockPos linkPos) {
        return new AllFixDisplayLinkTargetPickPacket(Action.START, linkPos, linkPos);
    }

    public static AllFixDisplayLinkTargetPickPacket add(BlockPos linkPos, BlockPos targetPos) {
        return new AllFixDisplayLinkTargetPickPacket(Action.ADD, linkPos, targetPos);
    }

    public static AllFixDisplayLinkTargetPickPacket stop(BlockPos linkPos) {
        return new AllFixDisplayLinkTargetPickPacket(Action.STOP, linkPos, linkPos);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AllFixDisplayLinkTargetPickPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> apply(packet, context.player()));
    }

    private static void apply(AllFixDisplayLinkTargetPickPacket packet, net.minecraft.world.entity.player.Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.isSpectator()
                || AdventureUtil.isAdventure(serverPlayer)) {
            return;
        }
        switch (packet.action) {
            case START -> start(packet, serverPlayer);
            case ADD -> add(packet, serverPlayer);
            case STOP -> stop(packet, serverPlayer);
        }
    }

    private static void start(AllFixDisplayLinkTargetPickPacket packet, ServerPlayer player) {
        Level level = player.level();
        if (!player.canInteractWithBlock(packet.linkPos, 20) || getLink(level, packet.linkPos) == null) {
            status(player, "allfix.display.pick_invalid");
            return;
        }
        SESSIONS.put(player.getUUID(), new Session(packet.linkPos, level.dimension(), System.currentTimeMillis()));
        status(player, "allfix.display.pick_started");
    }

    private static void add(AllFixDisplayLinkTargetPickPacket packet, ServerPlayer player) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || !session.linkPos.equals(packet.linkPos)
                || !session.dimension.equals(player.level().dimension()) || session.isExpired()) {
            SESSIONS.remove(player.getUUID());
            status(player, "allfix.display.pick_invalid");
            return;
        }
        Level level = player.level();
        DisplayLinkBlockEntity link = getLink(level, packet.linkPos);
        if (link == null || !player.canInteractWithBlock(packet.targetPos, 20) || !level.isLoaded(packet.targetPos)
                || DisplayTarget.get(level, packet.targetPos) == null) {
            status(player, "allfix.display.pick_invalid");
            return;
        }
        AllFixDisplayLinkAccess access = (AllFixDisplayLinkAccess) link;
        List<BlockPos> targets = new ArrayList<>(access.allfix$getTargets());
        if (targets.contains(packet.targetPos)) {
            status(player, "allfix.display.pick_exists");
            return;
        }
        if (targets.size() >= AllFixDisplayLinkAccess.MAX_TARGETS) {
            status(player, "allfix.display.pick_too_many");
            return;
        }
        if (!isValidTarget(link.getBlockPos(), packet.targetPos, targets, AllFixCreateConfig.displayLinkRange())) {
            status(player, "allfix.display.pick_invalid");
            return;
        }
        targets.add(packet.targetPos);
        access.allfix$setTargets(targets);
        link.updateGatheredData();
        link.notifyUpdate();
        session.lastUsed = System.currentTimeMillis();
        status(player, "allfix.display.pick_added", packet.targetPos.getX(), packet.targetPos.getY(),
                packet.targetPos.getZ(), targets.size());
    }

    private static void stop(AllFixDisplayLinkTargetPickPacket packet, ServerPlayer player) {
        Session session = SESSIONS.get(player.getUUID());
        if (session != null && !session.linkPos.equals(packet.linkPos)) {
            return;
        }
        SESSIONS.remove(player.getUUID());
        status(player, "allfix.display.pick_stopped");
    }

    private static DisplayLinkBlockEntity getLink(Level level, BlockPos pos) {
        if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof DisplayLinkBlockEntity link)
                || !(link instanceof AllFixDisplayLinkAccess)) {
            return null;
        }
        return link;
    }

    private static void status(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), true);
    }

    public static boolean isValidTarget(BlockPos linkPos, BlockPos target, List<BlockPos> targets, int range) {
        return linkPos != null && target != null && targets != null && !target.equals(linkPos)
                && !targets.contains(target) && linkPos.closerThan(target, range);
    }

    @SubscribeEvent
    public static void onLogout(PlayerLoggedOutEvent event) {
        SESSIONS.remove(event.getEntity().getUUID());
    }

    private static final class Session {
        private final BlockPos linkPos;
        private final ResourceKey<Level> dimension;
        private long lastUsed;

        private Session(BlockPos linkPos, ResourceKey<Level> dimension, long lastUsed) {
            this.linkPos = linkPos;
            this.dimension = dimension;
            this.lastUsed = lastUsed;
        }

        private boolean isExpired() {
            return System.currentTimeMillis() - lastUsed > SESSION_TIMEOUT_MS;
        }
    }
}
