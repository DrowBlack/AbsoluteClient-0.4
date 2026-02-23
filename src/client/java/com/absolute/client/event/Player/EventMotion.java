package com.absolute.client.event.Player;

import com.absolute.client.event.Event2;

public class EventMotion implements Event2 {
    private float yaw, pitch;
    private boolean onGround;
    private final boolean isPre;

    public EventMotion(float yaw, float pitch, boolean onGround, boolean isPre) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
        this.isPre = isPre;
    }

    public boolean isPre() { return isPre; }
    public boolean isPost() { return !isPre; }

    public float getYaw() { return yaw; }
    public void setYaw(float yaw) { this.yaw = yaw; }

    public float getPitch() { return pitch; }
    public void setPitch(float pitch) { this.pitch = pitch; }

    public boolean isOnGround() { return onGround; }
    public void setOnGround(boolean onGround) { this.onGround = onGround; }
}