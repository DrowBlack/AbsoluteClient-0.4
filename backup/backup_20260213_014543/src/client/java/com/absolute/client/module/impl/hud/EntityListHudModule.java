package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EntityListHudModule extends Module {
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);
    private final com.absolute.client.settings.BooleanSetting useThemeColor = new com.absolute.client.settings.BooleanSetting("Use Theme Color", false);
    private final NumberSetting range = new NumberSetting("Range", 32, 16, 128, 1);
    private final BooleanSetting showPlayers = new BooleanSetting("Show Players", true);
    private final BooleanSetting showMobs = new BooleanSetting("Show Mobs", true);
    private final BooleanSetting showAnimals = new BooleanSetting("Show Animals", false);
    
    private int x = 10;
    private int y = 400;
    private int width = 120;
    private int height = 60;
    
    public EntityListHudModule() {
        super("EntityList", "Shows nearby entities", Category.HUD, org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN);
        addSetting(useThemeColor);
        addSetting(color);
        addSetting(range);
        addSetting(showPlayers);
        addSetting(showMobs);
        addSetting(showAnimals);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (mc.player == null || mc.world == null) return;
        
        List<Entity> entities = new ArrayList<>();
        
        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (mc.player.distanceTo(entity) > range.getValue()) continue;
            
            if (entity instanceof PlayerEntity && showPlayers.getValue()) {
                entities.add(entity);
            } else if (entity instanceof Monster && showMobs.getValue()) {
                entities.add(entity);
            } else if (entity instanceof PassiveEntity && showAnimals.getValue()) {
                entities.add(entity);
            }
        }
        
        entities.sort(Comparator.comparingDouble(e -> mc.player.distanceTo(e)));
        
        int maxDisplay = 10;
        int displayCount = Math.min(entities.size(), maxDisplay);
        
        width = 120;
        height = 14 + displayCount * 10;
        
        // Background
        context.fill(x, y, x + width, y + height, 0x88000000);
        
        // Title
        int titleColor = useThemeColor.getValue() ? com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : color.getRGB();
        context.drawText(mc.textRenderer, "Nearby Entities", x + 2, y + 2, titleColor, true);
        
        // Entity list
        int yOffset = 14;
        for (int i = 0; i < displayCount; i++) {
            Entity entity = entities.get(i);
            String name = entity.getName().getString();
            int distance = (int)mc.player.distanceTo(entity);
            
            int entityColor = 0xFFFFFFFF;
            if (entity instanceof PlayerEntity) entityColor = 0xFF00FFFF;
            else if (entity instanceof Monster) entityColor = 0xFFFF0000;
            else if (entity instanceof PassiveEntity) entityColor = 0xFF00FF00;
            
            String text = name + " (" + distance + "m)";
            if (mc.textRenderer.getWidth(text) > width - 4) {
                text = name.substring(0, Math.min(name.length(), 10)) + "... (" + distance + "m)";
            }
            
            context.drawText(mc.textRenderer, text, x + 2, y + yOffset, entityColor, true);
            yOffset += 10;
        }
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
