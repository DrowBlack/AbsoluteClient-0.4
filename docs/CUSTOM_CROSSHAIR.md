# Custom Crosshair Module

Modern ve tamamen özelleştirilebilir nişangah modülü. Minecraft 1.21.4+ için optimize edilmiştir.

## Özellikler

### 🎯 Crosshair Stilleri

#### Temel Stiller
- **Cross (+)**: Klasik artı işareti nişangah
- **Dot**: Minimal nokta nişangah (hassas nişan için)
- **Circle**: Dairesel nişangah (recoil kontrolü için ideal)
- **Square**: Kare çerçeve nişangah
- **T-Shape**: T şeklinde nişangah (üst kısım yok)
- **Plus**: Boşluksuz artı işareti
- **Bracket**: Köşeli parantez stili []

#### Gelişmiş Stiller
- **Arrow (↑)**: Ok şeklinde nişangah
- **X-Shape**: Çapraz X nişangah
- **Diamond (◇)**: Elmas şeklinde nişangah
- **Hollow-Cross**: İçi boş artı nişangah
- **Thick-Dot**: Kalın yuvarlak nokta
- **Split-Cross**: Bölünmüş artı nişangah

#### Client-Style Modlar
- **Lunar-Arrow**: Lunar Client tarzı ok nişangah (gradient destekli)
- **Vape-Circle**: Vape Client tarzı çift halka (gradient destekli)
- **Rise-Cross**: Rise Client tarzı artı (smooth gradient)
- **Astolfo-Plus**: Astolfo Client tarzı plus (rainbow gradient)
- **Exhibition-Dot**: Exhibition Client tarzı nokta (gradient ring)

### 🎨 Renk Özellikleri
- **RGB Renk Kontrolü**: Tam RGB renk desteği (0-255)
- **Alpha (Şeffaflık)**: Nişangahın şeffaflığını ayarlayın
- **Rainbow Modu**: Otomatik renk geçişi
- **Gradient Desteği**: İki renk arası smooth geçiş efekti
  - Ana renk ve gradient rengi ayrı ayrı ayarlanabilir
  - Render2DEngine ile optimize edilmiş gradient rendering
  - TargetHUD health bar ile aynı gradient sistemi
  - Tüm client-style modlarda gradient desteği

### 📏 Boyut ve Şekil Ayarları
- **Size (Boyut)**: 1-20 arası nişangah boyutu
- **Thickness (Kalınlık)**: 1-10 arası çizgi kalınlığı
- **Gap (Boşluk)**: 0-10 arası merkez boşluğu

### 🖼️ Outline (Dış Çizgi)
- **Outline Toggle**: Dış çizgiyi aç/kapa
- **Outline Thickness**: Dış çizgi kalınlığı (1-5)
- **Outline Alpha**: Dış çizgi şeffaflığı (0-255)
- Siyah outline ile her arka planda görünürlük

### ⚫ Center Dot (Merkez Nokta)
- **Center Dot Toggle**: Merkez noktayı aç/kapa
- **Dot Size**: Nokta boyutu (1-10)
- Tüm stillerde merkez nokta eklenebilir

### 🌊 Dynamic (Dinamik) Efekt
- **Dynamic Toggle**: Animasyonlu nişangah
- **Dynamic Speed**: Animasyon hızı (0.5-10.0)
- Pulse (nabız) efekti ile nişangah büyüyüp küçülür

## Teknik Detaylar

### Mixin Entegrasyonu
```java
@Mixin(InGameHud.class)
public class InGameHudCrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void onRenderCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        // Vanilla crosshair'i iptal et ve custom crosshair'i render et
    }
}
```

### Render Sistemi
- `DrawContext.fill()` kullanarak 2D çizim
- Ekran merkezini otomatik hesaplama
- Gradient için pixel-by-pixel rendering
- Circle için segment-based approximation

### Performans
- Minimal CPU kullanımı
- GPU-friendly rendering
- Frame rate üzerinde etkisi yok
- Tüm Minecraft versiyonlarında stabil

