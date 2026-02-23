package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.util.render.Render2DEngine;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;

public class TargetHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB()); 
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting healthBarColor1 = new ColorSetting("Health Bar Start", new Color(0, 255, 255, 200).getRGB());
    private final ColorSetting healthBarColor2 = new ColorSetting("Health Bar End", new Color(139, 127, 255, 200).getRGB());
    private final ColorSetting healthBarBg = new ColorSetting("Health Bar Background", new Color(0, 0, 0, 100).getRGB());
    
    private float animatedHealth = 20.0f;
    private float animationScale = 0.0f;
    private LivingEntity targetEntity;
    private LivingEntity lastTarget;

    public TargetHudModule() {
        super("TargetHUD", "ThunderHack style dark capsule HUD.", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(healthBarColor1);
        addSetting(healthBarColor2);
        addSetting(healthBarBg);
    }

    public void setTarget(LivingEntity entity) {
        this.targetEntity = entity;
        if (entity != null) this.lastTarget = entity;
    }

    public void render(DrawContext context, int width, int height) {
        onRender(context, mc.getRenderTickCounter().getTickDelta(true));
    }

    public void onRender(DrawContext context, float tickDelta) {
        // Auto target selection
        LivingEntity target = (targetEntity != null && !targetEntity.isRemoved() && targetEntity.getHealth() > 0) 
                             ? targetEntity : (mc.targetedEntity instanceof LivingEntity ? (LivingEntity) mc.targetedEntity : null);

        // Animation Logic
        if (target != null) {
            lastTarget = target;
            animationScale = MathHelper.lerp(tickDelta * 0.15f, animationScale, 1.0f);
        } else {
            animationScale = MathHelper.lerp(tickDelta * 0.15f, animationScale, 0.0f);
        }

        if (animationScale < 0.01f || lastTarget == null) return;

        // Position & Size
        float w = 135, h = 42; 
        float x = (mc.getWindow().getScaledWidth() / 2f) + 30;
        float y = (mc.getWindow().getScaledHeight() / 2f) + 50;

        // Matrix Stack for Scale Animation
        context.getMatrices().push();
        float centerX = x + w/2;
        float centerY = y + h/2;
        context.getMatrices().translate(centerX, centerY, 0);
        context.getMatrices().scale(animationScale, animationScale, 1f);
        context.getMatrices().translate(-centerX, -centerY, 0);

        // 1. BACKGROUND
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);

        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(context, x, y, w, h, 8, finalColor, 8.0f, 1.0f);
        } catch (Exception ignored) {
             Render2DEngine.drawRound(context.getMatrices(), x, y, w, h, 8, finalColor);
        }

        // 2. HEAD PORTRAIT
        float portraitSize = 34;
        float portraitX = x + 4;
        float portraitY = y + (h - portraitSize) / 2;
        
        try {
            double sScale = mc.getWindow().getScaleFactor();
            int scissorX = (int)(x * sScale);
            int scissorY = (int)((mc.getWindow().getFramebufferHeight() - (y + h) * sScale));
            int scissorW = (int)(45 * sScale);
            int scissorH = (int)(h * sScale);
            
            RenderSystem.enableScissor(scissorX, scissorY, scissorW, scissorH);
            
            float mouseX = (float)mc.mouse.getX() * ((float)mc.getWindow().getScaledWidth() / mc.getWindow().getWidth());
            float mouseY = (float)mc.mouse.getY() * ((float)mc.getWindow().getScaledHeight() / mc.getWindow().getHeight());
            
            float lookX = (x + 22) - mouseX;
            float lookY = (y + 20) - mouseY;

            InventoryScreen.drawEntity(context, (int)x + 5, (int)y + 5, (int)x + 40, (int)y + 38, 17, 0.0625f, lookX, lookY, lastTarget);
            
            RenderSystem.disableScissor();
        } catch (Exception ignored) {}

        // 3. NAME
        float contentX = x + 42;
        context.drawTextWithShadow(mc.textRenderer, lastTarget.getName().getString(), (int)(contentX), (int)(y + 5), -1);

        // 4. ARMOR
        int itemX = (int)(contentX);
        int itemY = (int)(y + 16);
        
        java.util.List<net.minecraft.item.ItemStack> items = new java.util.ArrayList<>();
        if (!lastTarget.getMainHandStack().isEmpty()) items.add(lastTarget.getMainHandStack());
        
        for (net.minecraft.item.ItemStack s : lastTarget.getArmorItems()) if (!s.isEmpty()) items.add(s);
        java.util.Collections.reverse(items);

        for (net.minecraft.item.ItemStack stack : items) {
             if (itemX + 16 > x + w - 5) break;
             context.drawItem(stack, itemX, itemY);
             itemX += 15;
        }

        // 5. HEALTH BAR - FIXED FOR MULTIPLAYER
        float currentHealth = lastTarget.getHealth();
        float absorption = lastTarget.getAbsorptionAmount();
        
        // Get max health - multiplayer için düzeltildi
        float maxHealth = lastTarget.getMaxHealth();
        
        // Validation: multiplayer'da bazen maxHealth 0 veya çok büyük olabiliyor
        if (maxHealth <= 0 || maxHealth > 2048) {
            maxHealth = 20.0f;
        }
        
        // Eğer current health max'tan büyükse (multiplayer bug), düzelt
        if (currentHealth > maxHealth) {
            currentHealth = maxHealth;
        }
        
        // Total values
        float totalHealth = currentHealth + absorption;
        float totalMaxHealth = maxHealth + absorption;
        
        // Smooth animation
        animatedHealth = MathHelper.lerp(0.15f, animatedHealth, totalHealth);
        
        // Calculate percentage
        float hpPercent = totalMaxHealth > 0 ? MathHelper.clamp(animatedHealth / totalMaxHealth, 0.0f, 1.0f) : 1.0f;
        
        float barX = x + 40;
        float barY = y + 33;
        float barWidth = w - 46;
        float barHeight = 6;

        // Background bar - Ayarlanabilir renk
        int bgColorInt = healthBarBg.getRGB();
        Color bgColorObj = new Color(bgColorInt, true);
        Render2DEngine.drawRound(context.getMatrices(), barX, barY, barWidth, barHeight, 2, bgColorObj);
        
        // Filled bar - Gradient efekti (yuvarlak köşeli smooth dikdörtgen)
        float filledWidth = barWidth * hpPercent;
        if (filledWidth > 2.5f) {
            int color1Int = healthBarColor1.getRGB();
            int color2Int = healthBarColor2.getRGB();
            
            // Yuvarlak köşeli gradient için önce arka plan çiz, sonra gradient overlay
            Color color1 = new Color(color1Int, true);
            Render2DEngine.drawRound(context.getMatrices(), barX, barY, filledWidth, barHeight, 2, color1);
            
            // Gradient overlay (horizontal)
            Render2DEngine.drawHorizontalGradientRect(context.getMatrices(), barX, barY, filledWidth, barHeight, color1Int, color2Int);
        }

        // Health text
        String hpText = String.format("%.1f / %.0f", animatedHealth, totalMaxHealth);
        int textX = (int)(barX + (barWidth - mc.textRenderer.getWidth(hpText)) / 2);
        context.drawTextWithShadow(mc.textRenderer, hpText, textX, (int)(barY - 1), -1);

        context.getMatrices().pop();
    }
}
