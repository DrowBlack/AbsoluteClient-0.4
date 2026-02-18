package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.client.MusicPlayerModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ChatMixin {
    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void onSendChatMessage(String message, CallbackInfo ci) {
        if (message.startsWith(">")) {
            ci.cancel();
            com.absolute.client.command.ClientCommandManager.INSTANCE.execute(message.substring(1));
        } else if (message.startsWith(".music ")) {
            ci.cancel();
            handleMusicCommand(message);
        } else if (message.equals(".music")) {
            ci.cancel();
            showMusicHelp();
        }
    }
    
    private void handleMusicCommand(String message) {
        MinecraftClient mc = MinecraftClient.getInstance();
        String[] args = message.substring(7).split(" ", 2);
        
        if (args.length == 0 || args[0].isEmpty()) {
            showMusicHelp();
            return;
        }
        
        String subCommand = args[0].toLowerCase();
        MusicPlayerModule musicModule = ModuleManager.INSTANCE.getModule(MusicPlayerModule.class);
        
        if (musicModule == null) {
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal("§c[Music] Modül bulunamadı!"), false);
            }
            return;
        }
        
        com.absolute.client.audio.AudioPlayerManager audioManager = 
            com.absolute.client.audio.AudioPlayerManager.getInstance();
        
        switch (subCommand) {
            case "play":
                if (args.length < 2) {
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.literal("§c[Music] Kullanım: .music play <url>"), false);
                    }
                    return;
                }
                String url = args[1].trim();
                musicModule.setUrl(url);
                
                // Enable module if not already enabled
                if (!musicModule.isEnabled()) {
                    musicModule.toggle();
                } else {
                    // If already enabled, just replay with new URL
                    musicModule.replay();
                }
                break;
                
            case "stop":
                // Stop command completely disables the module
                if (musicModule.isEnabled()) {
                    musicModule.toggle(); // This will disable and stop music
                } else {
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.literal("§e[Music] Zaten kapalı"), false);
                    }
                }
                break;
                
            case "pause":
                musicModule.pauseToggle();
                break;
                
            case "replay":
                musicModule.replay();
                break;
                
            case "info":
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal(musicModule.getCurrentTrackInfo()), false);
                    if (audioManager.getPlaylistSize() > 0) {
                        mc.player.sendMessage(Text.literal("§7Playlist: " + 
                            (audioManager.getCurrentTrackIndex() + 1) + "/" + 
                            audioManager.getPlaylistSize()), false);
                    }
                }
                break;
                
            case "seek":
                if (args.length < 2) {
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.literal("§c[Music] Kullanım: .music seek <saniye>"), false);
                    }
                    return;
                }
                try {
                    long seconds = Long.parseLong(args[1].trim());
                    musicModule.seek(seconds);
                } catch (NumberFormatException e) {
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.literal("§c[Music] Geçersiz saniye değeri!"), false);
                    }
                }
                break;
                
            case "volume":
            case "vol":
                if (args.length < 2) {
                    if (mc.player != null) {
                        int currentVol = (int)(musicModule.getVolume() * 100);
                        mc.player.sendMessage(Text.literal("§a[Music] Ses seviyesi: " + currentVol + "%"), false);
                        mc.player.sendMessage(Text.literal("§7Kullanım: .music volume <0-100>"), false);
                    }
                    return;
                }
                try {
                    int volume = Integer.parseInt(args[1].trim());
                    if (volume < 0 || volume > 100) {
                        if (mc.player != null) {
                            mc.player.sendMessage(Text.literal("§c[Music] Ses seviyesi 0-100 arasında olmalı!"), false);
                        }
                        return;
                    }
                    musicModule.setVolume(volume / 100.0f);
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.literal("§a[Music] Ses seviyesi: " + volume + "%"), false);
                    }
                } catch (NumberFormatException e) {
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.literal("§c[Music] Geçersiz ses seviyesi!"), false);
                    }
                }
                break;
                
            case "playlist":
            case "pl":
                if (args.length < 2) {
                    showPlaylistHelp();
                    return;
                }
                String[] plArgs = args[1].split(" ", 2);
                String plCommand = plArgs[0].toLowerCase();
                
                switch (plCommand) {
                    case "add":
                        if (plArgs.length < 2) {
                            if (mc.player != null) {
                                mc.player.sendMessage(Text.literal("§c[Music] Kullanım: .music playlist add <url>"), false);
                            }
                            return;
                        }
                        audioManager.addToPlaylist(plArgs[1].trim());
                        break;
                        
                    case "remove":
                        if (plArgs.length < 2) {
                            if (mc.player != null) {
                                mc.player.sendMessage(Text.literal("§c[Music] Kullanım: .music playlist remove <index>"), false);
                            }
                            return;
                        }
                        try {
                            int index = Integer.parseInt(plArgs[1].trim()) - 1;
                            audioManager.removeFromPlaylist(index);
                        } catch (NumberFormatException e) {
                            if (mc.player != null) {
                                mc.player.sendMessage(Text.literal("§c[Music] Geçersiz index!"), false);
                            }
                        }
                        break;
                        
                    case "clear":
                        audioManager.clearPlaylist();
                        break;
                        
                    case "list":
                        if (mc.player != null) {
                            java.util.List<String> playlist = audioManager.getPlaylist();
                            if (playlist.isEmpty()) {
                                mc.player.sendMessage(Text.literal("§e[Music] Playlist boş"), false);
                            } else {
                                mc.player.sendMessage(Text.literal("§6§l[Playlist - " + playlist.size() + " şarkı]"), false);
                                for (int i = 0; i < playlist.size(); i++) {
                                    String trackUrl = playlist.get(i);
                                    String displayUrl = trackUrl.length() > 50 ? 
                                        trackUrl.substring(0, 47) + "..." : trackUrl;
                                    String prefix = (i == audioManager.getCurrentTrackIndex()) ? "§a▶ " : "§7  ";
                                    mc.player.sendMessage(Text.literal(prefix + (i + 1) + ". §f" + displayUrl), false);
                                }
                            }
                        }
                        break;
                        
                    case "play":
                        audioManager.playPlaylist();
                        if (!musicModule.isEnabled()) {
                            musicModule.toggle();
                        }
                        break;
                        
                    default:
                        showPlaylistHelp();
                }
                break;
                
            case "next":
                audioManager.playNext();
                break;
                
            case "prev":
            case "previous":
                audioManager.playPrevious();
                break;
                
            case "autoplay":
                if (args.length < 2) {
                    boolean current = audioManager.isAutoPlay();
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.literal("§a[Music] Auto-play: " + 
                            (current ? "§aAçık" : "§cKapalı")), false);
                        mc.player.sendMessage(Text.literal("§7Kullanım: .music autoplay <on/off>"), false);
                    }
                    return;
                }
                String toggle = args[1].toLowerCase();
                if (toggle.equals("on") || toggle.equals("true") || toggle.equals("1")) {
                    audioManager.setAutoPlay(true);
                } else if (toggle.equals("off") || toggle.equals("false") || toggle.equals("0")) {
                    audioManager.setAutoPlay(false);
                } else {
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.literal("§c[Music] Kullanım: .music autoplay <on/off>"), false);
                    }
                }
                break;
                
            case "help":
                showMusicHelp();
                break;
                
            default:
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("§c[Music] Bilinmeyen komut: " + subCommand), false);
                    showMusicHelp();
                }
        }
    }
    
    private void showMusicHelp() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("§6§l[Music Player Komutları]"), false);
            mc.player.sendMessage(Text.literal("§e.music play <url> §7- YouTube/Spotify müzik çal"), false);
            mc.player.sendMessage(Text.literal("§e.music stop §7- Müziği durdur"), false);
            mc.player.sendMessage(Text.literal("§e.music pause §7- Duraklat/Devam et"), false);
            mc.player.sendMessage(Text.literal("§e.music volume <0-100> §7- Ses seviyesi ayarla"), false);
            mc.player.sendMessage(Text.literal("§e.music replay §7- Yeniden başlat"), false);
            mc.player.sendMessage(Text.literal("§e.music info §7- Şu anki şarkı bilgisi"), false);
            mc.player.sendMessage(Text.literal("§e.music seek <saniye> §7- İleri/geri sar"), false);
            mc.player.sendMessage(Text.literal("§e.music next §7- Sıradaki şarkı"), false);
            mc.player.sendMessage(Text.literal("§e.music prev §7- Önceki şarkı"), false);
            mc.player.sendMessage(Text.literal("§e.music autoplay <on/off> §7- Otomatik çalma"), false);
            mc.player.sendMessage(Text.literal("§e.music playlist §7- Playlist komutları"), false);
            mc.player.sendMessage(Text.literal("§e.music help §7- Bu yardım mesajı"), false);
            mc.player.sendMessage(Text.literal("§7Örnek: .music play https://youtube.com/watch?v=dQw4w9WgXcQ"), false);
        }
    }
    
    private void showPlaylistHelp() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("§6§l[Playlist Komutları]"), false);
            mc.player.sendMessage(Text.literal("§e.music playlist add <url> §7- Playlist'e ekle"), false);
            mc.player.sendMessage(Text.literal("§e.music playlist remove <index> §7- Playlist'ten çıkar"), false);
            mc.player.sendMessage(Text.literal("§e.music playlist list §7- Playlist'i göster"), false);
            mc.player.sendMessage(Text.literal("§e.music playlist play §7- Playlist'i çal"), false);
            mc.player.sendMessage(Text.literal("§e.music playlist clear §7- Playlist'i temizle"), false);
        }
    }
}
