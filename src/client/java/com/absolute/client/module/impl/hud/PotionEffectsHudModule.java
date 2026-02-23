package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PotionEffectsHudModule extends Module {
    private int x = 50;
    private int y = 150;
    private int width = 100;
    private int height = 20;

    private float alphaAnim = 0;
    private boolean isVisible = false;

    private final List<StatusEffectInstance> potions = new ArrayList<>();
    private final List<Identifier> allPotionIcons = new ArrayList<>();

    public PotionEffectsHudModule() {
        super("Potions", "Shows active potions", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        for (StatusEffect effect : Registries.STATUS_EFFECT) {
            Identifier id = Registries.STATUS_EFFECT.getId(effect);
            if (id != null) {
                allPotionIcons.add(Identifier.of("minecraft", "textures/mob_effect/" + id.getPath() + ".png"));
            }
        }
    }

    private void updatePotionList() {
        potions.clear();
        if (mc.player == null) return;
        potions.addAll(mc.player.getStatusEffects());
    }

    private String formatDuration(int seconds) {
        int m = seconds / 60;
        int s = seconds % 60;
        return String.format("%d:%02d", m, s);
    }

    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        updatePotionList();

        boolean isInChatScreen = mc.currentScreen instanceof ChatScreen;
        boolean shouldBeVisible = !potions.isEmpty() || isInChatScreen;

        if (shouldBeVisible != isVisible) {
            isVisible = shouldBeVisible;
        }

        if (isVisible) {
            alphaAnim += (255 - alphaAnim) * 0.1f;
        } else {
            alphaAnim += (0 - alphaAnim) * 0.1f;
        }

        if (alphaAnim < 1.0f && !isVisible) return;
        int alpha = (int) Math.min(255, Math.max(0, alphaAnim));
        if (alpha == 0 && !isVisible) return;

        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        float padding = 3f;
        int fontHeight = RenderUtil2.getFontHeight();
        float headerHeight = fontHeight + padding * 2;
        int headerBgColor = new Color(0, 0, 0, (int) (170 * (alpha / 255f))).hashCode();
        int bodyBgColor = new Color(0, 0, 0, (int) (170 * (alpha / 255f))).hashCode();
        int textColor = new Color(255, 255, 255, alpha).hashCode();

        RenderUtil2.drawRoundedRect(context, x, y, width, headerHeight + 1, 5, headerBgColor);

        String headerText = "Active Potions";
        float headerTextWidth = RenderUtil2.getTextWidth(headerText);
        RenderUtil2.drawText(context, "E", x + 4, y + padding + 0.5f, textColor, false);
        RenderUtil2.drawText(context, headerText, x + 20, y + padding + 0.5f, textColor, false);

        float currentY = y + headerHeight + padding + 0.7f;
        float maxWidth = headerTextWidth + padding * 2;

        if (potions.isEmpty() && isInChatScreen) {
            String potionName = "Preview";
            String level = "10";
            String duration = "**:**";
            float rowHeight = fontHeight + padding * 2 - 1;

            RenderUtil2.drawRoundedRect(context, x, currentY - padding, width, rowHeight, 5, bodyBgColor);
            RenderUtil2.drawRoundedRect(context, x + 18, currentY - padding + 1.5f, 1, 11, 1, -1);

            if (!allPotionIcons.isEmpty()) {
                long timeInSeconds = System.currentTimeMillis() / 1000;
                int iconIndex = (int) (timeInSeconds % allPotionIcons.size());
                Identifier icon = allPotionIcons.get(iconIndex);
                com.mojang.blaze3d.systems.RenderSystem.enableBlend();
                context.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, icon, x + (int)padding + 1, (int)(currentY - 0.5f), 0, 0, 9, 9, 9, 9);
            }

            float textOffsetX = x + padding + 20;
            RenderUtil2.drawText(context, potionName, textOffsetX, currentY, textColor, false);
            textOffsetX += RenderUtil2.getTextWidth(potionName) + 4;
            RenderUtil2.drawText(context, level, textOffsetX, currentY, new Color(235, 85, 105, alpha).hashCode(), false);
            float durationWidth = RenderUtil2.getTextWidth(duration);
            float durationX = x + width - durationWidth - padding;
            RenderUtil2.drawText(context, duration, durationX, currentY + 0.5f, textColor, false);

            currentY += fontHeight + 5;
            float lineWidth = RenderUtil2.getTextWidth(potionName) + RenderUtil2.getTextWidth(level) + durationWidth + 40;
            maxWidth = Math.max(maxWidth, lineWidth);
        } else {
            for (StatusEffectInstance potion : potions) {
                String potionName = potion.getEffectType().value().getName().getString();
                int level = potion.getAmplifier() + 1;
                String duration = formatDuration(potion.getDuration() / 20);
                float rowHeight = fontHeight + padding * 2 - 1;

                RenderUtil2.drawRoundedRect(context, x, currentY - padding, width, rowHeight, 5, bodyBgColor);
                RenderUtil2.drawRoundedRect(context, x + 18, currentY - padding + 1.5f, 1, 11, 1, -1);

                Identifier id = Registries.STATUS_EFFECT.getId(potion.getEffectType().value());
                if (id != null) {
                    Identifier icon = Identifier.of("minecraft", "textures/mob_effect/" + id.getPath() + ".png");
                    com.mojang.blaze3d.systems.RenderSystem.enableBlend();
                    context.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, icon, x + (int)padding + 1, (int)(currentY - 0.5f), 0, 0, 9, 9, 9, 9);
                }

                float textOffsetX = x + padding + 20;
                RenderUtil2.drawText(context, potionName, textOffsetX, currentY, textColor, false);
                textOffsetX += RenderUtil2.getTextWidth(potionName) + 4;
                RenderUtil2.drawText(context, "" + level, textOffsetX, currentY, new Color(235, 85, 105, alpha).hashCode(), false);
                float durationWidth = RenderUtil2.getTextWidth(duration);
                float durationX = x + width - durationWidth - padding;
                RenderUtil2.drawText(context, duration, durationX, currentY - 0.2f, textColor, false);

                currentY += fontHeight + 5;
                float lineWidth = RenderUtil2.getTextWidth(potionName) + RenderUtil2.getTextWidth("" + level) + durationWidth + 40;
                maxWidth = Math.max(maxWidth, lineWidth);
            }
        }

        if (isVisible || alpha > 0) {
            width = (int) maxWidth + 20; 
            height = (int) (currentY - y + padding);
        }

        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
