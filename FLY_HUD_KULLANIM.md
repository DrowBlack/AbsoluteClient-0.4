# Fly Modülü HUD Kullanım Kılavuzu

## Eklenen Özellikler

Fly modülüne görüntüdeki gibi 2D HUD (ekran göstergesi) eklendi. Bu gösterge şu bilgileri gösterir:

### Gösterilen Bilgiler

1. **Speed** - Hareket hızı (blok/saniye ve ham değer)
   - Format: `Speed = 0.20 | 3.03`
   - İlk değer: Ham hız
   - İkinci değer: Blok/saniye (BPS)

2. **Ymotion** - Dikey hareket (Y ekseni)
   - Format: `Ymotion = -0.01`
   - Pozitif: Yukarı hareket
   - Negatif: Aşağı hareket

3. **Ground** - Yerde olma durumu
   - Format: `Ground = YES` veya `Ground = NO`
   - YES: Oyuncu yerde
   - NO: Oyuncu havada

4. **Fall dst** - Düşme mesafesi
   - Format: `Fall dst = 1.1`
   - Oyuncunun ne kadar düştüğünü gösterir

5. **Hurt** - Hasar durumu
   - Format: `Hurt = M=F,N=F,S=F`
   - M: Matrix hasar
   - N: NCP hasar
   - S: SunRise hasar
   - T: True (hasar aldı)
   - F: False (hasar almadı)

6. **Fly time** - Uçuş süresi
   - Format: `Fly time = 2.40s` veya `Fly time = 1m 30.50s`
   - Modül aktif olduğu süreyi gösterir

## Nasıl Kullanılır

### 1. Modülü Aktifleştirme
```
1. ClickGUI'yi aç (varsayılan: Right Shift)
2. Movement kategorisine git
3. "Fly" modülünü bul
4. Tıklayarak aktifleştir
```

### 2. HUD'ı Gösterme/Gizleme
```
1. Fly modülüne tıkla
2. Ayarlar menüsünde "Show HUD" seçeneğini bul
3. Açık/Kapalı yap
```

### 3. HUD Konumunu Değiştirme
HUD varsayılan olarak ekranın sol üst köşesinde (x=10, y=100) konumunda görünür.

Konumu değiştirmek için `Fly.java` dosyasında şu değerleri düzenleyin:
```java
// HUD position
private int hudX = 10;   // Yatay konum (soldan sağa)
private int hudY = 100;  // Dikey konum (yukarıdan aşağıya)
```

### Örnek Konumlar:
- **Sol üst**: `hudX = 10, hudY = 10`
- **Sağ üst**: `hudX = ekran genişliği - 160, hudY = 10`
- **Sol alt**: `hudX = 10, hudY = ekran yüksekliği - 70`
- **Orta**: `hudX = ekran genişliği / 2 - 75, hudY = ekran yüksekliği / 2`

## Görsel Özelleştirme

### Renk Değiştirme
HUD'ın rengini değiştirmek için `onRender2D` metodunda şu satırı düzenleyin:
```java
int color = 0xFF00FFAA; // Cyan (mavi-yeşil)
```

Renk formatı: `0xAARRGGBB`
- AA: Alpha (şeffaflık) - FF = opak
- RR: Kırmızı
- GG: Yeşil
- BB: Mavi

### Örnek Renkler:
```java
int color = 0xFF00FFAA; // Cyan (varsayılan)
int color = 0xFFFF0000; // Kırmızı
int color = 0xFF00FF00; // Yeşil
int color = 0xFF0000FF; // Mavi
int color = 0xFFFFFF00; // Sarı
int color = 0xFFFF00FF; // Magenta
int color = 0xFFFFFFFF; // Beyaz
```

### Arka Plan Değiştirme
Arka plan rengini değiştirmek için:
```java
int bgColor = 0x80000000; // Yarı saydam siyah
```

Daha koyu arka plan:
```java
int bgColor = 0xC0000000; // Daha koyu siyah
```

Tamamen saydam (arka plan yok):
```java
int bgColor = 0x00000000; // Tamamen saydam
```

