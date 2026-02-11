package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.MusicPlayerModule;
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
        if (message.startsWith(".music ")) {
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
                if (!musicModule.isEnabled()) {
                    musicModule.toggle();
                } else {
                    musicModule.replay();
                }
                break;
                
            case "stop":
                if (musicModule.isEnabled()) {
                    musicModule.toggle();
                } else {
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.literal("§e[Music] Modül zaten kapalı."), false);
                    }
                }
                break;
                
            case "pause":
                if (musicModule.isEnabled()) {
                    musicModule.pause();
                } else {
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.literal("§e[Music] Önce müzik çalmalısınız!"), false);
                    }
                }
                break;
                
            case "replay":
                musicModule.replay();
                break;
                
            case "info":
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal(musicModule.getCurrentTrackInfo()), false);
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
            mc.player.sendMessage(Text.literal("§e.music replay §7- Yeniden başlat"), false);
            mc.player.sendMessage(Text.literal("§e.music info §7- Şu anki şarkı bilgisi"), false);
            mc.player.sendMessage(Text.literal("§e.music seek <saniye> §7- İleri/geri sar"), false);
            mc.player.sendMessage(Text.literal("§e.music help §7- Bu yardım mesajı"), false);
            mc.player.sendMessage(Text.literal("§7Örnek: .music play https://youtube.com/watch?v=dQw4w9WgXcQ"), false);
        }
    }
}
