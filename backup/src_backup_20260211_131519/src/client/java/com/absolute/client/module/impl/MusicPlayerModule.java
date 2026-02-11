package com.absolute.client.module.impl;

import com.absolute.client.audio.AudioPlayerManager;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.StringSetting;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import org.lwjgl.glfw.GLFW;

public class MusicPlayerModule extends Module {
    private final StringSetting urlSetting;
    private final BooleanSetting autoPlay;
    private final NumberSetting volume;
    private final AudioPlayerManager audioManager;
    
    public MusicPlayerModule() {
        super("MusicPlayer", "YouTube veya Spotify müzik çal (Oyun içi)", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
        
        urlSetting = new StringSetting("URL", "");
        autoPlay = new BooleanSetting("Auto Play", true);
        volume = new NumberSetting("Volume", 50, 0, 100, 1);
        
        addSetting(urlSetting);
        addSetting(autoPlay);
        addSetting(volume);
        
        audioManager = AudioPlayerManager.getInstance();
    }
    
    @Override
    public void onEnable() {
        String url = urlSetting.getValue().trim();
        
        if (url.isEmpty()) {
            if (mc.player != null) {
                mc.player.sendMessage(net.minecraft.text.Text.literal("§c[Music] URL boş! Lütfen bir YouTube veya Spotify linki girin."), false);
            }
            toggle();
            return;
        }
        
        if (!isValidUrl(url)) {
            if (mc.player != null) {
                mc.player.sendMessage(net.minecraft.text.Text.literal("§c[Music] Geçersiz URL! Sadece YouTube veya Spotify linkleri desteklenir."), false);
            }
            toggle();
            return;
        }
        
        if (autoPlay.getValue()) {
            audioManager.setVolume(volume.getValue().floatValue() / 100.0f);
            audioManager.loadAndPlay(url);
        }
    }
    
    @Override
    public void onDisable() {
        audioManager.stop();
    }
    
    @Override
    public void onTick() {
        // Update volume in real-time
        audioManager.setVolume(volume.getValue().floatValue() / 100.0f);
        
        // Auto-disable if track finished
        if (!audioManager.isPlaying() && isEnabled()) {
            AudioTrack track = audioManager.getCurrentTrack();
            if (track == null) {
                // Track finished, disable module
                toggle();
            }
        }
    }
    
    private boolean isValidUrl(String url) {
        url = url.toLowerCase();
        return url.contains("youtube.com") || 
               url.contains("youtu.be") || 
               url.contains("spotify.com") ||
               url.contains("open.spotify.com") ||
               url.contains("soundcloud.com") ||
               url.startsWith("http://") ||
               url.startsWith("https://");
    }
    
    // URL'yi değiştirmek için komut
    public void setUrl(String url) {
        urlSetting.setValue(url);
        if (mc.player != null) {
            mc.player.sendMessage(net.minecraft.text.Text.literal("§a[Music] URL güncellendi"), false);
        }
    }
    
    // Müziği yeniden aç
    public void replay() {
        if (isEnabled()) {
            String url = urlSetting.getValue().trim();
            if (!url.isEmpty() && isValidUrl(url)) {
                audioManager.stop();
                audioManager.setVolume(volume.getValue().floatValue() / 100.0f);
                audioManager.loadAndPlay(url);
            }
        }
    }
    
    public void pause() {
        audioManager.pause();
    }
    
    public void seek(long seconds) {
        audioManager.seek(seconds * 1000);
    }
    
    public String getCurrentTrackInfo() {
        AudioTrack track = audioManager.getCurrentTrack();
        if (track != null) {
            long position = track.getPosition() / 1000;
            long duration = track.getDuration() / 1000;
            return String.format("§a%s §7[%d:%02d / %d:%02d]", 
                track.getInfo().title,
                position / 60, position % 60,
                duration / 60, duration % 60);
        }
        return "§cMüzik çalmıyor";
    }
}

