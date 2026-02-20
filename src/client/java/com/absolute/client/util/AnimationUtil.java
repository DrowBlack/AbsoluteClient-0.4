package com.absolute.client.util;

/**
 * Frame-rate-independent animation helpers for Absolute Client UI.
 * <p>
 * Uses linear interpolation (lerp) scaled by delta time so animations
 * look identical on 60 fps and 144 fps monitors.
 * <p>
 * Typical usage for hover effects / panel expansion:
 * <pre>{@code
 *   hoverProgress = AnimationUtil.animate(hovered ? 1.0 : 0.0, hoverProgress, 6.0);
 *   panelHeight   = AnimationUtil.animate(expanded ? 200.0 : 0.0, panelHeight, 8.0);
 * }</pre>
 */
public final class AnimationUtil {

    private AnimationUtil() {}

    /** Nanosecond timestamp of the previous frame (set via {@link #updateDelta()}). */
    private static long lastFrame = System.nanoTime();

    /** Delta time in seconds between the current and previous frame. */
    private static double delta = 0.016;  // sensible default (~60 fps)

    // ---------------------------------------------------------------
    //  Delta time
    // ---------------------------------------------------------------

    /**
     * Call once per frame (e.g. at the start of your HUD render callback)
     * to keep delta time accurate.  If you forget, the class will still
     * work but may be slightly less precise on the first tick.
     */
    public static void updateDelta() {
        long now = System.nanoTime();
        delta = (now - lastFrame) / 1_000_000_000.0;
        // Clamp to avoid crazy jumps after lag spikes or alt-tabs
        if (delta > 0.1) delta = 0.1;
        if (delta < 0.001) delta = 0.001;
        lastFrame = now;
    }

    /**
     * @return the current frame delta in seconds
     */
    public static double getDelta() {
        return delta;
    }

    // ---------------------------------------------------------------
    //  Core interpolation
    // ---------------------------------------------------------------

    /**
     * Smoothly animate {@code current} towards {@code target}.
     * <p>
     * Math: {@code current + (target - current) * (1 - e^(-speed * deltaTime))}
     * <p>
     * This is an exponential ease-out that is naturally frame-rate
     * independent. Higher {@code speed} = faster convergence.
     *
     * @param target  value to animate towards
     * @param current current value
     * @param speed   animation speed (recommended 4–15)
     * @return the new interpolated value
     */
    public static double animate(double target, double current, double speed) {
        double factor = 1.0 - Math.exp(-speed * delta);
        double result = current + (target - current) * factor;

        // Snap when close enough to avoid floating-point jitter
        if (Math.abs(target - result) < 0.001) return target;
        return result;
    }

    /**
     * Float overload for convenience.
     */
    public static float animate(float target, float current, float speed) {
        return (float) animate((double) target, (double) current, (double) speed);
    }

    // ---------------------------------------------------------------
    //  Convenience helpers
    // ---------------------------------------------------------------

    /**
     * Simple linear interpolation without delta-time scaling.
     * Useful for one-off calculations (e.g. colour blending).
     *
     * @param start start value
     * @param end   end value
     * @param t     progress 0.0–1.0
     */
    public static double lerp(double start, double end, double t) {
        return start + (end - start) * t;
    }

    /**
     * Float overload of {@link #lerp}.
     */
    public static float lerp(float start, float end, float t) {
        return start + (end - start) * t;
    }

    /**
     * Clamp a value between min and max.
     */
    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Clamp a float value between min and max.
     */
    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    // ---------------------------------------------------------------
    //  Easing functions  (optional, for fancier transitions)
    // ---------------------------------------------------------------

    /** Ease-in quadratic: slow start. */
    public static double easeIn(double t) {
        return t * t;
    }

    /** Ease-out quadratic: slow end. */
    public static double easeOut(double t) {
        return 1.0 - (1.0 - t) * (1.0 - t);
    }

    /** Ease-in-out quadratic: slow start and end. */
    public static double easeInOut(double t) {
        return t < 0.5
                ? 2.0 * t * t
                : 1.0 - Math.pow(-2.0 * t + 2.0, 2) / 2.0;
    }
}
