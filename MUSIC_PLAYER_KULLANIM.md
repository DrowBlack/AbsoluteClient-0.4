# Music Player Modülü Kullanım Rehberi

Music Player modülü ile Minecraft içinden YouTube veya Spotify müziklerini tarayıcınızda açabilirsiniz!

## Kullanım Yöntemleri

### 1. Chat Komutları (Önerilen)

Oyun içinde chat'e şu komutları yazabilirsiniz:

#### Müzik Çalmak
```
.music play https://youtube.com/watch?v=dQw4w9WgXcQ
```
veya
```
.music play https://open.spotify.com/track/xxxxx
```

#### Müziği Durdurmak
```
.music stop
```

#### Müziği Yeniden Başlatmak
```
.music replay
```

#### Yardım Almak
```
.music help
```

### 2. ClickGUI ile Kullanım

1. ClickGUI'yi açın (varsayılan: Right Shift)
2. "Client" kategorisine gidin
3. "MusicPlayer" modülünü bulun
4. URL kutusuna tıklayın ve müzik linkini yapıştırın
   - Ctrl+V ile clipboard'dan yapıştırabilirsiniz
   - Enter'a basarak kaydedin
   - ESC ile iptal edebilirsiniz
5. Modülü aktif edin

## Ayarlar

### URL
- Çalmak istediğiniz YouTube veya Spotify linkini girin
- Boş bırakırsanız modül uyarı verir

### Auto Play
- Açık: Modül aktif edildiğinde otomatik olarak müziği açar
- Kapalı: Manuel olarak açmanız gerekir

### Volume
- 0-100 arası ses seviyesi (sadece bilgi amaçlı)
- Gerçek ses kontrolü tarayıcıdan yapılır

## Desteklenen Platformlar

✅ YouTube (youtube.com, youtu.be)
✅ Spotify (spotify.com, open.spotify.com)

## Örnekler

### YouTube Video
```
.music play https://www.youtube.com/watch?v=dQw4w9WgXcQ
```

### YouTube Kısa Link
```
.music play https://youtu.be/dQw4w9WgXcQ
```

### Spotify Şarkı
```
.music play https://open.spotify.com/track/3n3Ppam7vgaVa1iaRUc9Lp
```

### Spotify Playlist
```
.music play https://open.spotify.com/playlist/37i9dQZF1DXcBWIGoYBM5M
```

## Notlar

- Müzik tarayıcınızda açılır, Minecraft içinde çalmaz
- Tarayıcınızın varsayılan olarak ayarlanmış olması gerekir
- Müziği durdurmak için tarayıcı sekmesini kapatabilir veya `.music stop` yazabilirsiniz
- URL'yi değiştirmek için yeni bir link ile `.music play` komutunu kullanın

## Sorun Giderme

### "Geçersiz URL" Hatası
- Sadece YouTube ve Spotify linkleri desteklenir
- URL'nin tam olduğundan emin olun

### Tarayıcı Açılmıyor
- Varsayılan tarayıcınızın doğru ayarlandığından emin olun
- Windows'ta: Ayarlar > Uygulamalar > Varsayılan uygulamalar
- Tarayıcınızı yeniden başlatın

### Modül Hemen Kapanıyor
- URL kutusunun boş olmadığından emin olun
- Geçerli bir YouTube veya Spotify linki girdiğinizden emin olun
