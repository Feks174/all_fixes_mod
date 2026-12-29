package dev.feks.allfixmod.display;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.foundation.utility.AdventureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class AllFixDisplayBoardPacket implements CustomPacketPayload {
    public static final int MAX_TEXT_LENGTH = 256;
    public static final CustomPacketPayload.Type<AllFixDisplayBoardPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("allfixmod", "display_board"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AllFixDisplayBoardPacket> STREAM_CODEC = StreamCodec.of(
            (buffer, packet) -> {
                buffer.writeBlockPos(packet.pos);
                buffer.writeBlockPos(packet.interactionPos);
                buffer.writeVarInt(packet.line);
                buffer.writeBoolean(packet.textSet);
                buffer.writeUtf(packet.text);
                buffer.writeInt(packet.rgb);
                buffer.writeVarInt(packet.fontSize);
            },
            buffer -> new AllFixDisplayBoardPacket(
                    buffer.readBlockPos(),
                    buffer.readBlockPos(),
                    buffer.readVarInt(),
                    buffer.readBoolean(),
                    buffer.readUtf(),
                    buffer.readInt(),
                    buffer.readVarInt()));

    public final BlockPos pos;
    public final BlockPos interactionPos;
    public final int line;
    public final boolean textSet;
    public final String text;
    public final int rgb;
    public final int fontSize;

    public AllFixDisplayBoardPacket(BlockPos pos, int line, boolean textSet, String text, int rgb, int fontSize) {
        this(pos, pos, line, textSet, text, rgb, fontSize);
    }

    public AllFixDisplayBoardPacket(BlockPos pos, BlockPos interactionPos, int line, boolean textSet, String text,
                                    int rgb, int fontSize) {
        this.pos = pos;
        this.interactionPos = interactionPos;
        this.line = line;
        this.textSet = textSet;
        this.text = text;
        this.rgb = rgb;
        this.fontSize = fontSize;
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AllFixDisplayBoardPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> apply(packet, context.player()));
    }

    private static void apply(AllFixDisplayBoardPacket packet, net.minecraft.world.entity.player.Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.isSpectator()
                || AdventureUtil.isAdventure(serverPlayer)) {
            return;
        }
        if ((packet.textSet && packet.text.length() > MAX_TEXT_LENGTH)
                || !serverPlayer.canInteractWithBlock(packet.interactionPos, 20)) {
            return;
        }
        Level level = serverPlayer.level();
        if (!level.isLoaded(packet.pos) || !level.isLoaded(packet.interactionPos)) {
            return;
        }
        if (!packet.pos.equals(packet.interactionPos)) {
            BlockEntity anchor = level.getBlockEntity(packet.interactionPos);
            if (!(anchor instanceof DisplayLinkBlockEntity link)
                    || !link.getTargetPosition().equals(packet.pos)) {
                return;
            }
        }
        BlockEntity blockEntity = level.getBlockEntity(packet.pos);
        if (!(blockEntity instanceof FlapDisplayBlockEntity display)) {
            return;
        }
        FlapDisplayBlockEntity controller = display.getController();
        if (controller == null || packet.line < 0 || packet.line >= AllFixFlapDisplayAccess.MAX_LINES) {
            return;
        }
        if (packet.textSet && packet.line >= controller.getLines().size()) {
            return;
        }
        if (controller instanceof AllFixFlapDisplayAccess access) {
            access.allfix$setRgb(packet.line, packet.rgb);
            access.allfix$setFontSize(packet.line, packet.fontSize);
        }
        if (packet.textSet) {
            controller.applyTextManually(packet.line,
                    packet.text.isEmpty() ? null : Component.literal(packet.text));
        }
        controller.notifyUpdate();
    }
}
