package com.absolute.client.ui;

public class Notification {
    private final String title;
    private final String message;
    private final long startTime;
    private final long duration;
    private final Type type;
    private float slideProgress = 0f;
    
    public enum Type {
        INFO(0xFF4A90E2),      // Blue
        SUCCESS(0xFF50C878),   // Green
        WARNING(0xFFFFA500),   // Orange
        ERROR(0xFFFF4444);     // Red
        
        private final int color;
        
        Type(int color) {
            this.color = color;
        }
        
        public int getColor() {
            return color;
        }
    }
    
    public Notification(String title, String message, long duration, Type type) {
        this.title = title;
        this.message = message;
        this.startTime = System.currentTimeMillis();
        this.duration = duration;
        this.type = type;
    }
    
    public String getTitle() {
        return title;
    }
    
    public String getMessage() {
        return message;
    }
    
    public Type getType() {
        return type;
    }
    
    public boolean isExpired() {
        return System.currentTimeMillis() - startTime > duration;
    }
    
    public float getProgress() {
        long elapsed = System.currentTimeMillis() - startTime;
        return Math.min(1.0f, (float) elapsed / duration);
    }
    
    public float getSlideProgress() {
        return slideProgress;
    }
    
    public void updateSlideProgress(float delta) {
        if (isExpired()) {
            slideProgress = Math.max(0f, slideProgress - delta * 3f);
        } else {
            slideProgress = Math.min(1.0f, slideProgress + delta * 5f);
        }
    }
}
