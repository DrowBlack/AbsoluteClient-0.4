package com.absolute.client.module;

import com.absolute.client.module.impl.ClickGuiModule;
import com.absolute.client.module.impl.StorageESP;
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

    private void init() {
        modules.add(new ClickGuiModule());
        modules.add(new com.absolute.client.module.impl.KillAura());
        modules.add(new com.absolute.client.module.impl.ESP());
        modules.add(new StorageESP());
        modules.add(new com.absolute.client.module.impl.Fullbright());
        modules.add(new com.absolute.client.module.impl.Xray());
        modules.add(new com.absolute.client.module.impl.Chams());
        modules.add(new com.absolute.client.module.impl.BlockESP());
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
}