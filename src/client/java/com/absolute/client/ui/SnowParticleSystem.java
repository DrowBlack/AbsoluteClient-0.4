package com.absolute.client.ui;

import net.minecraft.client.gui.DrawContext;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SnowParticleSystem {
    private List<SnowParticle> particles = new ArrayList<>();
    private Random random = new Random();
    private int screenWidth;
    private int screenHeight;

    public SnowParticleSystem(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        initParticles();
    }

    private void initParticles() {
        for (int i = 0; i < 150; i++) {
            particles.add(new SnowParticle(random, screenWidth, screenHeight));
        }
    }

    public void update(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        
        for (SnowParticle particle : particles) {
            particle.update(screenWidth, screenHeight);
        }
    }

    public void render(DrawContext context) {
        for (SnowParticle particle : particles) {
            particle.render(context);
        }
    }

    public void resize(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        particles.clear();
        initParticles();
    }

    private static class SnowParticle {
        float x, y;
        float vx, vy;
        float size;
        float alpha;
        float swingOffset;
        float swingSpeed;

        SnowParticle(Random random, int screenWidth, int screenHeight) {
            this.x = random.nextFloat() * screenWidth;
            this.y = random.nextFloat() * screenHeight - screenHeight;
            this.vx = (random.nextFloat() - 0.5f) * 0.3f;
            this.vy = random.nextFloat() * 0.5f + 0.5f;
            this.size = random.nextFloat() * 3 + 2;
            this.alpha = random.nextFloat() * 0.6f + 0.4f;
            this.swingOffset = random.nextFloat() * 360;
            this.swingSpeed = random.nextFloat() * 2 + 1;
        }

        void update(int screenWidth, int screenHeight) {
            swingOffset += swingSpeed;
            float swing = (float) Math.sin(Math.toRadians(swingOffset)) * 0.5f;
            
            x += vx + swing;
            y += vy;

            if (y > screenHeight) {
                y = -10;
                x = (float) (Math.random() * screenWidth);
            }
            if (x < -10) x = screenWidth + 10;
            if (x > screenWidth + 10) x = -10;
        }

        void render(DrawContext context) {
            int color = new Color(1f, 1f, 1f, alpha).getRGB();
            
            // Draw snowflake with glow
            float glowSize = size * 1.5f;
            int glowColor = new Color(1f, 1f, 1f, alpha * 0.3f).getRGB();
            
            context.fill((int)(x - glowSize/2), (int)(y - glowSize/2), 
                        (int)(x + glowSize/2), (int)(y + glowSize/2), glowColor);
            context.fill((int)(x - size/2), (int)(y - size/2), 
                        (int)(x + size/2), (int)(y + size/2), color);
        }
    }
}
