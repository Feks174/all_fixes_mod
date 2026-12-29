package dev.feks.allfixmod.display.client;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkScreen;
import net.minecraft.client.gui.screens.Screen;

public class AllFixDisplayLinkScreen extends DisplayLinkScreen {
    private final Screen parent;

    public AllFixDisplayLinkScreen(DisplayLinkBlockEntity link, Screen parent) {
        super(link);
        this.parent = parent;
    }

    @Override
    public void onClose() {
        super.onClose();
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
