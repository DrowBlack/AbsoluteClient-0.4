package com.absolute.client.module;

import com.absolute.client.settings.Setting;
import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    private final String name;
    private final String description;
    private final Category category;
    private int key;
    private boolean enabled;
    private final List<Setting<?>> settings = new ArrayList<>();

    public boolean expanded;
    public float expandAnim;
    public boolean binding;
    public String bind = "-";
    
    public Module(String name, String description, Category category, int key) {
        this.name = name;
        this.description = description;
        this.category = category;
        if (name.equals("ClickGUI")) {
            this.key = key;
            this.bind = "RIGHT SHIFT";
        } else {
            this.key = 0;
            this.bind = "-";
        }
    }

    public void toggle() {
        if (enabled)
            disable();
        else
            enable();
    }

    public void enable() {
        enabled = true;
        onEnable();
        
        // Play enable sound
        try {
            com.absolute.client.module.impl.client.SoundsModule sounds = 
                com.absolute.client.module.impl.client.SoundsModule.getInstance();
            if (sounds != null) {
                sounds.playEnableSound();
            }
        } catch (Exception ignored) {}
        
        // Notify
        try {
            com.absolute.client.module.impl.client.NotificationsModule notif = com.absolute.client.module.impl.client.NotificationsModule.getInstance();
            if (notif != null) {
                notif.onModuleToggle(this, true);
            }
        } catch (Exception ignored) {}
    }

    public void disable() {
        enabled = false;
        onDisable();
        
        // Play disable sound
        try {
            com.absolute.client.module.impl.client.SoundsModule sounds = 
                com.absolute.client.module.impl.client.SoundsModule.getInstance();
            if (sounds != null) {
                sounds.playDisableSound();
            }
        } catch (Exception ignored) {}
        
        // Notify
        try {
            com.absolute.client.module.impl.client.NotificationsModule notif = com.absolute.client.module.impl.client.NotificationsModule.getInstance();
            if (notif != null) {
                notif.onModuleToggle(this, false);
            }
        } catch (Exception ignored) {}
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void onTick() {
    }

    public void onPacketReceive(com.absolute.client.event.PacketEvent event) {
    }

    public void onPacketSend(com.absolute.client.event.PacketEvent event) {
    }

    public void onRender3D(net.minecraft.client.util.math.MatrixStack matrices) {
    }
    
    public void onRender3D(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext context) {
    }
    
    public void onRender2D(net.minecraft.client.gui.DrawContext context, float tickDelta) {
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public int getKey() {
        return key;
    }

    public void setKey(int key) {
        // HUD modülleri keybind alamaz
        if (this.category == Category.HUD) {
            return;
        }
        this.key = key;
    }

    public boolean isEnabled() {
        return enabled;
    }

    protected void addSetting(Setting<?> setting) {
        settings.add(setting);
    }

    public List<Setting<?>> getSettings() {
        return settings;
    }
}
