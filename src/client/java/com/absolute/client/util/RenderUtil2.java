package com.absolute.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import com.mojang.blaze3d.systems.RenderSystem;
import com.absolute.client.font.FontRenderer;
import com.absolute.client.module.impl.client.FontModule;
import net.minecraft.client.MinecraftClient;

import java.awt.Color;

public final class RenderUtil2 {

    private RenderUtil2() {
    }

    public static RenderLayer getLinesNoDepth() {
        return RenderLayer.LINES;
    }

    private static Color intToColor(int color) {
        int a = (color >> 24) & 0xFF;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        return new Color(r, g, b, a);
    }

    public static void drawRoundedRect(DrawContext ctx, float x, float y, float width, float height, float radius,
            int color) {
        if (radius <= 0) {
            ctx.fill((int) x, (int) y, (int) (x + width), (int) (y + height), color);
            return;
        }

        radius = Math.min(radius, Math.min(width / 2f, height / 2f));

        Matrix4f matrix = ctx.getMatrices().peek().getPositionMatrix();
        net.minecraft.client.render.Tessellator tessellator = net.minecraft.client.render.Tessellator.getInstance();
        net.minecraft.client.render.BufferBuilder buffer = tessellator.begin(
                net.minecraft.client.render.VertexFormat.DrawMode.TRIANGLE_FAN,
                net.minecraft.client.render.VertexFormats.POSITION_COLOR);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.disableCull();

        int a = (color >> 24) & 0xFF;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        buffer.vertex(matrix, x + width / 2f, y + height / 2f, 0).color(r, g, b, a);

        for (int i = 0; i <= 90; i += 3) {
            float rad = (float) Math.toRadians(i);
            buffer.vertex(matrix, x + width - radius + (float) Math.cos(rad) * radius,
                    y + height - radius + (float) Math.sin(rad) * radius, 0).color(r, g, b, a);
        }
        for (int i = 90; i <= 180; i += 3) {
            float rad = (float) Math.toRadians(i);
            buffer.vertex(matrix, x + radius + (float) Math.cos(rad) * radius,
                    y + height - radius + (float) Math.sin(rad) * radius, 0).color(r, g, b, a);
        }
        for (int i = 180; i <= 270; i += 3) {
            float rad = (float) Math.toRadians(i);
            buffer.vertex(matrix, x + radius + (float) Math.cos(rad) * radius,
                    y + radius + (float) Math.sin(rad) * radius, 0).color(r, g, b, a);
        }
        for (int i = 270; i <= 360; i += 3) {
            float rad = (float) Math.toRadians(i);
            buffer.vertex(matrix, x + width - radius + (float) Math.cos(rad) * radius,
                    y + radius + (float) Math.sin(rad) * radius, 0).color(r, g, b, a);
        }

        buffer.vertex(matrix, x + width - radius + radius, y + height - radius, 0).color(r, g, b, a);

        net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawGlowAnimation(DrawContext ctx, float x, float y, float width, float height, float glowRadius,
            int color) {
        // 1. Zaman faktörünü al (her 2-3 saniyede bir döngü)
        // Hızı değiştirmek için 300.0 değerini artırıp azaltabilirsiniz.
        long time = System.currentTimeMillis();
        float oscillation = (float) (Math.sin(time / 300.0) * 0.5 + 0.5);

        // 2. Ana rengin bileşenlerini ayır
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        // 3. Parlak ve karanlık renkleri hesapla
        // Karanlık hali, ana rengin %40 parlaklığında olsun
        int darkR = (int) (r * 0.4f);
        int darkG = (int) (g * 0.4f);
        int darkB = (int) (b * 0.4f);

        // 4. Zaman dalgasına göre şu anki rengi bul (Lineer Enterpolasyon)
        int currentR = (int) (darkR + (r - darkR) * oscillation);
        int currentG = (int) (darkG + (g - darkG) * oscillation);
        int currentB = (int) (darkB + (b - darkB) * oscillation);

        // 5. Katmanlı çizim (Halkalar)
        int layers = 8; // Daha pürüzsüz bir geçiş için katman sayısını artırdık
        float maxAlpha = 70f; // Glow'un en içteki maksimum opaklığı (0-255 arası, biraz daha belirgin yaptık)

        for (int i = 1; i <= layers; i++) {
            // Dışa gittikçe opaklığı azalt
            int alpha = (int) (maxAlpha * (1.0f - (float) i / layers));
            if (alpha <= 0)
                continue;

            // Rengi oluştur
            int glowColor = (alpha << 24) | (currentR << 16) | (currentG << 8) | currentB;

            // Dışa doğru genişleme miktarı
            float offset = (glowRadius / layers) * i;

            // Yuvarlaklığı dışa doğru hafifçe artırarak daha yumuşak bir görünüm sağla
            float cornerRadius = 4f + offset * 0.5f;

            drawRoundedRect(ctx, x - offset, y - offset, width + offset * 2, height + offset * 2, cornerRadius,
                    glowColor);
        }
    }

    /**
     * İki renk arasında belirli bir oranda geçiş yapar (Linear Interpolation).
     */
    private static int lerpColor(int color1, int color2, float amount) {
        int a1 = (color1 >> 24) & 0xFF, r1 = (color1 >> 16) & 0xFF, g1 = (color1 >> 8) & 0xFF, b1 = color1 & 0xFF;
        int a2 = (color2 >> 24) & 0xFF, r2 = (color2 >> 16) & 0xFF, g2 = (color2 >> 8) & 0xFF, b2 = color2 & 0xFF;

        int a = (int) (a1 + (a2 - a1) * amount);
        int r = (int) (r1 + (r2 - r1) * amount);
        int g = (int) (g1 + (g2 - g1) * amount);
        int b = (int) (b1 + (b2 - b1) * amount);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void drawBorder(DrawContext ctx, float x, float y, float width, float height, int color) {
        drawBorder(ctx, x, y, width, height, 1, color);
    }

    public static void drawBorder(DrawContext ctx, float x, float y, float width, float height, float thickness,
            int color) {
        int ix = (int) x, iy = (int) y, iw = (int) width, ih = (int) height, t = (int) Math.max(1, thickness);
        ctx.fill(ix, iy, ix + iw, iy + t, color);
        ctx.fill(ix, iy + ih - t, ix + iw, iy + ih, color);
        ctx.fill(ix, iy + t, ix + t, iy + ih - t, color);
        ctx.fill(ix + iw - t, iy + t, ix + iw, iy + ih - t, color);
    }

    public static void drawRoundedRectOutline(DrawContext ctx, float x, float y, float width, float height,
            float radius, int thickness, int color) {
        drawRoundedRect(ctx, x, y, width, height, radius, color);
        drawRoundedRect(ctx, x + thickness, y + thickness, width - (thickness * 2), height - (thickness * 2),
                radius - 1, 0x00000000);
    }

    public static void drawGradientRoundedRect(DrawContext ctx, float x, float y, float width, float height,
            float radius, int colorTop, int colorBottom) {
        drawRoundedRect(ctx, x, y, width, height, radius, colorTop);
    }

    public static void drawDiagonalGradient(DrawContext ctx, float x, float y, float width, float height, int colorTL,
            int colorTR, int colorBR, int colorBL) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);

        net.minecraft.client.render.Tessellator tessellator = net.minecraft.client.render.Tessellator.getInstance();
        net.minecraft.client.render.BufferBuilder buffer = tessellator.begin(
                net.minecraft.client.render.VertexFormat.DrawMode.QUADS,
                net.minecraft.client.render.VertexFormats.POSITION_COLOR);

        Matrix4f matrix = ctx.getMatrices().peek().getPositionMatrix();
        buffer.vertex(matrix, x, y + height, 0).color(colorBL);
        buffer.vertex(matrix, x + width, y + height, 0).color(colorBR);
        buffer.vertex(matrix, x + width, y, 0).color(colorTR);
        buffer.vertex(matrix, x, y, 0).color(colorTL);

        net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }

