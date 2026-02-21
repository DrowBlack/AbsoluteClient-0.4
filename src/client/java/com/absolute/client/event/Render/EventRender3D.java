package com.absolute.client.event.Render;

import com.absolute.client.event.Event2;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;

public final class EventRender3D implements Event2 {

    private final MatrixStack matrix;
    private final float tickDelta; // partialTicks yerine modern 1.21.4 isimlendirmesi
    private final Camera camera;   // Shader hesaplamaları için çok işimize yarayacak

    public EventRender3D(MatrixStack matrix, float tickDelta, Camera camera) {
        this.matrix = matrix;
        this.tickDelta = tickDelta;
        this.camera = camera;
    }

    public MatrixStack getMatrix() {
        return matrix;
    }

    public float getTickDelta() {
        return tickDelta;
    }

    public Camera getCamera() {
        return camera;
    }
}