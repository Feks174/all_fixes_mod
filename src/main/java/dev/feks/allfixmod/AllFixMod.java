package dev.feks.allfixmod;

import dev.feks.allfixmod.chunk.AllFixChunkLoader;
import dev.feks.allfixmod.chunk.AllFixDiagnostics;
import dev.feks.allfixmod.chunk.AllFixWirelessConfig;
import dev.feks.allfixmod.display.AllFixDisplayBoardPacket;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(AllFixMod.MODID)
public final class AllFixMod {
    public static final String MODID = "allfixmod";

    public AllFixMod(IEventBus modEventBus, ModContainer modContainer) {
        AllFixDiagnostics.logOnce("constructor", "AllFixMod constructor");
        modContainer.registerConfig(ModConfig.Type.SERVER, AllFixWirelessConfig.SPEC, "allfixmod-server.toml");
        modEventBus.addListener(this::registerPayloads);
        modEventBus.addListener(this::registerChunkLoader);
        modEventBus.addListener(this::migrateWirelessConfig);
        NeoForge.EVENT_BUS.addListener(AllFixChunkLoader::onChunkUnload);
        NeoForge.EVENT_BUS.addListener(AllFixChunkLoader::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(AllFixChunkLoader::onServerStarting);
        NeoForge.EVENT_BUS.addListener(AllFixChunkLoader::onServerStopping);
        NeoForge.EVENT_BUS.addListener(AllFixChunkLoader::onServerStopped);
    }

    private void registerChunkLoader(RegisterTicketControllersEvent event) {
        if (ModList.get().isLoaded("create")) {
            event.register(AllFixChunkLoader.CONTROLLER);
            AllFixDiagnostics.logOnce("ticket-registration", "Registered allfixmod:wireless_chunks ticket controller");
        } else {
            AllFixDiagnostics.logOnce("ticket-registration-skipped", "Create is not loaded; wireless chunk tickets disabled");
        }
    }

    private void migrateWirelessConfig(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == AllFixWirelessConfig.SPEC) {
            AllFixWirelessConfig.migrateLegacyDefaultRange();
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        if (!ModList.get().isLoaded("create")) {
            return;
        }
        event.registrar(MODID).playToServer(
                AllFixDisplayBoardPacket.TYPE,
                AllFixDisplayBoardPacket.STREAM_CODEC,
                AllFixDisplayBoardPacket::handle);
    }
}