### Boyut Ayarlama
HUD kutusunun boyutunu ayarlamak için:
```java
int width = 150;  // Genişlik (piksel)
int height = lineHeight * 6 + 4; // Yükseklik (otomatik)
```

Satır yüksekliğini değiştirmek için:
```java
int lineHeight = 10; // Satırlar arası boşluk
```

## Mod Ayarları

### Visualization Ayarı
- **Açıklama**: Genel görselleştirme kontrolü
- **Varsayılan**: Açık (true)
- **Etki**: Ana görselleştirme özelliklerini kontrol eder

### Show HUD Ayarı
- **Açıklama**: 2D HUD göstergesini göster/gizle
- **Varsayılan**: Açık (true)
- **Etki**: Sadece HUD'ı kontrol eder

## Performans Notları

HUD her frame'de çizilir, bu nedenle:
- Minimal performans etkisi vardır
- Düşük FPS'de sorun yaratmaz
- Gerekirse "Show HUD" ile kapatılabilir

## Sorun Giderme

### HUD Görünmüyor
1. "Show HUD" ayarının açık olduğundan emin olun
2. Fly modülünün aktif olduğunu kontrol edin
3. Oyunda olduğunuzdan emin olun (menüde değil)

### HUD Yanlış Konumda
1. `hudX` ve `hudY` değerlerini kontrol edin
2. Ekran çözünürlüğünüze göre ayarlayın
3. Negatif değerler kullanmayın

### Metin Okunamıyor
1. Renk kontrastını artırın
2. Arka plan opaklığını artırın
3. Font boyutunu değiştirin (gelişmiş)

## Gelişmiş Özelleştirme

### Font Değiştirme
Farklı bir font kullanmak için:
```java
// Minecraft'ın varsayılan fontu yerine
context.drawText(mc.textRenderer, text, x, y, color, true);

// Özel font kullanmak için (eğer varsa)
// customFont.drawString(text, x, y, color);
```

### Gölge Ekleme/Kaldırma
```java
// Gölgeli metin (varsayılan)
context.drawText(mc.textRenderer, text, x, y, color, true);

// Gölgesiz metin
context.drawText(mc.textRenderer, text, x, y, color, false);
```

### Animasyon Ekleme
HUD'a fade-in/fade-out animasyonu eklemek için:
```java
private float hudAlpha = 0.0f;

// onTick içinde
if (isEnabled()) {
    hudAlpha = Math.min(1.0f, hudAlpha + 0.05f);
} else {
    hudAlpha = Math.max(0.0f, hudAlpha - 0.05f);
}

// onRender2D içinde
int color = (int)(0xFF * hudAlpha) << 24 | 0x00FFAA;
```

## Örnek Kullanım Senaryoları

### 1. Matrix Sunucusunda
```
Mode: MatrixChunk
Show HUD: Açık
Konum: Sol üst (varsayılan)
```
HUD, bypass durumunu ve hızı takip etmenize yardımcı olur.

### 2. Test/Debug
```
Mode: Rage
Show HUD: Açık
Konum: Ekran ortası
```
Tüm değerleri net görmek için ortada konumlandırın.

### 3. Kayıt/Streaming
```
Show HUD: Kapalı
```
Kayıt sırasında HUD'ı gizleyin.

## Teknik Detaylar

### Render Sırası
1. Arka plan çizilir (fill)
2. Her satır sırayla yazılır
3. Gölgeler otomatik eklenir

### Güncelleme Sıklığı
- HUD her frame güncellenir (~60 FPS)
- Değerler gerçek zamanlı hesaplanır
- Fly time her saniye güncellenir

### Bellek Kullanımı
- Minimal bellek kullanımı
- String formatlaması optimize edilmiş
- Garbage collection etkisi düşük

## Sonuç

Fly modülü artık görüntüdeki gibi detaylı bir HUD'a sahip. Tüm uçuş bilgilerinizi gerçek zamanlı olarak takip edebilirsiniz!

Herhangi bir sorun yaşarsanız veya özelleştirme yardımına ihtiyacınız olursa, bu kılavuzu referans alabilirsiniz.
