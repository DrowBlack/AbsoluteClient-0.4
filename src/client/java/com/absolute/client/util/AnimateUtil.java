package com.absolute.client.util;

public class AnimateUtil {
    public static double animate(double target, double current, double speed) {
        boolean larger = target > current;
        if (speed < 0.0) {
            speed = 0.0;
        } else if (speed > 1.0) {
            speed = 1.0;
        }

        double dif = Math.abs(current - target);
        double factor = dif * speed;
        if (factor < 0.1) {
            factor = 0.1;
        }

        if (larger) {
            current = current + factor;
            if (current >= target) return target;
        } else {
            current = current - factor;
            if (current <= target) return target;
        }
        return current;
    }
}
