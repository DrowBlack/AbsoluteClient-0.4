package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.AnimationUtil;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class TargetHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting healthBarColor;
    private final ColorSetting damageColor;
    private final ColorSetting textColor;
    private final BooleanSetting showArmor;
    private final BooleanSetting showHead;
    private final BooleanSetting enableBorder;
    private final ModeSetting animationMode;
    private final NumberSetting animationSpeed;
    private final BooleanSetting enableGlow;
    private final ModeSetting displayMode;
    private final NumberSetting panelScale;
    
    private int x = 300;
    private int y = 300;
    
    private LivingEntity currentTarget;
    private float displayHealth;
    private float targetHealth;
    private float previousHealth;
    private float damageAnimHealth;
    private float animationProgress = 0f;
    private float scaleAnimation = 0f;
    private float slideAnimation = 0f;
    private float fadeAnimation = 0f;
    private long lastHitTime = 0;
    private long lastDamageTime = 0;
    private static final long DISPLAY_DURATION = 4000; // 4 seconds
    private static final long DAMAGE_ANIM_DURATION = 500; // 0.5 seconds
    
    public TargetHudModule() {
        super("Target HUD", "Shows target player information", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.healthBarColor = new ColorSetting("Health Bar", 0xFF8B7FFF);
        this.damageColor = new ColorSetting("Damage Color", 0xFFFF4444);
        this.textColor = new ColorSetting("Text Color", 0xFFE0E0E0);
        this.showArmor = new BooleanSetting("Show Armor", true);
        this.showHead = new BooleanSetting("Show Head", true);
        this.animationMode = new ModeSetting("Animation", "Smooth", "Smooth", "Slide", "Fade", "Scale", "Bounce");
        this.animationSpeed = new NumberSetting("Animation Speed", 0.15, 0.05, 0.5, 0.05);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.enableBorder = new BooleanSetting("Enable Border", true);
        this.displayMode = new ModeSetting("Display Mode", "Glass", "Glass", "Modern", "Compact", "Minimal", "Classic");
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 1.5, 0.1);
        
        addSetting(backgroundColor);
        addSetting(healthBarColor);
        addSetting(damageColor);
        addSetting(textColor);
        addSetting(showArmor);
        addSetting(showHead);
        addSetting(displayMode);
        addSetting(panelScale);
        addSetting(animationMode);
        addSetting(animationSpeed);
        addSetting(enableBorder);
        addSetting(enableGlow);
    }
    
    public void setTarget(LivingEntity entity) {
        if (entity != null && entity != currentTarget) {
            this.currentTarget = entity;
            this.targetHealth = entity.getHealth();
            this.displayHealth = entity.getHealth();
            this.previousHealth = entity.getHealth();
            this.damageAnimHealth = entity.getHealth();
            this.lastHitTime = System.currentTimeMillis();
            this.animationProgress = 0f;
            this.scaleAnimation = 0f;
            this.slideAnimation = 0f;
            this.fadeAnimation = 0f;
        } else if (entity == currentTarget) {
            this.lastHitTime = System.currentTimeMillis();
            // Detect damage
            if (entity.getHealth() < previousHealth) {
                this.lastDamageTime = System.currentTimeMillis();
                this.damageAnimHealth = previousHealth;
            }
            this.previousHealth = entity.getHealth();
        }
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        
        float speed = animationSpeed.getValue().floatValue();
        
        // Check if we should hide the HUD
        long timeSinceHit = System.currentTimeMillis() - lastHitTime;
        if (timeSinceHit > DISPLAY_DURATION) {
            if (animationProgress > 0) {
                animationProgress -= speed * 0.5f;
                if (animationProgress < 0) animationProgress = 0;
            }
            if (animationProgress <= 0) {
                currentTarget = null;
                scaleAnimation = 0f;
                slideAnimation = 0f;
                fadeAnimation = 0f;
            }
        } else {
            if (animationProgress < 1) {
                animationProgress += speed;
                if (animationProgress > 1) animationProgress = 1;
            }
        }
        
        // Smooth health animation with easing
        if (currentTarget != null && currentTarget.isAlive()) {
            targetHealth = currentTarget.getHealth();
            float diff = targetHealth - displayHealth;
            displayHealth += diff * (speed * 0.8f);
            
            // Damage animation
            long timeSinceDamage = System.currentTimeMillis() - lastDamageTime;
            if (timeSinceDamage < DAMAGE_ANIM_DURATION) {
                float damageProgress = timeSinceDamage / (float) DAMAGE_ANIM_DURATION;
                damageAnimHealth = MathHelper.lerp(damageProgress, damageAnimHealth, targetHealth);
            } else {
                damageAnimHealth = targetHealth;
            }
        }
        
        // Update animation values based on mode
        updateAnimations(speed);
    }
    
    private void updateAnimations(float speed) {
        float target = animationProgress;
        
        switch (animationMode.getValue()) {
            case "Smooth":
            case "Slide":
                slideAnimation = easeOutCubic(slideAnimation, target, speed);
                break;
            case "Fade":
                fadeAnimation = easeOutQuad(fadeAnimation, target, speed);
                break;
            case "Scale":
                scaleAnimation = easeOutBack(scaleAnimation, target, speed);
                break;
            case "Bounce":
                scaleAnimation = easeOutBounce(scaleAnimation, target, speed);
                break;
        }
    }
    
    // Easing functions for smooth animations
    private float easeOutCubic(float current, float target, float speed) {
        float diff = target - current;
        return current + diff * speed * 1.5f;
    }
    
    private float easeOutQuad(float current, float target, float speed) {
        float diff = target - current;
        return current + diff * speed * 1.2f;
    }
    
    private float easeOutBack(float current, float target, float speed) {
        float diff = target - current;
        float t = current + diff * speed * 1.3f;
        if (t > 1.0f) {
            float overshoot = 1.70158f;
            t = 1.0f + overshoot * (float)Math.pow(t - 1.0f, 3);
        }
        return Math.min(t, target);
    }
    
    private float easeOutBounce(float current, float target, float speed) {
        float diff = target - current;
        current += diff * speed * 1.4f;
        
        if (current > target * 0.9f && current < target * 1.1f) {
            float bounce = (float)Math.sin((current - target * 0.9f) * 20) * 0.05f;
            return current + bounce;
        }
        return current;
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        // In HUD Editor, always show with dummy data
        boolean isHudEditor = mc.currentScreen instanceof com.absolute.client.hud.core.HudEditorScreen;
        
        if (!isEnabled()) return;
        
        if (isHudEditor) {
            // Show dummy target in HUD editor
            if (currentTarget == null && mc.player != null) {
                currentTarget = mc.player;
                displayHealth = 20f;
                targetHealth = 20f;
                previousHealth = 20f;
                damageAnimHealth = 20f;
                animationProgress = 1f;
                scaleAnimation = 1f;
                slideAnimation = 1f;
                fadeAnimation = 1f;
            }
        } else if (currentTarget == null || animationProgress <= 0) {
            return;
        }
        
        AnimationUtil.updateDelta();
        
        // Apply scale
        float scale = panelScale.getValue().floatValue();
        int baseWidth = 200;
        int baseHeight = 55;
        
        // Different sizes based on display mode
        switch (displayMode.getValue()) {
            case "Glass":
                baseWidth = 180;
                baseHeight = 50;
                break;
            case "Modern":
                baseWidth = 200;
                baseHeight = 55;
                break;
            case "Compact":
                baseWidth = 160;
                baseHeight = 45;
                break;
            case "Minimal":
                baseWidth = 140;
                baseHeight = 40;
                break;
            case "Classic":
                baseWidth = 150;
                baseHeight = 42;
                break;
        }
        
        int width = (int)(baseWidth * scale);
        int height = (int)(baseHeight * scale);
        
        // Calculate animation values
        float currentAnim = animationProgress;
        switch (animationMode.getValue()) {
            case "Slide":
                currentAnim = slideAnimation;
                break;
            case "Fade":
                currentAnim = fadeAnimation;
                break;
            case "Scale":
            case "Bounce":
                currentAnim = scaleAnimation;
                break;
        }
        
        // Apply animation transformations
        int renderX = x;
        int renderY = y;
        float alpha = currentAnim;
        int renderWidth = width;
        int renderHeight = height;
        
        switch (animationMode.getValue()) {
            case "Slide":
                renderX = (int) (x - (1 - currentAnim) * 80);
                break;
            case "Fade":
            case "Smooth":
                alpha = currentAnim;
                break;
            case "Scale":
            case "Bounce":
                float animScale = 0.5f + (currentAnim * 0.5f);
                renderWidth = (int) (width * animScale);
                renderHeight = (int) (height * animScale);
                renderX = x + (width - renderWidth) / 2;
                renderY = y + (height - renderHeight) / 2;
                break;
        }
        
        // Clamp alpha
        alpha = Math.max(0, Math.min(1, alpha));
        
        // Render based on display mode
        float contentScale = renderWidth / 200.0f; // Base width is 200
        
        switch (displayMode.getValue()) {
            case "Glass":
                renderGlassStyle(context, renderX, renderY, renderWidth, renderHeight, alpha, contentScale);
                break;
            case "Modern":
                renderModernStyle(context, renderX, renderY, renderWidth, renderHeight, alpha, contentScale);
                break;
            case "Compact":
                renderCompactStyle(context, renderX, renderY, renderWidth, renderHeight, alpha, contentScale);
                break;
            case "Minimal":
                renderMinimalStyle(context, renderX, renderY, renderWidth, renderHeight, alpha, contentScale);
                break;
            case "Classic":
                renderClassicStyle(context, renderX, renderY, renderWidth, renderHeight, alpha, contentScale);
                break;
        }
    }
    
    private void renderGlassStyle(DrawContext context, int renderX, int renderY, int renderWidth, int renderHeight, float alpha, float contentScale) {
        // Glass style: Clean glass morphism with subtle effects
        int bgColor = applyAlpha(backgroundColor.getRGB(), alpha);
        int accentColor = applyAlpha(healthBarColor.getRGB(), alpha);
        
        // Glass morphism panel
        RenderUtil.drawGlassMorphismPanel(context, renderX, renderY, renderWidth, renderHeight, 12, bgColor, accentColor);
        
        // Border outline (NO left vertical bar)
        if (enableBorder.getValue()) {
            RenderUtil.drawRoundedRectOutline(context, renderX, renderY, renderWidth, renderHeight, 12, 1, applyAlpha(accentColor, 0.6f));
        }
        
        // Content rendering
        renderTargetContent(context, renderX, renderY, renderWidth, renderHeight, alpha, contentScale);
    }
    
    private void renderClassicStyle(DrawContext context, int renderX, int renderY, int renderWidth, int renderHeight, float alpha, float contentScale) {
        // Classic mode: Simple black background, white text, no effects
        int bgColor = applyAlpha(0xC0000000, alpha);
        context.fill(renderX, renderY, renderX + renderWidth, renderY + renderHeight, bgColor);
        
        // Content rendering
        renderTargetContent(context, renderX, renderY, renderWidth, renderHeight, alpha, contentScale);
    }
    
    private void renderModernStyle(DrawContext context, int renderX, int renderY, int renderWidth, int renderHeight, float alpha, float contentScale) {
        int bgColor = applyAlpha(backgroundColor.getRGB(), alpha);
        int glowColor = applyAlpha(healthBarColor.getRGB(), alpha * 0.3f);
        
        if (enableGlow.getValue()) {
            RenderUtil.drawGlow(context, renderX - 2, renderY - 2, renderWidth + 4, renderHeight + 4, 15, glowColor);
        }
        
        RenderUtil.drawRoundedRect(context, renderX, renderY, renderWidth, renderHeight, 10, bgColor);
        
        int borderColor = applyAlpha(healthBarColor.getRGB(), alpha * 0.5f);
        RenderUtil.drawRoundedRectOutline(context, renderX, renderY, renderWidth, renderHeight, 10, 2, borderColor);
        
        renderTargetContent(context, renderX, renderY, renderWidth, renderHeight, alpha, contentScale);
    }
    
    private void renderCompactStyle(DrawContext context, int renderX, int renderY, int renderWidth, int renderHeight, float alpha, float contentScale) {
        int bgColor = applyAlpha(0x2D000000, alpha);
        int accentColor = applyAlpha(healthBarColor.getRGB(), alpha);
        
        RenderUtil.drawGlassMorphismPanel(context, renderX, renderY, renderWidth, renderHeight, 10, bgColor, accentColor);
        renderTargetContent(context, renderX, renderY, renderWidth, renderHeight, alpha, contentScale);
    }
    
    private void renderMinimalStyle(DrawContext context, int renderX, int renderY, int renderWidth, int renderHeight, float alpha, float contentScale) {
        int bgColor = applyAlpha(0x20000000, alpha);
        RenderUtil.drawRoundedRect(context, renderX, renderY, renderWidth, renderHeight, 8, bgColor);
        
        int borderColor = applyAlpha(healthBarColor.getRGB(), alpha * 0.4f);
        RenderUtil.drawRoundedRectOutline(context, renderX, renderY, renderWidth, renderHeight, 8, 1, borderColor);
        
        renderTargetContent(context, renderX, renderY, renderWidth, renderHeight, alpha, contentScale);
    }
    
    private void renderTargetContent(DrawContext context, int renderX, int renderY, int renderWidth, int renderHeight, float alpha, float contentScale) {
        // Player head
        int headSize = (int) (48 * contentScale);
        int headX = renderX + (int) (6 * contentScale);
        int headY = renderY + (int) (6 * contentScale);
        
        if (showHead.getValue() && currentTarget instanceof AbstractClientPlayerEntity player) {
            // Draw head background with glow
            int headBg = applyAlpha(0xFF1a1a1a, alpha);
            RenderUtil.drawRoundedRect(context, headX, headY, headSize, headSize, 8, headBg);
            
            // Draw player skin head using PlayerSkinDrawer
            try {
                net.minecraft.client.gui.PlayerSkinDrawer.draw(
                    context,
                    player.getSkinTextures(),
                    headX + 4,
                    headY + 4,
                    headSize - 8
                );
            } catch (Exception e) {
                // Fallback: draw player name initial
                String initial = player.getName().getString().substring(0, 1).toUpperCase();
                int textCol = applyAlpha(textColor.getRGB(), alpha);
                int initialX = headX + (headSize / 2) - (mc.textRenderer.getWidth(initial) / 2);
                int initialY = headY + (headSize / 2) - (mc.textRenderer.fontHeight / 2);
                context.drawText(mc.textRenderer, initial, initialX, initialY, textCol, false);
            }
            
            // Draw head border with accent color
            RenderUtil.drawRoundedRectOutline(context, headX, headY, headSize, headSize, 8, 2, applyAlpha(healthBarColor.getRGB(), alpha * 0.6f));
        }
        
        // Text and health bar area
        int contentX = renderX + headSize + (int) (12 * contentScale);
        int contentY = renderY + (int) (8 * contentScale);
        int contentWidth = renderWidth - headSize - (int) (18 * contentScale);
        
        // Player name
        String name = currentTarget.getName().getString();
        if (name.length() > 16) name = name.substring(0, 14) + "...";
        int textCol = applyAlpha(textColor.getRGB(), alpha);
        
        context.drawText(mc.textRenderer, name, contentX, contentY, textCol, true);
        
        // Health text
        String healthText = String.format("%.1f / %.1f", displayHealth, currentTarget.getMaxHealth());
        context.drawText(mc.textRenderer, healthText, contentX, contentY + (int) (12 * contentScale), textCol, true);
        
        // Armor display
        if (showArmor.getValue() && currentTarget instanceof PlayerEntity player) {
            int armorValue = player.getArmor();
            if (armorValue > 0) {
                String armorText = "⛨ " + armorValue;
                int armorX = renderX + renderWidth - mc.textRenderer.getWidth(armorText) - (int) (8 * contentScale);
                context.drawText(mc.textRenderer, armorText, armorX, contentY, textCol, true);
            }
        }
        
        // Health bar
        float maxHealth = currentTarget.getMaxHealth();
        float healthPercent = Math.max(0, Math.min(1, displayHealth / maxHealth));
        float damagePercent = Math.max(0, Math.min(1, damageAnimHealth / maxHealth));
        
        int barX = contentX;
        int barY = contentY + (int) (26 * contentScale);
        int barWidth = contentWidth;
        int barHeight = (int) (10 * contentScale);
        
        // Background bar
        RenderUtil.drawRoundedRect(context, barX, barY, barWidth, barHeight, 5, applyAlpha(0x33FFFFFF, alpha));
        
        // Damage indicator (red bar showing lost health)
        if (damagePercent > healthPercent) {
            int damageColor = applyAlpha(this.damageColor.getRGB(), alpha * 0.7f);
            RenderUtil.drawRoundedRect(context, barX, barY, (int)(barWidth * damagePercent), barHeight, 5, damageColor);
        }
        
        // Health bar with gradient effect
        int healthColor = applyAlpha(healthBarColor.getRGB(), alpha);
        int healthBarWidth = (int)(barWidth * healthPercent);
        
        if (healthBarWidth > 0) {
            RenderUtil.drawRoundedRect(context, barX, barY, healthBarWidth, barHeight, 5, healthColor);
            
            // Add shine effect on health bar
            int shineColor = applyAlpha(0xFFFFFFFF, alpha * 0.3f);
            int shineHeight = barHeight / 3;
            RenderUtil.drawRoundedRect(context, barX + 2, barY + 2, Math.max(0, healthBarWidth - 4), shineHeight, 3, shineColor);
        }
        
        // Health bar border
        RenderUtil.drawRoundedRectOutline(context, barX, barY, barWidth, barHeight, 5, 1, applyAlpha(0x66FFFFFF, alpha));
    }
    
    private int applyAlpha(int color, float alpha) {
        int a = (int) ((color >> 24 & 0xFF) * alpha);
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    
    public int getWidth() {
        return 220;
    }
    
    public int getHeight() {
        return 60;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() { return 10; }
    public int getDefaultY() { return 300; }
}
