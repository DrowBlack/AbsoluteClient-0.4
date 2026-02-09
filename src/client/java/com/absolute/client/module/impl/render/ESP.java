package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.util.RenderUtils;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class ESP extends Module {
    public static ESP INSTANCE;
    public final BooleanSetting players = new BooleanSetting("Players", true);
    public final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    public final ColorSetting color = new ColorSetting("Color", 0xFF800080); // ARGB

    public ESP() {
        super("ESP", "Highlights entities through walls", Category.RENDER, GLFW.GLFW_KEY_UNKNOWN);
        INSTANCE = this;
        addSetting(players);
        addSetting(mobs);
        addSetting(color);
    }
    
    // We don't need onRender3D for Glowing ESP (handled by Mixin)
    // But we might want Box ESP too? User asked for "Outer Line" (Glowing).
    // So we can remove onRender3D or keep it for Box ESP option?
    // User said "ESP çalışmıyor ... en dışta bir çizgi çeksin outline olarak".
    // This implies they WANT the outline, replacing the box? Or in addition?
    // Usually Outline is preferred. I'll comment out Box ESP to save performance/visual clutter.
    
    @Override
    public void onRender3D(MatrixStack matrices) {
        // Box ESP disabled in favor of Glowing/Outline
    }
}