## Kullanım

1. **Modülü Aktifleştir**: Render kategorisinden "CustomCrosshair" modülünü aç
2. **Stil Seç**: İstediğin crosshair stilini seç
3. **Renk Ayarla**: RGB değerlerini ayarla veya Rainbow modunu aç
4. **Boyut Ayarla**: Size, Thickness ve Gap değerlerini ayarla
5. **Outline Ekle**: Daha iyi görünürlük için outline'ı aktifleştir
6. **Merkez Nokta**: İsteğe bağlı merkez nokta ekle

## Popüler Konfigürasyonlar

### CS:GO Tarzı
- Style: Cross
- Size: 5
- Thickness: 2
- Gap: 3
- Outline: Enabled
- Center Dot: Enabled (Size: 2)

### Valorant Tarzı
- Style: Cross
- Size: 6
- Thickness: 2
- Gap: 2
- Outline: Enabled
- Center Dot: Disabled
- Gradient: Enabled (Cyan to White)

### Minimal Dot
- Style: Dot
- Thickness: 3
- Outline: Enabled
- Rainbow: Enabled

### Circle Recoil Control
- Style: Circle
- Size: 8
- Thickness: 2
- Outline: Enabled
- Dynamic: Enabled (Speed: 2.0)

### Lunar Client Style
- Style: Lunar-Arrow
- Size: 6
- Thickness: 2
- Gradient: Enabled (Cyan to Purple)
- Outline: Enabled

### Vape Client Style
- Style: Vape-Circle
- Size: 8
- Thickness: 2
- Gradient: Enabled (Red to Blue)
- Center Dot: Enabled

### Rise Client Style
- Style: Rise-Cross
- Size: 5
- Thickness: 2
- Gap: 3
- Gradient: Enabled (Green to Yellow)
- Outline: Enabled

### Astolfo Client Style
- Style: Astolfo-Plus
- Size: 6
- Thickness: 3
- Rainbow: Enabled
- Gradient: Enabled
- Dynamic: Enabled

### Exhibition Client Style
- Style: Exhibition-Dot
- Size: 4
- Gradient: Enabled (White to Cyan)
- Outline: Disabled

## Ayar Önerileri

### PvP için
- Küçük boyut (4-6)
- Outline aktif
- Parlak renkler (Cyan, Green, White)
- Center dot aktif

### Building için
- Orta boyut (6-8)
- T-Shape veya Cross
- Gradient efekt
- Dynamic kapalı

### Sniper için
- Dot style
- Küçük boyut (2-3)
- Yüksek contrast
- Outline aktif

## Sürüm Uyumluluğu

- ✅ Minecraft 1.21.4
- ✅ Minecraft 1.21.8
- ✅ Fabric Loader 0.18.4+
- ✅ Fabric API 0.136.1+

## Bilinen Sorunlar

Şu anda bilinen bir sorun bulunmamaktadır.

## Gelecek Güncellemeler

- [ ] Preset sistem (kayıtlı konfigürasyonlar)
- [ ] Daha fazla stil (X, V, Arrow)
- [ ] Hit marker efekti
- [ ] Recoil animasyonu
- [ ] Weapon-specific crosshairs

## Teknik Notlar

### Yarn Mappings
Modül Yarn mappings kullanır:
- `InGameHud.renderCrosshair()`
- `DrawContext.fill()`
- `RenderTickCounter`

### Mixin Priority
Crosshair mixin'i `@At("HEAD")` ile çalışır ve vanilla rendering'i iptal eder.

### Event System
Fabric'in deprecated `HudRenderCallback` yerine doğrudan mixin injection kullanır.

## Katkıda Bulunma

Yeni stil önerileri ve bug raporları için issue açabilirsiniz.

---

**Geliştirici**: Absolute Client Team  
**Versiyon**: 1.0.0  
**Son Güncelleme**: 2026-02-16
