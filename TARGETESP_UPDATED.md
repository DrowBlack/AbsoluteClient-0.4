# TargetESP - Güncellenmiş Versiyon

## 🎯 Yeni Özellikler

### 2D Billboard Rendering
- Oyuncunun **önünde** (1cm mesafede) render edilir
- Her zaman kameraya bakar (billboard effect)
- **Z-ekseni** etrafında döner (sağa-sola dönme efekti)

### Geliştirilmiş Glow Sistemi
- **Glow Radius**: Işıma yarıçapı ayarlanabilir (0.05-0.5)
- **Glow Layers**: Katman sayısı artırıldı (1-15)
- **Glow Intensity**: Parlaklık yoğunluğu kontrolü (0.3-2.0)
- Daha parlak çekirdek, yumuşak dış glow

### Yeni Efektler
- **Pulse Effect**: Nabız gibi büyüyüp küçülme
- **Pulse Speed**: Nabız hızı ayarı
- **Rainbow Pulse**: Renkli nabız efekti

## ⚙️ Ayarlar

| Ayar | Varsayılan | Aralık | Açıklama |
|------|-----------|--------|----------|
| Color Mode | Static | 4 mod | Renk modu |
| Base Color | Magenta | RGBA | Ana renk (mor/pembe) |
| Rotation Speed | 2.0 | 0-10 | Dönme hızı |
| Scale | 0.8 | 0.3-2.0 | Boyut |
| Distance | 0.5 | 0.1-2.0 | Oyuncudan uzaklık |
| Glow Radius | 0.15 | 0.05-0.5 | Işıma yarıçapı |
| Glow Layers | 8 | 1-15 | Işıma katmanları |
| Glow Intensity | 1.0 | 0.3-2.0 | Parlaklık |
| Bracket Size | 0.3 | 0.1-0.5 | Köşe boyutu |
| Pulse Effect | true | bool | Nabız efekti |
| Pulse Speed | 2.0 | 0.5-5.0 | Nabız hızı |
| Through Walls | true | bool | Duvardan görünme |

## 🎨 Renk Modları

1. **Static**: Sabit renk (mor/pembe varsayılan)
2. **RGB Chroma**: Gökkuşağı animasyonu
3. **Rainbow Pulse**: Nabız + gökkuşağı
4. **Health Based**: Can bazlı (yeşil→kırmızı)

## 🔥 Maksimum Glow Efekti İçin

```
Glow Radius: 0.25
Glow Layers: 12
Glow Intensity: 1.5
Pulse Effect: true
Pulse Speed: 2.0
Color: Magenta (255, 0, 255, 255)
```

## 💡 Önerilen Ayarlar

### Resimdeki Gibi (Mor Parlak)
```
Color Mode: Static
Base Color: RGB(255, 0, 255, 255) - Magenta
Rotation Speed: 2.5
Scale: 0.8
Distance: 0.5
Glow Radius: 0.2
Glow Layers: 10
Glow Intensity: 1.3
Bracket Size: 0.3
Pulse Effect: true
Pulse Speed: 2.0
```

### Maksimum Parlaklık
```
Color Mode: Rainbow Pulse
Rotation Speed: 3.0
Scale: 1.0
Glow Radius: 0.3
Glow Layers: 15
Glow Intensity: 2.0
Pulse Effect: true
```

### Performans Dostu
```
Glow Layers: 5
Glow Intensity: 0.8
Pulse Effect: false
```

## 🎮 Nasıl Çalışır?

1. **Billboard Positioning**: Oyuncunun pozisyonundan kameraya doğru vektör hesaplanır
2. **Distance Offset**: Belirlenen mesafe kadar oyuncunun önüne yerleştirilir
3. **Camera Facing**: Yaw ve Pitch ile kameraya döndürülür
4. **Z-Axis Rotation**: Z ekseni etrafında döndürülür (sağa-sola)
5. **Multi-Layer Glow**: Birden fazla katman ile parlak glow efekti

## 🔧 Teknik Detaylar

### Billboard Hesaplama
```java
Vec3d playerToCamera = cameraPos.subtract(interpolatedPos).normalize();
Vec3d billboardPos = interpolatedPos.add(
    playerToCamera.x * distance,
    player.getHeight() * 0.6, // Göğüs hizası
    playerToCamera.z * distance
);
```

### Glow Algoritması
```java
// Agresif alpha falloff - parlak çekirdek
float alphaMultiplier = Math.pow(1.0f - normalizedLayer, 2.0) * intensity;
```

### Pulse Efekti
```java
float pulseValue = Math.sin(time * pulseSpeed) * 0.15f + 1.0f;
size *= pulseValue;
```

## 📊 Performans

- **Düşük Ayarlar**: ~0.05ms per entity
- **Orta Ayarlar**: ~0.1ms per entity  
- **Yüksek Ayarlar**: ~0.2ms per entity

Glow Layers en büyük performans etkisi yapar.

## ✅ Değişiklikler

### Eski Versiyon
- 3D dünya uzayında render
- Oyuncunun etrafında
- Y-ekseni rotasyonu
- Basit bloom

### Yeni Versiyon
- ✅ 2D billboard (kameraya bakar)
- ✅ Oyuncunun önünde
- ✅ Z-ekseni rotasyonu (sağa-sola)
- ✅ Gelişmiş glow sistemi
- ✅ Pulse efekti
- ✅ Daha fazla özelleştirme
- ✅ Daha parlak görünüm

## 🎯 Sonuç

Artık resimdeki gibi oyuncunun önünde duran, parlak mor/pembe glow efektli, sağa-sola dönen 2D billboard target box'ınız var!

---

**Versiyon**: 2.0.0  
**Güncelleme**: 2026-02-14  
**Durum**: ✅ Hazır
