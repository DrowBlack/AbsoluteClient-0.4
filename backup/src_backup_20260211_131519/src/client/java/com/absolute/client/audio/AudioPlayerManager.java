package com.absolute.client.audio;

import com.sedmelluq.discord.lavaplayer.player.AudioLoadResultHandler;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManagers;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.track.playback.MutableAudioFrame;
import com.sedmelluq.discord.lavaplayer.format.StandardAudioDataFormats;
import dev.lavalink.youtube.YoutubeAudioSourceManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import javax.sound.sampled.*;
import java.nio.ByteBuffer;

public class AudioPlayerManager {
    private static AudioPlayerManager INSTANCE;
    private final DefaultAudioPlayerManager playerManager;
    private final AudioPlayer player;
    private SourceDataLine audioLine;
    private Thread playbackThread;
    private boolean isPlaying = false;
    private float volume = 0.5f;
    
    private AudioPlayerManager() {
        this.playerManager = new DefaultAudioPlayerManager();
        
        // Configure audio format to match what we'll use
        playerManager.getConfiguration().setOutputFormat(StandardAudioDataFormats.COMMON_PCM_S16_BE);
        
        // Use new YouTube source manager with better support
        YoutubeAudioSourceManager ytSourceManager = new dev.lavalink.youtube.YoutubeAudioSourceManager();
        playerManager.registerSourceManager(ytSourceManager);
        
        // Register other sources
        AudioSourceManagers.registerRemoteSources(playerManager, 
            com.sedmelluq.discord.lavaplayer.source.youtube.YoutubeAudioSourceManager.class);
        AudioSourceManagers.registerLocalSource(playerManager);
        
        this.player = playerManager.createPlayer();
        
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
        playerManager.loadItem(identifier, new AudioLoadResultHandler() {
            @Override
            public void trackLoaded(AudioTrack track) {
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
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("§c[Music] Şarkı bulunamadı!"), false);
                }
            }
            
            @Override
            public void loadFailed(FriendlyException exception) {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("§c[Music] Yükleme hatası: " + exception.getMessage()), false);
                }
                exception.printStackTrace();
            }
        });
    }
    
    private void startPlayback() {
        if (isPlaying) return;
        
        isPlaying = true;
        if (audioLine != null && !audioLine.isActive()) {
            audioLine.start();
        }
        
        playbackThread = new Thread(() -> {
            // Create frame with proper format
            MutableAudioFrame frame = new MutableAudioFrame();
            frame.setFormat(StandardAudioDataFormats.COMMON_PCM_S16_BE);
            
            // Allocate buffer - LavaPlayer will fill this
            ByteBuffer buffer = ByteBuffer.allocate(StandardAudioDataFormats.COMMON_PCM_S16_BE.maximumChunkSize());
            frame.setBuffer(buffer);
            
            while (isPlaying && player.getPlayingTrack() != null) {
                try {
                    if (player.provide(frame)) {
                        // Get the audio data from the frame
                        byte[] data = frame.getData();
                        
                        // Apply volume
                        if (volume != 1.0f) {
                            applyVolume(data);
                        }
                        
                        // Write to audio line
                        if (audioLine != null && audioLine.isOpen()) {
                            audioLine.write(data, 0, data.length);
                        }
                    } else {
                        // No data available, wait a bit
                        Thread.sleep(10);
                    }
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    System.err.println("Audio playback error: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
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
        }
        
        if (audioLine != null && audioLine.isActive()) {
            audioLine.stop();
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
    
    public void shutdown() {
        stop();
        if (audioLine != null) {
            audioLine.close();
        }
        playerManager.shutdown();
    }
}
