package com.absolute.client.command;

import com.absolute.client.command.impl.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CommandManager {
    public static final CommandManager INSTANCE = new CommandManager();
    private final List<Command> commands = new ArrayList<>();
    public final String PREFIX = ">";

    public CommandManager() {
        init();
    }

    private void init() {
        // Register commands here
        commands.add(new ModuleCommand());
        commands.add(new HelpCommand());
        commands.add(new BindsCommand());
        commands.add(new PresetCommand());
        commands.add(new FolderCommand());
        commands.add(new ProxyCommand());
    }

    public List<Command> getCommands() {
        return commands;
    }

    public void registerModuleCommands() {
        for (com.absolute.client.module.Module module : com.absolute.client.module.ModuleManager.INSTANCE.getModules()) {
            commands.add(new Command(module.getName(), "Manage " + module.getName()) {
                @Override
                public void execute(String[] args) {
                    if (args.length == 0) {
                        module.toggle();
                        print(module.getName() + " toggled " + (module.isEnabled() ? "ON" : "OFF"));
                        return;
                    }
                    
                    String settingName = args[0];
                    if (settingName.equalsIgnoreCase("Enabled") || settingName.equalsIgnoreCase("on")) {
                        if (!module.isEnabled()) module.toggle();
                        print(module.getName() + " Enabled");
                        return;
                    }
                    if (settingName.equalsIgnoreCase("Disabled") || settingName.equalsIgnoreCase("off")) {
                        if (module.isEnabled()) module.toggle();
                        print(module.getName() + " Disabled");
                        return;
                    }
                    
                    com.absolute.client.settings.Setting<?> setting = module.getSettings().stream()
                        .filter(s -> s.getName().equalsIgnoreCase(settingName.replace("_", " ")))
                        .findFirst()
                        .orElse(null);
                        
                    if (setting == null) {
                        print("Setting '" + settingName + "' not found.");
                        return;
                    }
                    
                    if (args.length < 2) {
                        print(setting.getName() + ": " + setting.getValue());
                        return;
                    }
                    
                    String valueStr = args[1];
                    try {
                        if (setting instanceof com.absolute.client.settings.BooleanSetting) {
                            ((com.absolute.client.settings.BooleanSetting) setting).setValue(Boolean.parseBoolean(valueStr));
                             print(setting.getName() + " set to " + setting.getValue());
                        } else if (setting instanceof com.absolute.client.settings.NumberSetting) {
                            ((com.absolute.client.settings.NumberSetting) setting).setValue(Double.parseDouble(valueStr));
                             print(setting.getName() + " set to " + setting.getValue());
                        } else if (setting instanceof com.absolute.client.settings.ModeSetting) {
                             ((com.absolute.client.settings.ModeSetting) setting).setValue(valueStr);
                             print(setting.getName() + " set to " + setting.getValue());
                        }
                    } catch (Exception e) {
                        print("Invalid value for " + setting.getName());
                    }
                }
            });
        }
    }

    public boolean processCommand(String message) {
        if (!message.startsWith(PREFIX)) return false;

        String[] parts = message.substring(PREFIX.length()).split(" ");
        if (parts.length > 0) {
            String commandName = parts[0];
            String[] args = Arrays.copyOfRange(parts, 1, parts.length);

            for (Command command : commands) {
                if (command.getName().equalsIgnoreCase(commandName)) {
                    command.execute(args);
                    return true;
                }
            }
            // If module command is not explicit, try to find a module with that name
            // Actually, let's make a generic processor or just rely on 'ModuleCommand' handling module names?
            // User asked for ">ClickGui Enabled", so "ClickGui" acts as the command?
            // Or ">Module Action". The user example ">ClickGui Enabled" suggests the module name IS the command.
            // But implementing a command for every module is tedious.
            // Better: Check if the first word is a module name. If so, treat it as a command.
            
            // Let's implement dynamic command dispatch for modules in ModuleCommand or here.
            // I'll add a generic fallback here.
            
             // Check if it's a module
             com.absolute.client.module.Module module = com.absolute.client.module.ModuleManager.INSTANCE.getModules().stream()
                 .filter(m -> m.getName().equalsIgnoreCase(commandName))
                 .findFirst()
                 .orElse(null);
             
             if (module != null) {
                 new ModuleCommand().execute(parts); // Re-use ModuleCommand logic but passing full parts including module name
                 return true;
             }
        }
        return false;
    }
}
