package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class ESP extends Module {
    public static ESP INSTANCE;
    
    private final BooleanSetting showPlayers = new BooleanSetting("Players", true);
    private final BooleanSetting showHostileMobs = new BooleanSetting("Hostile Mobs", true);
    private final BooleanSetting showPassiveMobs = new BooleanSetting("Passive Mobs", true);
    
    private final ColorSetting playerColor = new ColorSetting("Player Color", 0xFFFF0000);
    private final ColorSetting hostileMobColor = new ColorSetting("Hostile Color", 0xFFFF8800);
    private final ColorSetting passiveMobColor = new ColorSetting("Passive Color", 0xFF00FF00);

    public ESP() {
        super("ESP", "Renders bounding boxes around entities", Category.RENDER, GLFW.GLFW_KEY_UNKNOWN);
        INSTANCE = this;
        
        addSetting(showPlayers);
        addSetting(showHostileMobs);
        addSetting(showPassiveMobs);
        addSetting(playerColor);
        addSetting(hostileMobColor);
        addSetting(passiveMobColor);
    }
    
    public BooleanSetting getShowPlayers() {
        return showPlayers;
    }
    
    public BooleanSetting getShowHostileMobs() {
        return showHostileMobs;
    }
    
    public BooleanSetting getShowPassiveMobs() {
        return showPassiveMobs;
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;
        
        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            
            boolean shouldRender = false;
            int color = 0xFFFFFFFF;
            
            if (entity instanceof PlayerEntity && showPlayers.getValue()) {
                shouldRender = true;
                color = playerColor.getValue();
            } else if (entity instanceof Monster && showHostileMobs.getValue()) {
                shouldRender = true;
                color = hostileMobColor.getValue();
            } else if (entity instanceof PassiveEntity && showPassiveMobs.getValue()) {
                shouldRender = true;
                color = passiveMobColor.getValue();
            }
            
            if (shouldRender) {
                Box box = entity.getBoundingBox();
                if (box != null) {
                    box = box.offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);
                    
                    float r = ((color >> 16) & 0xFF) / 255.0f;
                    float g = ((color >> 8) & 0xFF) / 255.0f;
                    float b = (color & 0xFF) / 255.0f;
                    float a = ((color >> 24) & 0xFF) / 255.0f;
                    
                    if (a == 0) a = 1.0f;
                    
                    RenderUtil.drawBox(matrices, box, r, g, b, a);
                }
            }
        }
    }
}
