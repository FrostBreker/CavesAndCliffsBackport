package fr.frostbreker.cavesandcliffs.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.cavesandcliffs.block.GlowingSign;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.tileentity.SignTileEntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.item.DyeColor;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.Color;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Glowing text: full light, the bright dye color and a dark outline that is visible up to 16 blocks away. */
@Mixin(SignTileEntityRenderer.class)
public abstract class SignTileEntityRendererMixin {
    private static final int FULL_LIGHT = 15728880;

    @Redirect(method = "render(Lnet/minecraft/tileentity/SignTileEntity;FLcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawInBatch(Lnet/minecraft/util/IReorderingProcessor;FFIZLnet/minecraft/util/math/vector/Matrix4f;Lnet/minecraft/client/renderer/IRenderTypeBuffer;ZII)I"))
    private int cavesandcliffs$glowingText(FontRenderer font, IReorderingProcessor text, float x, float y, int color, boolean shadow, Matrix4f matrix, IRenderTypeBuffer buffer, boolean seeThrough,
                                           int background, int light, SignTileEntity sign, float partialTicks, MatrixStack matrixStack, IRenderTypeBuffer signBuffer, int signLight, int overlay) {
        if (!((GlowingSign) sign).cavesandcliffs$isGlowing()) {
            return font.drawInBatch(text, x, y, color, shadow, matrix, buffer, seeThrough, background, light);
        }
        boolean black = sign.getColor() == DyeColor.BLACK;
        int bright = black ? 0 : sign.getColor().getTextColor();
        Entity camera = Minecraft.getInstance().getCameraEntity();
        if (black || camera != null && camera.distanceToSqr(Vector3d.atCenterOf(sign.getBlockPos())) < 256.0D) {
            int outline = black ? 0xF0EBCC : color & 0xFFFFFF;
            IReorderingProcessor dark = consumer -> text.accept((index, style, codePoint) -> consumer.accept(index, style.withColor(Color.fromRgb(outline)), codePoint));
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx != 0 || dy != 0) {
                        font.drawInBatch(dark, x + dx, y + dy, outline, false, matrix, buffer, seeThrough, 0, FULL_LIGHT);
                    }
                }
            }
        }
        // The text stands a little in front of its outline.
        Matrix4f front = matrix.copy();
        front.multiply(Matrix4f.createTranslateMatrix(0.0F, 0.0F, 0.4F));
        return font.drawInBatch(text, x, y, bright, shadow, front, buffer, seeThrough, background, FULL_LIGHT);
    }
}