    public static void scissor(DrawContext ctx, float x, float y, float width, float height) {
        ctx.enableScissor((int) x, (int) y, (int) (x + width), (int) (y + height));
    }

    public static void endScissor(DrawContext ctx) {
        ctx.disableScissor();
    }

    // ===============================================================
    // 3D WORLD RENDERING (ESP, Tracers, Modules)
    // ===============================================================

    // (Aşağıdaki 3D Box/Line kısımları kodunda tamamen aynı bırakıldı, dokunulmadı)

    public static void drawSimpleBox(MatrixStack matrices, Box box, float r, float g, float b, float a,
            boolean depthTest) {
        if (!depthTest)
            RenderSystem.disableDepthTest();
        else
            RenderSystem.enableDepthTest();

        RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);
        net.minecraft.client.render.BufferBuilder buffer = net.minecraft.client.render.Tessellator.getInstance().begin(
                net.minecraft.client.render.VertexFormat.DrawMode.DEBUG_LINES,
                net.minecraft.client.render.VertexFormats.POSITION_COLOR);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float x1 = (float) box.minX, y1 = (float) box.minY, z1 = (float) box.minZ;
        float x2 = (float) box.maxX, y2 = (float) box.maxY, z2 = (float) box.maxZ;

        addSimpleLine(buffer, matrix, x1, y1, z1, x2, y1, z1, r, g, b, a);
        addSimpleLine(buffer, matrix, x2, y1, z1, x2, y1, z2, r, g, b, a);
        addSimpleLine(buffer, matrix, x2, y1, z2, x1, y1, z2, r, g, b, a);
        addSimpleLine(buffer, matrix, x1, y1, z2, x1, y1, z1, r, g, b, a);

