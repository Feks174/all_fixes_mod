package dev.feks.allfixmod.display.client;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class AllFixDisplaySourcesScreen extends Screen {
    private static final int PAGE_SIZE = 6;
    private static final int PANEL_WIDTH = 320;
    private static final int PANEL_HEIGHT = 250;

    private final Screen parent;
    private final List<DisplayLinkBlockEntity> links;
    private int page;

    public AllFixDisplaySourcesScreen(Screen parent, List<DisplayLinkBlockEntity> links) {
        super(Component.translatable("allfix.display.sources_title"));
        this.parent = parent;
        this.links = links == null ? List.of() : List.copyOf(links);
    }

    @Override
    protected void init() {
        super.init();
        int pageCount = Math.max(1, (links.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(pageCount - 1, page));
        int left = panelLeft();
        int top = panelTop();
        int start = page * PAGE_SIZE;
        for (int i = 0; i < PAGE_SIZE && start + i < links.size(); i++) {
            int index = start + i;
            DisplayLinkBlockEntity link = links.get(index);
            addRenderableWidget(Button.builder(sourceLabel(link, index), button ->
                    minecraft.setScreen(new AllFixDisplayLinkScreen(link, this)))
                    .bounds(left + 10, top + 45 + i * 24, 300, 20).build());
        }
        if (pageCount > 1) {
            addRenderableWidget(Button.builder(Component.literal("<"), button -> changePage(-1))
                    .bounds(left + 10, top + 205, 40, 20).build());
            addRenderableWidget(Button.builder(Component.literal(">"), button -> changePage(1))
                    .bounds(left + 270, top + 205, 40, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.back"), button ->
                minecraft.setScreen(parent)).bounds(left + 100, top + 205, 120, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xC0101010);
        super.render(graphics, mouseX, mouseY, partialTick);
        int top = panelTop();
        centered(graphics, getTitle(), width / 2, top + 8, 0xFFFFFF);
        int pageCount = Math.max(1, (links.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        centered(graphics, Component.translatable("allfix.display.page", page + 1, pageCount),
                width / 2, top + 28, 0xFFFFFF);
        if (links.isEmpty()) {
            centered(graphics, Component.translatable("allfix.display.no_sources"), width / 2, top + 90, 0xFF8080);
        }
    }

    private Component sourceLabel(DisplayLinkBlockEntity link, int index) {
        Component source = link.getBlockState().getBlock().getName();
        if (link.getLevel() != null) {
            source = link.getLevel().getBlockState(link.getSourcePosition()).getBlock().getName();
        }
        if (link.activeSource != null) {
            source = link.activeSource.getName();
        }
        return Component.translatable("allfix.display.source_entry", index + 1, source);
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    private void changePage(int direction) {
        int pageCount = Math.max(1, (links.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = (page + direction + pageCount) % pageCount;
        clearWidgets();
        init();
    }

    private int panelLeft() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int panelTop() {
        return (height - PANEL_HEIGHT) / 2;
    }

    private void centered(GuiGraphics graphics, Component text, int centerX, int y, int color) {
        graphics.drawString(font, text, centerX - font.width(text) / 2, y, color);
    }
}
