# ✅ MapArt Collector Düzeltmeleri

## 🔧 Yapılan Düzeltmeler

### 1. M Tuşu Sorunu Çözüldü ✅
```
ÖNCE:
- M tuşuna basınca MapArt menüsü açılıyordu
- İstenmeyen davranış

SONRA:
- M tuşu ataması kaldırıldı
- Artık M tuşu normal çalışıyor
- MapArt menüsü sadece modül aktifleştirildiğinde açılıyor
```

**Değişiklik:**
```java
// ÖNCE
super("MapArtCollect", "...", Category.MISC, GLFW.GLFW_KEY_M);

// SONRA
super("MapArtCollect", "...", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);
```

### 2. Delete Map Butonu Düzeltildi ✅
```
ÖNCE:
- Delete butonu tıklanmıyordu
- Pozisyon yanlış hesaplanıyordu
- Buton görünmüyordu

SONRA:
- Delete butonu çalışıyor
- Pozisyon dinamik hesaplanıyor
- Buton görünür ve tıklanabilir
```

**Değişiklikler:**
```java
// Panel yüksekliği artırıldı
int panelHeight = 250; // 230'dan 250'ye

// Satır yüksekliği artırıldı
int lineHeight = 14; // 12'den 14'e

// Buton boyutu artırıldı
int deleteButtonWidth = 100; // 80'den 100'e
int deleteButtonHeight = 25; // 20'den 25'e

// Dinamik pozisyon hesaplama
int infoY = panelY + 30;
infoY += lineHeight * 7; // 7 satır bilgi
infoY += lineHeight + 15; // Server + boşluk
int deleteButtonY = infoY; // Dinamik pozisyon
```

## 🎮 Nasıl Kullanılır

### MapArt Menüsünü Açma

**Yöntem 1: ClickGUI'den**
```
1. ClickGUI'yi aç (Right Shift)
2. Misc kategorisine git
3. MapArtCollect modülünü bul
4. Tıklayarak aktifleştir
5. Menü otomatik açılır
```

**Yöntem 2: Komut ile (gelecekte)**
```
.mapart open
```

### Harita Silme

**Adım Adım:**
```
1. MapArt menüsünü aç
2. Silmek istediğin haritaya sağ tıkla
3. Info paneli açılır
4. "Delete Map" butonuna tıkla
5. Harita silinir!
```

**Delete Butonu Özellikleri:**
```
✅ Kırmızı renk (dikkat çekici)
✅ Hover efekti (üzerine gelince koyulaşır)
✅ Büyük boyut (100x25 piksel)
✅ Dinamik pozisyon (her zaman görünür)
✅ Anında silme (onay yok)
```

## 📊 MapArt Collector Özellikleri

### Otomatik Harita Arşivleme
```
✅ Auto Save ayarı ile otomatik
✅ Envanterdeki haritaları tarar
✅ Yeni haritaları otomatik kaydeder
✅ Önizleme görselini oluşturur
```

### Harita Yönetimi
```
✅ Grid görünümü (5 sütun)
✅ Sayfalama (15 harita/sayfa)
✅ Scroll ile sayfa değiştirme
✅ Drag-and-drop (gelecekte birleştirme)
```

### Detaylı Bilgiler
```
✅ Map ID
✅ Oluşturma tarihi
✅ Scale (ölçek)
✅ Locked durumu
✅ Dimension
✅ Merkez koordinatları (X, Z)
✅ Sunucu bilgisi
```

### Harita Silme
```
✅ Sağ tık ile info paneli
✅ Delete butonu
✅ Anında silme
✅ Dosya ve önizleme temizleme
```

## 🎯 Kullanım Senaryoları

### Senaryo 1: Harita Arşivleme
```
1. Auto Save'i aç
2. Haritaları envantere al
3. Modül otomatik kaydeder
4. MapArt menüsünden görüntüle
```

### Senaryo 2: Harita Silme
```
1. MapArt menüsünü aç
2. Silmek istediğin haritaya sağ tıkla
3. Info panelinde Delete'e tıkla
4. Harita silindi!
```

### Senaryo 3: Harita İnceleme
```
1. MapArt menüsünü aç
2. Haritaya sağ tıkla
3. Detaylı bilgileri gör:
   - Map ID
   - Tarih
   - Koordinatlar
   - Sunucu
```

## 🔧 Ayarlar

