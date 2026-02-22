package com.absolute.client.mixin;

// Senin sistemine uygun doğru importlar!
import com.absolute.client.event.Player.EventMotion;
import com.absolute.client.module.impl.combat.Aura;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {

    // Gerçek kamera açılarını hafızada tutmak için değişkenler
    private float realYaw;
    private float realPitch;

    @Inject(method = "sendMovementPackets", at = @At("HEAD"))
    private void onSendMovementPacketsPre(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        
        // 1. Gerçek kameranın (mouse'un) baktığı yeri kaydet
        this.realYaw = player.getYaw();
        this.realPitch = player.getPitch();
        
        // Event'i çağır, Aura açıksa rotasyonları event üzerinden değiştirecek
        EventMotion event = new EventMotion(this.realYaw, this.realPitch, player.isOnGround(), true);
        
        if (Aura.INSTANCE != null && Aura.INSTANCE.isEnabled()) {
            Aura.INSTANCE.onMotion(event);
        }

        // 2. Sunucuya yollanacak paket için kamerayı anlık olarak (gizlice) hedefe çevir
        player.setYaw(event.getYaw());
        player.setPitch(event.getPitch());
        player.setOnGround(event.isOnGround());

        // 3. F5 modundayken karakterin kafasının hedefe döndüğünü görmek için render açılarını ayarla
        if (event.getYaw() != this.realYaw) {
            player.headYaw = event.getYaw();
            player.bodyYaw = event.getYaw(); // Karakterin vücudunu da hedefe döndürür
        }
    }

    @Inject(method = "sendMovementPackets", at = @At("TAIL"))
    private void onSendMovementPacketsPost(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        
        // 4. Paket sunucuya BİTTİĞİ AN kamerayı gerçek mouse yerine geri döndür! (Kamera hiç titremez)
        player.setYaw(this.realYaw);
        player.setPitch(this.realPitch);
        
        EventMotion event = new EventMotion(this.realYaw, this.realPitch, player.isOnGround(), false);
        if (Aura.INSTANCE != null && Aura.INSTANCE.isEnabled()) {
            Aura.INSTANCE.onMotion(event);
        }
    }
}