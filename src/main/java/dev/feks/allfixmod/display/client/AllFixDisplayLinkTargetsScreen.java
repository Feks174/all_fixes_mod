package dev.feks.allfixmod.display.client;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import dev.feks.allfixmod.AllFixCreateConfig;
import dev.feks.allfixmod.display.AllFixDisplayLinkAccess;
import dev.feks.allfixmod.display.AllFixDisplayLinkTargetsPacket;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class AllFixDisplayLinkTargetsScreen extends Screen {
    private static final int PANEL_WIDTH = 280;
    private static final int ROW_HEIGHT = 20;

    private final Screen parent;
    private final DisplayLinkBlockEntity link;
    private final List<String> rows = new ArrayList<>();
    private final List<EditBox> editBoxes = new ArrayList<>();
    private String error = "";

    public AllFixDisplayLinkTargetsScreen(Screen parent, DisplayLinkBlockEntity link) {
        super(Component.translatable("allfix.display.targets_title"));
        this.parent = parent;
        this.link = link;
        if (link instanceof AllFixDisplayLinkAccess access) {
            for (BlockPos target : access.allfix$getTargets()) {
                rows.add(formatTarget(target));
            }
        } else if (!link.getTargetPosition().equals(link.getBlockPos())) {
            rows.add(formatTarget(link.getTargetPosition()));
        }
        if (rows.isEmpty()) {
            rows.add("");
        }
    }

    @Override
    protected void init() {
        super.init();
        editBoxes.clear();
        int left = panelLeft();
        int top = panelTop();
        for (int i = 0; i < rows.size(); i++) {
            final int index = i;
            EditBox editBox = new EditBox(font, left + 28, top + 36 + i * ROW_HEIGHT, 210, 16,
                    Component.translatable("allfix.display.targets_row", i + 1));
            editBox.setMaxLength(64);
            editBox.setValue(rows.get(i));
            editBox.setResponder(value -> rows.set(index, value));
            addRenderableWidget(editBox);
            editBoxes.add(editBox);
            addRenderableWidget(Button.builder(Component.literal("x"), button -> removeRow(index))
                    .bounds(left + 242, top + 34 + i * ROW_HEIGHT, 24, 18).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.targets_add"),
                button -> addRow()).bounds(left + 10, top + panelHeight() - 24, 70, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.save"),
                button -> close(true)).bounds(left + 90, top + panelHeight() - 24, 85, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.cancel"),
                button -> close(false)).bounds(left + 185, top + panelHeight() - 24, 85, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xC0101010);
        graphics.fill(panelLeft() - 4, panelTop() - 4, panelLeft() + PANEL_WIDTH + 4,
                panelTop() + panelHeight() + 4, 0xC0101010);
        super.render(graphics, mouseX, mouseY, partialTick);
        centered(graphics, getTitle(), width / 2, panelTop() + 7, 0xFFFFFF);
        centered(graphics, Component.translatable("allfix.display.targets_hint"), width / 2,
                panelTop() + 21, 0xA0A0A0);
        for (int i = 0; i < rows.size(); i++) {
            graphics.drawString(font, Component.translatable("allfix.display.targets_row", i + 1),
                    panelLeft() + 5, panelTop() + 40 + i * ROW_HEIGHT, 0xD3D3D3);
        }
        if (!error.isEmpty()) {
            centered(graphics, Component.literal(error), width / 2, panelTop() + panelHeight() - 38, 0xFF5555);
        }
    }

    @Override
    public void onClose() {
        close(false);
    }

    private void addRow() {
        readRows();
        if (rows.size() >= AllFixDisplayLinkAccess.MAX_TARGETS) {
            error = Component.translatable("allfix.display.targets_too_many").getString();
            return;
        }
        rows.add("");
        error = "";
        rebuild();
    }

    private void removeRow(int index) {
        readRows();
        if (index >= 0 && index < rows.size()) {
            rows.remove(index);
        }
        if (rows.isEmpty()) {
            rows.add("");
        }
        error = "";
        rebuild();
    }

    private void rebuild() {
        clearWidgets();
        init();
    }

    private void readRows() {
        for (int i = 0; i < editBoxes.size() && i < rows.size(); i++) {
            rows.set(i, editBoxes.get(i).getValue());
        }
    }

    private void close(boolean save) {
        if (save) {
            readRows();
            List<BlockPos> targets = new ArrayList<>();
            for (String row : rows) {
                if (row == null || row.isBlank()) {
                    continue;
                }
                BlockPos target = parseTarget(row);
                if (target == null || target.equals(link.getBlockPos()) || targets.contains(target)
                        || !link.getBlockPos().closerThan(target, AllFixCreateConfig.DISPLAY_LINK_RANGE)) {
                    error = Component.translatable("allfix.display.targets_invalid").getString();
                    return;
                }
                targets.add(target);
                if (targets.size() > AllFixDisplayLinkAccess.MAX_TARGETS) {
                    error = Component.translatable("allfix.display.targets_too_many").getString();
                    return;
                }
            }
            CatnipServices.NETWORK.sendToServer(new AllFixDisplayLinkTargetsPacket(link.getBlockPos(), targets));
        }
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    private int panelLeft() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int panelTop() {
        return (height - panelHeight()) / 2;
    }

    private int panelHeight() {
        return 86 + Math.max(1, rows.size()) * ROW_HEIGHT;
    }

    private void centered(GuiGraphics graphics, Component text, int centerX, int y, int color) {
        graphics.drawString(font, text, centerX - font.width(text) / 2, y, color);
    }

    private static String formatTarget(BlockPos target) {
        return target.getX() + " " + target.getY() + " " + target.getZ();
    }

    private static BlockPos parseTarget(String value) {
        String[] parts = value.trim().split("[\\s,]+");
        if (parts.length != 3) {
            return null;
        }
        try {
            return new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
