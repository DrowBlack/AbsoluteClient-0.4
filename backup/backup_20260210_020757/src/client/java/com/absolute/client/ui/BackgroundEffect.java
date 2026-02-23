package com.absolute.client.ui;

import java.util.Random;

public class BackgroundEffect {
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

    public BackgroundEffect(int screenWidth, int screenHeight, int bgColor) {
        BackgroundEffect.screenWidth = screenWidth;
        BackgroundEffect.screenHeight = screenHeight;
        
        this.x = random.nextDouble() * screenWidth;
        this.y = random.nextDouble() * screenHeight;
        
        // Slow velocity
        double angle = random.nextDouble() * Math.PI * 2;
        double speed = random.nextDouble() * 0.5 + 0.2;
        this.vx = Math.cos(angle) * speed;
        this.vy = Math.sin(angle) * speed;
        
        this.size = (float)(random.nextDouble() * 8 + 4);
        this.maxLifetime = random.nextFloat() * 5 + 3;
        this.lifetime = maxLifetime;
        
        this.color = bgColor;
        this.alpha = 0.3f;
    }

    public void update() {
        x += vx;
        y += vy;
        
        // Wrap around screen
        if (x < -20) x = screenWidth + 20;
        if (x > screenWidth + 20) x = -20;
        if (y < -20) y = screenHeight + 20;
        if (y > screenHeight + 20) y = -20;
        
        // Fade out
        lifetime -= 0.008f;
        alpha = (lifetime / maxLifetime) * 0.3f;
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
