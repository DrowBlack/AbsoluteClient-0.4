package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class Nametags extends Module {

    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    private final BooleanSetting items = new BooleanSetting("Items", false);
    
    private final BooleanSetting showHealth = new BooleanSetting("Health", true);
    private final BooleanSetting showPing = new BooleanSetting("Ping", true);
    private final BooleanSetting showGamemode = new BooleanSetting("Gamemode", false);
    private final BooleanSetting showArmor = new BooleanSetting("Armor", true);
    private final BooleanSetting showHandItems = new BooleanSetting("Hand Items", true);

    public Nametags() {
        super("Nametags", "Better Nametags", Category.RENDER, 0);
        addSetting(players);
        addSetting(mobs);
        addSetting(items);
        addSetting(showHealth);
        addSetting(showPing);
        addSetting(showGamemode);
        addSetting(showArmor);
        addSetting(showHandItems);
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;

// Use simpler getter or check usage
// Replacing isEnabled() with getValue()
            if (entity instanceof PlayerEntity && !players.getValue()) continue;
            if (entity instanceof LivingEntity && !(entity instanceof PlayerEntity) && !mobs.getValue()) continue;
            if (entity instanceof ItemEntity && !items.getValue()) continue;

            double x = entity.getX() - cameraPos.x;
            double y = entity.getY() + entity.getHeight() + 0.5 - cameraPos.y;
            double z = entity.getZ() - cameraPos.z;

            float dist = (float) mc.player.distanceTo(entity);
            float scale = Math.max(dist * 0.003f, 0.025f); 

            matrices.push();
            matrices.translate(x, y, z);
            matrices.multiply(mc.gameRenderer.getCamera().getRotation());
            matrices.scale(-scale, -scale, scale);

            GL11.glDisable(GL11.GL_DEPTH_TEST);
            
            String name = entity.getDisplayName().getString();
            String info = "";
            
            if (entity instanceof PlayerEntity) {
                PlayerEntity player = (PlayerEntity) entity;
                if (showPing.getValue()) {
                    int ping = 0;
                    if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getPlayerListEntry(player.getUuid()) != null) {
                        ping = mc.getNetworkHandler().getPlayerListEntry(player.getUuid()).getLatency();
                    }
                    info += " " + ping + "ms";
                }
                if (showHealth.getValue()) {
                    info += " " + (int)(player.getHealth() + player.getAbsorptionAmount()) + "HP";
                }
                if (showGamemode.getValue()) {
                   if (player.isCreative()) info += " [C]";
                   else if (player.isSpectator()) info += " [S]";
                   else info += " [S]";
                }
            } else if (entity instanceof LivingEntity) {
                 if (showHealth.getValue()) {
                    info += " " + (int)((LivingEntity)entity).getHealth() + "HP";
                }
            } else if (entity instanceof ItemEntity) {
                name = ((ItemEntity)entity).getStack().getName().getString();
                if (((ItemEntity)entity).getStack().getCount() > 1) {
                    name += " x" + ((ItemEntity)entity).getStack().getCount();
                }
            }

            String fullText = name + info;
            float width = mc.textRenderer.getWidth(fullText);
            float halfWidth = width / 2f;

            int bgColor = new Color(0, 0, 0, 120).getRGB();
            
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            mc.textRenderer.draw(fullText, -halfWidth, 0, -1, false, matrix, immediate, TextRenderer.TextLayerType.SEE_THROUGH, bgColor, 15728880);
            mc.textRenderer.draw(fullText, -halfWidth, 0, -1, false, matrix, immediate, TextRenderer.TextLayerType.NORMAL, 0, 15728880);

            if (entity instanceof PlayerEntity) {
                PlayerEntity player = (PlayerEntity) entity;
                List<ItemStack> stacks = new ArrayList<>();
                
                if (showHandItems.getValue()) {
                    stacks.add(player.getMainHandStack());
                    stacks.add(player.getOffHandStack());
                }
                if (showArmor.getValue()) {
                    for (int i = 0; i < 4; i++) {
                         stacks.add(player.getInventory().getStack(36 + i));
                    }
                }

                // Filter empty
                stacks.removeIf(ItemStack::isEmpty);
                
                if (!stacks.isEmpty()) {
                    float totalItemWidth = stacks.size() * 16;
                    float startX = -totalItemWidth / 2f;
                    
                    matrices.push();
                    matrices.translate(0, -20, 0); // Move above text
                    
                    for (int i = 0; i < stacks.size(); i++) {
                        ItemStack stack = stacks.get(i);
                        matrices.push();
                        matrices.translate(startX + (i * 16), 0, 0);
                        matrices.scale(16, 16, 1); // Scale up to size
                        // Item Rendering in 3D world is ... complex.
                        // Standard item renderer expects gui/model context.
                        // Using FIXED transformation for 3D model look
                        // Item Rendering in 3D world is ... complex.
                        // Standard item renderer expects gui/model context.
                        // Using FIXED transformation for 3D model look
                        // Item rendering disabled due to mapping issues with ItemDisplayContext/ModelTransformationMode
                         // mc.getItemRenderer().renderItem(stack, ..., 15728880, 0, matrices, immediate, mc.world, 0);
                        matrices.pop();
                    }
                    matrices.pop();
                }
            }

            // Flush immediate if not done automatically, but onRender3D usually flushes at end of all modules? 
            // Better to let game handle it or flush if immediate.
            // Nametags often have transparency issues if not flushed per entity or sorted.
            // But immediate.draw() is heavy.
            
            // RenderSystem.enableDepthTest();
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            matrices.pop();
        }
    }
}
