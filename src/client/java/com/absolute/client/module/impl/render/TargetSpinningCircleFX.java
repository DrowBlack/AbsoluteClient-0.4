package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

import java.awt.Color;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

public class TargetSpinningCircleFX extends Module {

    private final ColorSetting color = new ColorSetting("Color", new Color(0, 255, 255).getRGB());
    private final NumberSetting radius = new NumberSetting("Radius", 0.7, 0.1, 2.0, 0.1);
    private final NumberSetting speed = new NumberSetting("Speed", 5.0, 0.1, 20.0, 0.1);
    private final NumberSetting thickness = new NumberSetting("Thickness", 2.0, 0.5, 10.0, 0.5);
    private final NumberSetting glowMultiplier = new NumberSetting("GlowMultiplier", 1.0, 0.1, 3.0, 0.1);
    
    // Logic Fields
    private net.minecraft.entity.LivingEntity lockedTarget = null;
    private float rotationAngle = 0.0f;
    private long startTime = 0;
    
    // Trail
    private static class TrailPoint {
        double x, y, z;
        double radius;
        double angle;
        long timestamp;
        
        public TrailPoint(double x, double y, double z, double radius, double angle) {
            this.x = x; this.y = y; this.z = z;
            this.radius = radius;
            this.angle = angle;
            this.timestamp = System.currentTimeMillis();
        }
    }
    private final Deque<TrailPoint> trails = new ArrayDeque<>();
    private static final int TRAIL_LENGTH = 15;
    
    // Reflection cache
    private static boolean renderInit = false;
    private static boolean renderAvailable = false;
    private static Method tickDeltaMethod;
    private static boolean tickDeltaHasArg;
    private static Method setShaderLineWidthMethod;
    
    public TargetSpinningCircleFX() {
        super("TargetSpinningCircleFX", "Spinning circle around target", Category.RENDER, 0);
        addSetting(color);
        addSetting(radius);
        addSetting(speed);
        addSetting(thickness);
        addSetting(glowMultiplier);
    }
    
    @Override
    public void onEnable() {
        lockedTarget = null;
        trails.clear();
        startTime = System.currentTimeMillis();
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (!renderAvailable) {
            if (!renderInit) initRender();
            if (!renderAvailable) return;
        }

        // 1. Target Logic
        if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof net.minecraft.entity.LivingEntity le) {
            lockedTarget = le;
        }
        
        if (lockedTarget != null) {
            if (!lockedTarget.isAlive() || mc.player.distanceTo(lockedTarget) > 5.0f) {
                lockedTarget = null; 
            }
        }
        
        if (lockedTarget == null) {
            trails.clear();
            return;
        }

        // 2. Tick Delta
        float tickDelta = 1.0f;
        try {
            if (tickDeltaMethod != null) {
                Object rtc = mc.getRenderTickCounter();
                if (tickDeltaHasArg) tickDelta = (float) tickDeltaMethod.invoke(rtc, true);
                else tickDelta = (float) tickDeltaMethod.invoke(rtc);
            }
        } catch (Exception e) {}

        // 3. Precise Interpolation (Match Entity Renderer)
        // Entity interpolation: lerp(delta, prev, curr)
        // Camera interpolation: lerp(delta, prevCam, currCam)
        // Relative Render Pos = EntityInterp - CameraInterp
        // We use that.
        
        double lastX = lockedTarget.lastRenderX;
        double lastY = lockedTarget.lastRenderY;
        double lastZ = lockedTarget.lastRenderZ;
        
        double currentX = lockedTarget.getX();
        double currentY = lockedTarget.getY();
        double currentZ = lockedTarget.getZ();

        double interpX = lastX + (currentX - lastX) * tickDelta;
        double interpY = lastY + (currentY - lastY) * tickDelta;
        double interpZ = lastZ + (currentZ - lastZ) * tickDelta;

        // 4. Smoother Animation: Sine Wave (0 to 1)
        double height = lockedTarget.getHeight();
        long time = System.currentTimeMillis();
        double cycle = (time % 2000) / 2000.0 * Math.PI * 2; // 0 to 2PI
        double sine = (Math.sin(cycle) + 1.0) / 2.0; // 0.0 to 1.0 smooth
        double animY = sine * height;
        
        double centerX = interpX;
        double centerY = interpY + animY;
        double centerZ = interpZ;

        // 5. Update Rotation
        rotationAngle += speed.getValue().floatValue() * tickDelta;
        rotationAngle %= 360.0f;
        
