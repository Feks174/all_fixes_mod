package dev.feks.allfixmod;

import dev.feks.allfixmod.display.AllFixDisplayBoardPacket;
import dev.feks.allfixmod.display.AllFixDisplayLinkTargetPickPacket;
import dev.feks.allfixmod.display.AllFixDisplayLinkTargetsPacket;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(AllFixMod.MODID)
public final class AllFixMod {
    public static final String MODID = "allfixmod";

    public AllFixMod(IEventBus modEventBus) {
        modEventBus.addListener(this::registerPayloads);
        modEventBus.addListener(EventPriority.LOWEST, AllFixCreateConfig::onLoading);
        modEventBus.addListener(EventPriority.LOWEST, AllFixCreateConfig::onReloading);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        if (!ModList.get().isLoaded("create")) {
            return;
        }
        event.registrar(MODID).playToServer(
                AllFixDisplayBoardPacket.TYPE,
                AllFixDisplayBoardPacket.STREAM_CODEC,
                AllFixDisplayBoardPacket::handle);
        event.registrar(MODID).playToServer(
                AllFixDisplayLinkTargetsPacket.TYPE,
                AllFixDisplayLinkTargetsPacket.STREAM_CODEC,
                AllFixDisplayLinkTargetsPacket::handle);
        event.registrar(MODID).playToServer(
                AllFixDisplayLinkTargetPickPacket.TYPE,
                AllFixDisplayLinkTargetPickPacket.STREAM_CODEC,
                AllFixDisplayLinkTargetPickPacket::handle);
    }
}
