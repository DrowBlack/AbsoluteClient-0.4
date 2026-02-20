# 🎨 Shader GUI - Hızlı Başlangıç Kılavuzu

## 🚀 Hızlı Başlangıç

### GUI'yi Açma

**En Kolay Yol:**
1. Oyunda chat'i aç (T tuşu)
2. Şunu yaz: `>shadergui`
3. Enter'a bas

**Alternatif Yollar:**
- Classic GUI'deyken → Sağ üstteki **"Shader GUI"** mor butonuna tıkla
- Modern GUI'deyken → Sol sidebar'ın altındaki **"Shader GUI"** mor butonuna tıkla

## 🎮 Temel Kontroller

### 📦 Panel Yönetimi

```
┌─────────────────┐
│   Combat        │  ← Header (Başlık)
├─────────────────┤
│ ☐ KillAura      │  ← Modüller
│ ☐ Velocity      │
│ ☑ AutoClicker   │  ← Aktif modül (yeşil tik)
└─────────────────┘
```

**Panel Kontrolü:**
- 🖱️ **Sol Tık + Sürükle** (Header üzerinde) → Paneli taşı
- 🖱️ **Sağ Tık** (Header üzerinde) → Paneli aç/kapat
- 🖱️ **Mouse Scroll** (Panel üzerinde) → Yukarı/aşağı kaydır

### 🔧 Modül Kontrolü

**Modül Açma/Kapatma:**
- 🖱️ **Sol Tık** (Modül üzerinde) → Modülü aç/kapat
- ✅ Yeşil tik = Modül aktif
- ⬜ Gri kutu = Modül kapalı

**Ayarları Gösterme:**
- 🖱️ **Sağ Tık** (Modül üzerinde) → Ayarları göster/gizle
- ▶ Ok sağa = Ayarlar kapalı
- ▼ Ok aşağı = Ayarlar açık

### 🔍 Arama Özelliği

```
┌─────────────────────────────┐
│ 🔍 Search modules...        │  ← Arama çubuğu
└─────────────────────────────┘
```

**Kullanım:**
1. Arama çubuğuna tıkla
2. Modül adını yazmaya başla (örn: "kill")
3. Sadece eşleşen modüller gösterilir
4. **ESC** tuşu ile aramadan çık

**İpucu:** Büyük/küçük harf fark etmez!

## ⚙️ Ayar Tipleri

### 1️⃣ Boolean (Açık/Kapalı)

```
Players Only        [✓]  ← Aktif
Teams               [ ]  ← Kapalı
```

**Kullanım:** Üzerine tıkla → Aç/kapat

### 2️⃣ Number (Sayı/Slider)

```
Range: 4.5
[████████░░░░░░░░]  ← Slider
```

**Kullanım:** 
- Slider'ı sürükle
- Veya slider üzerine tıkla

### 3️⃣ Mode (Seçenek)

```
Mode: Single    ▶  ← Kapalı
```

**Açık hali:**
```
Mode: Single    ▼
  ● Single         ← Seçili
  ○ Multi
  ○ Switch
```

**Kullanım:**
- Üzerine tıkla → Menüyü aç
- Seçeneğe tıkla → Seç

### 4️⃣ Color (Renk)

```
Color: [🟣]  ▶  ← Kapalı
```

**Açık hali:**
```
Color: [🟣]  ▼
  Hue:        [████████░░░░]
  Saturation: [████████░░░░]
  Brightness: [████████░░░░]
```

**Kullanım:**
- Üzerine tıkla → Renk seçiciyi aç
- Slider'ları sürükle → Rengi ayarla

## 🎨 Kategoriler

GUI'de 5 ana kategori var:

| Kategori | İçerik | Örnek Modüller |
|----------|--------|----------------|
| ⚔️ **Combat** | Savaş modülleri | KillAura, Velocity, AutoClicker |
| 🏃 **Movement** | Hareket modülleri | Flight, Speed, NoFall |
| 🔧 **Miscellaneous** | Yardımcı modüller | AutoTool, FastPlace, Timer |
| 💻 **Client** | İstemci ayarları | ClickGUI, HUD, Colors |
| 👁️ **Visuals** | Görsel modüller | ESP, Tracers, Nametags |

## 💡 İpuçları ve Püf Noktaları

### ⚡ Hızlı Erişim
```
Komut: >shadergui
Kısayol: Diğer GUI'lerden geçiş butonları
```

### 🎯 Verimli Kullanım
1. **Arama kullan** → Modülü hızlıca bul
2. **Panelleri düzenle** → Sık kullandıklarını ortaya al
3. **Scroll kullan** → Uzun listelerde gezin

