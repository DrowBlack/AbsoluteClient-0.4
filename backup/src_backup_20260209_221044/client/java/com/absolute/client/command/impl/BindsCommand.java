package com.absolute.client.command.impl;

import com.absolute.client.command.Command;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import org.lwjgl.glfw.GLFW;

public class BindsCommand extends Command {
    public BindsCommand() {
        super("Binds", "Manage keybinds (Usage: >Binds clear)");
    }

    @Override
    public void execute(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("clear")) {
            for (Module module : ModuleManager.INSTANCE.getModules()) {
                module.setKey(GLFW.GLFW_KEY_UNKNOWN);
            }
            print("All keybinds cleared.");
        } else {
            print("Usage: >Binds clear");
            // List binds
            for (Module module : ModuleManager.INSTANCE.getModules()) {
                if (module.getKey() != GLFW.GLFW_KEY_UNKNOWN) {
                    print(module.getName() + ": " + getKeyName(module.getKey()));
                }
            }
        }
    }

    private String getKeyName(int key) {
        String name = GLFW.glfwGetKeyName(key, 0);
        return name != null ? name.toUpperCase() : "Key " + key;
    }
}
