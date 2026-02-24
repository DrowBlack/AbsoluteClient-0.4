package com.absolute.client.module.impl.hud;

import com.absolute.client.audio.AudioPlayerManager;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class NowPlayingHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
    private final ColorSetting progressBarColor = new ColorSetting("Progress Bar", 0xFF00FFFF);
    private final BooleanSetting useThemeColor = new BooleanSetting("Use Theme Color", false);
    private final BooleanSetting showProgressBar = new BooleanSetting("Show Progress", true);
    private final BooleanSetting showDuration = new BooleanSetting("Show Duration", true);
    private final BooleanSetting showAuthor = new BooleanSetting("Show Author", true);
    private final ModeSetting displayMode = new ModeSetting("Display Mode", "Modern", "Modern", "Compact", "Minimal", "Vertical", "Horizontal");
    private final NumberSetting maxTitleLength = new NumberSetting("Max Title Length", 35, 15, 60, 1);
    
    private int x = 10;
    private int y = 10;
    
    private float slideAnimation = 0f;
    private float progressAnimation = 0f;
    private String lastTrackTitle = "";
    
    public NowPlayingHudModule() {
        super("Now Playing", "Shows currently playing music", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(textColor);
        addSetting(progressBarColor);
        addSetting(useThemeColor);
        addSetting(showProgressBar);
        addSetting(showDuration);
        addSetting(showAuthor);
        addSetting(displayMode);
        addSetting(maxTitleLength);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        
        AudioPlayerManager audioManager = AudioPlayerManager.getInstance();
        AudioTrack track = audioManager.getCurrentTrack();
        
        // Slide animation
        if (track != null && audioManager.isPlaying()) {
            if (slideAnimation < 1f) {
                slideAnimation += 0.08f;
                if (slideAnimation > 1f) slideAnimation = 1f;
            }
            
            // Check if track changed
            String currentTitle = track.getInfo().title;
            if (!currentTitle.equals(lastTrackTitle)) {
                lastTrackTitle = currentTitle;
            }
            
            // Progress animation
            float targetProgress = (float) track.getPosition() / track.getDuration();
            float diff = targetProgress - progressAnimation;
            progressAnimation += diff * 0.1f;
            
        } else {
            if (slideAnimation > 0f) {
                slideAnimation -= 0.1f;
                if (slideAnimation < 0f) slideAnimation = 0f;
            }
            progressAnimation = 0f;
        }
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || slideAnimation <= 0f) return;
        
        AudioPlayerManager audioManager = AudioPlayerManager.getInstance();
        AudioTrack track = audioManager.getCurrentTrack();
        
        if (track == null) return;
        
        switch (displayMode.getValue()) {
            case "Modern":
                renderModern(context, track, audioManager);
                break;
            case "Compact":
                renderCompact(context, track, audioManager);
                break;
            case "Minimal":
                renderMinimal(context, track, audioManager);
                break;
            case "Vertical":
                renderVertical(context, track, audioManager);
                break;
            case "Horizontal":
                renderHorizontal(context, track, audioManager);
                break;
        }
    }
    
    private void renderModern(DrawContext context, AudioTrack track, AudioPlayerManager audioManager) {
        int width = 240;
        int height = 60;
        
        // Apply slide animation
        int renderX = (int) (x - (1 - slideAnimation) * 60);
        int renderY = y;
        
        // STRICT SAFETY: Push matrix and reset color
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        // Glass panel background
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, renderX, renderY, width, height, 8, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, renderX, renderY, width, height, 8, finalColor.getRGB());
        }
        
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            textColor.getRGB();
        
        // Music icon
        String icon = "♪";
        int iconX = renderX + 8;
        int iconY = renderY + 8;
        context.drawText(mc.textRenderer, icon, iconX, iconY, progressBarColor.getRGB(), true);
        
        // Track title
        String title = track.getInfo().title;
        if (title.length() > maxTitleLength.getValue().intValue()) {
            title = title.substring(0, maxTitleLength.getValue().intValue() - 3) + "...";
        }
        
        int titleX = renderX + 24;
        int titleY = renderY + 8;
        context.drawText(mc.textRenderer, title, titleX, titleY, displayColor, true);
        
        // Author
        if (showAuthor.getValue()) {
            String author = track.getInfo().author;
            if (author.length() > 30) author = author.substring(0, 27) + "...";
            context.drawText(mc.textRenderer, author, titleX, titleY + 12, 
                (displayColor & 0x00FFFFFF) | 0x88000000, false);
        }
        
        // Progress bar - simple and clean
        if (showProgressBar.getValue()) {
            int barX = renderX + 8;
            int barY = renderY + height - 12;
            int barWidth = width - 16;
            int barHeight = 3;
            
            // Background bar
            RenderUtil2.drawRoundedRect(context, barX, barY, barWidth, barHeight, 2, 0x44FFFFFF);
            
            // Progress bar
            int progressWidth = (int) (barWidth * progressAnimation);
            if (progressWidth > 0) {
                RenderUtil2.drawRoundedRect(context, barX, barY, progressWidth, barHeight, 2, progressBarColor.getRGB());
            }
            
            // Duration text inside/above progress bar
            if (showDuration.getValue()) {
                String duration = formatTime(track.getPosition()) + " / " + formatTime(track.getDuration());
                int durationX = renderX + width - mc.textRenderer.getWidth(duration) - 8;
                int durationY = renderY + height - 22;
                context.drawText(mc.textRenderer, duration, durationX, durationY, 
                    (displayColor & 0x00FFFFFF) | 0xAA000000, false);
            }
        }
        
        // STRICT SAFETY: Restore state
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    private void renderCompact(DrawContext context, AudioTrack track, AudioPlayerManager audioManager) {
        String title = track.getInfo().title;
        if (title.length() > maxTitleLength.getValue().intValue()) {
            title = title.substring(0, maxTitleLength.getValue().intValue() - 3) + "...";
        }
        
        String text = "♪ " + title;
        int width = mc.textRenderer.getWidth(text) + 20;
        int height = 20;
        
        int renderX = (int) (x - (1 - slideAnimation) * 40);
        int renderY = y;
        
        // STRICT SAFETY: Push matrix and reset color
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        // Glass panel background
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, renderX, renderY, width, height, 8, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, renderX, renderY, width, height, 8, finalColor.getRGB());
        }
        
        // Text color
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            textColor.getRGB();
        
        // Draw text
        context.drawText(mc.textRenderer, text, renderX + 10, renderY + 6, displayColor, true);
        
        // Progress indicator (small bar)
        if (showProgressBar.getValue()) {
            int barWidth = (int) (width * progressAnimation);
            RenderUtil2.drawRoundedRect(context, renderX, renderY + height - 2, barWidth, 2, 1, progressBarColor.getRGB());
        }
        
        // STRICT SAFETY: Restore state
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    private void renderMinimal(DrawContext context, AudioTrack track, AudioPlayerManager audioManager) {
        String title = track.getInfo().title;
        if (title.length() > 20) {
            title = title.substring(0, 17) + "...";
        }
        
        int renderX = (int) (x - (1 - slideAnimation) * 30);
        int renderY = y;
        
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            textColor.getRGB();
        
        // Just title with progress bar
        context.drawText(mc.textRenderer, "♪ " + title, renderX, renderY, displayColor, true);
        
        if (showProgressBar.getValue()) {
            int barWidth = 100;
            int barHeight = 2;
            RenderUtil2.drawRoundedRect(context, renderX, renderY + 12, barWidth, barHeight, 1, 0x44FFFFFF);
            
            int progressWidth = (int) (barWidth * progressAnimation);
            if (progressWidth > 0) {
                RenderUtil2.drawRoundedRect(context, renderX, renderY + 12, progressWidth, barHeight, 1, progressBarColor.getRGB());
            }
        }
        
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    private void renderVertical(DrawContext context, AudioTrack track, AudioPlayerManager audioManager) {
        int width = 50;
        int height = 100;
        
        int renderX = (int) (x - (1 - slideAnimation) * 40);
        int renderY = y;
        
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        // Glass panel background
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, renderX, renderY, width, height, 8, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, renderX, renderY, width, height, 8, finalColor.getRGB());
        }
        
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            textColor.getRGB();
        
        // Music icon
        context.drawText(mc.textRenderer, "♪", renderX + 18, renderY + 8, progressBarColor.getRGB(), true);
        
        // Vertical progress bar
        if (showProgressBar.getValue()) {
            int barX = renderX + 20;
            int barY = renderY + 25;
            int barWidth = 10;
            int barHeight = 60;
            
            RenderUtil2.drawRoundedRect(context, barX, barY, barWidth, barHeight, 2, 0x44FFFFFF);
            
            int progressHeight = (int) (barHeight * progressAnimation);
            if (progressHeight > 0) {
                RenderUtil2.drawRoundedRect(context, barX, barY + barHeight - progressHeight, barWidth, progressHeight, 2, progressBarColor.getRGB());
            }
        }
        
        // Duration
        if (showDuration.getValue()) {
            String duration = formatTime(track.getPosition());
            context.drawText(mc.textRenderer, duration, renderX + 5, renderY + 88, 
                (displayColor & 0x00FFFFFF) | 0xAA000000, false);
        }
        
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    private void renderHorizontal(DrawContext context, AudioTrack track, AudioPlayerManager audioManager) {
        int width = 150;
        int height = 40;
        
        int renderX = (int) (x - (1 - slideAnimation) * 50);
        int renderY = y;
        
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        // Glass panel background
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, renderX, renderY, width, height, 8, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, renderX, renderY, width, height, 8, finalColor.getRGB());
        }
        
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            textColor.getRGB();
        
        // Music icon
        context.drawText(mc.textRenderer, "♪", renderX + 8, renderY + 8, progressBarColor.getRGB(), true);
        
        // Title
        String title = track.getInfo().title;
        if (title.length() > 15) {
            title = title.substring(0, 12) + "...";
        }
        context.drawText(mc.textRenderer, title, renderX + 24, renderY + 8, displayColor, true);
        
        // Horizontal progress bar
        if (showProgressBar.getValue()) {
            int barX = renderX + 8;
            int barY = renderY + 24;
            int barWidth = width - 16;
            int barHeight = 3;
            
            RenderUtil2.drawRoundedRect(context, barX, barY, barWidth, barHeight, 2, 0x44FFFFFF);
            
            int progressWidth = (int) (barWidth * progressAnimation);
            if (progressWidth > 0) {
                RenderUtil2.drawRoundedRect(context, barX, barY, progressWidth, barHeight, 2, progressBarColor.getRGB());
            }
        }
        
        // Duration
        if (showDuration.getValue()) {
            String duration = formatTime(track.getPosition()) + "/" + formatTime(track.getDuration());
            context.drawText(mc.textRenderer, duration, renderX + 8, renderY + 30, 
                (displayColor & 0x00FFFFFF) | 0xAA000000, false);
        }
        
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    private String formatTime(long milliseconds) {
        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
    
    public int getWidth() {
        return 240;
    }
    
    public int getHeight() {
        switch (displayMode.getValue()) {
            case "Modern":
                return 60;
            case "Compact":
                return 20;
            case "Minimal":
                return 20;
            case "Vertical":
                return 100;
            case "Horizontal":
                return 40;
            default:
                return 60;
        }
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() { return 10; }
    public int getDefaultY() { return 10; }
}
