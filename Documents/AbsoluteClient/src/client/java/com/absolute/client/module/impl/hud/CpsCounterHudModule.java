package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class CpsCounterHudModule extends Module {
    private final ColorSetting color;
    private final BooleanSetting showBoth;
    private int x = 5;
    private int y = 50;
    
    private final List<Long> leftClicks = new ArrayList<>();
    private final List<Long> rightClicks = new ArrayList<>();
    
    public CpsCounterHudModule() {
        super("CPS Counter", "Shows clicks per second", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.color = new ColorSetting("Color", 0xFFFFFFFF);
        this.showBoth = new BooleanSetting("Show Both", true);
        
        addSetting(color);
        addSetting(showBoth);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        
        long currentTime = System.currentTimeMillis();
        
        // Remove clicks older than 1 second
        leftClicks.removeIf(time -> currentTime - time > 1000);
        rightClicks.removeIf(time -> currentTime - time > 1000);
    }
    
    public void onLeftClick() {
        if (isEnabled()) {
            leftClicks.add(System.currentTimeMillis());
        }
    }
    
    public void onRightClick() {
        if (isEnabled()) {
            rightClicks.add(System.currentTimeMillis());
        }
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        int leftCps = leftClicks.size();
        int rightCps = rightClicks.size();
        
        String text;
        if (showBoth.getValue()) {
            text = String.format("CPS: %d | %d", leftCps, rightCps);
        } else {
            text = String.format("CPS: %d", leftCps);
        }
        
        context.drawText(mc.textRenderer, text, x, y, color.getRGB(), true);
    }
    
    public int getWidth() {
        return mc.textRenderer.getWidth("CPS: 99 | 99");
    }
    
    public int getHeight() {
        return mc.textRenderer.fontHeight;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 50; }
}
