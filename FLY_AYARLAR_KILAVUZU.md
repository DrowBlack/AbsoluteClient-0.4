# Fly Modülü Ayarlar Kılavuzu

## 📋 Tüm Ayarlar

Fly modülü artık görüntüdeki gibi dinamik ayarlara sahip. Her mod için sadece ilgili ayarlar görünür.

## 🎮 Mod Bazlı Ayarlar

### 1. MatrixChunk Modu
```
Mode: MatrixChunk
├── UpWard (Boolean) - Yukarı hareket
├── DownWard (Boolean) - Aşağı hareket
├── AutoUp (Boolean) - Otomatik yukarı
├── SmoothSpeed (Boolean) - Yumuşak hız
├── SpeedXZ (Number: 0.0-10.0) - Yatay hız
├── NoVanillaKick (Boolean) - Vanilla kick koruması
├── DisableOnFlag (Boolean) - Flag'de kapat
├── Visualization (Boolean) - Görselleştirme
└── Show HUD (Boolean) - HUD göster
```

**Önerilen Ayarlar:**
- UpWard: ✅ Açık
- DownWard: ✅ Açık
- AutoUp: ✅ Açık
- SmoothSpeed: ✅ Açık
- SpeedXZ: 4.5
- NoVanillaKick: ❌ Kapalı
- DisableOnFlag: ✅ Açık

### 2. MatrixOld Modu
```
Mode: MatrixOld
├── DisableOnFlag (Boolean) - Flag'de kapat
├── Visualization (Boolean) - Görselleştirme
└── Show HUD (Boolean) - HUD göster
```

**Önerilen Ayarlar:**
- DisableOnFlag: ✅ Açık

### 3. NCP Modu
```
Mode: NCP
└── Show HUD (Boolean) - HUD göster
```

**Not:** NCP modu minimal ayarlara sahiptir, visualization devre dışıdır.

### 4. StormHVH Modu
```
Mode: StormHVH
├── SpeedY (Number: 0.0-10.0) - Dikey hız
├── Visualization (Boolean) - Görselleştirme
└── Show HUD (Boolean) - HUD göster
```

**Önerilen Ayarlar:**
- SpeedY: 1.0

### 5. Jartex Modu
```
Mode: Jartex
└── Show HUD (Boolean) - HUD göster
```

**Not:** Jartex modu minimal ayarlara sahiptir, visualization devre dışıdır.

### 6. AAC Modu
```
Mode: AAC
├── Visualization (Boolean) - Görselleştirme
└── Show HUD (Boolean) - HUD göster
```

### 7. Rage Modu
```
Mode: Rage
├── SpeedCrate (Number: 0.0-10.0) - Hız çarpanı
├── StepCrate (Number: 0.0-10.0) - Step çarpanı
├── NoVanillaKick (Boolean) - Vanilla kick koruması
├── Visualization (Boolean) - Görselleştirme
└── Show HUD (Boolean) - HUD göster
```

**Önerilen Ayarlar:**
- SpeedCrate: 6.0
- StepCrate: 3.0
- NoVanillaKick: ❌ Kapalı

### 8. Motion Modu
```
Mode: Motion
├── SpeedY (Number: 0.0-10.0) - Dikey hız
├── SpeedXZ (Number: 0.0-10.0) - Yatay hız
├── Visualization (Boolean) - Görselleştirme
└── Show HUD (Boolean) - HUD göster
```

**Önerilen Ayarlar:**
- SpeedY: 1.0
- SpeedXZ: 4.5

### 9. Grim Modu
```
Mode: Grim
├── Visualization (Boolean) - Görselleştirme
└── Show HUD (Boolean) - HUD göster
```

## 📊 Ayar Detayları

### Boolean Ayarlar

#### UpWard
- **Açıklama**: Yukarı hareket kontrolü
- **Mod**: MatrixChunk
- **Varsayılan**: Açık
- **Kullanım**: Space tuşu ile yukarı çıkmanızı sağlar

#### DownWard
- **Açıklama**: Aşağı hareket kontrolü
- **Mod**: MatrixChunk
- **Varsayılan**: Açık
- **Kullanım**: Shift tuşu ile aşağı inmenizi sağlar

#### AutoUp
- **Açıklama**: Otomatik yukarı çıkma
- **Mod**: MatrixChunk
- **Varsayılan**: Açık
- **Kullanım**: Yerde iken otomatik zıplar

#### SmoothSpeed
- **Açıklama**: Yumuşak hız geçişleri
- **Mod**: MatrixChunk
- **Varsayılan**: Açık
- **Kullanım**: Hız değişimlerini yumuşatır

#### NoVanillaKick
- **Açıklama**: Vanilla anti-cheat kick koruması
- **Modlar**: MatrixChunk, Rage
- **Varsayılan**: Kapalı
- **Kullanım**: Vanilla sunucularda kick'i önler

#### DisableOnFlag
- **Açıklama**: Flag algılandığında otomatik kapat
- **Modlar**: MatrixChunk, MatrixOld
- **Varsayılan**: Açık
- **Kullanım**: Güvenlik için önerilir