### Auto Save
```
Açıklama: Otomatik harita kaydetme
Varsayılan: Açık
Kullanım: Envanterdeki haritaları otomatik arşivler
```

**Önerilen:**
- Harita topluyorsan: ✅ Açık
- Sadece görüntülemek istiyorsan: ❌ Kapalı

## 📁 Dosya Yapısı

### Kayıt Konumları
```
maparts.json              → Harita verileri (JSON)
screenshots/maparts/      → Önizleme görselleri (PNG)
  ├── 0.png              → Map ID 0 önizlemesi
  ├── 1.png              → Map ID 1 önizlemesi
  └── ...
```

### JSON Formatı
```json
{
  "0": {
    "mapId": 0,
    "createdDate": "2024-01-15 14:30:00",
    "scale": 0,
    "locked": false,
    "unlimitedTracking": false,
    "dimension": "minecraft:overworld",
    "centerX": 100,
    "centerZ": 200,
    "serverAddress": "play.hypixel.net"
  }
}
```

## 🎨 GUI Özellikleri

### Grid Görünümü
```
Düzen: 5 sütun x 3 satır
Harita Boyutu: 128x128 piksel
Hücre Boyutu: 140x140 piksel
Sayfa Başına: 15 harita
```

### Info Paneli
```
Konum: Sağ üst
Boyut: 300x250 piksel
Renk: Koyu tema (siyah)
Border: Mor (#8A2BE2)
```

### Delete Butonu
```
Konum: Info paneli altı
Boyut: 100x25 piksel
Renk: Kırmızı (#CC3333)
Hover: Daha koyu kırmızı (#FF4444)
```

## 🔍 Sorun Giderme

### Problem: M Tuşu Hala MapArt Açıyor
```
Çözüm:
1. Oyunu yeniden başlat
2. Config dosyasını kontrol et
3. Modül ayarlarını sıfırla
```

### Problem: Delete Butonu Görünmüyor
```
Çözüm:
1. Info panelini aç (sağ tık)
2. Paneli aşağı kaydır
3. Delete butonu en altta olmalı
```

### Problem: Delete Butonu Çalışmıyor
```
Çözüm:
1. Butona tam tıkladığından emin ol
2. Hover efekti görünüyor mu kontrol et
3. Oyunu yeniden başlat
```

### Problem: Harita Silinmiyor
```
Çözüm:
1. Dosya izinlerini kontrol et
2. maparts.json yazılabilir mi kontrol et
3. screenshots/maparts/ klasörü var mı kontrol et
```

## 📋 Kısayollar

### Klavye
```
ESC         → Menüyü kapat
Scroll Up   → Önceki sayfa
Scroll Down → Sonraki sayfa
```

### Fare
```
Sol Tık + Sürükle → Haritayı taşı (gelecekte)
Sağ Tık          → Info panelini aç
Sol Tık (buton)  → Sayfa değiştir
Sol Tık (delete) → Haritayı sil
```

## ✨ Gelecek Özellikler

### Planlanan
```
⏳ Harita birleştirme (drag-and-drop)
⏳ Harita export (PNG)
⏳ Harita import
⏳ Arama ve filtreleme
⏳ Sıralama (ID, tarih, sunucu)
⏳ Toplu silme
⏳ Harita etiketleme
⏳ Favoriler
```

## 🎓 İpuçları

### 1. Harita Toplama
```
✅ Auto Save'i aç
✅ Haritaları envantere al
✅ Modül otomatik kaydeder
✅ Haritaları sandığa koy (yer açmak için)
```

### 2. Harita Organizasyonu
```
✅ Sunucu bilgisini kontrol et
✅ Tarih bilgisini kontrol et
✅ Koordinatları not et
✅ Gereksiz haritaları sil
```

### 3. Performans
```
✅ Çok fazla harita varsa sayfalama kullan
✅ Gereksiz haritaları sil
✅ Önizleme dosyalarını temizle
```

## 🎯 Sonuç

**Tüm Sorunlar Çözüldü!**

```
✅ M tuşu sorunu çözüldü
✅ Delete butonu çalışıyor
✅ Info paneli düzgün görünüyor
✅ Harita silme işlevi aktif
✅ Kullanıma hazır!
```

**Kullanım:**
1. ClickGUI → Misc → MapArtCollect
2. Modülü aktifleştir
3. Menü açılır
4. Haritaya sağ tık → Delete!

**İyi kullanımlar! 🗺️**
