package dev.feks.allfixmod.display.mixin.client;

import com.mojang.blaze3d.font.GlyphInfo;
import com.simibubi.create.content.trains.display.FlapDisplaySection;
import dev.feks.allfixmod.display.AllFixFlapDisplaySectionAccess;
import dev.feks.allfixmod.display.client.AllFixRenderContext;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.simibubi.create.content.trains.display.FlapDisplayRenderer$FlapDisplayRenderOutput", remap = false)
public abstract class FlapDisplayRenderOutputMixin {
    @Shadow
    FlapDisplaySection section;
    @Shadow
    float x;
    @Shadow
    private int lineIndex;
    @Shadow
    private Level level;
    @Shadow
    @Final
    MultiBufferSource bufferSource;
    @Shadow
    @Final
    float r;
    @Shadow
    @Final
    float g;
    @Shadow
    @Final
    float b;
    @Shadow
    @Final
    float a;
    @Shadow
    @Final
    Matrix4f pose;
    @Shadow
    @Final
    int light;
    @Shadow
    @Final
    boolean paused;

    @Shadow
    private FontSet getFontSet() {
        throw new UnsupportedOperationException();
    }

    @Unique
    private float allfix$fontScale = 1.0f;

    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void allfix$init(MultiBufferSource bufferSource, int color, Matrix4f pose, int light, int lineIndex,
                             boolean paused, Level level, boolean glowing, CallbackInfo ci) {
        AllFixRenderContext.setLine(lineIndex);
        allfix$fontScale = AllFixRenderContext.fontScale(lineIndex);
    }

    @Inject(method = "nextSection", at = @At("HEAD"), require = 0)
    private void allfix$nextSection(FlapDisplaySection section, CallbackInfo ci) {
        AllFixRenderContext.setSection(section);
    }

    @Inject(method = "accept", at = @At("HEAD"), cancellable = true, require = 0)
    private void allfix$accept(int charIndex, Style style, int glyph, CallbackInfoReturnable<Boolean> cir) {
        allfix$fontScale = AllFixRenderContext.currentScale(lineIndex);
        if (section instanceof AllFixFlapDisplaySectionAccess
                && (allfix$fontScale != 1.0f || AllFixRenderContext.customColor(lineIndex)
                || AllFixRenderContext.isOverflow())) {
            cir.setReturnValue(allfix$acceptScaled(charIndex, style, glyph));
        }
    }

    @Unique
    private boolean allfix$acceptScaled(int charIndex, Style style, int glyph) {
        AllFixFlapDisplaySectionAccess sectionAccess = (AllFixFlapDisplaySectionAccess) section;
        boolean[] spinning = sectionAccess.allfix$spinning();
        int spinningTicks = sectionAccess.allfix$spinningTicks();
        String[] cyclingOptions = sectionAccess.allfix$cyclingOptions();
        FontSet fontSet = getFontSet();
        int ticks = paused ? 0 : AnimationTickHolder.getTicks(level);
        float time = paused ? 0 : AnimationTickHolder.getRenderTime(level);
        float dim = 1.0f;

        if (section.renderCharsIndividually()
                && spinning[Math.min(charIndex, Math.max(0, spinning.length - 1))]) {
            float speed = spinningTicks > 5 && spinningTicks < 20 ? 1.75f : 2.5f;
            float cycle = time / speed + charIndex * 16.83f + lineIndex * 0.75f;
            float partial = cycle % 1.0f;
            char cyclingGlyph = cyclingOptions[((int) cycle) % cyclingOptions.length].charAt(0);
            glyph = paused ? cyclingGlyph : partial > 0.5f ? partial > 0.75f ? '_' : '-' : cyclingGlyph;
            dim = 0.75f;
        }

        GlyphInfo glyphInfo = fontSet.getGlyphInfo(glyph, false);
        float baseGlyphWidth = glyphInfo.getAdvance(false);
        float glyphWidth = baseGlyphWidth * allfix$fontScale;

        if (!section.renderCharsIndividually() && spinning[0]) {
            glyph = ticks % 3 == 0 ? baseGlyphWidth == 6 ? '-' : baseGlyphWidth == 1 ? '\'' : glyph : glyph;
            glyph = ticks % 3 == 2 ? baseGlyphWidth == 6 ? '_' : baseGlyphWidth == 1 ? '.' : glyph : glyph;
            if (ticks % 3 != 1) {
                dim = 0.75f;
            }
        }

        BakedGlyph bakedGlyph = style.isObfuscated() && glyph != 32
                ? fontSet.getRandomGlyph(glyphInfo) : fontSet.getGlyph(glyph);
        TextColor textColor = style.getColor();
        float red = r * dim;
        float green = g * dim;
        float blue = b * dim;
        if (textColor != null && (!AllFixRenderContext.customColor(lineIndex)
                || AllFixRenderContext.isOverflow())) {
            int color = textColor.getValue();
            red = (color >> 16 & 255) / 255.0f;
            green = (color >> 8 & 255) / 255.0f;
            blue = (color & 255) / 255.0f;
        }

        float cellWidth = sectionAccess.allfix$wideFlaps() ? FlapDisplaySection.WIDE_MONOSPACE
                : FlapDisplaySection.MONOSPACE;
        float standardWidth = Math.max(cellWidth, glyphWidth);
        if (section.renderCharsIndividually()) {
            x += (standardWidth - glyphWidth) / 2.0f;
        }

        if (!(bakedGlyph instanceof EmptyGlyph)) {
            VertexConsumer vertexConsumer = bufferSource.getBuffer(
                    bakedGlyph.renderType(Font.DisplayMode.NORMAL));
            Matrix4f glyphPose = new Matrix4f(pose);
            glyphPose.translate(x, 0, 0)
                    .scale(allfix$fontScale, allfix$fontScale, 1.0f)
                    .translate(-x, 0, 0);
            bakedGlyph.render(style.isItalic(), x, 0, glyphPose, vertexConsumer,
                    red, green, blue, a, light);
        }

        if (section.renderCharsIndividually()) {
            x += standardWidth - (standardWidth - glyphWidth) / 2.0f;
        } else {
            x += glyphWidth;
        }
        return true;
    }
}
