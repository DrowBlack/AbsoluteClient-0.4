package com.absolute.client.audio;

import com.sedmelluq.discord.lavaplayer.player.AudioLoadResultHandler;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.event.AudioEventAdapter;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.track.AudioTrackEndReason;
import com.sedmelluq.discord.lavaplayer.track.playback.MutableAudioFrame;
import com.sedmelluq.discord.lavaplayer.format.StandardAudioDataFormats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import javax.sound.sampled.*;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class AudioPlayerManager {
    private static AudioPlayerManager INSTANCE;
    private final DefaultAudioPlayerManager playerManager;
    private final AudioPlayer player;
    private SourceDataLine audioLine;
    private Thread playbackThread;
    private boolean isPlaying = false;
    private float volume = 0.5f;
    private final List<String> playlist = new ArrayList<>();
    private int currentTrackIndex = -1;
    private boolean autoPlay = false;
    
    private AudioPlayerManager() {
        this.playerManager = new DefaultAudioPlayerManager();
        
        // Configure audio format to match what we'll use
        playerManager.getConfiguration().setOutputFormat(StandardAudioDataFormats.COMMON_PCM_S16_BE);
        
        // Register audio sources manually to have full control
        System.out.println("[AudioPlayerManager] Registering audio sources...");
        
        // 1. Register the new YouTube source manager (replaces deprecated built-in)
        try {
            dev.lavalink.youtube.YoutubeAudioSourceManager ytSource = 
                new dev.lavalink.youtube.YoutubeAudioSourceManager();
            playerManager.registerSourceManager(ytSource);
            System.out.println("[AudioPlayerManager] ✓ YouTube source registered");
        } catch (Exception e) {
            System.err.println("[AudioPlayerManager] ✗ Failed to register YouTube source: " + e.getMessage());
            e.printStackTrace();
        }
        
        // 2. Register HTTP source for direct MP3/audio URLs
        playerManager.registerSourceManager(new com.sedmelluq.discord.lavaplayer.source.http.HttpAudioSourceManager());
        System.out.println("[AudioPlayerManager] ✓ HTTP source registered");
        
        // 3. Register SoundCloud
        playerManager.registerSourceManager(com.sedmelluq.discord.lavaplayer.source.soundcloud.SoundCloudAudioSourceManager.createDefault());
        System.out.println("[AudioPlayerManager] ✓ SoundCloud source registered");
        
        // 4. Register Bandcamp
        playerManager.registerSourceManager(new com.sedmelluq.discord.lavaplayer.source.bandcamp.BandcampAudioSourceManager());
        System.out.println("[AudioPlayerManager] ✓ Bandcamp source registered");
        
        // 5. Register Vimeo
        playerManager.registerSourceManager(new com.sedmelluq.discord.lavaplayer.source.vimeo.VimeoAudioSourceManager());
        System.out.println("[AudioPlayerManager] ✓ Vimeo source registered");
        
        // 6. Register Twitch
        playerManager.registerSourceManager(new com.sedmelluq.discord.lavaplayer.source.twitch.TwitchStreamAudioSourceManager());
        System.out.println("[AudioPlayerManager] ✓ Twitch source registered");
        
        // 7. Register local file source
        playerManager.registerSourceManager(new com.sedmelluq.discord.lavaplayer.source.local.LocalAudioSourceManager());
        System.out.println("[AudioPlayerManager] ✓ Local file source registered");
        
        System.out.println("[AudioPlayerManager] All audio sources registered successfully!");
        
        this.player = playerManager.createPlayer();
        
        // Add event listener for track end
        player.addListener(new AudioEventAdapter() {
            @Override
            public void onTrackEnd(AudioPlayer player, AudioTrack track, AudioTrackEndReason endReason) {
                if (endReason.mayStartNext && autoPlay) {
                    if (!playlist.isEmpty()) {
                        // Playlist varsa sıradaki şarkıya geç
                        playNext();
                    } else {
                        // Playlist yoksa aynı şarkıyı tekrar çal
                        if (track != null) {
                            loadAndPlay(track.getInfo().uri);
                        }
                    }
                }
            }
        });
        
        try {
            // Match LavaPlayer's output: 48kHz, 16-bit, stereo, signed, BIG-endian
            AudioFormat format = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                48000.0f,  // sample rate
                16,        // sample size in bits
                2,         // channels (stereo)
                4,         // frame size (2 bytes * 2 channels)
                48000.0f,  // frame rate
                true       // BIG-endian to match COMMON_PCM_S16_BE
            );
            
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
            audioLine = (SourceDataLine) AudioSystem.getLine(info);
            // Open with larger buffer to reduce crackling
            audioLine.open(format, 8192);
        } catch (LineUnavailableException e) {
            System.err.println("Failed to initialize audio line: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static AudioPlayerManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new AudioPlayerManager();
        }
        return INSTANCE;
    }
    
    public void loadAndPlay(String identifier) {
        System.out.println("[AudioPlayerManager] Loading: " + identifier);
        
        // Stop any currently playing track first
        if (player.getPlayingTrack() != null) {
            stop();
        }
        
        playerManager.loadItem(identifier, new AudioLoadResultHandler() {
            @Override
            public void trackLoaded(AudioTrack track) {
                System.out.println("[AudioPlayerManager] Track loaded: " + track.getInfo().title);
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("§a[Music] Çalıyor: " + track.getInfo().title), false);
                    mc.player.sendMessage(Text.literal("§7Süre: " + formatDuration(track.getDuration())), false);
                }
                player.playTrack(track);
                startPlayback();
            }
            
            @Override
            public void playlistLoaded(AudioPlaylist playlist) {
                System.out.println("[AudioPlayerManager] Playlist loaded: " + playlist.getName());
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("§a[Music] Playlist yüklendi: " + playlist.getName()), false);
                    mc.player.sendMessage(Text.literal("§7" + playlist.getTracks().size() + " şarkı"), false);
                }
                
                if (!playlist.getTracks().isEmpty()) {
                    AudioTrack firstTrack = playlist.getTracks().get(0);
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.literal("§a[Music] Çalıyor: " + firstTrack.getInfo().title), false);
                    }
                    player.playTrack(firstTrack);
                    startPlayback();
                }
            }
            
            @Override
            public void noMatches() {
                System.err.println("[AudioPlayerManager] No matches found for: " + identifier);
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("§c[Music] Şarkı bulunamadı!"), false);
                    mc.player.sendMessage(Text.literal("§7URL: " + identifier), false);
                }
            }
            
            @Override
            public void loadFailed(FriendlyException exception) {
                System.err.println("[AudioPlayerManager] Load failed for: " + identifier);
                System.err.println("[AudioPlayerManager] Error: " + exception.getMessage());
                exception.printStackTrace();
                
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("§c[Music] Yükleme hatası!"), false);
                    mc.player.sendMessage(Text.literal("§7" + exception.getMessage()), false);
                }
            }
        });
    }
    
    private void startPlayback() {
        if (isPlaying && playbackThread != null && playbackThread.isAlive()) {
            System.out.println("[AudioPlayerManager] Playback already running");
            return; // Already playing
        }
        
        System.out.println("[AudioPlayerManager] Starting playback...");
        isPlaying = true;
        
        // Ensure audio line is ready
        if (audioLine != null && !audioLine.isOpen()) {
            try {
                AudioFormat format = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    48000.0f, 16, 2, 4, 48000.0f, true
                );
                audioLine.open(format, 8192);
                System.out.println("[AudioPlayerManager] Audio line opened");
            } catch (LineUnavailableException e) {
                System.err.println("Failed to open audio line: " + e.getMessage());
                e.printStackTrace();
                isPlaying = false;
                return;
            }
        }
        
        if (audioLine != null && !audioLine.isActive()) {
            audioLine.start();
            System.out.println("[AudioPlayerManager] Audio line started");
        }
        
        playbackThread = new Thread(() -> {
            System.out.println("[AudioPlayerManager] Playback thread started");
            // Create frame with proper format
            MutableAudioFrame frame = new MutableAudioFrame();
            frame.setFormat(StandardAudioDataFormats.COMMON_PCM_S16_BE);
            
            // Allocate buffer - LavaPlayer will fill this
            ByteBuffer buffer = ByteBuffer.allocate(StandardAudioDataFormats.COMMON_PCM_S16_BE.maximumChunkSize());
            frame.setBuffer(buffer);
            
            int frameCount = 0;
            while (isPlaying && player.getPlayingTrack() != null) {
                try {
                    if (player.provide(frame)) {
                        frameCount++;
                        if (frameCount % 100 == 0) {
                            System.out.println("[AudioPlayerManager] Frames processed: " + frameCount);
                        }
                        
                        // Get the audio data from the frame
                        byte[] frameData = frame.getData();
                        
                        if (frameData != null && frameData.length > 0) {
                            // Copy data to prevent buffer reuse issues
                            byte[] data = new byte[frameData.length];
                            System.arraycopy(frameData, 0, data, 0, frameData.length);
                            
                            // Apply volume
                            if (volume != 1.0f) {
                                applyVolume(data);
                            }
                            
                            // Write to audio line
                            if (audioLine != null && audioLine.isOpen()) {
                                audioLine.write(data, 0, data.length);
                            }
                        }
                    } else {
                        // No data available, wait a bit
                        Thread.sleep(5);
                    }
                } catch (InterruptedException e) {
                    System.out.println("Playback thread interrupted");
                    break;
                } catch (Exception e) {
                    System.err.println("Audio playback error: " + e.getMessage());
                    e.printStackTrace();
                    // Don't break on error, try to continue
                }
            }
            
            System.out.println("[AudioPlayerManager] Playback thread ended. Total frames: " + frameCount);
            isPlaying = false;
            if (audioLine != null && audioLine.isActive()) {
                audioLine.stop();
                audioLine.flush();
            }
        }, "Audio-Playback");
        
        playbackThread.setDaemon(true);
        playbackThread.start();
    }
    
    private void applyVolume(byte[] audioData) {
        // Process 16-bit samples (big-endian)
        for (int i = 0; i < audioData.length - 1; i += 2) {
            // Read big-endian 16-bit sample
            short sample = (short) ((audioData[i] << 8) | (audioData[i + 1] & 0xFF));
            // Apply volume
            sample = (short) (sample * volume);
            // Write back as big-endian
            audioData[i] = (byte) ((sample >> 8) & 0xFF);
            audioData[i + 1] = (byte) (sample & 0xFF);
        }
    }
    
    public void stop() {
        isPlaying = false;
        player.stopTrack();
        
        if (playbackThread != null && playbackThread.isAlive()) {
            playbackThread.interrupt();
            try {
                playbackThread.join(1000); // Wait up to 1 second
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        if (audioLine != null) {
            if (audioLine.isActive()) {
                audioLine.stop();
            }
            audioLine.flush();
        }
        
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("§e[Music] Müzik durduruldu"), false);
        }
    }
    
    public void pause() {
        player.setPaused(!player.isPaused());
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            if (player.isPaused()) {
                mc.player.sendMessage(Text.literal("§e[Music] Duraklatıldı"), false);
            } else {
                mc.player.sendMessage(Text.literal("§a[Music] Devam ediyor"), false);
            }
        }
    }
    
    public void setVolume(float volume) {
        this.volume = Math.max(0.0f, Math.min(1.0f, volume));
        player.setVolume((int) (this.volume * 100));
    }
    
    public float getVolume() {
        return volume;
    }
    
    public boolean isPlaying() {
        return player.getPlayingTrack() != null && !player.isPaused();
    }
    
    public AudioTrack getCurrentTrack() {
        return player.getPlayingTrack();
    }
    
    public void seek(long position) {
        AudioTrack track = player.getPlayingTrack();
        if (track != null && track.isSeekable()) {
            track.setPosition(position);
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal("§a[Music] Atlandı: " + formatDuration(position)), false);
            }
        }
    }
    
    private String formatDuration(long milliseconds) {
        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
    
    // Playlist methods
    public void addToPlaylist(String url) {
        if (!playlist.contains(url)) {
            playlist.add(url);
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal("§a[Music] Playlist'e eklendi (" + playlist.size() + " şarkı)"), false);
            }
        }
    }
    
    public void removeFromPlaylist(int index) {
        if (index >= 0 && index < playlist.size()) {
            playlist.remove(index);
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal("§e[Music] Playlist'ten kaldırıldı"), false);
            }
        }
    }
    
    public void clearPlaylist() {
        playlist.clear();
        currentTrackIndex = -1;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("§e[Music] Playlist temizlendi"), false);
        }
    }
    
    public List<String> getPlaylist() {
        return new ArrayList<>(playlist);
    }
    
    public void playPlaylist() {
        if (playlist.isEmpty()) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal("§c[Music] Playlist boş!"), false);
            }
            return;
        }
        currentTrackIndex = 0;
        autoPlay = true;
        loadAndPlay(playlist.get(0));
    }
    
    public void playNext() {
        if (playlist.isEmpty()) return;
        
        currentTrackIndex++;
        if (currentTrackIndex >= playlist.size()) {
            currentTrackIndex = 0; // Loop back to start
        }
        
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("§a[Music] Sıradaki şarkı çalıyor..."), false);
        }
        
        loadAndPlay(playlist.get(currentTrackIndex));
    }
    
    public void playPrevious() {
        if (playlist.isEmpty()) return;
        
        currentTrackIndex--;
        if (currentTrackIndex < 0) {
            currentTrackIndex = playlist.size() - 1; // Loop to end
        }
        
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("§a[Music] Önceki şarkı çalıyor..."), false);
        }
        
        loadAndPlay(playlist.get(currentTrackIndex));
    }
    
    public void setAutoPlay(boolean autoPlay) {
        this.autoPlay = autoPlay;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal(autoPlay ? 
                "§a[Music] Otomatik çalma açık" : 
                "§e[Music] Otomatik çalma kapalı"), false);
        }
    }
    
    public boolean isAutoPlay() {
        return autoPlay;
    }
    
    public boolean isPaused() {
        return player.isPaused();
    }
    
    public int getCurrentTrackIndex() {
        return currentTrackIndex;
    }
    
    public int getPlaylistSize() {
        return playlist.size();
    }
    
    public void shutdown() {
        stop();
        if (audioLine != null) {
            audioLine.close();
        }
        playerManager.shutdown();
    }
}
