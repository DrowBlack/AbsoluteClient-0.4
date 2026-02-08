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

    public ParticleEffect(int screenWidth, int screenHeight) {
        ParticleEffect.screenWidth = screenWidth;
        ParticleEffect.screenHeight = screenHeight;
        
        this.x = random.nextDouble() * screenWidth;
        this.y = random.nextDouble() * screenHeight;
        
        // Random velocity in all directions
        double angle = random.nextDouble() * Math.PI * 2;
        double speed = random.nextDouble() * 2 + 1;
        this.vx = Math.cos(angle) * speed;
        this.vy = Math.sin(angle) * speed;
        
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
        
        // Gravity effect
        vy += 0.1;
        
        // Fade out
        lifetime -= 0.016f; // ~60 FPS
        alpha = lifetime / maxLifetime;
        
        // Wrap around screen
        if (x < -10) x = screenWidth + 10;
        if (x > screenWidth + 10) x = -10;
        if (y < -10) y = screenHeight + 10;
        if (y > screenHeight + 10) y = -10;
    }

    public boolean isAlive() {
        return lifetime > 0;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public float getSize() { return size; }
    public float getAlpha() { return alpha; }
    public int getColor() { return color; }
}