        addSimpleLine(buffer, matrix, x1, y2, z1, x2, y2, z1, r, g, b, a);
        addSimpleLine(buffer, matrix, x2, y2, z1, x2, y2, z2, r, g, b, a);
        addSimpleLine(buffer, matrix, x2, y2, z2, x1, y2, z2, r, g, b, a);
        addSimpleLine(buffer, matrix, x1, y2, z2, x1, y2, z1, r, g, b, a);

        addSimpleLine(buffer, matrix, x1, y1, z1, x1, y2, z1, r, g, b, a);
        addSimpleLine(buffer, matrix, x2, y1, z1, x2, y2, z1, r, g, b, a);
        addSimpleLine(buffer, matrix, x2, y1, z2, x2, y2, z2, r, g, b, a);
        addSimpleLine(buffer, matrix, x1, y1, z2, x1, y2, z2, r, g, b, a);

        net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(buffer.end());

        if (!depthTest)
            RenderSystem.enableDepthTest();
    }

    private static void addSimpleLine(net.minecraft.client.render.VertexConsumer buffer, Matrix4f matrix, float x1,
            float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
    }

    public static void drawBox(MatrixStack matrices, Box box, float r, float g, float b, float a) {
        MinecraftClient mc = MinecraftClient.getInstance();
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());
        drawBox(matrices, buffer, box, (int) (r * 255), (int) (g * 255), (int) (b * 255), (int) (a * 255));
        immediate.draw();
    }

    public static void drawBox(MatrixStack matrices, VertexConsumer buffer, Box box, int r, int g, int b, int a) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float x1 = (float) box.minX, y1 = (float) box.minY, z1 = (float) box.minZ;
        float x2 = (float) box.maxX, y2 = (float) box.maxY, z2 = (float) box.maxZ;

        drawLineVert(buffer, matrix, x1, y1, z1, x2, y1, z1, r, g, b, a);
        drawLineVert(buffer, matrix, x2, y1, z1, x2, y1, z2, r, g, b, a);
        drawLineVert(buffer, matrix, x2, y1, z2, x1, y1, z2, r, g, b, a);
        drawLineVert(buffer, matrix, x1, y1, z2, x1, y1, z1, r, g, b, a);
        drawLineVert(buffer, matrix, x1, y2, z1, x2, y2, z1, r, g, b, a);
        drawLineVert(buffer, matrix, x2, y2, z1, x2, y2, z2, r, g, b, a);
        drawLineVert(buffer, matrix, x2, y2, z2, x1, y2, z2, r, g, b, a);
        drawLineVert(buffer, matrix, x1, y2, z2, x1, y2, z1, r, g, b, a);
        drawLineVert(buffer, matrix, x1, y1, z1, x1, y2, z1, r, g, b, a);
        drawLineVert(buffer, matrix, x2, y1, z1, x2, y2, z1, r, g, b, a);
        drawLineVert(buffer, matrix, x2, y1, z2, x2, y2, z2, r, g, b, a);
        drawLineVert(buffer, matrix, x1, y1, z2, x1, y2, z2, r, g, b, a);
    }

    public static void drawBoxThroughWalls(MatrixStack matrices, VertexConsumer buffer, Box box, int r, int g, int b,
            int a) {
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        drawBox(matrices, buffer, box, r, g, b, a);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    public static void drawFilledBoxBatched(MatrixStack matrices, VertexConsumer buffer, Box box, int r, int g, int b,
            int a) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float x1 = (float) box.minX, y1 = (float) box.minY, z1 = (float) box.minZ;
        float x2 = (float) box.maxX, y2 = (float) box.maxY, z2 = (float) box.maxZ;

        drawQuad(buffer, matrix, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, a, 0, -1, 0);
        drawQuad(buffer, matrix, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, r, g, b, a, 0, 1, 0);
        drawQuad(buffer, matrix, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, r, g, b, a, 0, 0, -1);
        drawQuad(buffer, matrix, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, r, g, b, a, 0, 0, 1);
        drawQuad(buffer, matrix, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, r, g, b, a, -1, 0, 0);
        drawQuad(buffer, matrix, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, r, g, b, a, 1, 0, 0);
    }

    public static void drawFilledBox(MatrixStack matrices, Box box, float r, float g, float b, float a) {
        MinecraftClient mc = MinecraftClient.getInstance();
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());
        drawBox(matrices, buffer, box, (int) (r * 255), (int) (g * 255), (int) (b * 255), (int) (a * 255));
        immediate.draw();
    }

    public static void drawLine(MatrixStack matrices, float x1, float y1, float z1, float x2, float y2, float z2,
            float r, float g, float b, float a) {
        MinecraftClient mc = MinecraftClient.getInstance();
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        drawLineVert(buffer, matrix, x1, y1, z1, x2, y2, z2, (int) (r * 255), (int) (g * 255), (int) (b * 255),
                (int) (a * 255));
        immediate.draw();
    }

    public static void drawLine(MatrixStack matrices, VertexConsumer buffer, float x1, float y1, float z1, float x2,
            float y2, float z2, int r, int g, int b, int a) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        drawLineVert(buffer, matrix, x1, y1, z1, x2, y2, z2, r, g, b, a);
    }

    public static void drawLineThroughWalls(MatrixStack matrices, VertexConsumer buffer, float x1, float y1, float z1,
            float x2, float y2, float z2, int r, int g, int b, int a) {
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        drawLine(matrices, buffer, x1, y1, z1, x2, y2, z2, r, g, b, a);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    private static void drawLineVert(VertexConsumer buffer, Matrix4f matrix, float x1, float y1, float z1, float x2,
            float y2, float z2, int r, int g, int b, int a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a).normal(0, 1, 0);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a).normal(0, 1, 0);
    }

    private static void drawQuad(VertexConsumer buffer, Matrix4f matrix, float x1, float y1, float z1, float x2,
            float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int a,
            float nx, float ny, float nz) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a).normal(nx, ny, nz);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a).normal(nx, ny, nz);
        buffer.vertex(matrix, x3, y3, z3).color(r, g, b, a).normal(nx, ny, nz);

        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a).normal(nx, ny, nz);
        buffer.vertex(matrix, x3, y3, z3).color(r, g, b, a).normal(nx, ny, nz);
        buffer.vertex(matrix, x4, y4, z4).color(r, g, b, a).normal(nx, ny, nz);
    }

    /**
     * Mouse konumuna göre yakınlık bazlı parlaklık efekti çizer.
     * Mouse'a yakın kısım açık renkli (yüksek alpha), uzak kısım koyu (düşük alpha).
     */
    public static void drawMouseProximityGlow(DrawContext ctx, float rx, float ry, float rw, float rh,
            int mouseX, int mouseY, int color, float maxDistance) {
        int segments = 12;
        float segW = rw / segments;

        int cr = (color >> 16) & 0xFF;
        int cg = (color >> 8) & 0xFF;
        int cb = color & 0xFF;

        // Mouse'un dikdörtgenin merkezine en yakın noktası
        float clampedMX = Math.max(rx, Math.min(mouseX, rx + rw));
        float clampedMY = Math.max(ry, Math.min(mouseY, ry + rh));

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);

        net.minecraft.client.render.Tessellator tessellator = net.minecraft.client.render.Tessellator.getInstance();
        net.minecraft.client.render.BufferBuilder buffer = tessellator.begin(
                net.minecraft.client.render.VertexFormat.DrawMode.QUADS,
                net.minecraft.client.render.VertexFormats.POSITION_COLOR);

        Matrix4f matrix = ctx.getMatrices().peek().getPositionMatrix();

        for (int i = 0; i < segments; i++) {
            float sx = rx + i * segW;
            // Segment'in merkezi
            float segCenterX = sx + segW / 2f;
            float segCenterY = ry + rh / 2f;

            // Mouse ile segment merkezi arası mesafe
            float dx = segCenterX - clampedMX;
            float dy = segCenterY - clampedMY;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);

            // Normalize et: 0 = en yakın (parlak), 1 = en uzak (koyu)
            float ratio = Math.min(dist / maxDistance, 1.0f);

            // Yakın = yüksek alpha (80), uzak = düşük alpha (5)
            int alpha = (int) (80 * (1.0f - ratio * ratio) + 5);
            alpha = Math.max(0, Math.min(255, alpha));

            buffer.vertex(matrix, sx, ry, 0).color(cr, cg, cb, alpha);
            buffer.vertex(matrix, sx, ry + rh, 0).color(cr, cg, cb, alpha);
            buffer.vertex(matrix, sx + segW, ry + rh, 0).color(cr, cg, cb, alpha);
            buffer.vertex(matrix, sx + segW, ry, 0).color(cr, cg, cb, alpha);
        }

        net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }

    /**
     * Tooltip kutusu çizer: koyu arkaplan + metin.
     */
    public static void drawTooltip(DrawContext ctx, String text, float tipX, float tipY, int themeColor) {
        if (text == null || text.isEmpty()) return;

        int textW = getTextWidth(text);
        int textH = getFontHeight();
        float padX = 5f, padY = 3f;
        float boxW = textW + padX * 2;
        float boxH = textH + padY * 2;

        // Koyu arkaplan
        drawRoundedRect(ctx, tipX, tipY, boxW, boxH, 3f, new Color(15, 18, 16, 230).getRGB());
        // İnce tema rengi border (üst çizgi)
        drawRoundedRect(ctx, tipX, tipY, boxW, 1f, 0f, themeColor);
        // Metin
        drawText(ctx, text, tipX + padX, tipY + padY, new Color(200, 200, 200).getRGB());
    }

    public static void drawText(DrawContext ctx, String text, float x, float y, int color) {
        drawText(ctx, text, x, y, color, true);
    }

    public static void drawText(DrawContext ctx, String text, float x, float y, int color, boolean shadow) {
        FontRenderer customFont = FontModule.getInstance() != null && FontModule.getInstance().isEnabled()
                ? FontModule.getInstance().getCurrentFont()
                : null;
        if (customFont != null) {
            customFont.drawString(ctx.getMatrices(), text, x, y, color);
        } else {
            if (shadow) {
                ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, (int) x, (int) y, color);
            } else {
                ctx.drawText(MinecraftClient.getInstance().textRenderer, text, (int) x, (int) y, color, false);
            }
        }
    }

    public static int getTextWidth(String text) {
        FontRenderer customFont = FontModule.getInstance() != null && FontModule.getInstance().isEnabled()
                ? FontModule.getInstance().getCurrentFont()
                : null;
        return customFont != null ? (int) customFont.getStringWidth(text)
                : MinecraftClient.getInstance().textRenderer.getWidth(text);
    }

    public static int getFontHeight() {
        FontRenderer customFont = FontModule.getInstance() != null && FontModule.getInstance().isEnabled()
                ? FontModule.getInstance().getCurrentFont()
                : null;
        return customFont != null ? (int) customFont.getStringHeight("ABC")
                : MinecraftClient.getInstance().textRenderer.fontHeight;
    }
}