#### Visualization
- **Açıklama**: Görsel efektler
- **Modlar**: Tüm modlar (Jartex ve NCP hariç)
- **Varsayılan**: Açık
- **Kullanım**: 3D görselleştirme (gelecekte eklenecek)

#### Show HUD
- **Açıklama**: 2D HUD göstergesi
- **Modlar**: Tüm modlar
- **Varsayılan**: Açık
- **Kullanım**: Ekranda bilgi gösterir

### Number Ayarlar

#### SpeedY
- **Açıklama**: Dikey hız çarpanı
- **Modlar**: StormHVH, Motion
- **Aralık**: 0.0 - 10.0
- **Varsayılan**: 1.0
- **Adım**: 0.1
- **Kullanım**: Yukarı/aşağı hareket hızını kontrol eder

#### SpeedXZ
- **Açıklama**: Yatay hız çarpanı
- **Modlar**: MatrixChunk, Motion
- **Aralık**: 0.0 - 10.0
- **Varsayılan**: 4.5
- **Adım**: 0.1
- **Kullanım**: İleri/geri/yan hareket hızını kontrol eder

#### SpeedCrate
- **Açıklama**: Rage modu hız çarpanı
- **Mod**: Rage
- **Aralık**: 0.0 - 10.0
- **Varsayılan**: 6.0
- **Adım**: 0.1
- **Kullanım**: Rage modunda genel hızı artırır

#### StepCrate
- **Açıklama**: Rage modu step çarpanı
- **Mod**: Rage
- **Aralık**: 0.0 - 10.0
- **Varsayılan**: 3.0
- **Adım**: 0.1
- **Kullanım**: Paket gönderme sayısını kontrol eder

## 🎯 Hızlı Ayar Profilleri

### Profil 1: Matrix Güvenli
```
Mode: MatrixChunk
UpWard: ✅
DownWard: ✅
AutoUp: ✅
SmoothSpeed: ✅
SpeedXZ: 3.5
NoVanillaKick: ❌
DisableOnFlag: ✅
```

### Profil 2: Matrix Hızlı
```
Mode: MatrixChunk
UpWard: ✅
DownWard: ✅
AutoUp: ✅
SmoothSpeed: ✅
SpeedXZ: 6.0
NoVanillaKick: ❌
DisableOnFlag: ✅
```

### Profil 3: Rage Test
```
Mode: Rage
SpeedCrate: 8.0
StepCrate: 5.0
NoVanillaKick: ❌
```

### Profil 4: Motion Smooth
```
Mode: Motion
SpeedY: 0.8
SpeedXZ: 3.0
```

## 🔧 Ayar Değiştirme

### ClickGUI'den
1. ClickGUI'yi aç (Right Shift)
2. Movement kategorisine git
3. Fly modülüne tıkla
4. Ayarlar otomatik görünecek
5. Mod değiştirince ayarlar dinamik güncellenir

### Komut ile (gelecekte)
```
.fly mode MatrixChunk
.fly speedxz 5.0
.fly upward true
```

## 📈 Performans İpuçları

### Düşük FPS için
- SmoothSpeed: Kapalı
- Visualization: Kapalı
- Show HUD: Kapalı

### Yüksek Ping için
- DisableOnFlag: Açık
- SpeedXZ: Düşük (3.0-4.0)
- NoVanillaKick: Açık

### Test/Debug için
- Show HUD: Açık
- Visualization: Açık
- Tüm ayarları görüntüle

## ⚠️ Önemli Notlar

1. **Mod Değiştirme**: Mod değiştirdiğinizde ayarlar otomatik güncellenir
2. **Görünürlük**: Sadece aktif mod için gerekli ayarlar görünür
3. **Varsayılan Değerler**: Her ayar optimize edilmiş varsayılan değerlere sahip
4. **Güvenlik**: DisableOnFlag her zaman açık tutulmalı
5. **Test**: Yeni ayarları önce local sunucuda test edin

## 🎨 Ayar Görünümü

Ayarlar ClickGUI'de şu şekilde görünür:

```
┌─────────────────────────┐
│ Fly                     │
├─────────────────────────┤
│ ⚙ Mode: MatrixChunk    │
│ ☑ UpWard               │
│ ☑ DownWard             │
│ ☑ AutoUp               │
│ ☑ SmoothSpeed          │
│ ━ SpeedXZ: 4.5         │
│ ☐ NoVanillaKick        │
│ ☑ DisableOnFlag        │
│ ☑ Visualization        │
│ ☑ Show HUD             │
└─────────────────────────┘
```

Mod değiştirildiğinde:

```
┌─────────────────────────┐
│ Fly                     │
├─────────────────────────┤
│ ⚙ Mode: Rage           │
│ ━ SpeedCrate: 6.0      │
│ ━ StepCrate: 3.0       │
│ ☐ NoVanillaKick        │
│ ☑ Visualization        │
│ ☑ Show HUD             │
└─────────────────────────┘
```

## 🚀 Sonuç

Fly modülü artık görüntüdeki gibi dinamik ayarlara sahip! Her mod için sadece ilgili ayarlar görünür, bu da kullanımı çok daha kolay hale getirir.

Ayarları değiştirirken HUD'da gerçek zamanlı olarak değişiklikleri görebilirsiniz!
