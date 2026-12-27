package dev.feks.allfixmod.display;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;

public interface AllFixScreenAccess {
    void allfix$addButton(Button button);

    void allfix$removeButton(GuiEventListener listener);
}
