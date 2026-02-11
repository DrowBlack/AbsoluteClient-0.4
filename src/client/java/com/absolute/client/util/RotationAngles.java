package com.absolute.client.util;

import net.minecraft.util.math.MathHelper;

/**
 * Represents a camera rotation with yaw and pitch components.
 * Provides utility methods for angle manipulation, interpolation, and normalization.
 */
public class RotationAngles {
    private float yaw;    // Horizontal rotation (-180 to 180)
    private float pitch;  // Vertical rotation (-90 to 90)

    public RotationAngles(float yaw, float pitch) {
        this.yaw = normalizeYaw(yaw);
        this.pitch = clampPitch(pitch);
    }

    /**
     * Interpolates toward a target rotation at the given speed.
     * 
     * @param target The target rotation to move toward
     * @param speed The maximum rotation change per axis (in degrees)
     * @return A new RotationAngles representing the interpolated rotation
     */
    public RotationAngles interpolate(RotationAngles target, float speed) {
        float yawDiff = angleDifference(this.yaw, target.yaw);
        float pitchDiff = angleDifference(this.pitch, target.pitch);
        
        float newYaw = this.yaw + clamp(yawDiff, -speed, speed);
        float newPitch = this.pitch + clamp(pitchDiff, -speed, speed);
        
        return new RotationAngles(newYaw, newPitch);
    }

    /**
     * Calculates the shortest angular difference between two angles.
     * Handles wrapping around the -180/180 boundary.
     * 
     * @param current The current angle
     * @param target The target angle
     * @return The shortest angular difference (-180 to 180)
     */
    public static float angleDifference(float current, float target) {
        float diff = target - current;
        while (diff > 180) diff -= 360;
        while (diff < -180) diff += 360;
        return diff;
    }

    /**
     * Clamps a value between min and max.
     */
    private static float clamp(float value, float min, float max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    /**
     * Normalizes a yaw angle to the range (-180 to 180).
     * 
     * @param yaw The yaw angle to normalize
     * @return The normalized yaw angle
     */
    public static float normalizeYaw(float yaw) {
        return MathHelper.wrapDegrees(yaw);
    }

    /**
     * Clamps a pitch angle to the valid Minecraft range (-90 to 90).
     * 
     * @param pitch The pitch angle to clamp
     * @return The clamped pitch angle
     */
    public static float clampPitch(float pitch) {
        return MathHelper.clamp(pitch, -90.0f, 90.0f);
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setYaw(float yaw) {
        this.yaw = normalizeYaw(yaw);
    }

    public void setPitch(float pitch) {
        this.pitch = clampPitch(pitch);
    }

    @Override
    public String toString() {
        return String.format("RotationAngles(yaw=%.2f, pitch=%.2f)", yaw, pitch);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        RotationAngles other = (RotationAngles) obj;
        return Float.compare(yaw, other.yaw) == 0 && Float.compare(pitch, other.pitch) == 0;
    }

    @Override
    public int hashCode() {
        int result = Float.hashCode(yaw);
        result = 31 * result + Float.hashCode(pitch);
        return result;
    }
}
