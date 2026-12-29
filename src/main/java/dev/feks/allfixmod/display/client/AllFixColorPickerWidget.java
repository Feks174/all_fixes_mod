package dev.feks.allfixmod.display.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class AllFixColorPickerWidget extends AbstractWidget {
    private static final int[] PALETTE = {
            0x000000, 0x404040, 0x808080, 0xC0C0C0, 0xFFFFFF, 0xD3C6BA, 0x800000, 0xA0522D,
            0xFF0000, 0xFF8000, 0xFFFF00, 0x80FF00, 0x00FF00, 0x008080, 0x00FFFF, 0x0000FF,
            0x8000FF, 0xFF00FF, 0xFF0080, 0xFFCCCC, 0xFF9999, 0xFF6666, 0xFF3333, 0xFFFFCC,
            0xFFFF99, 0xFFFF66, 0xCCFFCC, 0x99FFCC, 0x99FFFF, 0x9999FF, 0xCC99FF, 0xFFFFFFFF
    };
    private static final int COLUMNS = 8;
    private static final int CELL = 16;
    private static final int GAP = 3;
    private static final int SLIDER_Y = 82;
    private static final int SLIDER_STEP = 14;
    private static final int BAR_WIDTH = 150;

    private final Consumer<Integer> listener;
    private int rgb;
    private int activeChannel = -1;

    public AllFixColorPickerWidget(int x, int y, int width, int height, int rgb, Consumer<Integer> listener) {
        super(x, y, width, height, Component.literal("RGB color"));
        this.rgb = rgb & 0xFFFFFF;
        this.listener = listener;
    }

    public int getRgb() {
        return rgb;
    }

    public void setRgb(int rgb) {
        int value = rgb & 0xFFFFFF;
        if (this.rgb == value) {
            return;
        }
        this.rgb = value;
        listener.accept(value);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        for (int i = 0; i < PALETTE.length; i++) {
            int cellX = getX() + (i % COLUMNS) * (CELL + GAP);
            int cellY = getY() + (i / COLUMNS) * (CELL + GAP);
            if (mouseX >= cellX && mouseX < cellX + CELL && mouseY >= cellY && mouseY < cellY + CELL) {
                setRgb(PALETTE[i]);
                return;
            }
        }
        for (int channel = 0; channel < 3; channel++) {
            int sliderY = getY() + SLIDER_Y + channel * SLIDER_STEP;
            if (mouseX >= getX() + 14 && mouseX <= getX() + 14 + BAR_WIDTH
                    && mouseY >= sliderY && mouseY <= sliderY + 12) {
                activeChannel = channel;
                updateChannel(mouseX);
                return;
            }
        }
    }

    @Override
    protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        if (activeChannel >= 0) {
            updateChannel(mouseX);
        }
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        activeChannel = -1;
    }

    private void updateChannel(double mouseX) {
        float fraction = (float) (mouseX - (getX() + 14)) / BAR_WIDTH;
        fraction = Math.max(0.0f, Math.min(1.0f, fraction));
        int value = Math.round(fraction * 255.0f);
        int shift = 16 - activeChannel * 8;
        setRgb((rgb & ~(0xFF << shift)) | (value << shift));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (int i = 0; i < PALETTE.length; i++) {
            int cellX = getX() + (i % COLUMNS) * (CELL + GAP);
            int cellY = getY() + (i / COLUMNS) * (CELL + GAP);
            int border = rgb == (PALETTE[i] & 0xFFFFFF) ? 0xFFFFFFFF : 0xFF606060;
            graphics.fill(cellX - 1, cellY - 1, cellX + CELL + 1, cellY + CELL + 1, border);
            graphics.fill(cellX, cellY, cellX + CELL, cellY + CELL, 0xFF000000 | PALETTE[i]);
        }

        graphics.fill(getX() + 183, getY() - 1, getX() + 215, getY() + 74, 0xFF808080);
        graphics.fill(getX() + 184, getY(), getX() + 214, getY() + 73, 0xFF000000 | rgb);

        String[] names = {"R", "G", "B"};
        int[] colors = {0xFFFF5555, 0xFF55FF55, 0xFF5555FF};
        for (int channel = 0; channel < 3; channel++) {
            int sliderY = getY() + SLIDER_Y + channel * SLIDER_STEP;
            int value = channelValue(channel);
            graphics.drawString(Minecraft.getInstance().font, names[channel], getX(), sliderY + 2, 0xFFFFFFFF);
            graphics.fill(getX() + 14, sliderY, getX() + 14 + BAR_WIDTH, sliderY + 10, 0xFF404040);
            graphics.fill(getX() + 14, sliderY,
                    getX() + 14 + (BAR_WIDTH * value + 127) / 255, sliderY + 10, colors[channel]);
            graphics.drawString(Minecraft.getInstance().font, Integer.toString(value),
                    getX() + 168, sliderY + 2, 0xFFFFFFFF);
        }
    }

    private int channelValue(int channel) {
        return rgb >> (16 - channel * 8) & 0xFF;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
