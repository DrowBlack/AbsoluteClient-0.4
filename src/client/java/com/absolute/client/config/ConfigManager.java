package com.absolute.client.config;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.settings.*;
import com.grack.nanojson.*;
import net.minecraft.client.MinecraftClient;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    public static final ConfigManager INSTANCE = new ConfigManager();
    private final File configDir;

    public ConfigManager() {
        File mcDir = MinecraftClient.getInstance().runDirectory;
        // Use "AbsoluteClient" folder in game directory
        File clientDir = new File(mcDir, "AbsoluteClient"); 
        configDir = new File(clientDir, "configs");
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
    }

    public File getConfigDir() {
        return configDir;
    }

    public boolean saveConfig(String name) {
        File file = new File(configDir, name + ".json");
        try {
            JsonObject root = new JsonObject();
            
            // Metadata
            root.put("version", "1.0");
            root.put("timestamp", System.currentTimeMillis());

            // Modules
            JsonObject modulesObj = new JsonObject();
            for (Module module : ModuleManager.INSTANCE.getModules()) {
                JsonObject moduleObj = new JsonObject();
                
                // Basic properties
                moduleObj.put("enabled", module.isEnabled());
                moduleObj.put("key", module.getKey());
                
                // HUD positions (via reflection)
                if (module.getCategory() == Category.HUD) {
                    try {
                        Integer x = (Integer) module.getClass().getMethod("getX").invoke(module);
                        Integer y = (Integer) module.getClass().getMethod("getY").invoke(module);
                        if (x != null) moduleObj.put("hud_x", x);
                        if (y != null) moduleObj.put("hud_y", y);
                    } catch (Exception ignored) {
                        // Module might not have getX/getY
                    }
                }

                // Settings
                JsonObject settingsObj = new JsonObject();
                for (Setting<?> setting : module.getSettings()) {
                    if (setting instanceof BooleanSetting) {
                        settingsObj.put(setting.getName(), ((BooleanSetting) setting).getValue());
                    } else if (setting instanceof NumberSetting) {
                        settingsObj.put(setting.getName(), ((NumberSetting) setting).getValue());
                    } else if (setting instanceof ModeSetting) {
                        settingsObj.put(setting.getName(), ((ModeSetting) setting).getValue());
                    } else if (setting instanceof StringSetting) {
                        settingsObj.put(setting.getName(), ((StringSetting) setting).getValue());
                    } else if (setting instanceof ColorSetting) {
                        settingsObj.put(setting.getName(), ((ColorSetting) setting).getRGB());
                    }
                }
                
                if (!settingsObj.isEmpty()) {
                    moduleObj.put("settings", settingsObj);
                }
                
                modulesObj.put(module.getName(), moduleObj);
            }
            
            root.put("modules", modulesObj);

            // Write to file
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(JsonWriter.string(root)); // Pretty print not supported directly in nanojson? check docs if needed. 
                // NanoJson doesn't have pretty print built-in easily accessible in simple call, but saving as compact JSON is fine.
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean loadConfig(String name) {
        File file = new File(configDir, name + ".json");
        if (!file.exists()) return false;

        try {
            String jsonContent = new String(Files.readAllBytes(file.toPath()));
            JsonObject root = JsonParser.object().from(jsonContent);
            
            if (root.has("modules")) {
                JsonObject modulesObj = root.getObject("modules");
                
                for (String moduleName : modulesObj.keySet()) {
                    Module module = getModuleByName(moduleName);
                    if (module != null) {
                        JsonObject moduleObj = modulesObj.getObject(moduleName);
                        
                        // Load enabled state
                        if (moduleObj.has("enabled")) {
                            boolean enabled = moduleObj.getBoolean("enabled");
                            if (module.isEnabled() != enabled) {
                                module.toggle(); // Use toggle to ensure onEnable/onDisable are called
                            }
                        }
                        
                        // Load keybind
                        if (moduleObj.has("key")) {
                            module.setKey(moduleObj.getInt("key"));
                        }
                        
                        // Load HUD positions
                        if (module.getCategory() == Category.HUD) {
                            if (moduleObj.has("hud_x") && moduleObj.has("hud_y")) {
                                int x = moduleObj.getInt("hud_x");
                                int y = moduleObj.getInt("hud_y");
                                try {
                                    module.getClass().getMethod("setPosition", int.class, int.class).invoke(module, x, y);
                                } catch (Exception ignored) {}
                            }
                        }
                        
                        // Load Settings
                        if (moduleObj.has("settings")) {
                            JsonObject settingsObj = moduleObj.getObject("settings");
                            for (Setting<?> setting : module.getSettings()) {
                                if (settingsObj.has(setting.getName())) {
                                    try {
                                        if (setting instanceof BooleanSetting) {
                                            ((BooleanSetting) setting).setValue(settingsObj.getBoolean(setting.getName()));
                                        } else if (setting instanceof NumberSetting) {
                                            ((NumberSetting) setting).setValue(settingsObj.getDouble(setting.getName()));
                                        } else if (setting instanceof ModeSetting) {
                                            ((ModeSetting) setting).setValue(settingsObj.getString(setting.getName()));
                                        } else if (setting instanceof StringSetting) {
                                            ((StringSetting) setting).setValue(settingsObj.getString(setting.getName()));
                                        } else if (setting instanceof ColorSetting) {
                                            ((ColorSetting) setting).setColor(settingsObj.getInt(setting.getName()));
                                        }
                                    } catch (Exception e) {
                                        System.err.println("Error loading setting " + setting.getName() + " for module " + module.getName());
                                    }
                                }
                            }
                        }
                    }
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<String> listConfigs() {
        List<String> verifyConfigs = new ArrayList<>();
        File[] files = configDir.listFiles((dir, name) -> name.endsWith(".json"));
        if (files != null) {
            for (File file : files) {
                verifyConfigs.add(file.getName().replace(".json", ""));
            }
        }
        return verifyConfigs;
    }
    
    public boolean deleteConfig(String name) {
        File file = new File(configDir, name + ".json");
        return file.exists() && file.delete();
    }

    private Module getModuleByName(String name) {
        return ModuleManager.INSTANCE.getModules().stream()
                .filter(m -> m.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}
