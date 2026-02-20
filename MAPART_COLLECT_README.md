# MapArtCollect Modülü - Kullanım Kılavuzu

## 📋 Genel Bakış

MapArtCollect, Minecraft 1.21.4 (Fabric) için gelişmiş bir harita arşivleme ve yönetim modülüdür. Envanterdeki haritaları otomatik olarak tarar, arşivler ve özel bir GUI üzerinde yönetmenizi sağlar.

## ✨ Özellikler

### 1. Otomatik Harita Arşivleme
- **Auto Save** ayarı aktif olduğunda envantere giren her yeni haritayı otomatik olarak arşive kaydeder
- Harita ID'lerini ve metadata'larını `maparts.json` dosyasında saklar
- Harita önizlemelerini `screenshots/maparts/` klasöründe PNG formatında kaydeder

### 2. Gelişmiş GUI (MapArt Screen)
- **Grid Görünümü**: Tüm haritalar 5 sütunlu grid düzeninde görüntülenir
- **Scrollbar Desteği**: Çok sayıda harita için kaydırma desteği
- **Drag-and-Drop**: Haritaları sürükleyerek yeniden düzenleyebilirsiniz
- **Hover Efektleri**: Fare ile üzerine geldiğinizde haritalar vurgulanır

### 3. Detaylı Bilgi Paneli
Bir haritaya sağ tıkladığınızda şu bilgileri görebilirsiniz:
- **Map ID**: Haritanın benzersiz kimliği
- **Oluşturulma Tarihi**: Haritanın arşive eklendiği tarih ve saat
- **Scale**: Harita ölçeği (1:1, 1:2, 1:4, 1:8, 1:16)
- **Locked**: Haritanın kilitli olup olmadığı
- **Dimension**: Haritanın hangi boyutta oluşturulduğu (overworld, nether, end)
- **Center X/Z**: Haritanın merkez koordinatları

### 4. Harita Yönetimi
- **Silme**: Info panelinden haritaları silebilirsiniz
- **Önizleme**: Her harita 128x128 piksel önizleme ile gösterilir
- **Texture Cache**: Performans için texture önbellekleme

## 🎮 Kullanım

### Modülü Aktifleştirme
1. ClickGUI'yi açın (varsayılan tuş: Right Shift)
2. **Misc** kategorisine gidin
3. **MapArtCollect** modülünü bulun ve aktifleştirin
4. Varsayılan tuş ataması: **M** (değiştirilebilir)

### Ayarlar
- **Auto Save**: Otomatik harita kaydetmeyi açar/kapatır (varsayılan: Açık)

### GUI Kontrolleri
- **Sol Tık + Sürükle**: Haritaları taşıyın
- **Sağ Tık**: Harita bilgilerini görüntüleyin
- **Mouse Scroll**: Grid'de yukarı/aşağı kaydırın
- **ESC**: GUI'yi kapatın

### Info Panel Kontrolleri
- **X Butonu**: Info panelini kapatın
- **Delete Map Butonu**: Seçili haritayı arşivden silin

## 🔧 Teknik Detaylar

### Minecraft 1.21.4 Uyumluluğu
Bu modül Minecraft 1.21.4'ün yeni **Data Components API**'sini kullanır:
- `DataComponentTypes.MAP_ID` - Harita ID'sini almak için
- `MapIdComponent` - Harita bileşeni
- `MapState` - Harita durumu ve verileri
- `MapColor.get()` - Harita renklerini almak için

### Veri Saklama
```
maparts.json          # Harita metadata'ları (JSON formatında)
screenshots/maparts/  # Harita önizlemeleri (PNG formatında)
  ├── 0.png
  ├── 1.png
  └── ...
```

### MapArtData Yapısı
```java
{
  "mapId": 0,
  "createdDate": "2026-02-20 17:22:00",
  "scale": 0,
  "locked": false,
  "unlimitedTracking": false,
  "dimension": "minecraft:overworld",
  "centerX": 0,
  "centerZ": 0
}
```

## 🎨 Harita Birleştirme (Gelecek Özellik)

Şu anda haritaları sürükleyebilirsiniz, ancak birleştirme özelliği henüz tam olarak uygulanmamıştır. Gelecek güncellemelerde:
- Birden fazla haritayı seçebilme
- Haritaları yan yana hizalayarak büyük resimler oluşturma
- Birleştirilmiş haritaları tek bir dosya olarak kaydetme

## 🐛 Bilinen Sorunlar

1. **unlimitedTracking Field**: Bu field private olduğu için şu anda varsayılan değer (false) kullanılıyor
2. **MapColor.COLORS**: Private field olduğu için `MapColor.get()` metodu kullanılıyor

## 📝 Notlar

- Harita önizlemeleri 128x128 piksel boyutundadır (Minecraft harita boyutu)
- Harita renkleri MapColor sisteminden otomatik olarak alınır
- Texture'lar performans için önbelleklenir
- GUI kapatıldığında texture'lar otomatik olarak temizlenir

## 🔄 Güncelleme Geçmişi

### v1.0.0 (2026-02-20)
- İlk sürüm
- Otomatik harita arşivleme
- Grid görünümü ve scrollbar
- Detaylı bilgi paneli
- Harita silme özelliği
- Minecraft 1.21.4 Data Components API desteği

## 💡 İpuçları

1. **Performans**: Çok fazla harita varsa (100+), önizleme yükleme biraz zaman alabilir
2. **Yedekleme**: `maparts.json` dosyasını düzenli olarak yedekleyin
3. **Temizlik**: Kullanmadığınız haritaları info panelinden silebilirsiniz
4. **Organizasyon**: Haritaları sürükleyerek istediğiniz sırada düzenleyebilirsiniz

## 🤝 Katkıda Bulunma

Bu modül Absolute Client'ın bir parçasıdır. Önerileriniz ve hata raporlarınız için lütfen proje deposunu kullanın.

---

**Geliştirici**: Absolute Client Team  
**Versiyon**: 1.0.0  
**Minecraft Versiyonu**: 1.21.4 (Fabric)  
**Son Güncelleme**: 20 Şubat 2026
