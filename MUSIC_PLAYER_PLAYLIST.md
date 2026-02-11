# Music Player - Playlist ve Auto-Play Özellikleri

## Yeni Özellikler

### 1. Auto-Play (Otomatik Çalma)
Şarkı bittiğinde otomatik olarak sıradaki şarkıyı çalar.

**Kullanım:**
```
.music autoplay on   # Otomatik çalmayı aç
.music autoplay off  # Otomatik çalmayı kapat
```

**ClickGUI'den:**
- MusicPlayer modülünü aç
- "Auto-Play" ayarını aktifleştir

### 2. Playlist Sistemi
Birden fazla şarkıyı playlist'e ekleyip sırayla çalabilirsiniz.

## Playlist Komutları

### Playlist'e Şarkı Ekleme
```
.music playlist add <url>
```
**Örnek:**
```
.music playlist add https://youtube.com/watch?v=dQw4w9WgXcQ
.music playlist add https://youtube.com/watch?v=abc123
```

### Playlist'i Görüntüleme
```
.music playlist list
```
Çalan şarkı yeşil ok (▶) ile gösterilir.

### Playlist'ten Şarkı Çıkarma
```
.music playlist remove <index>
```
**Örnek:**
```
.music playlist remove 2  # 2. şarkıyı çıkar
```

### Playlist'i Temizleme
```
.music playlist clear
```

### Playlist'i Çalma
```
.music playlist play
```
Playlist'teki ilk şarkıdan başlar ve auto-play açıksa sırayla devam eder.

## Şarkı Kontrolü

### Sıradaki Şarkı
```
.music next
```

### Önceki Şarkı
```
.music prev
```

## Kullanım Senaryoları

### Senaryo 1: Playlist Oluştur ve Çal
```
.music playlist add https://youtube.com/watch?v=song1
.music playlist add https://youtube.com/watch?v=song2
.music playlist add https://youtube.com/watch?v=song3
.music autoplay on
.music playlist play
```
Artık şarkılar sırayla otomatik çalacak!

### Senaryo 2: Manuel Kontrol
```
.music playlist add https://youtube.com/watch?v=song1
.music playlist add https://youtube.com/watch?v=song2
.music playlist play
# İstediğiniz zaman:
.music next  # Sıradaki şarkıya geç
.music prev  # Önceki şarkıya dön
```

### Senaryo 3: Playlist Bilgisi
```
.music info  # Şu anki şarkı + playlist pozisyonu
.music playlist list  # Tüm playlist'i göster
```

## Özellikler

✅ Şarkı bitince otomatik sıradaki şarkıyı çalar (auto-play açıksa)
✅ Playlist sonuna gelince başa döner (loop)
✅ Manuel olarak next/prev ile şarkı değiştirebilirsiniz
✅ Playlist'i istediğiniz zaman düzenleyebilirsiniz
✅ ClickGUI'den auto-play ayarını açıp kapatabilirsiniz
✅ Chat komutları ve ClickGUI tamamen senkronize

## Tüm Komutlar

```
.music play <url>              - Tek şarkı çal
.music stop                    - Müziği durdur
.music pause                   - Duraklat/Devam et
.music volume <0-100>          - Ses seviyesi
.music seek <saniye>           - İleri/geri sar
.music replay                  - Yeniden başlat
.music info                    - Şarkı bilgisi
.music next                    - Sıradaki şarkı
.music prev                    - Önceki şarkı
.music autoplay <on/off>       - Otomatik çalma
.music playlist add <url>      - Playlist'e ekle
.music playlist remove <index> - Playlist'ten çıkar
.music playlist list           - Playlist'i göster
.music playlist play           - Playlist'i çal
.music playlist clear          - Playlist'i temizle
.music help                    - Yardım
```

## Notlar

- Auto-play açıkken şarkı bitince modül kapanmaz, sıradaki şarkıyı çalar
- Auto-play kapalıyken şarkı bitince modül kapanır (eski davranış)
- Playlist boşsa auto-play çalışmaz
- Playlist sonuna gelince başa döner (sonsuz döngü)
