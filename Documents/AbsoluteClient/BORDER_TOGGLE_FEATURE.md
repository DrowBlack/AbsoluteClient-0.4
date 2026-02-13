# Border Toggle Özelliği

## Genel Bakış
Tüm HUD modüllerine "Enable Border" ayarı eklendi. Artık istediğiniz zaman HUD panellerinin renkli sol border'ını açıp kapatabilirsiniz.

## Eklenen Özellik

### Enable Border Ayarı
- **Tip**: Boolean (Açık/Kapalı)
- **Varsayılan**: Açık (true)
- **Konum**: Her HUD modülünün ayarlar menüsünde

### Etkilenen HUD Modülleri

Aşağıdaki tüm HUD modüllerine border toggle özelliği eklendi:

1. **CpsCounterHudModule** ✅
   - 3px renkli sol border
   - Border style seçenekleri (Solid, Gradient, Glow, None)
   
2. **FpsHudModule** ✅
   - 3px renkli sol border
   - Border style seçenekleri
   
3. **SpeedHudModule** ✅
   - 3px renkli sol border
   - Hız göstergesine uygun renk
   
4. **TargetHudModule** ✅
   - 3px renkli sol border
   - Hedef bilgisi panelinde
   
5. **TotemCounterHudModule** ✅
   - 3px renkli sol border
   - Dinamik renk desteği
   
6. **HotkeysHudModule** ✅
   - 3px renkli sol border
   - Tuş listesi panelinde
   
7. **PotionEffectsHudModule** ✅
   - 3px renkli sol border
   - İksir rengine göre border

## Kullanım

### HUD Editor'da
1. HUD modülünü seçin
2. Ayarlar menüsünde "Enable Border" seçeneğini bulun
3. Açık/Kapalı yaparak border'ı kontrol edin

### Kod Örneği
```java
// Border ayarı tanımı
private final BooleanSetting enableBorder;

// Constructor'da initialization
this.enableBorder = new BooleanSetting("Enable Border", true);

// Ayarları ekle
addSetting(enableBorder);

// Render metodunda kullanım
if (enableBorder.getValue()) {
    int borderWidth = 3;
    RenderUtil.drawRoundedRect(context, x, y, borderWidth, height, radius, accentColor);
}
```

## Özellikler

### Border Özellikleri
- **Genişlik**: 3 piksel (sabit)
- **Konum**: Sol kenar
- **Renk**: Accent color veya gradient renk
- **Yuvarlatma**: Panel radius'una uyumlu
- **Anti-aliasing**: Ultra smooth rendering

### Border Stilleri (Bazı Modüllerde)
- **Solid**: Düz renkli border
- **Gradient**: Gradient renkli border
- **Glow**: Parlayan efektli border
- **None**: Border yok

## Avantajlar

### Esneklik
- İstediğiniz zaman açıp kapatabilirsiniz
- Minimal görünüm için border'ı kapatın
- Modern görünüm için border'ı açın

### Performans
- Border kapalıyken render edilmez
- Daha az çizim işlemi = daha iyi FPS

### Özelleştirme
- Her HUD için ayrı ayrı kontrol
- Bazı HUD'larda border açık, bazılarında kapalı olabilir
- Kendi tarzınızı yaratın

## Teknik Detaylar

### Implementasyon
- Her HUD modülüne `BooleanSetting enableBorder` eklendi
- Varsayılan değer: `true` (açık)
- Border çizimi `if (enableBorder.getValue())` ile kontrol ediliyor
- Border style seçenekleri de enableBorder'a bağlı

### Render Sırası
1. Glass morphism panel
2. Border (eğer açıksa)
3. Border style efektleri (eğer açıksa)
4. İçerik (text, icon, vb.)

### Smooth Rendering
- Border'lar anti-aliasing ile çiziliyor
- Yumuşak, profesyonel görünüm
- Piksel görünmüyor

## Örnekler

### Border Açık
```
┌───────────────┐
│███ CPS: 12   │  <- 3px renkli border
│███ L: 8 R: 4 │
└───────────────┘
```

### Border Kapalı
```
┌───────────────┐
│   CPS: 12     │  <- Border yok
│   L: 8 R: 4   │
└───────────────┘
```

## Notlar

- Border kapalı olsa bile panel border'ı (outline) hala çizilebilir (border style ayarına bağlı)
- Sol renkli border ile panel outline'ı farklı şeylerdir
- Enable Border sadece sol 3px renkli border'ı kontrol eder

## Sonuç

Artık tüm HUD modüllerinde border'ı istediğiniz gibi kontrol edebilirsiniz. Minimal bir görünüm mü istiyorsunuz? Border'ı kapatın. Modern, renkli bir görünüm mü? Border'ı açın ve gradient renklerle özelleştirin!
