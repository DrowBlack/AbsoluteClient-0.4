package com.absolute.client.ui;

import java.util.Random;

public class ParticleEffect {
    private double x, y;
    private double vx, vy;
    private float size;
    private float alpha;
    private int color;
    private float lifetime;
    private float maxLifetime;
    private static final Random random = new Random();
    private static int screenWidth = 1024;
    private static int screenHeight = 768;
    private static double speedMultiplier = 1.0;

    public ParticleEffect(int screenWidth, int screenHeight) {
        ParticleEffect.screenWidth = screenWidth;
        ParticleEffect.screenHeight = screenHeight;
        
        this.x = random.nextDouble() * screenWidth;
        this.y = -10; // Start from top
        
        // Straight down movement
        this.vx = 0;
        this.vy = (random.nextDouble() * 1.0 + 0.5) * speedMultiplier;
        
        this.size = (float)(random.nextDouble() * 3 + 1);
        this.maxLifetime = random.nextFloat() * 2 + 1;
        this.lifetime = maxLifetime;
        
        // Random colors
        int[] colors = {
            0xFFFF0000, // Red
            0xFF00FF00, // Green
            0xFF0000FF, // Blue
            0xFFFFFF00, // Yellow
            0xFFFF00FF, // Magenta
            0xFF00FFFF, // Cyan
            0xFFFF8800, // Orange
            0xFFFF1493  // Pink
        };
        this.color = colors[random.nextInt(colors.length)];
        this.alpha = 1.0f;
    }

    public void update() {
        x += vx;
        y += vy;
        
        // Fade out
        lifetime -= 0.016f; // ~60 FPS
        alpha = lifetime / maxLifetime;
        
        // Wrap around screen
        if (x < -10) x = screenWidth + 10;
        if (x > screenWidth + 10) x = -10;
        if (y > screenHeight + 10) {
            y = -10;
        }
    }

    public boolean isAlive() {
        return lifetime > 0;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public float getSize() { return size; }
    public float getAlpha() { return alpha; }
    public int getColor() { return color; }
    
    public static void setSpeedMultiplier(double multiplier) {
        speedMultiplier = multiplier;
    }
}
