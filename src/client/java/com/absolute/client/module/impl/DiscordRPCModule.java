package com.absolute.client.module.impl;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.discord.DiscordRPC;
import org.lwjgl.glfw.GLFW;

public class DiscordRPCModule extends Module {
    private final BooleanSetting showServer;
    private final BooleanSetting showDimension;
    private final ModeSetting detailsMode;
    private final ModeSetting logoMode;
    private long lastUpdate = 0;
    
    public DiscordRPCModule() {
        super("DiscordRPC", "Shows your game status on Discord", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
        
        showServer = new BooleanSetting("Show Server", true);
        showDimension = new BooleanSetting("Show Dimension", true);
        detailsMode = new ModeSetting("Details", "Playing Minecraft", "Playing Minecraft", "Using Absolute Client", "Custom");
        logoMode = new ModeSetting("Logo", "Minecraft", "Minecraft", "Absolute Client", "Custom");
        
        addSetting(showServer);
        addSetting(showDimension);
        addSetting(detailsMode);
        addSetting(logoMode);
    }
    
    @Override
    public void onEnable() {
        DiscordRPC.init();
        if (DiscordRPC.isConnected()) {
            updatePresence();
        }
    }
    
    @Override
    public void onDisable() {
        DiscordRPC.shutdown();
    }
    
    @Override
    public void onTick() {
        if (!DiscordRPC.isConnected()) return;
        
        // Update every 5 seconds
        if (System.currentTimeMillis() - lastUpdate > 5000) {
            updatePresence();
            lastUpdate = System.currentTimeMillis();
        }
    }
    
    private void updatePresence() {
        if (mc.player == null || mc.world == null) {
            DiscordRPC.updatePresence(
                "In Menu",
                "Absolute Client",
                getLogo(),
                getLogoText()
            );
            return;
        }
        
        String details = getDetails();
        String state = getState();
        
        DiscordRPC.updatePresence(
            details,
            state,
            getLogo(),
            getLogoText()
        );
    }
    
    private String getDetails() {
        switch (detailsMode.getValue()) {
            case "Using Absolute Client":
                return "Using Absolute Client";
            case "Custom":
                return "Playing with mods";
            default:
                return "Playing Minecraft";
        }
    }
    
    private String getState() {
        if (mc.player == null || mc.world == null) {
            return "In Menu";
        }
        
        StringBuilder state = new StringBuilder();
        
        // Server info
        if (showServer.getValue()) {
            if (mc.isInSingleplayer()) {
                state.append("Singleplayer");
            } else if (mc.getCurrentServerEntry() != null) {
                state.append(mc.getCurrentServerEntry().address);
            } else {
                state.append("Multiplayer");
            }
        }
        
        // Dimension info
        if (showDimension.getValue()) {
            if (state.length() > 0) state.append(" | ");
            
            String dimension = mc.world.getRegistryKey().getValue().getPath();
            switch (dimension) {
                case "overworld":
                    state.append("Overworld");
                    break;
                case "the_nether":
                    state.append("Nether");
                    break;
                case "the_end":
                    state.append("The End");
                    break;
                default:
                    state.append(dimension);
            }
        }
        
        return state.length() > 0 ? state.toString() : "Playing";
    }
    
    private String getLogo() {
        // NOTE: You need to upload these images to your Discord Application
        // Go to https://discord.com/developers/applications
        // Select your app -> Rich Presence -> Art Assets
        // Upload images and use their key names here
        
        switch (logoMode.getValue()) {
            case "Absolute Client":
                return "absolute_logo"; // Upload your logo with this key
            case "Custom":
                return "custom_logo"; // Upload custom logo with this key
            default:
                return "minecraft"; // Default Minecraft logo
        }
    }
    
    private String getLogoText() {
        switch (logoMode.getValue()) {
            case "Absolute Client":
                return "Absolute Client";
            case "Custom":
                return "Custom Client";
            default:
                return "Minecraft 1.21.1";
        }
    }
}
