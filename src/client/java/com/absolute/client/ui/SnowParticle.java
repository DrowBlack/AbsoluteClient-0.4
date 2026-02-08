package com.absolute.client.ui;

import java.util.Random;

public class SnowParticle {
    private double x, y;
    private double vy;
    private float size;
    private float alpha;
    private float lifetime;
    private float maxLifetime;
    private double wobbleOffset;
    private double wobbleSpeed;
    private static final Random random = new Random();
    private static int screenWidth = 1024;

    public SnowParticle(int screenWidth, int screenHeight) {
        SnowParticle.screenWidth = screenWidth;
        
        // Random horizontal start position
        this.x = random.nextDouble() * screenWidth;
        this.y = -5; // Start just above screen
        
        // Very slow downward movement - more stable
        this.vy = random.nextDouble() * 0.2 + 0.08; // Slower falling speed
        
        // Small snowflake size - exactly 2 pixels
        this.size = 2.0f;
        
        // Longer lifetime for slower falling
        this.maxLifetime = (float)((screenWidth / 0.2) * 0.016f + random.nextFloat() * 3);
        this.lifetime = maxLifetime;
        
        // Wobble effect for natural movement - more subtle
        this.wobbleOffset = random.nextDouble() * Math.PI * 2;
        this.wobbleSpeed = random.nextDouble() * 0.03 + 0.01;
        
        this.alpha = 1.0f;
    }

    public void update(int screenHeight) {
        // Horizontal wobble for natural falling - more subtle
        double wobble = Math.sin(wobbleOffset) * 0.15;
        x += wobble * wobbleSpeed;
        wobbleOffset += wobbleSpeed;
        
        // Vertical movement
        y += vy;
        
        // Fade out effect
        lifetime -= 0.016f; // ~60 FPS
        alpha = Math.max(0, lifetime / maxLifetime);
        
        // Wrap around horizontally
        if (x < -5) x = screenWidth + 5;
        if (x > screenWidth + 5) x = -5;
        
        // Reset when falls off screen
        if (y > screenHeight + 5) {
            y = -5;
            lifetime = maxLifetime;
            alpha = 1.0f;
        }
    }

    public boolean isAlive() {
        return lifetime > 0;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public float getSize() { return size; }
    public float getAlpha() { return alpha; }
    public int getColor() { return 0xFFFFFFFF; } // White snowflake
}
