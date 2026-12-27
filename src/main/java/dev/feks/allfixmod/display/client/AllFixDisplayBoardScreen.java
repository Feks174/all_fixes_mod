package dev.feks.allfixmod.display.client;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkScreen;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.content.trains.display.FlapDisplayLayout;
import com.simibubi.create.content.trains.display.FlapDisplaySection;
import dev.feks.allfixmod.display.AllFixDisplayBoardPacket;
import dev.feks.allfixmod.display.AllFixFlapDisplayAccess;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AllFixDisplayBoardScreen extends Screen {
    private static final int[] FONT_SIZES = {6, 8, 9, 10, 11, 12, 14, 16, 18, 20, 24, 28, 32, 36, 48, 64, 72};
    private static final int PANEL_WIDTH = 250;
    private static final int PANEL_HEIGHT = 290;
    private static final int CHUNK_RADIUS = 8;

    private final Screen parent;
    private final BlockPos origin;
    private final BlockPos interactionPos;
    private final FlapDisplayBlockEntity controller;
    private final List<DisplayLinkBlockEntity> links;
    private final int targetLine;
    private AllFixColorPickerWidget colorPicker;
    private EditBox textBox;
    private int lineIndex;
    private int lineCount = 1;
    private int rgb = 0xD3C6BA;
    private int fontSize = 12;
    private String currentText = "";
    private boolean textEdited;
    private boolean updatingText;

    public AllFixDisplayBoardScreen(DisplayLinkScreen parent, DisplayLinkBlockEntity link, int targetLine) {
        this(parent, link.getTargetPosition(), link.getBlockPos(), controllerFrom(link), targetLine, linksFrom(link));
    }

    public AllFixDisplayBoardScreen(BlockPos origin, FlapDisplayBlockEntity controller,
                                    List<DisplayLinkBlockEntity> links) {
        this(null, origin, origin, controller, 0, links);
    }

    public AllFixDisplayBoardScreen(Screen parent, BlockPos origin, BlockPos interactionPos,
                                    FlapDisplayBlockEntity controller, int targetLine,
                                    List<DisplayLinkBlockEntity> links) {
        super(Component.translatable("allfix.display.title"));
        this.parent = parent;
        this.origin = origin;
        this.interactionPos = interactionPos;
        this.controller = controller;
        this.targetLine = targetLine;
        this.links = links == null ? List.of() : List.copyOf(links);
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
                .bounds(left + 220, top + 22, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("-"), button -> changeFontSize(-1))
                .bounds(left + 10, top + 70, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> changeFontSize(1))
                .bounds(left + 220, top + 70, 20, 20).build());

        textBox = new EditBox(font, left + 10, top + 55, 230, 16,
                Component.translatable("allfix.display.text"));
        textBox.setMaxLength(AllFixDisplayBoardPacket.MAX_TEXT_LENGTH);
        textBox.setValue(currentText);
        textBox.setResponder(value -> {
            if (!updatingText) {
                textEdited = true;
            }
        });
        addRenderableWidget(textBox);

        colorPicker = new AllFixColorPickerWidget(left + 10, top + 96, 230, 128, rgb, value -> rgb = value);
        addRenderableWidget(colorPicker);
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.sources", links.size()),
                button -> minecraft.setScreen(new AllFixDisplaySourcesScreen(this, links)))
                .bounds(left + 10, top + 228, 230, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.save"), button -> close(true))
                .bounds(left + 10, top + 254, 110, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("allfix.display.cancel"), button -> close(false))
                .bounds(left + 130, top + 254, 110, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xC0101010);
        super.render(graphics, mouseX, mouseY, partialTick);
        int top = panelTop();
        centered(graphics, getTitle(), width / 2, top + 6, 0xFFFFFF);
        centered(graphics, Component.translatable("allfix.display.line", lineIndex + 1, lineCount),
                width / 2, top + 29, 0xFFFFFF);
        centered(graphics, Component.translatable("allfix.display.text"), width / 2, top + 44, 0xFFFFFF);
        centered(graphics, Component.translatable("allfix.display.font_size", fontSize),
                width / 2, top + 77, 0xFFFFFF);
        centered(graphics, Component.translatable("allfix.display.text_hint"), width / 2, top + 218, 0xA0A0A0);
    }

    @Override
    public void onClose() {
        close(false);
    }

    private void changeLine(int direction) {
        lineIndex = (lineIndex + direction + lineCount) % lineCount;
        loadLine();
        updateTextBox();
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
        currentText = readLineText();
        textEdited = false;
        if (controller instanceof AllFixFlapDisplayAccess access) {
            int storedRgb = access.allfix$getRgb(lineIndex);
            rgb = storedRgb < 0 ? 0xD3C6BA : storedRgb;
            fontSize = access.allfix$getFontSize(lineIndex);
        } else {
            rgb = 0xD3C6BA;
            fontSize = 12;
        }
    }

    private String readLineText() {
        if (controller == null || lineIndex < 0 || lineIndex >= controller.getLines().size()) {
            return "";
        }
        FlapDisplayLayout layout = controller.getLines().get(lineIndex);
        if (layout == null || layout.getSections() == null) {
            return "";
        }
        StringBuilder text = new StringBuilder();
        for (FlapDisplaySection section : layout.getSections()) {
            if (section != null && section.getText() != null) {
                text.append(section.getText().getString());
            }
        }
        return text.toString();
    }

    private void updateTextBox() {
        if (textBox == null) {
            return;
        }
        updatingText = true;
        textBox.setValue(currentText);
        updatingText = false;
    }

    private void close(boolean save) {
        if (save && controller != null && origin != null) {
            String value = textBox == null ? currentText : textBox.getValue();
            CatnipServices.NETWORK.sendToServer(new AllFixDisplayBoardPacket(
                    origin, interactionPos, lineIndex, textEdited, value, rgb, fontSize));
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
        graphics.drawString(font, text, centerX - font.width(text) / 2, y, color);
    }

    private static FlapDisplayBlockEntity controllerFrom(DisplayLinkBlockEntity link) {
        if (link.getLevel() == null) {
            return null;
        }
        BlockEntity target = link.getLevel().getBlockEntity(link.getTargetPosition());
        if (!(target instanceof FlapDisplayBlockEntity display)) {
            return null;
        }
        return display.getController();
    }

    private static List<DisplayLinkBlockEntity> linksFrom(DisplayLinkBlockEntity link) {
        FlapDisplayBlockEntity controller = controllerFrom(link);
        return controller == null || link.getLevel() == null ? List.of() : findLinks(link.getLevel(), controller);
    }

    public static FlapDisplayBlockEntity controllerAt(Level level, BlockPos pos) {
        if (level == null || !(level.getBlockEntity(pos) instanceof FlapDisplayBlockEntity display)) {
            return null;
        }
        return display.getController();
    }

    public static List<DisplayLinkBlockEntity> findLinks(Level level, FlapDisplayBlockEntity controller) {
        if (level == null || controller == null) {
            return List.of();
        }
        BlockPos center = controller.getBlockPos();
        Map<Long, DisplayLinkBlockEntity> found = new LinkedHashMap<>();
        ChunkPos centerChunk = new ChunkPos(center);
        int chunkRadius = Math.max(CHUNK_RADIUS,
                Minecraft.getInstance().options.getEffectiveRenderDistance() + 2);
        for (int dx = -chunkRadius; dx <= chunkRadius; dx++) {
            for (int dz = -chunkRadius; dz <= chunkRadius; dz++) {
                LevelChunk chunk = level.getChunk(centerChunk.x + dx, centerChunk.z + dz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (blockEntity instanceof DisplayLinkBlockEntity) {
                        collectLink(level, blockEntity.getBlockPos(), center, found);
                    }
                }
            }
        }
        List<DisplayLinkBlockEntity> result = new ArrayList<>(found.values());
        result.sort(Comparator.comparingLong(link -> link.getBlockPos().asLong()));
        return result;
    }

    private static void collectLink(Level level, BlockPos pos, BlockPos controllerPos,
                                    Map<Long, DisplayLinkBlockEntity> found) {
        if (!(level.getBlockEntity(pos) instanceof DisplayLinkBlockEntity link)) {
            return;
        }
        BlockEntity target = level.getBlockEntity(link.getTargetPosition());
        if (!(target instanceof FlapDisplayBlockEntity display)) {
            return;
        }
        FlapDisplayBlockEntity targetController = display.getController();
        if (targetController == null || !targetController.getBlockPos().equals(controllerPos)) {
            return;
        }
        found.putIfAbsent(pos.asLong(), link);
    }
}
