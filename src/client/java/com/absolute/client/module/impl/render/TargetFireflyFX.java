package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class TargetFireflyFX extends Module {

    private final ColorSetting color = new ColorSetting("Color", new Color(255, 170, 0, 255).getRGB());
    private final NumberSetting speed = new NumberSetting("Speed", 1.0, 0.1, 5.0, 0.1);
    private final NumberSetting size = new NumberSetting("Size", 0.1, 0.05, 0.5, 0.01);

    private static String interpFieldPrefix;
    private static Method tickDeltaMethod;
    private static boolean tickDeltaHasArg;
    private static boolean renderInit = false;
    private static boolean renderAvailable = false;

    public TargetFireflyFX() {
        super("TargetFireflyFX", "Renders fireflies around the target.", Category.RENDER, 0);
        addSetting(color);
        addSetting(speed);
        addSetting(size);
    }

    private static void initRender() {
        if (renderInit) return;
        renderInit = true;
        try {
            // Probe for Entity fields for interpolation (same as before)
            try {
                net.minecraft.entity.Entity.class.getField("lastRenderX");
                interpFieldPrefix = "lastRender";
            } catch (NoSuchFieldException nsfe) {
                try {
                    net.minecraft.entity.Entity.class.getField("prevX");
                    interpFieldPrefix = "prev";
                } catch (NoSuchFieldException nsfe2) {
                    interpFieldPrefix = null;
                }
            }

            // Probe for RenderTickCounter (same as before)
            Class<?> rtcClass = findClass("net.minecraft.client.render.RenderTickCounter");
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

            // Probe for modern rendering classes
            try {
                Class<?> vcpClass = findClass("net.minecraft.client.render.VertexConsumerProvider", "net.minecraft.client.renderer.MultiBufferSource");
                // Find RenderLayer
                Class<?> rlClass = findClass("net.minecraft.client.render.RenderLayer", "net.minecraft.client.renderer.RenderType");
                
                // Try to find how to get the provider from MC instance
                Object clientInstance = net.minecraft.client.MinecraftClient.getInstance();
                Method getBuffersMethod = clientInstance.getClass().getMethod("getBufferBuilders");
                Object bufferBuilders = getBuffersMethod.invoke(clientInstance);
                    
                try {
                    // Now find getEntityVertexConsumers or similar on bufferBuilders
                    for (Method m : bufferBuilders.getClass().getMethods()) {
                        if (m.getReturnType().isAssignableFrom(vcpClass) && m.getParameterCount() == 0) {
                             // This is likely getEntityVertexConsumers() or getEffectVertexConsumers()
                             // But we need Immediate provider to force draw?
                             // Actually, in onRender3D we might just add to the buffer and let MC draw it later?
                             // No, for ESP/overlays we usually want immediate.
                             // Let's assume we can use this provider.
                        }
                    }
                    
                    // For now, let's mark as potentially available if classes found
                    renderAvailable = true;
                    System.out.println("[FireflyFX] Found modern rendering classes. Attempting to use VertexConsumerProvider.");
                } catch (Exception e) {
                    System.out.println("[FireflyFX] Could not find buffer builders: " + e.getMessage());
                     renderAvailable = false;
                }

            } catch (ClassNotFoundException e) {
                System.out.println("[FireflyFX] Modern rendering classes not found.");
                renderAvailable = false;
            }
            
        } catch (Exception e) {
            e.printStackTrace();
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

    private net.minecraft.entity.LivingEntity lockedTarget = null;

    @Override
    public void onRender3D(MatrixStack matrices) { // Object because it might be MatrixStack or PoseStack
        if (!renderAvailable) {
            if (!renderInit) initRender();
            if (!renderAvailable) return;
        }

        try {
            // Target Logic: Lock and Persist
            net.minecraft.entity.LivingEntity newTarget = getTarget();
            if (newTarget != null && newTarget != lockedTarget) {
                lockedTarget = newTarget;
            } else if (lockedTarget != null) {
                if (!lockedTarget.isAlive() || mc.player.distanceTo(lockedTarget) > 10.0f) {
                    lockedTarget = null;
                }
            }
            
            if (lockedTarget == null) return;

             // Calculate interpolated position
            float tickDelta = 1.0f;
            if (tickDeltaMethod != null) {
                Object rtc = mc.getRenderTickCounter();
                if (tickDeltaHasArg) tickDelta = (float) tickDeltaMethod.invoke(rtc, true);
                else tickDelta = (float) tickDeltaMethod.invoke(rtc);
            }
            
            double[] interp;
            if (lockedTarget instanceof LivingEntity) {
                interp = getInterpPos((LivingEntity)lockedTarget, tickDelta);
            } else {
                interp = new double[]{lockedTarget.getX(), lockedTarget.getY(), lockedTarget.getZ()};
            }

            // Camera position handling
            Object gameRenderer = mc.gameRenderer;
            Object camera = gameRenderer.getClass().getMethod("getCamera").invoke(gameRenderer);
            Object camPos = camera.getClass().getMethod("getPos").invoke(camera);
            double camX = (double) camPos.getClass().getMethod("getX").invoke(camPos);
            double camY = (double) camPos.getClass().getMethod("getY").invoke(camPos);
            double camZ = (double) camPos.getClass().getMethod("getZ").invoke(camPos);

            double entityX = interp[0] - camX;
            double entityY = interp[1] - camY + lockedTarget.getHeight() * 0.5;
            double entityZ = interp[2] - camZ;
            
            // Get VertexConsumerProvider
            Object clientInstance = net.minecraft.client.MinecraftClient.getInstance();
            Object bufferBuilders = clientInstance.getClass().getMethod("getBufferBuilders").invoke(clientInstance);
            
            Object vertexConsumers = null;
            
            for (Method m : bufferBuilders.getClass().getMethods()) {
                 if (m.getName().equals("getEntityVertexConsumers")) {
                     vertexConsumers = m.invoke(bufferBuilders);
                     break;
                 }
            }
            if (vertexConsumers == null) {
                 for (Method m : bufferBuilders.getClass().getMethods()) {
                     if (m.getParameterCount() == 0 && m.getReturnType().getName().contains("VertexConsumerProvider")) {
                         vertexConsumers = m.invoke(bufferBuilders);
                         break;
                     }
                }
            }
            if (vertexConsumers == null) return;
            
            // Get VertexConsumer - Use LINES for "Stars" / Dots
            Class<?> rlClass = findClass("net.minecraft.client.render.RenderLayer", "net.minecraft.client.renderer.RenderType");
            Object renderLayer;
            try {
                // getLines is safer and cleaner than Lightning
                renderLayer = rlClass.getMethod("getLines").invoke(null);
            } catch (Exception e) {
                 return;
            }
            
            Method getBufferMethod = vertexConsumers.getClass().getMethod("getBuffer", rlClass);
            Object consumer = getBufferMethod.invoke(vertexConsumers, renderLayer);
            
            // Reflect methods
            Method vertexMethod = null;
            Method colorMethod = null;
            Method normalMethod = null;
            Method nextMethod = null;
            
            for (Method m : consumer.getClass().getMethods()) {
                if (m.getName().equals("vertex") && m.getParameterCount() == 3 && m.getParameterTypes()[0] == float.class) {
                    vertexMethod = m;
                }
                if (m.getName().equals("color") && m.getParameterCount() == 4 && m.getParameterTypes()[0] == int.class) {
                     colorMethod = m;
                }
                if (m.getName().equals("normal") && m.getParameterCount() == 3 && m.getParameterTypes()[0] == float.class) {
                    normalMethod = m;
                }
                if ((m.getName().equals("next") || m.getName().equals("endVertex")) && m.getParameterCount() == 0) {
                    nextMethod = m;
                }
            }
            if (vertexMethod == null) {
                 for (Method m : consumer.getClass().getMethods()) {
                    if (m.getName().equals("vertex") && m.getParameterCount() == 3 && m.getParameterTypes()[0] == double.class) {
                        vertexMethod = m;
                    }
                }
            }
            
            if (vertexMethod == null) return;
            
            updateFireflies();
            
            int colInt = color.getRGB();
            int r = (colInt >> 16) & 0xFF;
            int g = (colInt >> 8) & 0xFF;
            int b = colInt & 0xFF;
            
            // Draw Orbiting Stars
            for (Firefly f : fireflies) {
                double fx = entityX + f.x;
                double fy = entityY + f.y;
                double fz = entityZ + f.z;
                
                // Draw 3 lines to make a dot (cube)
                float s = (float) (size.getValue() * 0.2); 
                
                drawStarLine(consumer, vertexMethod, colorMethod, normalMethod, nextMethod, fx, fy, fz, s, r, g, b, 255);
            }
            
            // Flush
            try {
                 Method drawMethod = vertexConsumers.getClass().getMethod("draw");
                 drawMethod.invoke(vertexConsumers);
            } catch (NoSuchMethodException ignored) {}

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void drawStarLine(Object consumer, Method v, Method c, Method n, Method next, double x, double y, double z, double size, int r, int g, int b, int a) throws Exception {
        // Draw a small cube "dot"
        float s = (float)size;
        float x1 = (float)(x - s);
        float y1 = (float)(y - s);
        float z1 = (float)(z - s);
        float x2 = (float)(x + s);
        float y2 = (float)(y + s);
        float z2 = (float)(z + s);
        
        // Draw 3 lines to form a small box/point style visual or just a small solid-ish shape using lines
        // Bottom square
        drawLine(consumer, v, c, n, next, x1, y1, z1, x2, y1, z1, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y1, z1, x2, y1, z2, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y1, z2, x1, y1, z2, r, g, b, a);
        drawLine(consumer, v, c, n, next, x1, y1, z2, x1, y1, z1, r, g, b, a);
        
        // Top square
        drawLine(consumer, v, c, n, next, x1, y2, z1, x2, y2, z1, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y2, z1, x2, y2, z2, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y2, z2, x1, y2, z2, r, g, b, a);
        drawLine(consumer, v, c, n, next, x1, y2, z2, x1, y2, z1, r, g, b, a);
        
        // Vertical pillars
        drawLine(consumer, v, c, n, next, x1, y1, z1, x1, y2, z1, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y1, z1, x2, y2, z1, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y1, z2, x2, y2, z2, r, g, b, a);
        drawLine(consumer, v, c, n, next, x1, y1, z2, x1, y2, z2, r, g, b, a);
    }

    private void drawLine(Object consumer, Method v, Method c, Method n, Method next, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b, int a) throws Exception {
        Object chain;
        if (v.getParameterTypes()[0] == float.class) chain = v.invoke(consumer, x1, y1, z1);
        else chain = v.invoke(consumer, (double)x1, (double)y1, (double)z1);
        c.invoke(chain, r, g, b, a);
        if (n != null) n.invoke(chain, 0f, 1f, 0f);
        if (next != null) next.invoke(chain);

        if (v.getParameterTypes()[0] == float.class) chain = v.invoke(consumer, x2, y2, z2);
        else chain = v.invoke(consumer, (double)x2, (double)y2, (double)z2);
        c.invoke(chain, r, g, b, a);
        if (n != null) n.invoke(chain, 0f, 1f, 0f);
        if (next != null) next.invoke(chain);
    }

    private double interpolate(double prev, double curr, float delta) {
        return prev + (curr - prev) * delta;
    }

    private void updateFireflies() {
        if (fireflies.size() < 20) {
            fireflies.add(new Firefly());
        }
        fireflies.removeIf(f -> f.update(lockedTarget));
    }
    
    private LivingEntity getTarget() {
        if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity le) return le;
        
        // Manual scan if crosshair isn't on it (sometimes happens in certain states)
        Vec3d start = mc.player.getCameraPosVec(1.0f);
        Vec3d rot = mc.player.getRotationVec(1.0f);
        Vec3d end = start.add(rot.x * 6.0, rot.y * 6.0, rot.z * 6.0); // 6 block reach
        
        net.minecraft.util.math.Box box = mc.player.getBoundingBox().stretch(rot.multiply(6.0)).expand(1.0);
        for (net.minecraft.entity.Entity entity : mc.world.getEntitiesByClass(LivingEntity.class, box, e -> e != mc.player)) {
            net.minecraft.util.math.Box eb = entity.getBoundingBox().expand(entity.getTargetingMargin());
            if (eb.raycast(start, end).isPresent()) return (LivingEntity) entity;
        }
        return null;
    }

    private double[] getInterpPos(LivingEntity target, float delta) throws Exception {
        double[] result = new double[3];
        if (interpFieldPrefix != null) {
            String[] axes = {"X", "Y", "Z"};
            String[] getters = {"getX", "getY", "getZ"};
            for (int i = 0; i < 3; i++) {
                try {
                    Field f = findField(net.minecraft.entity.Entity.class, interpFieldPrefix + axes[i]);
                    f.setAccessible(true);
                    double prev = f.getDouble(target);
                    double curr = (double) target.getClass().getMethod(getters[i]).invoke(target);
                    result[i] = MathHelper.lerp(delta, prev, curr);
                } catch (Exception e) {
                    result[i] = (double) target.getClass().getMethod(getters[i]).invoke(target);
                }
            }
        } else {
            result[0] = target.getX();
            result[1] = target.getY();
            result[2] = target.getZ();
        }
        return result;
    }
    
    // Fallback getter for manual interpolate calls in onRender3D
    private double getField(net.minecraft.entity.Entity entity, String... names) {
        for (String name : names) {
             try {
                 java.lang.reflect.Field f = entity.getClass().getField(name);
                 return f.getDouble(entity);
             } catch (Exception e) {
                 // Try declared
                 try {
                     Field f = findField(entity.getClass(), name);
                     f.setAccessible(true);
                     return f.getDouble(entity);
                 } catch (Exception e2) {}
             }
        }
        return 0;
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try { return c.getDeclaredField(name); }
            catch (NoSuchFieldException e) { c = c.getSuperclass(); }
        }
        throw new NoSuchFieldException(name);
    }
    


    private class Firefly {
        double x, y, z;
        double angle;
        double speed;
        double radius;
        double heightOffset;
        
        int life;
        int maxLife;
        Color color; // Kept for per-firefly variance if needed, but currently unused as we use module color

        public Firefly() {
            this.angle = Math.random() * Math.PI * 2;
            this.speed = (0.05 + Math.random() * 0.05) * TargetFireflyFX.this.speed.getValue();
            this.heightOffset = (Math.random() - 0.5) * 1.5;
            this.radius = 0.5 + Math.random() * 1.0; 
            
            this.color = new Color(255, 255, 255); // Placeholder
            this.life = 0;
            this.maxLife = 20 + (int)(Math.random() * 100);
            updatePos(1.0); // init pos
        }

        public boolean update(net.minecraft.entity.LivingEntity base) {
            double width = base != null ? base.getWidth() : 0.5;
            // Closer orbit: generally width/2 + small random variance (radius) + oscillation
            double targetRadius = width * 0.6 + (this.radius * 0.3) + Math.sin(life * 0.1) * 0.1;
            
            this.angle += this.speed;
            this.heightOffset += Math.sin(this.angle) * 0.02;
            
            updatePos(targetRadius);
            
            this.life++;
            return this.life >= this.maxLife;
        }
        
        private void updatePos(double rad) {
            this.x = Math.cos(this.angle) * rad;
            this.z = Math.sin(this.angle) * rad;
            this.y = this.heightOffset;
        }
    }
    
    // Unused fields removed by cleanup
    private java.util.List<Firefly> fireflies = new java.util.ArrayList<>();


}
