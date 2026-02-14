package com.absolute.client.ui.clickgui;

import net.minecraft.client.gui.DrawContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ParticleRenderer {
    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private int width, height;

    public void render(DrawContext ctx, int width, int height, String type, float speedMult) {
        if (type.equalsIgnoreCase("None"))
            return;

        if (this.width != width || this.height != height) {
            this.width = width;
            this.height = height;
            particles.clear();
            int count = type.equalsIgnoreCase("Nebula") ? 20 : (type.equalsIgnoreCase("Snowstorm") ? 300 : 150);
            for (int i = 0; i < count; i++) {
                particles.add(new Particle(random.nextInt(width), random.nextInt(height)));
            }
        }

        for (Particle p : particles) {
            p.update(width, height, type, speedMult);
            int color;
            switch (type.toLowerCase()) {
                case "snow":
                    color = 0xAAFFFFFF;
                    break;
                case "stars":
                    color = 0xAAFFFFBB;
                    break;
                case "bubbles":
                    color = 0x66AADDFF;
                    break;
                case "fireflies":
                    color = p.getFireflyColor();
                    break;
                case "rain":
                    color = 0x884444FF;
                    break;
                case "autumn":
                    color = p.getAutumnColor();
                    break;
                case "sakura":
                    color = 0xAAFFC0CB; // Pink
                    break;
                case "electric":
                    color = 0xAA00FFFF; // Cyan sparks
                    break;
                case "snowstorm":
                    color = 0xCCFFFFFF;
                    break;
                case "matrix":
                    color = 0xFF00FF00;
                    break;
                case "nebula":
                    p.renderNebula(ctx);
                    continue;
                default:
                    color = 0xFFFFFFFF;
                    break;
            }

            if (type.equalsIgnoreCase("rain")) {
                ctx.fill((int) p.x, (int) p.y, (int) p.x + 1, (int) p.y + p.size * 3, color);
            } else if (type.equalsIgnoreCase("autumn") || type.equalsIgnoreCase("sakura")) {
                ctx.getMatrices().push();
                ctx.getMatrices().translate((float)p.x, (float)p.y, 0.0f);
                ctx.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(p.rotation));
                ctx.fill(-p.size, -p.size, p.size, p.size, color);
                ctx.getMatrices().pop();
            } else if (type.equalsIgnoreCase("matrix")) {
                String chr = String.valueOf((char) (33 + random.nextInt(94)));
                ctx.drawText(net.minecraft.client.MinecraftClient.getInstance().textRenderer, chr, (int) p.x, (int) p.y,
                        (0xAA << 24) | (color & 0x00FFFFFF), false);
            } else if (type.equalsIgnoreCase("electric")) {
                ctx.fill((int) p.x, (int) p.y, (int) p.x + 1, (int) p.y + 1, color);
                if (random.nextFloat() > 0.8f) {
                    ctx.fill((int) p.x - 1, (int) (p.y + random.nextFloat() * 2), (int) p.x + 1, (int) p.y + 1, color);
                }
            } else {
                ctx.fill((int) p.x, (int) p.y, (int) p.x + p.size, (int) p.y + p.size, color);
            }
        }
    }

    private class Particle {
        float x, y;
        float speed;
        int size;
        float phase;
        float rotation;
        int nebulaColor;

        Particle(float x, float y) {
            this.x = x;
            this.y = y;
            this.speed = 0.5f + random.nextFloat() * 1.5f;
            this.size = 1 + random.nextInt(2);
            this.phase = random.nextFloat() * 6.28f;
            this.rotation = random.nextFloat() * 360f;

            int[] nebCols = { 0xFF6C63FF, 0xFFB563FF, 0xFF4A00E0, 0xFFEE0979 };
            this.nebulaColor = nebCols[random.nextInt(nebCols.length)];
        }

        int getFireflyColor() {
            int alpha = (int) (100 + 155 * Math.abs(Math.sin(System.currentTimeMillis() / 500.0 + phase)));
            return (alpha << 24) | 0xDDFF00;
        }

        int getAutumnColor() {
            return (0xAA << 24) | (0xD3 + random.nextInt(40) << 16) | (0x54 + random.nextInt(40) << 8) | 0x1B;
        }

        void renderNebula(DrawContext ctx) {
            float s = 100 + (float) Math.sin(System.currentTimeMillis() / 2000.0 + phase) * 50;
            int alpha = (int) (20 + 20 * Math.sin(System.currentTimeMillis() / 1500.0 + phase));
            int col = (alpha << 24) | (nebulaColor & 0x00FFFFFF);
            ctx.fillGradient((int) (x - s), (int) (y - s), (int) (x + s), (int) (y + s), col, 0x00000000);
        }

        void update(int width, int height, String type, float speedMult) {
            float s = speed * speedMult;
            switch (type.toLowerCase()) {
                case "snow":
                    y += s;
                    x += Math.sin(y / 20.0 + phase) * 0.5;
                    break;
                case "stars":
                    y += s * 0.2f;
                    break;
                case "bubbles":
                    y -= s * 0.5f;
                    x += Math.sin(y / 15.0 + phase) * 0.3;
                    break;
                case "fireflies":
                    y += Math.sin(System.currentTimeMillis() / 1000.0 + phase) * 0.2 * speedMult;
                    x += Math.cos(System.currentTimeMillis() / 1000.0 + phase) * 0.2 * speedMult;
                    break;
                case "rain":
                    y += s * 4.0f;
                    x += 1.0f * speedMult;
                    break;
                case "autumn":
                    y += s;
                    x += Math.sin(y / 30.0 + phase) * 1.5 * speedMult;
                    rotation += s * 2.0f;
                    break;
                case "sakura":
                    y += s * 0.7f;
                    x += Math.sin(y / 40.0 + phase) * 1.0 * speedMult;
                    rotation += s * 1.5f;
                    break;
                case "electric":
                    x += (random.nextFloat() - 0.5f) * 4.0f * speedMult;
                    y += (random.nextFloat() - 0.5f) * 4.0f * speedMult;
                    break;
                case "snowstorm":
                    y += s * 5.0f;
                    x -= 2.0f * speedMult;
                    break;
                case "matrix":
                    y += s * 3.0f;
                    if (random.nextFloat() > 0.95f)
                        x = random.nextInt(width);
                    break;
                case "nebula":
                    x += Math.sin(System.currentTimeMillis() / 5000.0 + phase) * 0.1 * speedMult;
                    y += Math.cos(System.currentTimeMillis() / 5000.0 + phase) * 0.1 * speedMult;
                    break;
            }

            if (y > height + 20) {
                y = -20;
                x = random.nextInt(width);
            } else if (y < -20) {
                y = height + 20;
                x = random.nextInt(width);
            }

            if (x > width + 20)
                x = -20;
            else if (x < -20)
                x = width + 20;
        }
    }
}
