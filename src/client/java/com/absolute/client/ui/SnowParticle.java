package com.absolute.client.ui;

import java.util.Random;

public class SnowParticle {
    private double x, y;
    private double vx, vy;
    private float size;
    private float alpha;
    private static final Random random = new Random();

    public SnowParticle(int screenWidth, int screenHeight) {
        this.x = random.nextDouble() * screenWidth;
        this.y = -10;
        this.vx = (random.nextDouble() - 0.5) * 0.5;
        this.vy = random.nextDouble() * 0.5 + 0.3;
        this.size = (float)(random.nextDouble() * 2 + 1);
        this.alpha = 0.6f;
    }

    public void update(int screenHeight) {
        x += vx;
        y += vy;
        
        // Wrap around screen
        if (x < -10) x = screenWidth + 10;
        if (x > screenWidth + 10) x = -10;
        if (y > screenHeight + 10) {
            y = -10;
            x = random.nextDouble() * screenWidth;
        }
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public float getSize() { return size; }
    public float getAlpha() { return alpha; }
    
    private static int screenWidth = 1024;
    
    public static void setScreenWidth(int width) {
        screenWidth = width;
    }
}
