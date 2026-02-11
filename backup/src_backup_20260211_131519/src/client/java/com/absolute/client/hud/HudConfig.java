package com.absolute.client.hud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class HudConfig {
    private static final Path CONFIG_FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("absolute-client-hud.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    
    public void save(List<HudElement> elements) {
        try {
            JsonObject root = new JsonObject();
            JsonArray elementsArray = new JsonArray();
            
            for (HudElement element : elements) {
                JsonObject elementObj = new JsonObject();
                elementObj.addProperty("name", element.getName());
                elementObj.addProperty("enabled", element.isEnabled());
                elementObj.addProperty("x", element.getX());
                elementObj.addProperty("y", element.getY());
                elementsArray.add(elementObj);
            }
            
            root.add("elements", elementsArray);
            
            String json = GSON.toJson(root);
            Files.writeString(CONFIG_FILE, json);
        } catch (IOException e) {
            System.err.println("Failed to save HUD config: " + e.getMessage());
        }
    }
    
    public void load(List<HudElement> elements) {
        if (!Files.exists(CONFIG_FILE)) {
            return;
        }
        
        try {
            String json = Files.readString(CONFIG_FILE);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            
            if (!root.has("elements")) {
                return;
            }
            
            JsonArray elementsArray = root.getAsJsonArray("elements");
            
            for (int i = 0; i < elementsArray.size(); i++) {
                JsonObject elementObj = elementsArray.get(i).getAsJsonObject();
                String name = elementObj.get("name").getAsString();
                
                // Find matching element
                for (HudElement element : elements) {
                    if (element.getName().equals(name)) {
                        element.setEnabled(elementObj.get("enabled").getAsBoolean());
                        element.setPosition(
                            elementObj.get("x").getAsInt(),
                            elementObj.get("y").getAsInt()
                        );
                        break;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load HUD config: " + e.getMessage());
            System.err.println("Using default positions and states");
        }
    }
}