### 🎨 Görsel Özellikler
- **Mor vurgu** → Aktif öğeler
- **Yeşil tik** → Açık modüller
- **Gri metin** → Kapalı öğeler
- **Yumuşak animasyonlar** → Her şey akıcı

### 🖱️ Mouse İpuçları
- **Hover** (üzerine gel) → Buton rengi değişir
- **Drag** (sürükle) → Panelleri taşı
- **Scroll** (kaydır) → Uzun listelerde gezin
- **Right-click** (sağ tık) → Ayarları aç

## 🔄 GUI'ler Arası Geçiş

### Shader GUI'den Diğerlerine

Sağ üstteki butonlar:

```
┌──────────────┐
│ Classic GUI  │  ← Yeşil buton → Classic GUI'ye geç
├──────────────┤
│ Modern GUI   │  ← Turuncu buton → Modern GUI'ye geç
└──────────────┘
```

### Diğer GUI'lerden Shader GUI'ye

**Classic GUI'den:**
- Sağ üstte **"Shader GUI"** mor butonu

**Modern GUI'den:**
- Sol sidebar'ın altında **"Shader GUI"** mor butonu

## 🎮 Örnek Kullanım Senaryoları

### Senaryo 1: KillAura Modülünü Aktifleştir

1. Shader GUI'yi aç (`>shadergui`)
2. **Combat** panelini bul (soldan ilk panel)
3. **KillAura** modülüne **sol tık**
4. ✅ Yeşil tik görünür → Modül aktif!

### Senaryo 2: KillAura Menzilini Ayarla

1. KillAura modülüne **sağ tık** → Ayarlar açılır
2. **Range** slider'ını bul
3. Slider'ı **sürükle** → Menzili ayarla (örn: 4.5)
4. Bırak → Ayar kaydedilir

### Senaryo 3: Flight Modülünü Bul ve Aç

1. Üstteki **arama çubuğuna tıkla**
2. **"flight"** yaz
3. Sadece Flight modülü gösterilir
4. **Sol tık** → Modül aktif!
5. **ESC** → Aramadan çık

### Senaryo 4: ESP Rengini Değiştir

1. **Visuals** panelini bul (sağdan 2. panel)
2. **ESP** modülüne **sağ tık** → Ayarlar açılır
3. **Color** ayarına tıkla → Renk seçici açılır
4. **Hue slider'ını sürükle** → Rengi değiştir
5. İstediğin rengi bul → Tıkla

## 🐛 Sorun Giderme

### GUI Açılmıyor
```
Çözüm 1: >shadergui komutunu tekrar dene
Çözüm 2: Oyunu yeniden başlat
Çözüm 3: Classic/Modern GUI'den geçiş butonunu kullan
```

### Paneller Görünmüyor
```
Çözüm: Panelleri sağ tıklayarak aç
```

### Scroll Çalışmıyor
```
Çözüm: Mouse'u panel üzerine getir, sonra scroll yap
```

### Ayarlar Kayboldu
```
Çözüm: Modüle sağ tıkla → Ayarlar tekrar açılır
```

## 🎓 Gelişmiş Özellikler

### Çoklu Panel Yönetimi
- Panelleri istediğin yere taşı
- Kullanmadıklarını kapat (sağ tık)
- Ekranı düzenle

### Hızlı Modül Değiştirme
- Arama ile hızlıca bul
- Tek tıkla aç/kapat
- Ayarları hızlıca değiştir

### Tema Uyumu
- Mor vurgu rengi (#8A2BE2)
- Koyu tema (göz yormaz)
- Smooth animasyonlar

## 📊 Kısayol Tablosu

| Aksiyon | Kontrol | Sonuç |
|---------|---------|-------|
| GUI Aç | `>shadergui` | Shader GUI açılır |
| Panel Taşı | Sol Tık + Sürükle (Header) | Panel hareket eder |
| Panel Aç/Kapat | Sağ Tık (Header) | Panel açılır/kapanır |
| Modül Aç/Kapat | Sol Tık (Modül) | Modül aktif/pasif olur |
| Ayarları Göster | Sağ Tık (Modül) | Ayarlar açılır/kapanır |
| Scroll | Mouse Scroll (Panel) | Liste kayar |
| Arama | Tıkla + Yaz (Arama çubuğu) | Modüller filtrelenir |
| Aramadan Çık | ESC | Normal görünüm |
| GUI Kapat | ESC | GUI kapanır |

## 🎉 Başarılar

Artık Shader GUI'yi kullanmaya hazırsın! 

**Önemli:** 
- Modülleri test et
- Ayarları dene
- Kendi düzenini oluştur

**Kolay gelsin! 🚀**

---

**Sorular?**
- README.md dosyasına bak
- Shader detayları için SHADER_GUI_README.md'ye bak
- Kod örnekleri için kaynak dosyalara bak
