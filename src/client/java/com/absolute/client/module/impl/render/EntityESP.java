package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

import java.awt.Color;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class EntityESP extends Module {

    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", true);
    private final BooleanSetting animals = new BooleanSetting("Animals", true);
    private final BooleanSetting items = new BooleanSetting("Items", true);
    private final BooleanSetting tracers = new BooleanSetting("Tracers", false);
    private final ColorSetting color = new ColorSetting("Color", new Color(255, 255, 255, 255).getRGB());

    // Reflection cache
    private static String interpFieldPrefix;
    private static Method tickDeltaMethod;
    private static boolean tickDeltaHasArg;
    private static boolean renderInit = false;
    private static boolean renderAvailable = false;

    public EntityESP() {
        super("EntityESP", "Highlights entities through walls", Category.RENDER, 0);
        addSetting(players);
        addSetting(mobs);
        addSetting(animals);
        addSetting(items);
        addSetting(tracers);
        addSetting(color);
    }

    private static void initRender() {
        if (renderInit) return;
        renderInit = true;
        try {
            // Probe for Entity interpolation fields
            try {
                Entity.class.getField("lastRenderX");
                interpFieldPrefix = "lastRender";
            } catch (NoSuchFieldException nsfe) {
                try {
                    Entity.class.getField("prevX");
                    interpFieldPrefix = "prev";
                } catch (NoSuchFieldException nsfe2) {
                    interpFieldPrefix = null;
                }
            }

            // Probe for RenderTickCounter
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

            // Verify modern rendering classes exist
            findClass("net.minecraft.client.render.VertexConsumerProvider", "net.minecraft.client.renderer.MultiBufferSource");
            findClass("net.minecraft.client.render.RenderLayer", "net.minecraft.client.renderer.RenderType");
            
            renderAvailable = true;
            System.out.println("[EntityESP] Reflection init successful. Mode: " + (interpFieldPrefix != null ? "Interpolated" : "Static"));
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

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (!renderAvailable) {
            if (!renderInit) initRender();
            if (!renderAvailable) return;
        }
        if (mc.world == null || mc.player == null) return;

        try {
            // Calculate tick delta
            float tickDelta = 1.0f;
            if (tickDeltaMethod != null) {
                Object rtc = mc.getRenderTickCounter();
                if (tickDeltaHasArg) tickDelta = (float) tickDeltaMethod.invoke(rtc, true);
                else tickDelta = (float) tickDeltaMethod.invoke(rtc);
            }

            // Camera bounds
            Object gameRenderer = mc.gameRenderer;
            Object camera = gameRenderer.getClass().getMethod("getCamera").invoke(gameRenderer);
            Object camPos = camera.getClass().getMethod("getPos").invoke(camera);
            double camX = (double) camPos.getClass().getMethod("getX").invoke(camPos);
            double camY = (double) camPos.getClass().getMethod("getY").invoke(camPos);
            double camZ = (double) camPos.getClass().getMethod("getZ").invoke(camPos);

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

            // Reflection methods for VertexConsumer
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

            Color c = new Color(color.getValue(), true);
            int r = c.getRed();
            int g = c.getGreen();
            int b = c.getBlue();
            int a = c.getAlpha();

            for (Entity entity : mc.world.getEntities()) {
                if (entity == mc.player) continue;

                boolean shouldRender = false;
                if (entity instanceof PlayerEntity && players.getValue()) shouldRender = true;
                else if (entity instanceof MobEntity && mobs.getValue()) shouldRender = true;
                else if (entity instanceof AnimalEntity && animals.getValue()) shouldRender = true;
                else if (entity instanceof ItemEntity && items.getValue()) shouldRender = true;

                if (shouldRender) {
                    double[] interp = getInterpPos(entity, tickDelta);
                    double x = interp[0] - camX;
                    double y = interp[1] - camY;
                    double z = interp[2] - camZ;
                    
                    Box box = entity.getBoundingBox().offset(-entity.getX(), -entity.getY(), -entity.getZ()).offset(x, y, z);
                    
                    drawBox(consumer, vertexMethod, colorMethod, normalMethod, nextMethod, box, r, g, b, a);
                    
                    if (tracers.getValue()) {
                        drawTracer(matrices, consumer, vertexMethod, colorMethod, normalMethod, nextMethod, box, r, g, b, a);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private double[] getInterpPos(Entity entity, float delta) {
        double[] result = new double[3];
        if (interpFieldPrefix != null) {
            String[] axes = {"X", "Y", "Z"};
            String[] getters = {"getX", "getY", "getZ"};
            for (int i = 0; i < 3; i++) {
                try {
                    Field f = findField(Entity.class, interpFieldPrefix + axes[i]);
                    f.setAccessible(true);
                    double prev = f.getDouble(entity);
                    double curr = (double) entity.getClass().getMethod(getters[i]).invoke(entity);
                    result[i] = MathHelper.lerp(delta, prev, curr);
                } catch (Exception e) {
                    try { result[i] = (double) entity.getClass().getMethod(getters[i]).invoke(entity); } catch (Exception ignored) {}
                }
            }
        } else {
             result[0] = entity.getX();
             result[1] = entity.getY();
             result[2] = entity.getZ();
        }
        return result;
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try { return c.getDeclaredField(name); }
            catch (NoSuchFieldException e) { c = c.getSuperclass(); }
        }
        throw new NoSuchFieldException(name);
    }

    private void drawBox(Object consumer, Method v, Method c, Method n, Method next, Box box, int r, int g, int b, int a) throws Exception {
        float x1 = (float)box.minX;
        float y1 = (float)box.minY;
        float z1 = (float)box.minZ;
        float x2 = (float)box.maxX;
        float y2 = (float)box.maxY;
        float z2 = (float)box.maxZ;

        // Bottom
        drawLine(consumer, v, c, n, next, x1, y1, z1, x2, y1, z1, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y1, z1, x2, y1, z2, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y1, z2, x1, y1, z2, r, g, b, a);
        drawLine(consumer, v, c, n, next, x1, y1, z2, x1, y1, z1, r, g, b, a);

        // Top
        drawLine(consumer, v, c, n, next, x1, y2, z1, x2, y2, z1, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y2, z1, x2, y2, z2, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y2, z2, x1, y2, z2, r, g, b, a);
        drawLine(consumer, v, c, n, next, x1, y2, z2, x1, y2, z1, r, g, b, a);

        // Verticals
        drawLine(consumer, v, c, n, next, x1, y1, z1, x1, y2, z1, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y1, z1, x2, y2, z1, r, g, b, a);
        drawLine(consumer, v, c, n, next, x2, y1, z2, x2, y2, z2, r, g, b, a);
        drawLine(consumer, v, c, n, next, x1, y1, z2, x1, y2, z2, r, g, b, a);
    }
    
    private void drawTracer(MatrixStack matrices, Object consumer, Method v, Method c, Method n, Method next, Box box, int r, int g, int b, int a) throws Exception {
         float centerX = (float)(box.minX + (box.maxX - box.minX) / 2.0);
         float centerY = (float)(box.minY + (box.maxY - box.minY) / 2.0);
         float centerZ = (float)(box.minZ + (box.maxZ - box.minZ) / 2.0);

         Vec3d vec = new Vec3d(0, 0, 1)
            .rotateX(-(float)Math.toRadians(mc.player.getPitch()))
            .rotateY(-(float)Math.toRadians(mc.player.getYaw()));
            
         drawLine(consumer, v, c, n, next, (float)vec.x, (float)vec.y, (float)vec.z, centerX, centerY, centerZ, r, g, b, a);
    }

    private void drawLine(Object consumer, Method v, Method c, Method n, Method next, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b, int a) throws Exception {
        Object chain;
        // Check for float/double vertex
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
}
