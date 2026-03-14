package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.util.render.Render2DEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.item.ItemStack;

public class TargetHudModule extends Module {
    private float animatedHealth = 20.0f;
    private float animationScale = 0.0f;
    private LivingEntity targetEntity;
    private LivingEntity lastTarget;

    private int x = 100;
    private int y = 100;
    private int width = 103;
    private int height = 31;

    public TargetHudModule() {
        super("TargetHUD", "Rockstar style Target HUD.", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
    }

    public void setTarget(LivingEntity entity) {
        this.targetEntity = entity;
        if (entity != null) this.lastTarget = entity;
    }

    public void render(DrawContext context, int screenWidth, int screenHeight) {
        onRender(context, mc.getRenderTickCounter().getTickDelta(true));
    }

    public void onRender(DrawContext context, float tickDelta) {
        LivingEntity target = (targetEntity != null && !targetEntity.isRemoved() && targetEntity.getHealth() > 0) 
                             ? targetEntity : (mc.targetedEntity instanceof LivingEntity ? (LivingEntity) mc.targetedEntity : null);

        if (target != null) {
            lastTarget = target;
            animationScale = MathHelper.lerp(tickDelta * 0.15f, animationScale, 1.0f);
        } else {
            animationScale = MathHelper.lerp(tickDelta * 0.15f, animationScale, 0.0f);
        }

        if (animationScale < 0.01f || lastTarget == null) return;

        context.getMatrices().push();
        float centerX = x + width/2f;
        float centerY = y + height/2f;
        context.getMatrices().translate(centerX, centerY, 0);
        context.getMatrices().scale(animationScale, animationScale, 1f);
        context.getMatrices().translate(-centerX, -centerY, 0);

        // 1. BACKGROUND (Squircle style)
        Color bgColor = new Color(20, 20, 20, 200);
        Render2DEngine.drawRound(context.getMatrices(), x, y, width, height, 6, bgColor);
        
        // 2. HEAD PORTRAIT
        try {
            double sScale = mc.getWindow().getScaleFactor();
            int scissorX = (int)(x * sScale);
            int scissorY = (int)((mc.getWindow().getFramebufferHeight() - (y + height) * sScale));
            int scissorW = (int)(width * sScale);
            int scissorH = (int)(height * sScale);
            
            RenderSystem.enableScissor(scissorX, scissorY, scissorW, scissorH);
            
            float mouseX = (float)mc.mouse.getX() * ((float)mc.getWindow().getScaledWidth() / mc.getWindow().getWidth());
            float mouseY = (float)mc.mouse.getY() * ((float)mc.getWindow().getScaledHeight() / mc.getWindow().getHeight());
            
            float lookX = (x + 15) - mouseX;
            float lookY = (y + 15) - mouseY;

            InventoryScreen.drawEntity(context, x + 15, y + 6, x + 25, y + 25, 9, 0.0625f, lookX, lookY, lastTarget);
            
            RenderSystem.disableScissor();
        } catch (Exception ignored) {}

        // 3. NAME
        String targetName = lastTarget.getName().getString();
        if (targetName.length() > 10) targetName = targetName.substring(0, 8) + "...";
        float nameWidth = mc.textRenderer.getWidth(targetName);
        context.drawText(mc.textRenderer, targetName, x + 30, y + 5, new Color(255, 255, 255, 255).getRGB(), true);

        // 4. ARMOR
        int itemX = x + 30;
        int itemY = y + 13;
        List<ItemStack> items = new ArrayList<>();
        if (!lastTarget.getMainHandStack().isEmpty()) items.add(lastTarget.getMainHandStack());
        for (ItemStack s : lastTarget.getArmorItems()) {
            if (!s.isEmpty()) items.add(s);
        }
        Collections.reverse(items);
        
        float scale = 0.6f;
        context.getMatrices().push();
        context.getMatrices().scale(scale, scale, 1.0f);
        for (ItemStack stack : items) {
            context.drawItem(stack, (int)(itemX / scale), (int)(itemY / scale));
            itemX += 10;
            if (itemX > x + width - 10) break;
        }
        context.getMatrices().pop();

        // 5. HEALTH BAR
        float currentHealth = lastTarget.getHealth();
        float maxHealth = lastTarget.getMaxHealth();
        if (maxHealth <= 0 || maxHealth > 2048) maxHealth = 20.0f;
        if (currentHealth > maxHealth) currentHealth = maxHealth;
        
        float absorption = lastTarget.getAbsorptionAmount();
        float totalHealth = currentHealth + absorption;
        animatedHealth = MathHelper.lerp(0.15f, animatedHealth, totalHealth);
        
        float hpPercent = MathHelper.clamp(animatedHealth / maxHealth, 0.0f, 1.0f);
        float absPercent = MathHelper.clamp(absorption / 20.0f, 0.0f, 1.0f);
        
        float barX = x + 30;
        float barY = y + height - 6;
        float barWidth = 65;
        float barHeight = 2.5f;

        // Background line
        Render2DEngine.drawRound(context.getMatrices(), barX, barY, barWidth, barHeight, 0.7f, new Color(50, 50, 50, 200));
        
        // Health filled
        float filledWidth = barWidth * hpPercent;
        if (filledWidth > 1.0f) {
            Render2DEngine.drawRound(context.getMatrices(), barX, barY, filledWidth, barHeight, 0.7f, new Color(255, 255, 255, 255));
        }

        // Absorption filled
        float absWidth = barWidth * absPercent;
        if (absWidth > 1.0f) {
            Render2DEngine.drawRound(context.getMatrices(), barX + barWidth - absWidth, barY, absWidth, barHeight, 0.7f, new Color(255, 220, 81, 255));
        }

        // Health text right
        String hpText = String.format("%.1f", animatedHealth);
        context.drawText(mc.textRenderer, hpText, x + width - 7 - mc.textRenderer.getWidth(hpText), y + 5, new Color(255, 255, 255, 255).getRGB(), true);

        context.getMatrices().pop();
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
