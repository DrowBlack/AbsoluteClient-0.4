package com.absolute.client.command.impl;

import com.absolute.client.command.Command;
import com.absolute.client.config.ConfigManager;
import java.util.List;

public class PresetCommand extends Command {
    public PresetCommand() {
        super("preset", "Manage configuration presets (save, load, list, delete)");
    }

    @Override
    public void execute(String[] args) {
        if (args.length == 0) {
            print("Usage: preset <save|load|list|delete> [name]");
            return;
        }

        String action = args[0].toLowerCase();
        
        if (action.equals("list")) {
            List<String> configs = ConfigManager.INSTANCE.listConfigs();
            if (configs.isEmpty()) {
                print("No presets found.");
            } else {
                print("Available presets:");
                for (String name : configs) {
                    print(" - " + name);
                }
            }
            return;
        }

        if (args.length < 2) {
            print("Usage: preset " + action + " <name>");
            return;
        }

        String name = args[1];

        switch (action) {
            case "save":
                if (ConfigManager.INSTANCE.saveConfig(name)) {
                    print("Preset '" + name + "' saved successfully.");
                } else {
                    print("Failed to save preset '" + name + "'.");
                }
                break;
            case "load":
                if (ConfigManager.INSTANCE.loadConfig(name)) {
                    print("Preset '" + name + "' loaded successfully.");
                } else {
                    print("Failed to load preset '" + name + "'. Make sure it exists.");
                }
                break;
            case "delete":
                if (ConfigManager.INSTANCE.deleteConfig(name)) {
                    print("Preset '" + name + "' deleted successfully.");
                } else {
                    print("Failed to delete preset '" + name + "'. Make sure it exists.");
                }
                break;
            default:
                print("Unknown action: " + action);
                print("Usage: preset <save|load|list|delete> [name]");
        }
    }
}
