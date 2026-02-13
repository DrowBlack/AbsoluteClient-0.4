package com.absolute.client.module.impl.client;

import com.absolute.client.audio.AudioPlayerManager;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.StringSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.settings.ButtonSetting;
import com.absolute.client.settings.BooleanSetting;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import org.lwjgl.glfw.GLFW;

public class MusicPlayerModule extends Module {
    private final StringSetting urlSetting;
    private final NumberSetting volumeSetting;
    private final ButtonSetting pauseButton;
    private final ButtonSetting openButton;
    private final BooleanSetting autoPlaySetting;
    private final AudioPlayerManager audioManager;
    private boolean isPaused = false;
    private boolean isLoading = false;

    public MusicPlayerModule() {
        super("MusicPlayer", "Oyun içi müzik çalar", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);

        urlSetting = new StringSetting("URL", "");
        volumeSetting = new NumberSetting("Volume", 50, 0, 100, 1);
        pauseButton = new ButtonSetting("Pause/Resume", this::pauseToggle);
        openButton = new ButtonSetting("Open UI", () -> {
            mc.execute(() -> mc.setScreen(new com.absolute.client.ui.MusicPlayerScreen()));
        });
        autoPlaySetting = new BooleanSetting("Auto-Play", false);

        addSetting(urlSetting);
        addSetting(volumeSetting);
        addSetting(pauseButton);
        addSetting(openButton);
        addSetting(autoPlaySetting);

        audioManager = AudioPlayerManager.getInstance();
    }

    @Override
    public void onEnable() {
        if (isLoading)
            return; // Prevent recursive calls

        String url = urlSetting.getValue().trim();

        // If URL is empty, just enable the module without playing
        if (url.isEmpty()) {
            if (mc.player != null) {
                mc.player.sendMessage(
                        net.minecraft.text.Text.literal("§e[Music] URL girin veya .music play <url> kullanın"), false);
            }
            return; // Don't toggle, just stay enabled
        }

        if (!isValidUrl(url)) {
            if (mc.player != null) {
                mc.player.sendMessage(net.minecraft.text.Text.literal("§c[Music] Geçersiz URL!"), false);
            }
            return; // Don't toggle, just stay enabled
        }

        isLoading = true;
        audioManager.setVolume(volumeSetting.getValue().floatValue() / 100.0f);
        audioManager.loadAndPlay(url);
        isPaused = false;
        isLoading = false;
    }

    @Override
    public void onDisable() {
        if (isLoading)
            return;
        audioManager.stop();
        isPaused = false;
    }

    @Override
    public void onTick() {
        if (!isEnabled())
            return;

        // Update volume in real-time
        float newVolume = volumeSetting.getValue().floatValue() / 100.0f;
        if (Math.abs(audioManager.getVolume() - newVolume) > 0.01f) {
            audioManager.setVolume(newVolume);
        }

        // Update auto-play setting
        boolean autoPlayEnabled = autoPlaySetting.getValue();
        if (audioManager.isAutoPlay() != autoPlayEnabled) {
            audioManager.setAutoPlay(autoPlayEnabled);
        }

        // Auto-disable if track finished (but not if paused or no URL set or autoplay
        // is on)
        String url = urlSetting.getValue().trim();
        if (!url.isEmpty() && !isPaused && !isLoading && !autoPlayEnabled) {
            AudioTrack track = audioManager.getCurrentTrack();
            if (track == null) {
                // Track finished, disable module
                if (mc.player != null) {
                    mc.player.sendMessage(net.minecraft.text.Text.literal("§7[Music] Şarkı bitti"), false);
                }
                // Use a flag to prevent issues
                isLoading = true;
                toggle();
                isLoading = false;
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

    public void setUrl(String url) {
        urlSetting.setValue(url);
        if (mc.player != null) {
            mc.player.sendMessage(net.minecraft.text.Text.literal("§a[Music] URL güncellendi"), false);
        }
    }

    public void replay() {
        String url = urlSetting.getValue().trim();

        if (url.isEmpty()) {
            if (mc.player != null) {
                mc.player.sendMessage(net.minecraft.text.Text.literal("§c[Music] URL boş!"), false);
            }
            return;
        }

        if (!isValidUrl(url)) {
            if (mc.player != null) {
                mc.player.sendMessage(net.minecraft.text.Text.literal("§c[Music] Geçersiz URL!"), false);
            }
            return;
        }

        audioManager.stop();
        audioManager.setVolume(volumeSetting.getValue().floatValue() / 100.0f);
        audioManager.loadAndPlay(url);
        isPaused = false;

        if (!isEnabled()) {
            toggle(); // Enable if not already enabled
        }
    }

    public void pauseToggle() {
        AudioTrack track = audioManager.getCurrentTrack();
        if (track == null) {
            if (mc.player != null) {
                mc.player.sendMessage(net.minecraft.text.Text.literal("§c[Music] Müzik çalmıyor!"), false);
            }
            return;
        }

        audioManager.pause();
        isPaused = !isPaused;
    }

    public void seek(long seconds) {
        AudioTrack track = audioManager.getCurrentTrack();
        if (track == null) {
            if (mc.player != null) {
                mc.player.sendMessage(net.minecraft.text.Text.literal("§c[Music] Müzik çalmıyor!"), false);
            }
            return;
        }
        audioManager.seek(seconds * 1000);
    }

    public String getCurrentTrackInfo() {
        AudioTrack track = audioManager.getCurrentTrack();
        if (track != null) {
            long position = track.getPosition() / 1000;
            long duration = track.getDuration() / 1000;
            String pausedText = isPaused ? " §c[PAUSED]" : "";
            return String.format("§a%s §7[%d:%02d / %d:%02d]%s",
                    track.getInfo().title,
                    position / 60, position % 60,
                    duration / 60, duration % 60,
                    pausedText);
        }
        return "§cMüzik çalmıyor";
    }

    public void setVolume(float volume) {
        audioManager.setVolume(volume);
        this.volumeSetting.setValue((double) (volume * 100));
    }

    public float getVolume() {
        return audioManager.getVolume();
    }
}
