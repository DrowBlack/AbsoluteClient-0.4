package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

public class Chams extends Module {
    public static Chams INSTANCE;
    
    // Entity Settings
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting hostiles = new BooleanSetting("Hostiles", false);
    private final BooleanSetting passives = new BooleanSetting("Passives", false);
    private final BooleanSetting invisibles = new BooleanSetting("Invisibles", true);
    private final BooleanSetting items = new BooleanSetting("Items", false);
    private final BooleanSetting crystals = new BooleanSetting("Crystals", true);
    
    // Rendering Settings
    private final ModeSetting mode = new ModeSetting("Mode", "Both", "Fill", "Outline", "Both");
    private final NumberSetting opacity = new NumberSetting("Opacity", 80.0, 0.0, 255.0, 1.0);
    private final NumberSetting glowWidth = new NumberSetting("Glow Width", 5.0, 1.0, 15.0, 0.5);
    private final NumberSetting glowIntensity = new NumberSetting("Glow Intensity", 2.0, 0.5, 5.0, 0.1);
    
    // Color Settings
    private final ColorSetting entityColor = new ColorSetting("Entity Color", 0x6000FF00);
    
    // Friend Settings
    private final ModeSetting friendMode = new ModeSetting("Friend Mode", "Default", "Default", "Custom", "Sync");
    private final ColorSetting friendColor = new ColorSetting("Friend Color", 0x6055FFFF);
    
    // Damage Settings
    private final BooleanSetting damageModify = new BooleanSetting("Damage Modify", false);
    private final ColorSetting damageColor = new ColorSetting("Damage Color", 0xFFFF0000);
    
    // Effects
    private final BooleanSetting pulse = new BooleanSetting("Pulse", false);
    private final BooleanSetting shine = new BooleanSetting("Shine", false);

    public Chams() {
        super("Chams", "Renders entities through walls with shader effects", Category.RENDER, GLFW.GLFW_KEY_UNKNOWN);
        
        // Entity settings
        addSetting(players);
        addSetting(hostiles);
        addSetting(passives);
        addSetting(invisibles);
        addSetting(items);
        addSetting(crystals);
        
        // Rendering settings
        addSetting(mode);
        addSetting(opacity);
        addSetting(glowWidth);
        addSetting(glowIntensity);
        
        // Color settings
        addSetting(entityColor);
        
        // Friend settings
        addSetting(friendMode);
        addSetting(friendColor);
        
        // Damage settings
        addSetting(damageModify);
        addSetting(damageColor);
        
        // Effects
        addSetting(pulse);
        addSetting(shine);
        
        INSTANCE = this;
    }
    
    @Override
    public void onEnable() {
        // Module enabled
    }
    
    @Override
    public void onDisable() {
        // Module disabled
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;
    }

    public boolean isValidEntity(Entity entity) {
        EntityType<?> type = entity.getType();
        
        // Check players
        if (players.getValue() && type == EntityType.PLAYER) {
            return true;
        }
        
        // Check hostiles
        if (hostiles.getValue() && type.getSpawnGroup() == SpawnGroup.MONSTER) {
            return true;
        }
        
        // Check passives
        if (passives.getValue()) {
            SpawnGroup group = type.getSpawnGroup();
            if (group == SpawnGroup.CREATURE || 
                group == SpawnGroup.AMBIENT || 
                group == SpawnGroup.WATER_CREATURE || 
                group == SpawnGroup.WATER_AMBIENT ||
                group == SpawnGroup.AXOLOTLS) {
                return true;
            }
        }
        
        // Check invisibles
        if (invisibles.getValue() && entity.isInvisible()) {
            return true;
        }
        
        // Check items
        if (items.getValue() && (type == EntityType.ITEM || type == EntityType.ITEM_FRAME)) {
            return true;
        }
        
        // Check crystals
        if (crystals.getValue() && type == EntityType.END_CRYSTAL) {
            return true;
        }
        
        return false;
    }
    
    public Color getEntityColor(Entity entity) {
        // Check if damaged
        if (damageModify.getValue() && entity instanceof LivingEntity living && living.hurtTime > 0) {
            return new Color(damageColor.getValue(), true);
        }
        
        // Check if friend (for players)
        if (entity instanceof PlayerEntity) {
            // TODO: Implement friend system check
            // For now, use default entity color
        }
        
        Color color = new Color(entityColor.getValue(), true);
        
        // Apply pulse effect
        if (pulse.getValue()) {
            color = applyPulse(color);
        }
        
        // Apply shine effect
        if (shine.getValue()) {
            color = applyShine(color);
        }
        
        return color;
    }
    
    private Color applyPulse(Color color) {
        long time = System.currentTimeMillis();
        double pulse = (Math.sin(time / 500.0) + 1.0) / 2.0; // 0.0 to 1.0
        
        int alpha = color.getAlpha();
        int newAlpha = (int) (alpha * (0.5 + pulse * 0.5)); // Pulse between 50% and 100%
        
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), newAlpha);
    }
    
    private Color applyShine(Color color) {
        long time = System.currentTimeMillis();
        double shine = (Math.sin(time / 300.0) + 1.0) / 2.0 * 0.3; // 0 to 0.3
        
        int r = Math.min(255, (int)(color.getRed() * (1.0 + shine)));
        int g = Math.min(255, (int)(color.getGreen() * (1.0 + shine)));
        int b = Math.min(255, (int)(color.getBlue() * (1.0 + shine)));
        
        return new Color(r, g, b, color.getAlpha());
    }
    
    // Getters for mixin access
    public BooleanSetting getPlayers() { return players; }
    public BooleanSetting getHostiles() { return hostiles; }
    public BooleanSetting getPassives() { return passives; }
    public BooleanSetting getInvisibles() { return invisibles; }
    public BooleanSetting getItems() { return items; }
    public BooleanSetting getCrystals() { return crystals; }
    
    public ModeSetting getMode() { return mode; }
    public NumberSetting getOpacity() { return opacity; }
    public NumberSetting getGlowWidth() { return glowWidth; }
    public NumberSetting getGlowIntensity() { return glowIntensity; }
    
    public ColorSetting getEntityColor() { return entityColor; }
    public BooleanSetting getPulse() { return pulse; }
    public BooleanSetting getShine() { return shine; }
    
    public BooleanSetting getDamageModify() { return damageModify; }
    public ColorSetting getDamageColor() { return damageColor; }
}
