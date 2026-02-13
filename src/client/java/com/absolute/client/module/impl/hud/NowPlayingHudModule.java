package com.absolute.client.module.impl.hud;

import com.absolute.client.audio.AudioPlayerManager;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class NowPlayingHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting accentColor;
    private final ColorSetting textColor;
    private final ColorSetting progressBarColor;
    private final ColorSetting gradientStartColor;
    private final ColorSetting gradientEndColor;
    private final BooleanSetting showProgressBar;
    private final BooleanSetting showDuration;
    private final BooleanSetting showControls;
    private final BooleanSetting compactMode;
    private final ModeSetting displayMode;
    private final ModeSetting colorMode;
    private final NumberSetting maxTitleLength;
    private final BooleanSetting enableGlow;
    
    private int x = 10;
    private int y = 10;
    
    private float slideAnimation = 0f;
    private float progressAnimation = 0f;
    private String lastTrackTitle = "";
    private float titleScrollOffset = 0f;
    private long titleScrollDelay = 0;
    
    public NowPlayingHudModule() {
        super("Now Playing", "Shows currently playing music", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0xDD000000);
        this.accentColor = new ColorSetting("Accent Color", 0xFF6C63FF);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.progressBarColor = new ColorSetting("Progress Bar", 0xFF00FF88);
        this.gradientStartColor = new ColorSetting("Gradient Start", 0xFF6C63FF);
        this.gradientEndColor = new ColorSetting("Gradient End", 0xFF00FFFF);
        this.showProgressBar = new BooleanSetting("Show Progress", true);
        this.showDuration = new BooleanSetting("Show Duration", true);
        this.showControls = new BooleanSetting("Show Controls", false);
        this.compactMode = new BooleanSetting("Compact Mode", false);
        this.displayMode = new ModeSetting("Display Mode", "Glass", "Glass", "Modern", "Minimal", "Classic");
        this.colorMode = new ModeSetting("Color Mode", "Static", "Static", "Theme", "Gradient");
        this.maxTitleLength = new NumberSetting("Max Title Length", 30, 15, 50, 1);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        
        addSetting(displayMode);
        addSetting(colorMode);
        addSetting(backgroundColor);
        addSetting(accentColor);
        addSetting(textColor);
        addSetting(progressBarColor);
        addSetting(gradientStartColor);
        addSetting(gradientEndColor);
        addSetting(showProgressBar);
        addSetting(showDuration);
        addSetting(showControls);
        addSetting(compactMode);
        addSetting(maxTitleLength);
        addSetting(enableGlow);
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
                titleScrollOffset = 0f;
                titleScrollDelay = System.currentTimeMillis() + 2000; // 2 second delay before scrolling
            }
            
            // Scroll long titles
            if (currentTitle.length() > maxTitleLength.getValue().intValue()) {
                if (System.currentTimeMillis() > titleScrollDelay) {
                    titleScrollOffset += 0.5f;
                    if (titleScrollOffset > mc.textRenderer.getWidth(currentTitle) + 20) {
                        titleScrollOffset = -100f;
                        titleScrollDelay = System.currentTimeMillis() + 1000;
                    }
                }
            } else {
                titleScrollOffset = 0f;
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
            titleScrollOffset = 0f;
        }
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        // In HUD Editor, always show with dummy data
        boolean isHudEditor = mc.currentScreen instanceof com.absolute.client.hud.core.HudEditorScreen;
        
        if (!isEnabled()) return;
        
        AudioPlayerManager audioManager = AudioPlayerManager.getInstance();
        AudioTrack track = audioManager.getCurrentTrack();
        
        // Show dummy track in HUD editor
        if (isHudEditor && track == null) {
            slideAnimation = 1f;
            // Create a dummy display
            renderDummyTrack(context);
            return;
        }
        
        if (slideAnimation <= 0f || track == null) return;
        
        switch (displayMode.getValue()) {
            case "Glass":
                renderGlass(context, track, audioManager);
                break;
            case "Modern":
                renderModern(context, track, audioManager);
                break;
            case "Minimal":
                renderMinimal(context, track, audioManager);
                break;
            case "Classic":
                renderClassic(context, track, audioManager);
                break;
        }
    }
    
    private void renderGlass(DrawContext context, AudioTrack track, AudioPlayerManager audioManager) {
        // Glass style is same as Modern but with glass morphism
        renderModern(context, track, audioManager);
    }
    
    private void renderModern(DrawContext context, AudioTrack track, AudioPlayerManager audioManager) {
        int width = compactMode.getValue() ? 180 : 240;
        int height = compactMode.getValue() ? 40 : 60;
        
        // Apply slide animation
        int renderX = (int) (x - (1 - slideAnimation) * 60);
        int renderY = y;
        
        // Background with glow
        int bgColor = backgroundColor.getRGB();
        int accent = getMusicColor();
        int glowColor = (accent & 0x00FFFFFF) | 0x33000000;
        
        if (enableGlow.getValue()) {
            RenderUtil.drawGlow(context, renderX - 2, renderY - 2, width + 4, height + 4, 12, glowColor);
        }
        RenderUtil.drawRoundedRect(context, renderX, renderY, width, height, 8, bgColor);
        
        // Accent border
        RenderUtil.drawRoundedRectOutline(context, renderX, renderY, width, height, 8, 2, 
            (accent & 0x00FFFFFF) | 0x88000000);
        
        // Music icon (♪)
        String icon = "♪";
        int iconX = renderX + 8;
        int iconY = renderY + 8;
        context.drawText(mc.textRenderer, icon, iconX, iconY, accent, true);
        
        // Track title
        String title = track.getInfo().title;
        if (title.length() > maxTitleLength.getValue().intValue()) {
            title = title.substring(0, maxTitleLength.getValue().intValue() - 3) + "...";
        }
        
        int titleX = renderX + 28;
        int titleY = renderY + 8;
        context.drawText(mc.textRenderer, title, titleX, titleY, textColor.getRGB(), true);
        
        // Author
        if (!compactMode.getValue()) {
            String author = track.getInfo().author;
            if (author.length() > 25) author = author.substring(0, 22) + "...";
            context.drawText(mc.textRenderer, author, titleX, titleY + 12, 
                (textColor.getRGB() & 0x00FFFFFF) | 0xAA000000, false);
        }
        
        // Duration
        if (showDuration.getValue()) {
            String duration = formatTime(track.getPosition()) + " / " + formatTime(track.getDuration());
            int durationX = renderX + width - mc.textRenderer.getWidth(duration) - 8;
            int durationY = compactMode.getValue() ? renderY + 8 : renderY + height - 18;
            context.drawText(mc.textRenderer, duration, durationX, durationY, 
                (textColor.getRGB() & 0x00FFFFFF) | 0xCC000000, false);
        }
        
        // Progress bar
        if (showProgressBar.getValue()) {
            int barX = renderX + 8;
            int barY = renderY + height - 10;
            int barWidth = width - 16;
            int barHeight = 4;
            
            // Background
            RenderUtil.drawRoundedRect(context, barX, barY, barWidth, barHeight, 2, 0x33FFFFFF);
            
            // Progress with glow
            int progressWidth = (int) (barWidth * progressAnimation);
            if (progressWidth > 0) {
                // Glow effect
                if (enableGlow.getValue()) {
                    RenderUtil.drawGlow(context, barX - 1, barY - 1, progressWidth + 2, barHeight + 2, 10, 
                        (progressBarColor.getRGB() & 0x00FFFFFF) | 0x66000000);
                }
                
                // Main progress bar
                RenderUtil.drawRoundedRect(context, barX, barY, progressWidth, barHeight, 2, progressBarColor.getRGB());
                
                // Shine effect on top
                int shineColor = (0xFFFFFFFF & 0x00FFFFFF) | 0x44000000;
                RenderUtil.drawRoundedRect(context, barX + 1, barY, Math.max(0, progressWidth - 2), 1, 1, shineColor);
                
                // Animated pulse at the end
                if (progressWidth > 4) {
                    int pulseColor = (progressBarColor.getRGB() & 0x00FFFFFF) | 0xAA000000;
                    RenderUtil.drawRoundedRect(context, barX + progressWidth - 4, barY, 4, barHeight, 2, pulseColor);
                }
            }
        }
        
        // Controls
        if (showControls.getValue() && !compactMode.getValue()) {
            int controlY = renderY + height - 22;
            int controlX = renderX + 8;
            
            String playPause = audioManager.isPlaying() ? "⏸" : "▶";
            context.drawText(mc.textRenderer, "⏮", controlX, controlY, textColor.getRGB(), false);
            context.drawText(mc.textRenderer, playPause, controlX + 20, controlY, accent, false);
            context.drawText(mc.textRenderer, "⏭", controlX + 40, controlY, textColor.getRGB(), false);
        }
    }
    
    private int getMusicColor() {
        String mode = colorMode.getValue();
        
        if (mode.equals("Gradient")) {
            // Animated gradient
            float t = (System.currentTimeMillis() % 3000) / 3000.0f;
            return lerpColor(gradientStartColor.getRGB(), gradientEndColor.getRGB(), t);
        } else if (mode.equals("Theme")) {
            return com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
        } else {
            return accentColor.getRGB();
        }
    }
    
    private int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        
        int a = (int)(a1 + (a2 - a1) * t);
        int r = (int)(r1 + (r2 - r1) * t);
        int g = (int)(g1 + (g2 - g1) * t);
        int b = (int)(b1 + (b2 - b1) * t);
        
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    
    private void renderMinimal(DrawContext context, AudioTrack track, AudioPlayerManager audioManager) {
        String title = track.getInfo().title;
        if (title.length() > maxTitleLength.getValue().intValue()) {
            title = title.substring(0, maxTitleLength.getValue().intValue() - 3) + "...";
        }
        
        String text = "♪ " + title;
        int width = mc.textRenderer.getWidth(text) + 16;
        int height = 20;
        
        int renderX = (int) (x - (1 - slideAnimation) * 40);
        int renderY = y;
        
        // Background
        RenderUtil.drawRoundedRect(context, renderX, renderY, width, height, 6, backgroundColor.getRGB());
        
        // Text
        context.drawText(mc.textRenderer, text, renderX + 8, renderY + 6, textColor.getRGB(), true);
        
        // Progress indicator (small bar)
        if (showProgressBar.getValue()) {
            int barWidth = (int) (width * progressAnimation);
            RenderUtil.drawRoundedRect(context, renderX, renderY + height - 2, barWidth, 2, 1, progressBarColor.getRGB());
        }
    }
    
    private void renderClassic(DrawContext context, AudioTrack track, AudioPlayerManager audioManager) {
        int width = 200;
        int height = 50;
        
        int renderX = (int) (x - (1 - slideAnimation) * 50);
        int renderY = y;
        
        // Background
        RenderUtil.drawRoundedRect(context, renderX, renderY, width, height, 4, backgroundColor.getRGB());
        RenderUtil.drawRoundedRectOutline(context, renderX, renderY, width, height, 4, 1, accentColor.getRGB());
        
        // Title
        String title = track.getInfo().title;
        if (title.length() > 28) title = title.substring(0, 25) + "...";
        context.drawText(mc.textRenderer, "Now Playing:", renderX + 8, renderY + 8, accentColor.getRGB(), false);
        context.drawText(mc.textRenderer, title, renderX + 8, renderY + 20, textColor.getRGB(), true);
        
        // Progress bar
        if (showProgressBar.getValue()) {
            int barX = renderX + 8;
            int barY = renderY + 35;
            int barWidth = width - 16;
            int barHeight = 6;
            
            RenderUtil.drawRoundedRect(context, barX, barY, barWidth, barHeight, 3, 0x44FFFFFF);
            
            int progressWidth = (int) (barWidth * progressAnimation);
            if (progressWidth > 0) {
                RenderUtil.drawRoundedRect(context, barX, barY, progressWidth, barHeight, 3, progressBarColor.getRGB());
            }
        }
        
        // Duration
        if (showDuration.getValue()) {
            String duration = formatTime(track.getPosition()) + " / " + formatTime(track.getDuration());
            int durationX = renderX + width - mc.textRenderer.getWidth(duration) - 8;
            context.drawText(mc.textRenderer, duration, durationX, renderY + 8, 
                (textColor.getRGB() & 0x00FFFFFF) | 0xAA000000, false);
        }
    }
    
    private String formatTime(long milliseconds) {
        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
    
    private void renderDummyTrack(DrawContext context) {
        int renderX = x;
        int renderY = y;
        
        switch (displayMode.getValue()) {
            case "Glass":
            case "Modern":
                int width = compactMode.getValue() ? 180 : 240;
                int height = compactMode.getValue() ? 40 : 60;
                
                // Background with glow
                int bgColor = backgroundColor.getRGB();
                int accent = getMusicColor();
                int glowColor = (accent & 0x00FFFFFF) | 0x33000000;
                
                RenderUtil.drawGlow(context, renderX - 2, renderY - 2, width + 4, height + 4, 12, glowColor);
                RenderUtil.drawRoundedRect(context, renderX, renderY, width, height, 8, bgColor);
                RenderUtil.drawRoundedRectOutline(context, renderX, renderY, width, height, 8, 2, 
                    (accent & 0x00FFFFFF) | 0x88000000);
                
                // Music icon
                context.drawText(mc.textRenderer, "♪", renderX + 8, renderY + 8, accent, true);
                
                // Dummy text
                context.drawText(mc.textRenderer, "Song Title", renderX + 28, renderY + 8, textColor.getRGB(), true);
                if (!compactMode.getValue()) {
                    context.drawText(mc.textRenderer, "Artist Name", renderX + 28, renderY + 20, 
                        (textColor.getRGB() & 0x00FFFFFF) | 0xAA000000, false);
                }
                
                // Duration
                if (showDuration.getValue()) {
                    String duration = "1:23 / 3:45";
                    int durationX = renderX + width - mc.textRenderer.getWidth(duration) - 8;
                    int durationY = compactMode.getValue() ? renderY + 8 : renderY + height - 18;
                    context.drawText(mc.textRenderer, duration, durationX, durationY, 
                        (textColor.getRGB() & 0x00FFFFFF) | 0xCC000000, false);
                }
                
                // Progress bar
                if (showProgressBar.getValue()) {
                    int barX = renderX + 8;
                    int barY = renderY + height - 10;
                    int barWidth = width - 16;
                    int barHeight = 4;
                    
                    RenderUtil.drawRoundedRect(context, barX, barY, barWidth, barHeight, 2, 0x44FFFFFF);
                    RenderUtil.drawRoundedRect(context, barX, barY, barWidth / 3, barHeight, 2, progressBarColor.getRGB());
                }
                break;
                
            case "Minimal":
                String text = "♪ Song Title";
                int minWidth = mc.textRenderer.getWidth(text) + 16;
                int minHeight = 20;
                
                RenderUtil.drawRoundedRect(context, renderX, renderY, minWidth, minHeight, 6, backgroundColor.getRGB());
                context.drawText(mc.textRenderer, text, renderX + 8, renderY + 6, textColor.getRGB(), true);
                
                if (showProgressBar.getValue()) {
                    RenderUtil.drawRoundedRect(context, renderX, renderY + minHeight - 2, minWidth / 3, 2, 1, progressBarColor.getRGB());
                }
                break;
                
            case "Classic":
                int classicWidth = 200;
                int classicHeight = 50;
                
                // Simple black background
                context.fill(renderX, renderY, renderX + classicWidth, renderY + classicHeight, 0xC0000000);
                
                context.drawText(mc.textRenderer, "Now Playing:", renderX + 8, renderY + 8, 0xFFFFFFFF, false);
                context.drawText(mc.textRenderer, "Song Title", renderX + 8, renderY + 20, 0xFFFFFFFF, false);
                
                if (showProgressBar.getValue()) {
                    int barX = renderX + 8;
                    int barY = renderY + 35;
                    int barWidth = classicWidth - 16;
                    int barHeight = 6;
                    
                    context.fill(barX, barY, barX + barWidth, barY + barHeight, 0x44FFFFFF);
                    context.fill(barX, barY, barX + barWidth / 3, barY + barHeight, 0xFFFFFFFF);
                }
                break;
        }
    }
    
    public int getWidth() {
        switch (displayMode.getValue()) {
            case "Modern":
                return compactMode.getValue() ? 180 : 240;
            case "Minimal":
                return 150;
            case "Classic":
            default:
                return 200;
        }
    }
    
    public int getHeight() {
        switch (displayMode.getValue()) {
            case "Modern":
                return compactMode.getValue() ? 40 : 60;
            case "Minimal":
                return 20;
            case "Classic":
            default:
                return 50;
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
