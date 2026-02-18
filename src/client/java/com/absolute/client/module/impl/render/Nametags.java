package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
// import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Nametags extends Module {

    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    private final BooleanSetting items = new BooleanSetting("Items", false);
    private final NumberSetting scale = new NumberSetting("Scale", 1.0, 0.1, 5.0, 0.1);
    
    private final BooleanSetting showHealth = new BooleanSetting("Health", true);
    private final BooleanSetting showPing = new BooleanSetting("Ping", true);
    private final BooleanSetting showGamemode = new BooleanSetting("Gamemode", false);
    private final BooleanSetting showArmor = new BooleanSetting("Armor", true);
    private final BooleanSetting showTotems = new BooleanSetting("Totems", true); // Replaces "Hand Items" + "Pops" logic approximately

    public Nametags() {
        super("NameTags", "Better Nametags from ThunderHack", Category.RENDER, 0); // Capitalized NameTags to match TH style request
        addSetting(players);
        addSetting(mobs);
        addSetting(items);
        addSetting(scale);
        addSetting(showHealth);
        addSetting(showPing);
        addSetting(showGamemode);
        addSetting(showArmor);
        addSetting(showTotems);
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;

            if (entity instanceof PlayerEntity && !players.getValue()) continue;
            if (entity instanceof LivingEntity && !(entity instanceof PlayerEntity) && !mobs.getValue()) continue;
            if (entity instanceof ItemEntity && !items.getValue()) continue;

            double x = entity.getX() - cameraPos.x;
            double y = entity.getY() + entity.getHeight() + 0.5 - cameraPos.y;
            double z = entity.getZ() - cameraPos.z;

            float dist = (float) mc.player.distanceTo(entity);
            float currentScale = (float) Math.max(dist * 0.003f * scale.getValue(), 0.025f); 

            matrices.push();
            matrices.translate(x, y, z);
            matrices.multiply(mc.gameRenderer.getCamera().getRotation());
            matrices.scale(-currentScale, -currentScale, currentScale);

            // Disable depth for text to see through walls usually
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            
            String name = entity.getDisplayName().getString();
            String info = "";
            int color = 0xFFFFFFFF;
            
            if (entity instanceof PlayerEntity) {
                PlayerEntity player = (PlayerEntity) entity;
                
                // Color friends (placeholder logic)
                // if (FriendManager.isFriend(player.getName().getString())) color = 0xFF00FFFF;

                if (showPing.getValue()) {
                    int ping = 0;
                    if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getPlayerListEntry(player.getUuid()) != null) {
                        ping = mc.getNetworkHandler().getPlayerListEntry(player.getUuid()).getLatency();
                    }
                    info += " " + ping + "ms";
                }
                if (showGamemode.getValue()) {
                   if (player.isCreative()) info += " [C]";
                   else if (player.isSpectator()) info += " [S]";
                }
                if (showHealth.getValue()) {
                    float hp = player.getHealth() + player.getAbsorptionAmount();
                    String hpColor = "\u00a7a";
                    if (hp < 15) hpColor = "\u00a7e";
                    if (hp < 10) hpColor = "\u00a76";
                    if (hp < 5) hpColor = "\u00a7c";
                    info += " " + hpColor + (int)hp + "HP";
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
            mc.textRenderer.draw(fullText, -halfWidth, 0, color, false, matrix, immediate, TextRenderer.TextLayerType.SEE_THROUGH, bgColor, 15728880);
            mc.textRenderer.draw(fullText, -halfWidth, 0, color, false, matrix, immediate, TextRenderer.TextLayerType.NORMAL, 0, 15728880);

            if (entity instanceof PlayerEntity && showArmor.getValue()) {
                PlayerEntity player = (PlayerEntity) entity;
                List<ItemStack> stacks = new ArrayList<>();
                
                stacks.add(player.getMainHandStack());
                for (int i = 3; i >= 0; i--) {
                     stacks.add(player.getInventory().getArmorStack(i));
                }
                stacks.add(player.getOffHandStack());

                stacks.removeIf(ItemStack::isEmpty);
                
                if (!stacks.isEmpty()) {
                    float totalItemWidth = stacks.size() * 16; // Assuming 16px width
                    float startX = -totalItemWidth / 2f;
                    
                    matrices.push();
                    matrices.translate(0, -20, 0); 
                    
                    int xOffset = 0;
                    for (ItemStack stack : stacks) {
                        matrices.push();
                        matrices.translate(startX + xOffset, 0, 0);
                        matrices.scale(16, 16, 1); 
                        matrices.scale(0.5f, 0.5f, 0.5f); // Scale down items a bit?
                        // Armor rendering placeholder
                        // Doing actual ModelTransformationMode.FIXED might work:
                        try {
                           // mc.getItemRenderer().renderItem(stack, ModelTransformationMode.GUI, 15728880, 0, matrices, immediate, mc.world, 0);
                        } catch (Exception ignored) {}
                        
                        matrices.pop();

                        // Enchants
                       //  renderEnchants(stack, startX + xOffset, -10, matrices); // Would require helper
                        
                        xOffset += 16;
                    }
                    matrices.pop();
                }
            }

            GL11.glEnable(GL11.GL_DEPTH_TEST);
            matrices.pop();
        }
    }
}
