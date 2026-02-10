package com.absolute.client.module.impl;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import org.lwjgl.glfw.GLFW;

public class YouTubePlayerModule extends Module {
    private static YouTubePlayerModule INSTANCE;
    private final BooleanSetting autoPlay;
    private String currentVideoUrl = "";
    private String videoId = "";
    private boolean panelOpen = false;
    
    public YouTubePlayerModule() {
        super("YouTube", "Play YouTube videos in-game", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
        INSTANCE = this;
        
        autoPlay = new BooleanSetting("Auto Play", true);
        addSetting(autoPlay);
    }
    
    public static YouTubePlayerModule getInstance() {
        return INSTANCE;
    }
    
    @Override
    public void onEnable() {
        panelOpen = true;
    }
    
    @Override
    public void onDisable() {
        panelOpen = false;
    }
    
    public void setVideoUrl(String url) {
        this.currentVideoUrl = url;
        this.videoId = extractVideoId(url);
    }
    
    public String getVideoId() {
        return videoId;
    }
    
    public String getCurrentVideoUrl() {
        return currentVideoUrl;
    }
    
    public boolean isPanelOpen() {
        return panelOpen && isEnabled();
    }
    
    public void togglePanel() {
        panelOpen = !panelOpen;
    }
    
    public boolean shouldAutoPlay() {
        return autoPlay.getValue();
    }
    
    private String extractVideoId(String url) {
        // Extract video ID from various YouTube URL formats
        // https://www.youtube.com/watch?v=VIDEO_ID
        // https://youtu.be/VIDEO_ID
        // https://www.youtube.com/embed/VIDEO_ID
        
        if (url.contains("youtube.com/watch?v=")) {
            int start = url.indexOf("v=") + 2;
            int end = url.indexOf("&", start);
            if (end == -1) end = url.length();
            return url.substring(start, end);
        } else if (url.contains("youtu.be/")) {
            int start = url.indexOf("youtu.be/") + 9;
            int end = url.indexOf("?", start);
            if (end == -1) end = url.length();
            return url.substring(start, end);
        } else if (url.contains("youtube.com/embed/")) {
            int start = url.indexOf("embed/") + 6;
            int end = url.indexOf("?", start);
            if (end == -1) end = url.length();
            return url.substring(start, end);
        }
        
        return url; // Assume it's already a video ID
    }
}
