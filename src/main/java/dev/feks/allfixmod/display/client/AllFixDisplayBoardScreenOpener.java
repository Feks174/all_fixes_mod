package dev.feks.allfixmod.display.client;

import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class AllFixDisplayBoardScreenOpener {
    private AllFixDisplayBoardScreenOpener() {
    }

    public static void open(Level level, BlockPos pos) {
        FlapDisplayBlockEntity controller = AllFixDisplayBoardScreen.controllerAt(level, pos);
        if (controller == null) {
            return;
        }
        Minecraft.getInstance().setScreen(new AllFixDisplayBoardScreen(
                pos, controller, AllFixDisplayBoardScreen.findLinks(level, controller)));
    }
}
