# Fly Modülü HUD - Hızlı Başlangıç

## ✅ Yapılanlar

Fly modülüne görüntüdeki gibi 2D HUD (ekran göstergesi) eklendi.

## 🎮 Nasıl Kullanılır

### 1. Modülü Aç
- ClickGUI'yi aç (Right Shift)
- Movement → Fly
- Modülü aktifleştir

### 2. HUD'ı Göster
- Fly ayarlarında "Show HUD" seçeneği açık olmalı
- Varsayılan olarak AÇIK

## 📊 Gösterilen Bilgiler

```
Speed = 0.20 | 3.03      → Hız (ham | blok/saniye)
Ymotion = -0.01          → Dikey hareket
Ground = NO              → Yerde mi? (YES/NO)
Fall dst = 1.1           → Düşme mesafesi
Hurt = M=F,N=F,S=F       → Hasar durumu
Fly time = 2.40s         → Uçuş süresi
```

## 🎨 Özelleştirme

### Konum Değiştirme
`Fly.java` dosyasında:
```java
private int hudX = 10;   // Yatay (soldan)
private int hudY = 100;  // Dikey (yukarıdan)
```

### Renk Değiştirme
`onRender2D` metodunda:
```java
int color = 0xFF00FFAA; // Cyan (varsayılan)
```

Diğer renkler:
- `0xFFFF0000` - Kırmızı
- `0xFF00FF00` - Yeşil
- `0xFF0000FF` - Mavi
- `0xFFFFFF00` - Sarı
- `0xFFFFFFFF` - Beyaz

## 📍 Popüler Konumlar

```java
// Sol üst (varsayılan)
hudX = 10, hudY = 10

// Sağ üst
hudX = ekran genişliği - 160, hudY = 10

// Sol alt
hudX = 10, hudY = ekran yüksekliği - 70

// Orta
hudX = ekran genişliği / 2 - 75
hudY = ekran yüksekliği / 2
```

## ⚙️ Ayarlar

| Ayar | Açıklama | Varsayılan |
|------|----------|------------|
| Show HUD | HUD'ı göster/gizle | Açık |
| Visualization | Genel görselleştirme | Açık |

## 🔧 Sorun Giderme

**HUD görünmüyor?**
1. "Show HUD" açık mı kontrol et
2. Fly modülü aktif mi kontrol et
3. Oyunda olduğundan emin ol

**Metin okunamıyor?**
1. Rengi değiştir (daha açık/koyu)
2. Arka plan opaklığını artır

## 📝 Dosyalar

- **Modül**: `src/client/java/com/absolute/client/module/impl/movement/Fly.java`
- **Detaylı Kılavuz**: `FLY_HUD_KULLANIM.md`

## ✨ Özellikler

✅ Gerçek zamanlı hız göstergesi
✅ Dikey hareket takibi
✅ Yerde olma durumu
✅ Düşme mesafesi
✅ Hasar durumu (Matrix/NCP/SunRise)
✅ Uçuş süresi sayacı
✅ Özelleştirilebilir konum
✅ Özelleştirilebilir renkler
✅ Minimal performans etkisi

## 🚀 Hemen Kullan

1. Oyunu başlat
2. Fly modülünü aç
3. HUD otomatik görünecek!

Detaylı bilgi için `FLY_HUD_KULLANIM.md` dosyasına bakın.
