package com.springfestival.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.springfestival.SpringFestivalMod;
import com.springfestival.couplet.CoupletBlock;
import com.springfestival.couplet.CoupletBlockEntity;
import com.springfestival.couplet.CoupletData;
import com.springfestival.couplet.CoupletInk;
import com.springfestival.couplet.CoupletStyle;
import com.springfestival.couplet.CoupletType;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public class CoupletBlockEntityRenderer implements BlockEntityRenderer<CoupletBlockEntity> {
    private static final ResourceLocation WHITE_TEX = SpringFestivalMod.id("textures/block/couplet_white.png");
    private final Font font;

    public CoupletBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public AABB getRenderBoundingBox(CoupletBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(1.5, 2.0, 1.5);
    }

    @Override
    public void render(CoupletBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        CoupletData data = be.getData();
        Direction facing = be.getBlockState().getValue(CoupletBlock.FACING);
        int offsetMode = be.getOffsetMode();

        // Subtle brightness floor so red/gold couplets stay cheerful & readable at night
        int blockL = Math.max(LightTexture.block(packedLight), 7);
        int skyL = LightTexture.sky(packedLight);
        int litLight = LightTexture.pack(blockL, skyL);

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        // Flush just outside the back wall (wall face is at z = -0.5)
        poseStack.translate(0.0, 0.0, -0.482);

        switch (data.type()) {
            case UPPER, LOWER -> renderVertical(data, offsetMode, poseStack, bufferSource, litLight, packedOverlay);
            case HORIZONTAL -> renderHorizontal(data, offsetMode, poseStack, bufferSource, litLight, packedOverlay);
            case FU -> renderFu(data, poseStack, bufferSource, litLight, packedOverlay);
        }

        poseStack.popPose();
    }

    private void renderVertical(CoupletData data, int offsetMode, PoseStack poseStack,
                                MultiBufferSource bufferSource, int light, int overlay) {
        boolean tall = data.wideOrTall();
        float w = 0.44F;
        float h = tall ? 1.88F : 0.94F;
        float yShift = 0.0F;
        if (tall) {
            // Mode 0: centered spanning down over door frame; 1: shifted up; 2: shifted down
            yShift = switch (offsetMode) {
                case 1 -> 0.5F;
                case 2 -> -0.5F;
                default -> -0.48F;
            };
        } else {
            yShift = switch (offsetMode) {
                case 1 -> 0.12F;
                case 2 -> -0.12F;
                default -> 0.0F;
            };
        }

        poseStack.pushPose();
        poseStack.translate(0.0F, yShift, 0.0F);
        drawScrollBackground(poseStack, bufferSource, w, h, data.style(), true, light, overlay);

        // Draw characters top-to-bottom
        String[] chars = data.splitCodePoints();
        int n = Math.max(1, chars.length);
        float innerH = h - 0.18F;
        float stepY = innerH / n;
        float textScale = Math.min(w * 0.072F, stepY * 0.095F);
        if (n <= 5 && tall) {
            textScale = Math.min(w * 0.076F, 0.032F);
        }

        poseStack.translate(0.0F, 0.0F, 0.012F);
        CoupletInk ink = data.ink();
        for (int i = 0; i < n; i++) {
            float cy = (innerH / 2.0F) - (i + 0.5F) * stepY;
            drawCenteredChar(chars[i], 0.0F, cy, textScale, ink, poseStack, bufferSource, light);
        }
        poseStack.popPose();
    }

    private void renderHorizontal(CoupletData data, int offsetMode, PoseStack poseStack,
                                  MultiBufferSource bufferSource, int light, int overlay) {
        boolean wide = data.wideOrTall();
        float w = wide ? 1.88F : 1.06F;
        float h = 0.42F;
        float xShift = switch (offsetMode) {
            case 1 -> -0.5F;
            case 2 -> 0.5F;
            default -> 0.0F;
        };

        poseStack.pushPose();
        poseStack.translate(xShift, 0.0F, 0.0F);
        drawScrollBackground(poseStack, bufferSource, w, h, data.style(), false, light, overlay);

        String[] chars = data.splitCodePoints();
        int n = Math.max(1, chars.length);
        float innerW = w - 0.14F;
        float stepX = innerW / n;
        float textScale = Math.min(h * 0.072F, stepX * 0.096F);

        poseStack.translate(0.0F, 0.0F, 0.012F);
        CoupletInk ink = data.ink();
        for (int i = 0; i < n; i++) {
            float cx = -(innerW / 2.0F) + (i + 0.5F) * stepX;
            drawCenteredChar(chars[i], cx, 0.0F, textScale, ink, poseStack, bufferSource, light);
        }
        poseStack.popPose();
    }

    private void renderFu(CoupletData data, PoseStack poseStack,
                          MultiBufferSource bufferSource, int light, int overlay) {
        float s = 0.68F;
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
        drawScrollBackground(poseStack, bufferSource, s, s, data.style(), false, light, overlay);
        poseStack.popPose();

        // Upright or inverted (倒福!) character
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.014F);
        if (data.inverted()) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        }
        String ch = data.text().isEmpty() ? "福" : data.splitCodePoints()[0];
        drawCenteredChar(ch, 0.0F, 0.0F, 0.056F, data.ink(), poseStack, bufferSource, light);
        poseStack.popPose();
    }

    private void drawScrollBackground(PoseStack poseStack, MultiBufferSource bufferSource,
                                      float w, float h, CoupletStyle style, boolean rollers,
                                      int light, int overlay) {
        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEX));
        Matrix4f mat = poseStack.last().pose();
        float hw = w / 2.0F;
        float hh = h / 2.0F;

        // Subtle outer border frame
        float b1 = 0.022F;
        putQuad(vc, mat, -hw, -hh, hw, hh, 0.0F, style.getBorderColor(), light, overlay);
        // Deep inner matte
        putQuad(vc, mat, -hw + b1, -hh + b1, hw - b1, hh - b1, 0.002F, style.getInnerShadeColor(), light, overlay);
        // Rich Xuan paper body
        float b2 = 0.036F;
        putQuad(vc, mat, -hw + b2, -hh + b2, hw - b2, hh - b2, 0.004F, style.getPaperColor(), light, overlay);
        // Corner gold flourishes
        float cSize = 0.032F;
        int acc = style.getAccentColor();
        putQuad(vc, mat, -hw + b2, hh - b2 - cSize, -hw + b2 + cSize, hh - b2, 0.006F, acc, light, overlay);
        putQuad(vc, mat, hw - b2 - cSize, hh - b2 - cSize, hw - b2, hh - b2, 0.006F, acc, light, overlay);
        putQuad(vc, mat, -hw + b2, -hh + b2, -hw + b2 + cSize, -hh + b2 + cSize, 0.006F, acc, light, overlay);
        putQuad(vc, mat, hw - b2 - cSize, -hh + b2, hw - b2, -hh + b2 + cSize, 0.006F, acc, light, overlay);

        // Decorative wooden/gold roller bars for vertical couplets
        if (rollers) {
            float rw = hw + 0.035F;
            putQuad(vc, mat, -rw, hh - 0.015F, rw, hh + 0.026F, 0.008F, style.getBorderColor(), light, overlay);
            putQuad(vc, mat, -rw, -hh - 0.026F, rw, -hh + 0.015F, 0.008F, style.getBorderColor(), light, overlay);
            putQuad(vc, mat, -rw - 0.015F, hh - 0.020F, -rw + 0.012F, hh + 0.031F, 0.009F, acc, light, overlay);
            putQuad(vc, mat, rw - 0.012F, hh - 0.020F, rw + 0.015F, hh + 0.031F, 0.009F, acc, light, overlay);
            putQuad(vc, mat, -rw - 0.015F, -hh - 0.031F, -rw + 0.012F, -hh + 0.020F, 0.009F, acc, light, overlay);
            putQuad(vc, mat, rw - 0.012F, -hh - 0.031F, rw + 0.015F, -hh + 0.020F, 0.009F, acc, light, overlay);
        }
    }

    private void drawCenteredChar(String ch, float cx, float cy, float scale, CoupletInk ink,
                                  PoseStack poseStack, MultiBufferSource bufferSource, int light) {
        poseStack.pushPose();
        poseStack.translate(cx, cy, 0.0F);
        poseStack.scale(scale, -scale, scale);
        float tw = this.font.width(ch);
        float x = -tw / 2.0F;
        float y = -4.0F;
        if (ink.getShadowColor() != 0) {
            this.font.drawInBatch(ch, x + 0.55F, y + 0.55F, ink.getShadowColor(), false,
                    poseStack.last().pose(), bufferSource, Font.DisplayMode.NORMAL, 0, light);
        }
        this.font.drawInBatch(ch, x, y, ink.getColor(), false,
                poseStack.last().pose(), bufferSource, Font.DisplayMode.NORMAL, 0, light);
        poseStack.popPose();
    }

    private static void putQuad(VertexConsumer vc, Matrix4f mat, float x0, float y0, float x1, float y1,
                                float z, int argb, int light, int overlay) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        vc.addVertex(mat, x0, y0, z).setColor(r, g, b, a).setUv(0, 1).setOverlay(overlay).setLight(light).setNormal(0, 0, 1);
        vc.addVertex(mat, x1, y0, z).setColor(r, g, b, a).setUv(1, 1).setOverlay(overlay).setLight(light).setNormal(0, 0, 1);
        vc.addVertex(mat, x1, y1, z).setColor(r, g, b, a).setUv(1, 0).setOverlay(overlay).setLight(light).setNormal(0, 0, 1);
        vc.addVertex(mat, x0, y1, z).setColor(r, g, b, a).setUv(0, 0).setOverlay(overlay).setLight(light).setNormal(0, 0, 1);
    }
}