        // 6. Camera Offset
        double camX = 0, camY = 0, camZ = 0;
        try {
            Object gameRenderer = mc.gameRenderer;
            Object camera = gameRenderer.getClass().getMethod("getCamera").invoke(gameRenderer);
            Object camPos = camera.getClass().getMethod("getPos").invoke(camera);
            camX = (double) camPos.getClass().getMethod("getX").invoke(camPos);
            camY = (double) camPos.getClass().getMethod("getY").invoke(camPos);
            camZ = (double) camPos.getClass().getMethod("getZ").invoke(camPos);
        } catch(Exception e) {}

        double finalX = centerX - camX;
        double finalY = centerY - camY;
        double finalZ = centerZ - camZ;
        
        // 7. Store Trail (Relative to Camera at that moment isn't enough if cam moves)
        // Trails need WORLD coordinates to stay fixed in world
        // But we render relative to current camera. 
        // So we store WORLD pos, then subtract CURRENT camera each frame.
        trails.addFirst(new TrailPoint(centerX, centerY, centerZ, radius.getValue(), rotationAngle));
        while (trails.size() > TRAIL_LENGTH) trails.removeLast();

        // 8. Render
        try {
            // Get VertexConsumer
            Object clientInstance = net.minecraft.client.MinecraftClient.getInstance();
            Object bufferBuilders = clientInstance.getClass().getMethod("getBufferBuilders").invoke(clientInstance);
            
            Object vertexConsumers = null;
            for (Method m : bufferBuilders.getClass().getMethods()) {
                 if (m.getName().equals("getEntityVertexConsumers")) {
                     vertexConsumers = m.invoke(bufferBuilders);
                     break;
                 }
            }
            if (vertexConsumers == null) return;

            Class<?> rlClass = findClass("net.minecraft.client.render.RenderLayer", "net.minecraft.client.renderer.RenderType");
            Object renderLayer = rlClass.getMethod("getLines").invoke(null);
            
            Method getBufferMethod = vertexConsumers.getClass().getMethod("getBuffer", rlClass);
            Object consumer = getBufferMethod.invoke(vertexConsumers, renderLayer);
            
            Method vertexMethod = null, colorMethod = null, normalMethod = null, nextMethod = null;
            for (Method m : consumer.getClass().getMethods()) {
                if (m.getName().equals("vertex") && m.getParameterCount() == 3 && m.getParameterTypes()[0] == float.class) vertexMethod = m;
                if (m.getName().equals("color") && m.getParameterCount() == 4 && m.getParameterTypes()[0] == int.class) colorMethod = m;
                if (m.getName().equals("normal") && m.getParameterCount() == 3 && m.getParameterTypes()[0] == float.class) normalMethod = m;
                if ((m.getName().equals("next") || m.getName().equals("endVertex")) && m.getParameterCount() == 0) nextMethod = m;
            }
            if (vertexMethod == null) {
                 for (Method m : consumer.getClass().getMethods()) {
                    if (m.getName().equals("vertex") && m.getParameterCount() == 3 && m.getParameterTypes()[0] == double.class) {
                        vertexMethod = m;
                        break;
                    }
                }
            }
            if (vertexMethod == null) return;

            // Prepare base color
            int baseColor = color.getRGB();
            int r = (baseColor >> 16) & 0xFF;
            int g = (baseColor >> 8) & 0xFF;
            int b = baseColor & 0xFF;

            if (lockedTarget.hurtTime > 0) {
                // Hurt color override? Or tint? 
                // Keep tint
                r = (int)(r * 0.6);
                g = (int)(g * 0.6);
                b = (int)(b * 0.6);
            }
            
            // Set Thickness
            if (setShaderLineWidthMethod != null) {
                setShaderLineWidthMethod.invoke(null, thickness.getValue().floatValue());
            }
            
            // Draw Trails
            int index = 0;
            // Iterate trails
            for (TrailPoint p : trails) {
                float fade = 1.0f - (float)index / (float)TRAIL_LENGTH;
                
                // Glow Multiplier Logic
                // If glow is high, we can boost alpha or similar, but alpha is max 255.
                // We'll just clamp alpha. 
                // Alternatively, we can draw it multiple times if multiplier > 1?
                // Let's just use it as an alpha booster for trails which usually fade out.
                float glow = glowMultiplier.getValue().floatValue();
                
                int ta = (int)(255 * fade * glow);
                if (ta > 255) ta = 255;
                
                // Render relative to CURRENT camera
                // p.x is COMPLETED interpolated world position of center
                double drawX = p.x - camX;
                double drawY = p.y - camY;
                double drawZ = p.z - camZ;

                drawRing(consumer, vertexMethod, colorMethod, normalMethod, nextMethod, drawX, drawY, drawZ, p.radius, p.angle, r, g, b, ta);
                index++;
            }
            
            // Reset Thickness
            if (setShaderLineWidthMethod != null) {
                setShaderLineWidthMethod.invoke(null, 1.0f);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void drawRing(Object consumer, Method v, Method c, Method n, Method next, double cx, double cy, double cz, double rad, double angleDeg, int r, int g, int b, int a) throws Exception {
        if (a <= 5) return;
        
        int segments = 40;
        double step = Math.PI * 2 / segments;
        
        double rotRad = Math.toRadians(angleDeg);
        double cosRot = Math.cos(rotRad);
        double sinRot = Math.sin(rotRad);

        double prevRelX = Math.cos(0) * rad;
        double prevRelZ = Math.sin(0) * rad;
        
        // Apply rotation
        double pX = prevRelX * cosRot - prevRelZ * sinRot;
        double pZ = prevRelX * sinRot + prevRelZ * cosRot;
        
        for (int i = 1; i <= segments; i++) {
            double angle = i * step;
            double relX = Math.cos(angle) * rad;
            double relZ = Math.sin(angle) * rad;
            
            // Rotate
            double currX = relX * cosRot - relZ * sinRot;
            double currZ = relX * sinRot + relZ * cosRot;
            
            drawLine(consumer, v, c, n, next,
                cx + pX, cy, cz + pZ,
                cx + currX, cy, cz + currZ,
                r, g, b, a
            );
            
            pX = currX;
            pZ = currZ;
        }
    }

    private void drawLine(Object consumer, Method v, Method c, Method n, Method next, double x1, double y1, double z1, double x2, double y2, double z2, int r, int g, int b, int a) throws Exception {
        Object chain;
        // Vert 1
        if (v.getParameterTypes()[0] == float.class) chain = v.invoke(consumer, (float)x1, (float)y1, (float)z1);
        else chain = v.invoke(consumer, x1, y1, z1);
        c.invoke(chain, r, g, b, a);
        if (n != null) n.invoke(chain, 0f, 1f, 0f);
        if (next != null) next.invoke(chain);

        // Vert 2
        if (v.getParameterTypes()[0] == float.class) chain = v.invoke(consumer, (float)x2, (float)y2, (float)z2);
        else chain = v.invoke(consumer, x2, y2, z2);
        c.invoke(chain, r, g, b, a);
        if (n != null) n.invoke(chain, 0f, 1f, 0f);
        if (next != null) next.invoke(chain);
    }
    
    private static void initRender() {
        if (renderInit) return;
        renderInit = true;
        try {
             // RenderTickCounter Probe
            try {
                Class<?> rtcClass = Class.forName("net.minecraft.client.render.RenderTickCounter");
                try {
                    tickDeltaMethod = rtcClass.getMethod("getTickDelta", boolean.class);
                    tickDeltaHasArg = true;
                } catch (NoSuchMethodException nsm) {
                     try { tickDeltaMethod = rtcClass.getMethod("getTickFraction", boolean.class); tickDeltaHasArg = true; }
                     catch (NoSuchMethodException e) {
                         try { tickDeltaMethod = rtcClass.getMethod("getTickDelta"); tickDeltaHasArg = false; }
                         catch (NoSuchMethodException e2) { tickDeltaMethod = null; }
                     }
                }
            } catch (Exception e) {
                tickDeltaMethod = null;
            }
            
            findClass("net.minecraft.client.render.VertexConsumerProvider", "net.minecraft.client.renderer.MultiBufferSource");
            findClass("net.minecraft.client.render.RenderLayer", "net.minecraft.client.renderer.RenderType");
            
            try {
                 Class<?> rsClass = findClass("com.mojang.blaze3d.systems.RenderSystem");
                 try {
                     setShaderLineWidthMethod = rsClass.getMethod("setShaderLineWidth", float.class);
                 } catch (NoSuchMethodException e) {
                     setShaderLineWidthMethod = rsClass.getMethod("lineWidth", float.class);
                 }
            } catch (Exception e) {}

            renderAvailable = true;
        } catch (Exception e) {
            renderAvailable = false;
        }
    }

    private static Class<?> findClass(String... names) throws ClassNotFoundException {
        for (String name : names) {
            try { return Class.forName(name); }
            catch (ClassNotFoundException ignored) {}
        }
        throw new ClassNotFoundException(names[0]);
    }
}
