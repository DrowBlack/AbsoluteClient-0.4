package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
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

    private static Object quadsMode;
    private static Object posColorFormat;
    private static Method beginMethod;
    private static Method drawMethod;
    private static Method glEnableBlend;
    private static Method glDisableBlend;
    private static Method glBlendFunc;
    private static Method glEnableDepthTest;
    private static Method glDisableDepthTest;
    private static Method setShaderMethod;
    private static Object shaderSupplier;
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
            Class<?> vfClass = findClass("net.minecraft.client.render.VertexFormat", "com.mojang.blaze3d.vertex.VertexFormat");
            
            Class<?> modeClass;
            try {
                modeClass = Class.forName(vfClass.getName() + "$DrawMode");
            } catch (ClassNotFoundException e) {
                try {
                    modeClass = Class.forName(vfClass.getName() + "$Mode");
                } catch (ClassNotFoundException e2) {
                     modeClass = findClass("net.minecraft.client.render.VertexFormat$DrawMode", "com.mojang.blaze3d.vertex.VertexFormat$DrawMode");
                }
            }

            for (Object e : modeClass.getEnumConstants()) {
                if (e.toString().equals("QUADS")) { quadsMode = e; break; }
            }
            
            Class<?> vfsClass = findClass("net.minecraft.client.render.VertexFormats", "com.mojang.blaze3d.vertex.VertexFormats");
            posColorFormat = vfsClass.getField("POSITION_COLOR").get(null);
            
            Class<?> tessClass = findClass("net.minecraft.client.render.Tessellator", "com.mojang.blaze3d.vertex.Tessellator");
            beginMethod = tessClass.getMethod("begin", modeClass, vfClass);
            
            // DEBUG: Print all Tessellator methods to find the draw one
            System.out.println("___ TESSELATOR METHODS ___");
            for (Method m : tessClass.getMethods()) System.out.println(m.getName());
            System.out.println("__________________________");

            Class<?> bbClass = findClass("net.minecraft.client.render.BufferBuilder", "com.mojang.blaze3d.vertex.BufferBuilder");
            Method endMethod = bbClass.getMethod("end");
            
            // Try to find a draw method on Tessellator first (classic way)
            try {
                drawMethod = tessClass.getMethod("draw");
                // If found, we invocation target is the tessellator instance
            } catch (NoSuchMethodException e) {
                 // Try BufferRenderer / BufferUploader logic...
                 System.out.println("Tessellator.draw() not found. Searching renderers...");
                 Class<?> rendererClass;
                 try {
                     rendererClass = findClass("net.minecraft.client.render.BufferRenderer", "com.mojang.blaze3d.vertex.BufferRenderer");
                     try {
                         drawMethod = rendererClass.getMethod("drawWithGlobalProgram", endMethod.getReturnType());
                     } catch (NoSuchMethodException nsm) {
                         drawMethod = rendererClass.getMethod("draw", endMethod.getReturnType());
                     }
                 } catch (ClassNotFoundException cnf) {
                     try {
                        rendererClass = findClass("net.minecraft.client.render.BufferUploader", "com.mojang.blaze3d.vertex.BufferUploader");
                        // Print methods of BufferUploader if found
                        System.out.println("___ BUFFERUPLOADER METHODS ___");
                        for (Method m : rendererClass.getMethods()) System.out.println(m.getName());
                        
                        try {
                            drawMethod = rendererClass.getMethod("drawWithShader", endMethod.getReturnType());
                        } catch (NoSuchMethodException nsm2) {
                            try {
                                drawMethod = rendererClass.getMethod("draw", endMethod.getReturnType());
                            } catch (NoSuchMethodException nsm3) {
                                // Maybe it's called something else?
                                for (Method m : rendererClass.getMethods()) {
                                    if (m.getParameterCount() == 1 && m.getParameterTypes()[0].isAssignableFrom(endMethod.getReturnType())) {
                                        drawMethod = m;
                                        break;
                                    }
                                }
                                if (drawMethod == null) throw new NoSuchMethodException("No draw method in BufferUploader");
                            }
                        }
                     } catch (ClassNotFoundException | NoSuchMethodException e2) {
                          // Check BuiltBuffer methods
                          System.out.println("Checking BuiltBuffer methods...");
                          Class<?> builtBufClass = endMethod.getReturnType();
                          for (Method m : builtBufClass.getMethods()) System.out.println(m.getName());
                          
                          try {
                              drawMethod = builtBufClass.getMethod("draw");
                          } catch (NoSuchMethodException e3) {
                              throw new ClassNotFoundException("No draw method found anywhere!");
                          }
                     }
                 }
            }

            Class<?> glsm = findClass("com.mojang.blaze3d.platform.GlStateManager", "com.mojang.blaze3d.systems.RenderSystem");
            try { glEnableBlend = glsm.getMethod("_enableBlend"); } catch (Exception e) { glEnableBlend = glsm.getMethod("enableBlend"); }
            try { glDisableBlend = glsm.getMethod("_disableBlend"); } catch (Exception e) { glDisableBlend = glsm.getMethod("disableBlend"); }
            try { glBlendFunc = glsm.getMethod("_blendFunc", int.class, int.class); } catch (Exception e) { glBlendFunc = glsm.getMethod("blendFunc", int.class, int.class); }
            try { glEnableDepthTest = glsm.getMethod("_enableDepthTest"); } catch (Exception e) { glEnableDepthTest = glsm.getMethod("enableDepthTest"); }
            try { glDisableDepthTest = glsm.getMethod("_disableDepthTest"); } catch (Exception e) { glDisableDepthTest = glsm.getMethod("disableDepthTest"); }

            try {
                setShaderMethod = RenderSystem.class.getMethod("setShader", java.util.function.Supplier.class);
            } catch (NoSuchMethodException nsm) {
                setShaderMethod = null;
            }

            try {
                GameRenderer.class.getMethod("getPositionColorProgram");
                shaderSupplier = (java.util.function.Supplier<Object>) () -> {
                    try { return GameRenderer.class.getMethod("getPositionColorProgram").invoke(null); }
                    catch (Exception e1) { return null; }
                };
            } catch (NoSuchMethodException nsm) {
                try {
                    GameRenderer.class.getMethod("getPositionColorShader");
                    shaderSupplier = (java.util.function.Supplier<Object>) () -> {
                        try { return GameRenderer.class.getMethod("getPositionColorShader").invoke(null); }
                        catch (Exception e1) { return null; }
                    };
                } catch (NoSuchMethodException nsm2) {
                    shaderSupplier = null;
                }
            }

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

            Class<?> rtcClass = findClass("net.minecraft.client.render.RenderTickCounter");
            try {
                tickDeltaMethod = rtcClass.getMethod("getTickDelta", boolean.class);
                tickDeltaHasArg = true;
            } catch (NoSuchMethodException nsm) {
                try {
                    tickDeltaMethod = rtcClass.getMethod("getTickFraction", boolean.class);
                    tickDeltaHasArg = true;
                } catch (NoSuchMethodException nsm2) {
                    try {
                        tickDeltaMethod = rtcClass.getMethod("getTickDelta");
                        tickDeltaHasArg = false;
                    } catch (NoSuchMethodException nsm3) {
                        try {
                            tickDeltaMethod = rtcClass.getMethod("getTickProgress");
                            tickDeltaHasArg = false;
                        } catch (Exception e1) {
                            tickDeltaMethod = null;
                        }
                    }
                }
            }

            renderAvailable = true;
            System.out.println("[FireflyFX] Render initialized successfully.");
        } catch (Exception e) {
            System.err.println("[FireflyFX] Failed to initialize: " + e.getMessage());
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
        if (mc.player == null || mc.world == null) return;
        
        LivingEntity target = getTarget();
        if (target == null) return;

        initRender();
        if (!renderAvailable) return;

        try {
            // System.out.println("[FireflyFX] Rendering on " + target.getName().getString());
            float tickDelta = getTickDelta();
            double[] interp = getInterpPos(target, tickDelta);

            Vec3d cam = mc.gameRenderer.getCamera().getPos();
            // Coordinates relative to camera for rendering
            double entityX = interp[0] - cam.x;
            double entityY = interp[1] - cam.y + target.getHeight() * 0.5;
            double entityZ = interp[2] - cam.z;

            glEnableBlend.invoke(null);
            glBlendFunc.invoke(null, 770, 771);
            glDisableDepthTest.invoke(null);

            if (setShaderMethod != null && shaderSupplier != null) {
                setShaderMethod.invoke(null, shaderSupplier);
            }

            Tessellator tessellator = Tessellator.getInstance();
            Object buffer = beginMethod.invoke(tessellator, quadsMode, posColorFormat);
            Matrix4f matrix = matrices.peek().getPositionMatrix();

            int colorInt = color.getRGB();
            float r = ((colorInt >> 16) & 0xFF) / 255f;
            float g = ((colorInt >> 8) & 0xFF) / 255f;
            float b = (colorInt & 0xFF) / 255f;

            double speedVal = speed.getValue();
            double sizeVal = size.getValue() * 1.5; // Slightly larger for visibility
            long time = System.currentTimeMillis();

            Method vertexMethod;
            try {
                vertexMethod = buffer.getClass().getMethod("vertex", Matrix4f.class, float.class, float.class, float.class);
            } catch (NoSuchMethodException nsm) {
                vertexMethod = buffer.getClass().getMethod("vertex", float.class, float.class, float.class);
            }
            Method colorMethod = buffer.getClass().getMethod("color", float.class, float.class, float.class, float.class);

            for (int i = 0; i < 8; i++) { // More fireflies
                double phase = (Math.PI * 2.0 / 8.0) * i;
                double t = time * 0.001 * speedVal;
                double radius = 1.2 + Math.sin(t + i) * 0.3;
                double hOsc = Math.sin(t * 1.5 + phase) * 0.6;
                double ox = Math.sin(t + phase) * radius;
                double oz = Math.cos(t + phase) * radius;
                float fx = (float) (entityX + ox);
                float fy = (float) (entityY + hOsc);
                float fz = (float) (entityZ + oz);
                drawQuad(buffer, vertexMethod, colorMethod, matrix, fx, fy, fz, (float) sizeVal, r, g, b, 0.8f);
            }

            Method endMethod = buffer.getClass().getMethod("end");
            Object built = endMethod.invoke(buffer);
            if (built != null) {
                if (drawMethod.getDeclaringClass().equals(tessellator.getClass())) {
                     // Using Tessellator directly
                     drawMethod.invoke(tessellator);
                } else if (java.lang.reflect.Modifier.isStatic(drawMethod.getModifiers())) {
                    drawMethod.invoke(null, built);
                } else {
                    // If it's an instance method, we assume it's on the BuiltBuffer instance itself
                    drawMethod.invoke(built);
                }
            }

            glEnableDepthTest.invoke(null);
            glDisableBlend.invoke(null);
        } catch (Exception e) {
            e.printStackTrace();
        }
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

    private float getTickDelta() throws Exception {
        Object counter = mc.getRenderTickCounter();
        if (tickDeltaMethod == null) return 1.0f;
        if (tickDeltaHasArg) return (float) tickDeltaMethod.invoke(counter, true);
        return (float) tickDeltaMethod.invoke(counter);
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

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try { return c.getDeclaredField(name); }
            catch (NoSuchFieldException e) { c = c.getSuperclass(); }
        }
        throw new NoSuchFieldException(name);
    }

    private void drawQuad(Object buf, Method vtx, Method clr, Matrix4f mat,
                           float x, float y, float z, float s,
                           float r, float g, float b, float a) throws Exception {
        float h = s * 0.5f;
        // Draw 6 faces of a cube
        v(buf, vtx, clr, mat, x-h,y+h,z-h, r,g,b,a); v(buf, vtx, clr, mat, x-h,y+h,z+h, r,g,b,a);
        v(buf, vtx, clr, mat, x+h,y+h,z+h, r,g,b,a); v(buf, vtx, clr, mat, x+h,y+h,z-h, r,g,b,a);
        
        v(buf, vtx, clr, mat, x-h,y-h,z-h, r,g,b,a); v(buf, vtx, clr, mat, x+h,y-h,z-h, r,g,b,a);
        v(buf, vtx, clr, mat, x+h,y-h,z+h, r,g,b,a); v(buf, vtx, clr, mat, x-h,y-h,z+h, r,g,b,a);
        
        v(buf, vtx, clr, mat, x-h,y-h,z-h, r,g,b,a); v(buf, vtx, clr, mat, x-h,y+h,z-h, r,g,b,a);
        v(buf, vtx, clr, mat, x+h,y+h,z-h, r,g,b,a); v(buf, vtx, clr, mat, x+h,y-h,z-h, r,g,b,a);
        
        v(buf, vtx, clr, mat, x-h,y-h,z+h, r,g,b,a); v(buf, vtx, clr, mat, x+h,y-h,z+h, r,g,b,a);
        v(buf, vtx, clr, mat, x+h,y+h,z+h, r,g,b,a); v(buf, vtx, clr, mat, x-h,y+h,z+h, r,g,b,a);
        
        v(buf, vtx, clr, mat, x-h,y-h,z-h, r,g,b,a); v(buf, vtx, clr, mat, x-h,y-h,z+h, r,g,b,a);
        v(buf, vtx, clr, mat, x-h,y+h,z+h, r,g,b,a); v(buf, vtx, clr, mat, x-h,y+h,z-h, r,g,b,a);
        
        v(buf, vtx, clr, mat, x+h,y-h,z-h, r,g,b,a); v(buf, vtx, clr, mat, x+h,y+h,z-h, r,g,b,a);
        v(buf, vtx, clr, mat, x+h,y+h,z+h, r,g,b,a); v(buf, vtx, clr, mat, x+h,y-h,z+h, r,g,b,a);
    }

    private void v(Object buf, Method vtx, Method clr, Matrix4f mat,
                    float x, float y, float z, float r, float g, float b, float a) throws Exception {
        if (vtx.getParameterCount() == 4)
            vtx.invoke(buf, mat, x, y, z);
        else
            vtx.invoke(buf, x, y, z);
        clr.invoke(buf, r, g, b, a);
    }
}
