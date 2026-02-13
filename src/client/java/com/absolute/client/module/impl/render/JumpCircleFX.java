package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.util.math.MatrixStack;


import java.awt.Color;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JumpCircleFX extends Module {

    private final ColorSetting color = new ColorSetting("Color", new Color(255, 255, 255, 255).getRGB());
    private final NumberSetting maxRadius = new NumberSetting("MaxRadius", 2.5, 1.0, 5.0, 0.1);
    private final NumberSetting speed = new NumberSetting("Speed", 0.05, 0.01, 0.2, 0.01);
    private final NumberSetting thickness = new NumberSetting("Thickness", 2.0, 0.5, 10.0, 0.5);

    private final List<Circle> circles = new ArrayList<>();
    private boolean wasOnGround = false;

    // Reflection cache
    private static boolean renderInit = false;
    private static boolean renderAvailable = false;
    private static Method setShaderLineWidthMethod;
    
    public JumpCircleFX() {
        super("JumpCircleFX", "Spawns expanding circles when you jump", Category.RENDER, 0);
        addSetting(color);
        addSetting(maxRadius);
        addSetting(speed);
        addSetting(thickness);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        
        boolean onGround = mc.player.isOnGround();
        // Detect jump: was on ground, now not on ground, and vertical velocity is positive
        if (wasOnGround && !onGround && mc.player.getVelocity().y > 0) {
            circles.add(new Circle(mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }
        wasOnGround = onGround;
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (!renderAvailable) {
            if (!renderInit) initRender();
            if (!renderAvailable) return;
        }

        if (circles.isEmpty()) return;

        try {
            // Update circles
            Iterator<Circle> it = circles.iterator();
            while (it.hasNext()) {
                Circle c = it.next();
                c.update(speed.getValue());
                if (c.alpha <= 0 || c.radius >= maxRadius.getValue()) {
                    it.remove();
                }
            }

            if (circles.isEmpty()) return;
            
            // Set line width via reflection
            if (setShaderLineWidthMethod != null) {
                setShaderLineWidthMethod.invoke(null, thickness.getValue().floatValue());
            }

            // Camera calculations
            Object gameRenderer = mc.gameRenderer;
            Object camera = gameRenderer.getClass().getMethod("getCamera").invoke(gameRenderer);
            Object camPos = camera.getClass().getMethod("getPos").invoke(camera);
            double camX = (double) camPos.getClass().getMethod("getX").invoke(camPos);
            double camY = (double) camPos.getClass().getMethod("getY").invoke(camPos);
            double camZ = (double) camPos.getClass().getMethod("getZ").invoke(camPos);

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
            if (vertexConsumers == null) return;

            // Get RenderLayer - Try getLines first as it is reliable GL_LINES
            // We will draw lines manually A->B, B->C
            Class<?> rlClass = findClass("net.minecraft.client.render.RenderLayer", "net.minecraft.client.renderer.RenderType");
            Object renderLayer = rlClass.getMethod("getLines").invoke(null);
            
            Method getBufferMethod = vertexConsumers.getClass().getMethod("getBuffer", rlClass);
            Object consumer = getBufferMethod.invoke(vertexConsumers, renderLayer);

             // Reflection methods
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

            int colInt = color.getRGB();
            int r = (colInt >> 16) & 0xFF;
            int g = (colInt >> 8) & 0xFF;
            int b = colInt & 0xFF;

            for (Circle c : circles) {
                int a = (int) (c.alpha * 255.0);
                if (a <= 0) continue;

                double cx = c.x - camX;
                double cy = c.y - camY;
                double cz = c.z - camZ;
                double rad = c.radius;

                // Draw ring
                // Use many segments for smoothness
                int segments = 40;
                double step = Math.PI * 2 / segments;
                
                double prevX = Math.cos(0) * rad;
                double prevZ = Math.sin(0) * rad;

                for (int i = 1; i <= segments; i++) {
                    double angle = i * step;
                    double currX = Math.cos(angle) * rad;
                    double currZ = Math.sin(angle) * rad;

                    // Draw line from prev to curr
                    drawLine(consumer, vertexMethod, colorMethod, normalMethod, nextMethod,
                        cx + prevX, cy, cz + prevZ,
                        cx + currX, cy, cz + currZ,
                        r, g, b, a
                    );

                    prevX = currX;
                    prevZ = currZ;
                }
            }

            // Flush (OPTIONAL, sometimes needed if not immediate)
            // In 1.21 buffers usually flush at end of frame or manually
            // We can leave it to MC's main loop if we used the main buffer provider
            
            // Reset line width (optional, usually good practice)
            if (setShaderLineWidthMethod != null) {
                setShaderLineWidthMethod.invoke(null, 1.0f);
            }

        } catch (Exception e) {
            e.printStackTrace();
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
            // Check essential classes
            findClass("net.minecraft.client.render.VertexConsumerProvider", "net.minecraft.client.renderer.MultiBufferSource");
            findClass("net.minecraft.client.render.RenderLayer", "net.minecraft.client.renderer.RenderType");
            
            // RenderSystem for line width
            try {
                Class<?> rsClass = findClass("com.mojang.blaze3d.systems.RenderSystem");
                try {
                    setShaderLineWidthMethod = rsClass.getMethod("setShaderLineWidth", float.class);
                } catch (NoSuchMethodException e) {
                    setShaderLineWidthMethod = rsClass.getMethod("lineWidth", float.class);
                }
            } catch (Exception e) {
                System.out.println("JumpCircleFX: RenderSystem not found or lineWidth method missing");
            }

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

    private static class Circle {
        double x, y, z;
        double radius;
        double alpha;

        public Circle(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.radius = 0;
            this.alpha = 1.0;
        }

        public void update(double speed) {
            this.radius += speed;
            this.alpha -= speed / 2.0; // Fade slower than radius growth
            if (this.alpha < 0) this.alpha = 0;
        }
    }
}
