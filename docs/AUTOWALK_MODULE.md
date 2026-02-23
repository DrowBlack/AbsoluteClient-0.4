# AutoWalk Module

Otomatik yürüme modülü. Sprint, sneak ve safe walk özellikleriyle birlikte gelir.

## Özellikler

### 🚶 Temel Özellikler
- **Auto Forward**: Otomatik olarak ileri yürür
- **Sprint**: Otomatik koşma
- **Sneak**: Otomatik eğilme
- **Safe Walk**: Kenarlardan düşmeyi engeller

## Ayarlar

### Sprint
- **Açıklama**: Yürürken otomatik koşar
- **Varsayılan**: Açık (true)
- **Kullanım**: PvP, uzun mesafe yolculuklar için ideal

### Sneak
- **Açıklama**: Yürürken otomatik eğilir
- **Varsayılan**: Kapalı (false)
- **Kullanım**: Sessiz hareket, isim gizleme için

### Safe Walk
- **Açıklama**: Blokların kenarlarından düşmeyi engeller
- **Varsayılan**: Kapalı (false)
- **Kullanım**: Yüksek yerlerde güvenli hareket
- **Not**: Scaffold modülü ile aynı safe walk sistemini kullanır

## Kullanım Senaryoları

### 1. AFK Farming
```
Sprint: Enabled
Sneak: Disabled
Safe Walk: Disabled
```
Uzun mesafe yolculuklar veya AFK farming için.

### 2. Güvenli Keşif
```
Sprint: Disabled
Sneak: Disabled
Safe Walk: Enabled
```
Yüksek yerlerde veya tehlikeli alanlarda keşif için.

### 3. Gizli Hareket
```
Sprint: Disabled
Sneak: Enabled
Safe Walk: Enabled
```
Sessiz ve güvenli hareket için.

### 4. Hızlı Seyahat
```
Sprint: Enabled
Sneak: Disabled
Safe Walk: Disabled
```
Maksimum hız için.

## Teknik Detaylar

### Movement Kontrolü
```java
// Forward key her tick'te basılı tutuluyor
KeyBinding.setKeyPressed(mc.options.forwardKey.getDefaultKey(), true);

// Sprint kontrolü
if (sprint.getValue()) {
    KeyBinding.setKeyPressed(mc.options.sprintKey.getDefaultKey(), true);
    mc.player.setSprinting(true);
}

// Sneak kontrolü
if (sneak.getValue()) {
    KeyBinding.setKeyPressed(mc.options.sneakKey.getDefaultKey(), true);
}
```

### Safe Walk Entegrasyonu
Safe Walk özelliği `ClientPlayerEntitySafeWalkMixin` ile çalışır:
```java
@Inject(method = "isInSneakingPose", at = @At("HEAD"), cancellable = true)
private void onIsInSneakingPose(CallbackInfoReturnable<Boolean> cir) {
    AutoWalk autoWalk = ModuleManager.INSTANCE.getModule(AutoWalk.class);
    if (autoWalk != null && autoWalk.isEnabled() && autoWalk.isSafeWalkEnabled()) {
        cir.setReturnValue(true);
    }
}
```

### Disable Davranışı
Modül kapatıldığında tüm movement tuşları serbest bırakılır:
```java
@Override
public void onDisable() {
    KeyBinding.setKeyPressed(mc.options.forwardKey.getDefaultKey(), false);
    KeyBinding.setKeyPressed(mc.options.sprintKey.getDefaultKey(), false);
    KeyBinding.setKeyPressed(mc.options.sneakKey.getDefaultKey(), false);
}
```

## Diğer Modüllerle Uyumluluk

### ✅ Uyumlu Modüller
- **Sprint**: AutoWalk'un sprint ayarı Sprint modülü ile birlikte çalışır
- **Scaffold**: Safe Walk özelliği Scaffold ile aynı sistemi kullanır
- **Speed**: Speed modülü ile birlikte kullanılabilir
- **Flight**: Flight modülü ile birlikte kullanılabilir

### ⚠️ Dikkat Edilmesi Gerekenler
- Sprint modülü ile AutoWalk'un sprint ayarı aynı anda açıksa, her ikisi de çalışır
- Sneak ayarı açıkken sprint çalışmayabilir (Minecraft mekaniği)
- Safe Walk, Scaffold modülü ile aynı mixin'i paylaşır

## Performans

- **CPU Kullanımı**: Minimal (sadece key binding kontrolü)
- **RAM Kullanımı**: Yok denecek kadar az
- **Network**: Vanilla movement paketleri gönderir
- **FPS Etkisi**: Yok

## Güvenlik

### Anti-Cheat Uyumluluğu
- ✅ **Vanilla Sunucular**: Güvenli
- ⚠️ **Anti-Cheat Pluginleri**: Tespit edilebilir
  - AutoWalk sürekli forward paketleri gönderir
  - Sprint/Sneak kombinasyonları şüpheli görünebilir
- ⚠️ **Watchdog (Hypixel)**: Dikkatli kullanın
  - Uzun süre AFK AutoWalk kullanımı tespit edilebilir

### Öneriler
1. AFK farming için dikkatli kullanın
2. Anti-cheat olan sunucularda test edin
3. Uzun süre kullanımdan kaçının
4. Doğal hareket için bazen manuel kontrol edin

## Bilinen Sorunlar

Şu anda bilinen bir sorun bulunmamaktadır.

## Gelecek Güncellemeler

- [ ] Yön kontrolü (sağ/sol/geri)
- [ ] Otomatik yön değiştirme
- [ ] Random movement (anti-cheat bypass)
- [ ] Auto jump özelliği
- [ ] Engel algılama ve durma

## Sürüm Geçmişi

### v1.0.0 (2026-02-16)
- İlk sürüm
- Sprint, Sneak, Safe Walk özellikleri
- Scaffold ile safe walk entegrasyonu

---

**Kategori**: Movement  
**Varsayılan Keybind**: Yok  
**Geliştirici**: Absolute Client Team
