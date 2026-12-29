package dev.feks.allfixmod.display.client;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import dev.feks.allfixmod.AllFixMod;
import dev.feks.allfixmod.display.AllFixDisplayLinkTargetPickPacket;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = AllFixMod.MODID)
public final class AllFixDisplayLinkTargetPickClientHandler {
    private static BlockPos activeLink;

    private AllFixDisplayLinkTargetPickClientHandler() {
    }

    public static void start(DisplayLinkBlockEntity link) {
        activeLink = link.getBlockPos();
        CatnipServices.NETWORK.sendToServer(AllFixDisplayLinkTargetPickPacket.start(activeLink));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void rightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (activeLink == null || !event.getLevel().isClientSide || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Player player = event.getEntity();
        if (player == null || player.isSpectator()) {
            activeLink = null;
            return;
        }
        if (player.isShiftKeyDown()) {
            CatnipServices.NETWORK.sendToServer(AllFixDisplayLinkTargetPickPacket.stop(activeLink));
            activeLink = null;
        } else {
            CatnipServices.NETWORK.sendToServer(AllFixDisplayLinkTargetPickPacket.add(activeLink, event.getPos()));
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (activeLink == null) {
            return;
        }
        if (minecraft.player == null) {
            activeLink = null;
        } else if (minecraft.screen != null) {
            CatnipServices.NETWORK.sendToServer(AllFixDisplayLinkTargetPickPacket.stop(activeLink));
            activeLink = null;
        }
    }
}
