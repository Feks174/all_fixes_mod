package dev.feks.allfixmod.display.client;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkConfigurationPacket;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkScreen;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import dev.feks.allfixmod.display.AllFixDisplaySettings;
import dev.feks.allfixmod.display.AllFixFlapDisplayAccess;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

public class AllFixDisplayBoardScreen extends Screen {
    private static final int[] FONT_SIZES = {6, 8, 9, 10, 11, 12, 14, 16, 18, 20, 24, 28, 32, 36, 48, 64, 72};
    private static final int PANEL_WIDTH = 240;
    private static final int PANEL_HEIGHT = 230;

    private final DisplayLinkScreen parent;
    private final DisplayLinkBlockEntity link;
    private final int targetLine;
    private FlapDisplayBlockEntity controller;
    private AllFixColorPickerWidget colorPicker;
    private int lineIndex;
    private int lineCount = 1;
    private int rgb = 0xD3C6BA;
    private int fontSize = 12;

    public AllFixDisplayBoardScreen(DisplayLinkScreen parent, DisplayLinkBlockEntity link, int targetLine) {
        super(Component.translatable("allfix.display.title"));
        this.parent = parent;
        this.link = link;
        this.targetLine = targetLine;
        if (link.getLevel() != null) {
            BlockEntity target = link.getLevel().getBlockEntity(link.getTargetPosition());
            if (target instanceof FlapDisplayBlockEntity display) {
                FlapDisplayBlockEntity found = display.getController();
                controller = found == null ? display : found;
            }
        }
        if (controller != null) {
            lineCount = Math.max(1, controller.ySize * 2);
        }
        lineIndex = Math.max(0, Math.min(targetLine, lineCount - 1));
        loadLine();
    }

    @Override
    protected void init() {
        super.init();
        int left = panelLeft();
        int top = panelTop();
        addRenderableWidget(Button.builder(Component.literal("<"), button -> changeLine(-1))
                .bounds(left + 10, top + 22, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), button -> changeLine(1))
                .bounds(left + 210, top + 22, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("-"), button -> changeFontSize(-1))
                .bounds(left + 10, top + 45, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> changeFontSize(1))
                .bounds(left + 210, top + 45, 20, 20).build());
        colorPicker = new AllFixColorPickerWidget(left + 10, top + 68, 220, 128, rgb, value -> rgb = value);
        addRenderableWidget(colorPicker);
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.save"), button -> close(true))
                .bounds(left + 10, top + 204, 105, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.cancel"), button -> close(false))
                .bounds(left + 125, top + 204, 105, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xC0101010);
        super.render(graphics, mouseX, mouseY, partialTick);
        int top = panelTop();
        centered(graphics, getTitle(), width / 2, top + 6, 0xFFFFFF);
        centered(graphics, Component.translatable("allfix.display.line", lineIndex + 1, lineCount),
                width / 2, top + 29, 0xFFFFFF);
        centered(graphics, Component.translatable("allfix.display.font_size", fontSize),
                width / 2, top + 52, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        close(false);
    }

    private void changeLine(int direction) {
        lineIndex = (lineIndex + direction + lineCount) % lineCount;
        loadLine();
        if (colorPicker != null) {
            colorPicker.setRgb(rgb);
        }
    }

    private void changeFontSize(int direction) {
        int index = 0;
        for (int i = 0; i < FONT_SIZES.length; i++) {
            if (FONT_SIZES[i] == fontSize) {
                index = i;
                break;
            }
        }
        index = Math.max(0, Math.min(FONT_SIZES.length - 1, index + direction));
        fontSize = FONT_SIZES[index];
    }

    private void loadLine() {
        if (controller instanceof AllFixFlapDisplayAccess access) {
            int storedRgb = access.allfix$getRgb(lineIndex);
            rgb = storedRgb < 0 ? 0xD3C6BA : storedRgb;
            fontSize = access.allfix$getFontSize(lineIndex);
        } else {
            rgb = 0xD3C6BA;
            fontSize = 12;
        }
    }

    private void close(boolean save) {
        if (save) {
            CompoundTag data = new CompoundTag();
            data.putInt(AllFixDisplaySettings.LINE_KEY, lineIndex);
            data.putInt(AllFixDisplaySettings.RGB_KEY, rgb);
            data.putInt(AllFixDisplaySettings.FONT_SIZE_KEY, fontSize);
            CatnipServices.NETWORK.sendToServer(new DisplayLinkConfigurationPacket(
                    link.getBlockPos(), data, targetLine));
        }
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    private int panelLeft() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int panelTop() {
        return (height - PANEL_HEIGHT) / 2;
    }

    private void centered(GuiGraphics graphics, Component text, int centerX, int y, int color) {
        graphics.drawString(font, text, centerX - font.width(text.getString()) / 2, y, color);
    }
}
