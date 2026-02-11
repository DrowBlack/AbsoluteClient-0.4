package com.absolute.client.util;

public class MathUtil {
    public static double interpolate(double previous, double current, float delta) {
        return previous + (current - previous) * delta;
    }
}
