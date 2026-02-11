package com.absolute.client.module;

import com.absolute.client.module.impl.ClickGuiModule;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    public static final ModuleManager INSTANCE = new ModuleManager();
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        init();
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.LAST.register(context -> {
            for (Module module : modules) {
                if (module.isEnabled()) {
                    module.onRender3D(context.matrixStack());
                }
            }
        });

        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (Module module : modules) {
                if (module.isEnabled()) {
                    module.onTick();
                }
            }
        });
    }

    public void onPacketReceive(com.absolute.client.event.PacketEvent event) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onPacketReceive(event);
            }
        }
    }

    public void onPacketSend(com.absolute.client.event.PacketEvent event) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onPacketSend(event);
            }
        }
    }

    private void init() {
        modules.add(new ClickGuiModule());
        modules.add(new com.absolute.client.module.impl.NotificationsModule());
        modules.add(new com.absolute.client.module.impl.MusicPlayerModule());
        modules.add(new com.absolute.client.module.impl.KillAura());
        modules.add(new com.absolute.client.module.impl.CrystalAura());
        modules.add(new com.absolute.client.module.impl.Sprint());
        modules.add(new com.absolute.client.module.impl.Velocity());
        modules.add(new com.absolute.client.module.impl.Speed());
        modules.add(new com.absolute.client.module.impl.Flight());
        modules.add(new com.absolute.client.module.impl.NoRotate());
        modules.add(new com.absolute.client.module.impl.ESP());
        modules.add(new com.absolute.client.module.impl.Fullbright());
        modules.add(new com.absolute.client.module.impl.Xray());
        modules.add(new com.absolute.client.module.impl.Chams());
        modules.add(new com.absolute.client.module.impl.BlockESP());
        modules.add(new com.absolute.client.module.impl.Criticals());
        modules.add(new com.absolute.client.module.combat.CombatAimbotModule());
        
        // HUD Modules
        modules.add(new com.absolute.client.module.impl.PositionHudModule());
        modules.add(new com.absolute.client.module.impl.FpsHudModule());
        modules.add(new com.absolute.client.module.impl.WatermarkHudModule());
        modules.add(new com.absolute.client.module.impl.ArrayListHudModule());
        modules.add(new com.absolute.client.module.impl.InventoryViewerHudModule());
        modules.add(new com.absolute.client.module.impl.KeyStrokesHudModule());
        modules.add(new com.absolute.client.module.impl.CpsCounterHudModule());
        modules.add(new com.absolute.client.module.impl.LagNotifierHudModule());
        modules.add(new com.absolute.client.module.impl.ArmorHudModule());
        modules.add(new com.absolute.client.module.impl.PingHudModule());
        modules.add(new com.absolute.client.module.impl.EntityListHudModule());
        modules.add(new com.absolute.client.module.impl.ServerBrandHudModule());
        modules.add(new com.absolute.client.module.impl.TotemCounterHudModule());
        modules.add(new com.absolute.client.module.impl.SessionInfoHudModule());
        
        // Games Modules
        modules.add(new com.absolute.client.module.impl.TetrisModule());
        modules.add(new com.absolute.client.module.impl.SnakeModule());
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getModulesByCategory(Category category) {
        return modules.stream().filter(m -> m.getCategory() == category).collect(Collectors.toList());
    }

    public void onKeyPress(int key) {
        for (Module module : modules) {
            if (module.getKey() == key) {
                module.toggle();
            }
        }
    }

    public boolean isEnabled(Class<? extends Module> clazz) {
        return modules.stream().filter(m -> m.getClass().equals(clazz)).anyMatch(Module::isEnabled);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> clazz) {
        return (T) modules.stream().filter(m -> m.getClass().equals(clazz)).findFirst().orElse(null);
    }
}