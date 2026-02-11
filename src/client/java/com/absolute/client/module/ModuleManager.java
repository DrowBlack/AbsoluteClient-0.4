package com.absolute.client.module;

import com.absolute.client.module.impl.client.ClickGuiModule;
import com.absolute.client.module.impl.combat.*;
import com.absolute.client.module.impl.render.*;
import com.absolute.client.module.impl.movement.*;
import com.absolute.client.module.impl.hud.*;
import com.absolute.client.module.impl.misc.*;
import com.absolute.client.module.impl.games.*;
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
            com.absolute.client.util.RotationUtils.reset();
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
        modules.add(new KillAura());
        modules.add(new AutoCrystal());
        modules.add(new Sprint());
        modules.add(new Velocity());
        modules.add(new Step());
        modules.add(new com.absolute.client.module.impl.Flight());
        modules.add(new ESP());
        modules.add(new Fullbright());
        modules.add(new Speed());
        modules.add(new NoRotate());
        modules.add(new Xray());
        modules.add(new Chams());
        modules.add(new BlockESP());
        modules.add(new Criticals());
        modules.add(new AutoTotem());
        modules.add(new com.absolute.client.module.combat.CombatAimbotModule());
        
        // HUD Modules
        modules.add(new PositionHudModule());
        modules.add(new FpsHudModule());
        modules.add(new WatermarkHudModule());
        modules.add(new ArrayListHudModule());
        modules.add(new InventoryViewerHudModule());
        modules.add(new KeyStrokesHudModule());
        modules.add(new CpsCounterHudModule());
        modules.add(new LagNotifierHudModule());
        modules.add(new ArmorHudModule());
        modules.add(new PingHudModule());
        modules.add(new EntityListHudModule());
        modules.add(new ServerBrandHudModule());
        modules.add(new TotemCounterHudModule());
        modules.add(new SessionInfoHudModule());

        // Games Modules
        modules.add(new TetrisModule());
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