package com.absolute.client.module;

import com.absolute.client.util.render.Render2DEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

public class HudElement extends Module {
    private float x, y;
    private float width, height;
    private float dragX, dragY;
    private boolean mouseState = false;
    private boolean mouseButton = false;

    // Simple position setting for now, can be expanded to a full Setting object if needed
    // In ThunderHack this is a Setting<PositionSetting>
    // We will just store x/y as normalized 0-1 values relative to screen size
    private float normalizedX = 0.5f;
    private float normalizedY = 0.5f;

    public HudElement(String name, String description, int width, int height) {
        super(name, description, Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        this.width = width;
        this.height = height;
    }

    public void onRender2D(DrawContext context) {
        // Update position based on normalized coordinates
        x = mc.getWindow().getScaledWidth() * normalizedX;
        y = mc.getWindow().getScaledHeight() * normalizedY;
        
        // Handle dragging if in ChatScreen or HudEditor (if we had one open)
        // For now just ChatScreen as a debug/edit mode
        if (mc.currentScreen instanceof ChatScreen || mc.currentScreen instanceof com.absolute.client.hud.core.HudEditorScreen) {
             handleDragging(context);
        }

        // Render the element content
        onRender(context);
    }

    public void onRender(DrawContext context) {
        // To be implemented by subclasses
    }

    private void handleDragging(DrawContext context) {
        // Check if mouse is clicked
        boolean isClicking = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;
        
        // Calculate mouse position
        double mouseX = mc.mouse.getX() * mc.getWindow().getScaledWidth() / (double)mc.getWindow().getWidth();
        double mouseY = mc.mouse.getY() * mc.getWindow().getScaledHeight() / (double)mc.getWindow().getHeight();

        if (isClicking && !mouseState) {
            // Started clicking
            if (isHovering(mouseX, mouseY)) {
                dragX = (float) (mouseX - x);
                dragY = (float) (mouseY - y);
                mouseButton = true;
            }
        } else if (!isClicking) {
            mouseButton = false;
        }

        if (mouseButton) {
            // Dragging
            float newX = (float) (mouseX - dragX);
            float newY = (float) (mouseY - dragY);
            
            // Normalize and clamp
            normalizedX = MathHelper.clamp(newX / mc.getWindow().getScaledWidth(), 0f, 1f);
            normalizedY = MathHelper.clamp(newY / mc.getWindow().getScaledHeight(), 0f, 1f);
        }
        
        mouseState = isClicking;

        // Draw outline if hovering or dragging
        if (isHovering(mouseX, mouseY) || mouseButton) {
           Render2DEngine.drawRound(context.getMatrices(), x, y, width, height, 2, new Color(255, 255, 255, 60));
        }
    }

    public boolean isHovering(double mouseX, double mouseY) {
         return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }
    
    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }
    
    public void setWidth(float width) { this.width = width; }
    public void setHeight(float height) { this.height = height; }
}
