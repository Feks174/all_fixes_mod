package dev.feks.allfixmod.display;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.foundation.utility.AdventureUtil;
import dev.feks.allfixmod.AllFixCreateConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public final class AllFixDisplayLinkTargetsPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<AllFixDisplayLinkTargetsPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("allfixmod", "display_link_targets"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AllFixDisplayLinkTargetsPacket> STREAM_CODEC = StreamCodec.of(
            (buffer, packet) -> {
                buffer.writeBlockPos(packet.pos);
                buffer.writeVarInt(packet.targets.size());
                for (BlockPos target : packet.targets) {
                    buffer.writeBlockPos(target);
                }
            },
            buffer -> {
                BlockPos pos = buffer.readBlockPos();
                int count = buffer.readVarInt();
                if (count < 0 || count > AllFixDisplayLinkAccess.MAX_TARGETS) {
                    throw new IllegalArgumentException("Invalid Display Link target count: " + count);
                }
                List<BlockPos> targets = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    targets.add(buffer.readBlockPos());
                }
                return new AllFixDisplayLinkTargetsPacket(pos, targets);
            });

    public final BlockPos pos;
    public final List<BlockPos> targets;

    public AllFixDisplayLinkTargetsPacket(BlockPos pos, List<BlockPos> targets) {
        this.pos = pos;
        this.targets = List.copyOf(targets);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AllFixDisplayLinkTargetsPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> apply(packet, context.player()));
    }

    private static void apply(AllFixDisplayLinkTargetsPacket packet, net.minecraft.world.entity.player.Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.isSpectator()
                || AdventureUtil.isAdventure(serverPlayer) || packet.targets.size() > AllFixDisplayLinkAccess.MAX_TARGETS) {
            return;
        }
        if (!serverPlayer.canInteractWithBlock(packet.pos, 20)) {
            return;
        }
        Level level = serverPlayer.level();
        if (!level.isLoaded(packet.pos) || !(level.getBlockEntity(packet.pos) instanceof DisplayLinkBlockEntity link)
                || !(link instanceof AllFixDisplayLinkAccess access)) {
            return;
        }

        List<BlockPos> targets = new ArrayList<>(packet.targets.size());
        for (BlockPos target : packet.targets) {
            if (target.equals(link.getBlockPos()) || !link.getBlockPos().closerThan(target,
                    AllFixCreateConfig.DISPLAY_LINK_RANGE) || targets.contains(target)) {
                return;
            }
            targets.add(target);
        }
        access.allfix$setTargets(targets);
        link.updateGatheredData();
        link.notifyUpdate();
    }
}
