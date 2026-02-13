package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.awt.Color;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;

public class StorageESP extends Module {

    private final BooleanSetting chests = new BooleanSetting("Chests", true);
    private final BooleanSetting echests = new BooleanSetting("EnderChests", true);
    private final BooleanSetting shulkers = new BooleanSetting("ShulkerBoxes", true);
    private final BooleanSetting furnaces = new BooleanSetting("Furnaces", true);

    private final BooleanSetting tracer = new BooleanSetting("Tracer", false);

    private final ColorSetting chestColor = new ColorSetting("ChestColor", new Color(255, 160, 0, 255).getRGB());
    private final ColorSetting echestColor = new ColorSetting("EChestColor", new Color(150, 0, 255, 255).getRGB());
    private final ColorSetting shulkerColor = new ColorSetting("ShulkerColor", new Color(255, 0, 150, 255).getRGB());
    private final ColorSetting furnaceColor = new ColorSetting("FurnaceColor", new Color(100, 100, 100, 255).getRGB());

    private static boolean renderInit = false;
    private static boolean renderAvailable = false;

    public StorageESP() {
        super("StorageESP", "Highlights storage blocks through walls", Category.RENDER, 0);
        addSetting(chests);
        addSetting(echests);
        addSetting(shulkers);
        addSetting(furnaces);
        addSetting(tracer);
        addSetting(chestColor);
        addSetting(echestColor);
        addSetting(shulkerColor);
        addSetting(furnaceColor);
    }

    private static void initRender() {
        if (renderInit) return;
        renderInit = true;
        try {
            findClass("net.minecraft.client.render.VertexConsumerProvider", "net.minecraft.client.renderer.MultiBufferSource");
            findClass("net.minecraft.client.render.RenderLayer", "net.minecraft.client.renderer.RenderType");
            renderAvailable = true;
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
        if (mc.world == null || mc.cameraEntity == null) return;

        try {
            List<BlockEntity> blockEntities = new ArrayList<>();
            
            // Chunk Iteration logic to find block entities
            // Access mc.world.getChunkManager().chunks (ClientChunkMap.chunks)
            try {
                Object chunkManager = mc.world.getChunkManager();
                // ClientChunkManager field: chunks (ClientChunkMap)
                // We need to find the ClientChunkMap field or method.
                // Usually it's 'chunks' (ClientChunkMap)
                
                Object chunksMap = null;
                for (Field f : chunkManager.getClass().getDeclaredFields()) {
                    if (f.getType().getName().contains("ClientChunkMap") || f.getType().getSimpleName().equals("ClientChunkMap")) {
                         f.setAccessible(true);
                         chunksMap = f.get(chunkManager);
                         break;
                    }
                }
                
                if (chunksMap != null) {
                     // ClientChunkMap has 'chunks' which is AtomicReferenceArray
                     Field chunksField = null;
                     for (Field f : chunksMap.getClass().getDeclaredFields()) {
                         if (f.getType() == AtomicReferenceArray.class) {
                             f.setAccessible(true);
                             chunksField = f;
                             break;
                         }
                     }
                     
                     if (chunksField != null) {
                         AtomicReferenceArray<?> chunksArray = (AtomicReferenceArray<?>) chunksField.get(chunksMap);
                         for (int i = 0; i < chunksArray.length(); i++) {
                             Object chunk = chunksArray.get(i);
                             if (chunk != null) {
                                 // WorldChunk.getBlockEntities() -> Map<BlockPos, BlockEntity>
                                 Method getBeMethod = chunk.getClass().getMethod("getBlockEntities");
                                 java.util.Map<?, ?> beMap = (java.util.Map<?, ?>) getBeMethod.invoke(chunk);
                                 for (Object val : beMap.values()) {
                                     if (val instanceof BlockEntity) {
                                         blockEntities.add((BlockEntity) val);
                                     }
                                 }
                             }
                         }
                     }
                }
                
            } catch (Exception e) {
                 // Fallback: try standard methods if above fails
                 try {
                     // Try direct access if mappings match
                     // for (BlockEntity be : mc.world.blockEntities) {} // This failed compilation
                 } catch (Exception ignored) {}
            }

            if (blockEntities.isEmpty()) {
                // Last ditch effort: Try reflection on "blockEntities" field of World/ClientWorld again maybe?
                 try {
                    Field f = net.minecraft.client.world.ClientWorld.class.getDeclaredField("blockEntities");
                    f.setAccessible(true);
                    blockEntities.addAll((List<BlockEntity>) f.get(mc.world));
                } catch (Exception e) {
                    try {
                        Field f = net.minecraft.world.World.class.getDeclaredField("blockEntities");
                        f.setAccessible(true);
                        blockEntities.addAll((List<BlockEntity>) f.get(mc.world));
                    } catch (Exception ignored) {}
                }
            }
            
            if (blockEntities.isEmpty()) return;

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

            for (BlockEntity be : blockEntities) {
                Color color = null;
                if (be instanceof ChestBlockEntity && chests.getValue()) {
                    color = new Color(chestColor.getValue(), true);
                } else if (be instanceof EnderChestBlockEntity && echests.getValue()) {
                    color = new Color(echestColor.getValue(), true);
                } else if (be instanceof ShulkerBoxBlockEntity && shulkers.getValue()) {
                    color = new Color(shulkerColor.getValue(), true);
                } else if (be instanceof AbstractFurnaceBlockEntity && furnaces.getValue()) {
                    color = new Color(furnaceColor.getValue(), true);
                }

                if (color != null) {
                    BlockPos pos = be.getPos();
                    // Create box
                    double x = pos.getX() - camX;
                    double y = pos.getY() - camY;
                    double z = pos.getZ() - camZ;

                    Box box = new Box(x, y, z, x + 1, y + 1, z + 1);

                    int r = color.getRed();
                    int g = color.getGreen();
                    int b = color.getBlue();
                    int a = color.getAlpha();
                    
                    drawBox(consumer, vertexMethod, colorMethod, normalMethod, nextMethod, box, r, g, b, a);
                    
                    if (tracer.getValue()) {
                        drawTracer(matrices, consumer, vertexMethod, colorMethod, normalMethod, nextMethod, box, r, g, b, a);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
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
         
         // Camera forward vector
         Object gameRenderer = mc.gameRenderer;
         Object camera = gameRenderer.getClass().getMethod("getCamera").invoke(gameRenderer);
         // Get rotation (pitch/yaw)
         Method getPitchM = camera.getClass().getMethod("getPitch");
         Method getYawM = camera.getClass().getMethod("getYaw");
         float pitch = (float) getPitchM.invoke(camera);
         float yaw = (float) getYawM.invoke(camera);

         Vec3d vec = new Vec3d(0, 0, 1) // Start 1 block forward?
            .rotateX(-(float)Math.toRadians(pitch))
            .rotateY(-(float)Math.toRadians(yaw));
            
         // The vector is direction. Start point is camera (0,0,0 relative).
         // So we draw from vec (small offset) to box center.
         
         drawLine(consumer, v, c, n, next, (float)vec.x, (float)vec.y, (float)vec.z, centerX, centerY, centerZ, r, g, b, a);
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
}
