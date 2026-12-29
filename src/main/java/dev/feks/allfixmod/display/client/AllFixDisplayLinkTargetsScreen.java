package dev.feks.allfixmod.display.client;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import dev.feks.allfixmod.AllFixCreateConfig;
import dev.feks.allfixmod.display.AllFixDisplayLinkAccess;
import dev.feks.allfixmod.display.AllFixDisplayLinkTargetPickPacket;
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
    private static final int ROW_HEIGHT = 18;
    private static final int PAGE_SIZE = 3;

    private final Screen parent;
    private final DisplayLinkBlockEntity link;
    private final List<String> rows = new ArrayList<>();
    private final List<EditBox> editBoxes = new ArrayList<>();
    private final List<Integer> visibleIndices = new ArrayList<>();
    private int page;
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
        visibleIndices.clear();
        int lastPage = Math.max(0, (rows.size() - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, lastPage));
        int start = page * PAGE_SIZE;
        int end = Math.min(rows.size(), start + PAGE_SIZE);
        int left = panelLeft();
        int top = panelTop();
        for (int i = start; i < end; i++) {
            final int index = i;
            int row = i - start;
            EditBox editBox = new EditBox(font, left + 28, top + 36 + row * ROW_HEIGHT, 210, 14,
                    Component.translatable("allfix.display.targets_row", i + 1));
            editBox.setMaxLength(64);
            editBox.setValue(rows.get(i));
            editBox.setResponder(value -> {
                if (index < rows.size()) {
                    rows.set(index, value);
                }
            });
            addRenderableWidget(editBox);
            editBoxes.add(editBox);
            visibleIndices.add(index);
            addRenderableWidget(Button.builder(Component.literal("x"), button -> removeRow(index))
                    .bounds(left + 242, top + 34 + row * ROW_HEIGHT, 24, 16).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.targets_pick"),
                button -> pickTargets()).bounds(left + 60, top + panelHeight() - 48, 210, 18).build());
        int bottom = top + panelHeight() - 24;
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.targets_add"),
                button -> addRow()).bounds(left + 10, bottom, 70, 20).build());
        if (rows.size() > PAGE_SIZE) {
            addRenderableWidget(Button.builder(Component.literal("<"), button -> changePage(-1))
                    .bounds(left + 84, bottom, 18, 20).build());
            addRenderableWidget(Button.builder(Component.literal(">"), button -> changePage(1))
                    .bounds(left + 105, bottom, 18, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.save"),
                button -> close(true)).bounds(left + 130, bottom, 70, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.cancel"),
                button -> close(false)).bounds(left + 205, bottom, 65, 20).build());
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
        for (int i = 0; i < visibleIndices.size(); i++) {
            int rowIndex = visibleIndices.get(i);
            graphics.drawString(font, Component.translatable("allfix.display.targets_row", rowIndex + 1),
                    panelLeft() + 5, panelTop() + 40 + i * ROW_HEIGHT, 0xD3D3D3);
        }
        if (rows.size() > PAGE_SIZE) {
            int lastPage = (rows.size() - 1) / PAGE_SIZE + 1;
            graphics.drawString(font, (page + 1) + "/" + lastPage, panelLeft() + 10,
                    panelTop() + panelHeight() - 43, 0xA0A0A0);
        }
        if (!error.isEmpty()) {
            centered(graphics, Component.literal(error), width / 2, panelTop() + panelHeight() - 68, 0xFF5555);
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
        page = (rows.size() - 1) / PAGE_SIZE;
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
        page = Math.min(page, Math.max(0, (rows.size() - 1) / PAGE_SIZE));
        error = "";
        rebuild();
    }

    private void changePage(int direction) {
        readRows();
        int lastPage = Math.max(0, (rows.size() - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(lastPage, page + direction));
        error = "";
        rebuild();
    }

    private void rebuild() {
        clearWidgets();
        init();
    }

    private void readRows() {
        for (int i = 0; i < editBoxes.size() && i < visibleIndices.size(); i++) {
            int rowIndex = visibleIndices.get(i);
            if (rowIndex < rows.size()) {
                rows.set(rowIndex, editBoxes.get(i).getValue());
            }
        }
    }

    private void pickTargets() {
        List<BlockPos> targets = readTargets();
        if (targets == null) {
            return;
        }
        CatnipServices.NETWORK.sendToServer(new AllFixDisplayLinkTargetsPacket(link.getBlockPos(), targets));
        AllFixDisplayLinkTargetPickClientHandler.start(link);
        if (minecraft != null) {
            minecraft.setScreen(null);
        }
    }

    private List<BlockPos> readTargets() {
        readRows();
        List<BlockPos> targets = new ArrayList<>();
        for (String row : rows) {
            if (row == null || row.isBlank()) {
                continue;
            }
            BlockPos target = parseTarget(row);
            if (target == null || !AllFixDisplayLinkTargetPickPacket.isValidTarget(link.getBlockPos(), target, targets,
                    AllFixCreateConfig.displayLinkRange())) {
                error = Component.translatable("allfix.display.targets_invalid").getString();
                return null;
            }
            targets.add(target);
            if (targets.size() > AllFixDisplayLinkAccess.MAX_TARGETS) {
                error = Component.translatable("allfix.display.targets_too_many").getString();
                return null;
            }
        }
        return targets;
    }

    private void close(boolean save) {
        if (save) {
            List<BlockPos> targets = readTargets();
            if (targets == null) {
                return;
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
        int visible = Math.min(PAGE_SIZE, Math.max(1, rows.size() - page * PAGE_SIZE));
        return 106 + visible * ROW_HEIGHT;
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
