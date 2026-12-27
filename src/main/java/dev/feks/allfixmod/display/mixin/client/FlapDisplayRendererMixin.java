package dev.feks.allfixmod.display.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.content.trains.display.FlapDisplayRenderer;
import dev.feks.allfixmod.display.client.AllFixRenderContext;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FlapDisplayRenderer.class, remap = false)
public abstract class FlapDisplayRendererMixin {
    @Inject(method = "renderSafe(Lcom/simibubi/create/content/trains/display/FlapDisplayBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("HEAD"), require = 0)
    private void allfix$startRender(FlapDisplayBlockEntity blockEntity, float partialTicks, PoseStack poseStack,
                                    MultiBufferSource bufferSource, int light, int overlay, CallbackInfo ci) {
        AllFixRenderContext.set(blockEntity);
    }

    @Inject(method = "renderSafe(Lcom/simibubi/create/content/trains/display/FlapDisplayBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("RETURN"), require = 0)
    private void allfix$endRender(FlapDisplayBlockEntity blockEntity, float partialTicks, PoseStack poseStack,
                                  MultiBufferSource bufferSource, int light, int overlay, CallbackInfo ci) {
        AllFixRenderContext.clear();
    }

    @Redirect(method = "renderSafe(Lcom/simibubi/create/content/trains/display/FlapDisplayBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/StringDecomposer;iterateFormatted(Ljava/lang/String;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"),
            require = 0)
    private boolean allfix$iterateFormatted(String text, Style style, FormattedCharSink sink) {
        String fittedText = AllFixRenderContext.fitText(text);
        Style renderStyle = AllFixRenderContext.isOverflow() ? style.withColor(0xFF0000) : style;
        return StringDecomposer.iterateFormatted(fittedText, renderStyle, sink);
    }
}
