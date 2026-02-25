package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class GifHudModule extends Module {
    private final ModeSetting gifType;
    private final NumberSetting frameDelay;
    private final NumberSetting scale;
    
    private int x = 100;
    private int y = 100;
    private int currentFrame = 0;
    private long lastFrameTime = 0;
    
    // Frame paths
    private static final String[] MIKU_FRAMES = {
        "gif/miku/frame_1.png",
        "gif/miku/frame_2.png",
        "gif/miku/frame_3.png",
        "gif/miku/frame_4.png",
        "gif/miku/frame_5.png",
        "gif/miku/frame_6.png",
        "gif/miku/frame_7.png",
        "gif/miku/frame_8.png",
        "gif/miku/frame_9.png"
    };
    
    private static final String[] NOVOURA_FRAMES = {
        "gif/novoura/frame_1.png",
        "gif/novoura/frame_2.png",
        "gif/novoura/frame_3.png",
        "gif/novoura/frame_4.png"
    };
    
    public GifHudModule() {
        super("GIF", "Displays animated GIF frames", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.gifType = new ModeSetting("GIF Type", "Miku", "Miku", "Novoura");
        this.frameDelay = new NumberSetting("Frame Delay", 100, 50, 500, 10);
        this.scale = new NumberSetting("Scale", 0.1, 0.05, 1.0, 0.05);
        
        addSetting(gifType);
        addSetting(frameDelay);
        addSetting(scale);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        // Get current frame array based on selected GIF type
        String[] frames = gifType.is("Miku") ? MIKU_FRAMES : NOVOURA_FRAMES;
        
        // Update frame based on time
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastFrameTime >= frameDelay.getValue().longValue()) {
            currentFrame = (currentFrame + 1) % frames.length;
            lastFrameTime = currentTime;
        }
        
        // Get current frame texture
        Identifier texture = Identifier.of("absoluteclient", frames[currentFrame]);
        
        // Calculate dimensions - actual frame size is 1024x1024
        int frameWidth = 1024;
        int frameHeight = 1024;
        double scaleValue = scale.getValue().doubleValue();
        int scaledWidth = (int)(frameWidth * scaleValue);
        int scaledHeight = (int)(frameHeight * scaleValue);
        
        // Render the frame
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        
        context.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, texture, x, y, 0, 0, scaledWidth, scaledHeight, scaledWidth, scaledHeight);
        
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        context.getMatrices().pop();
    }
    
    public int getWidth() {
        double scaleValue = scale.getValue().doubleValue();
        return (int)(1024 * scaleValue);
    }
    
    public int getHeight() {
        double scaleValue = scale.getValue().doubleValue();
        return (int)(1024 * scaleValue);
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() {
        return 100;
    }
    
    public int getDefaultY() {
        return 100;
    }
}
