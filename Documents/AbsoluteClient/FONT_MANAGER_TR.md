# Font Modülü

## Genel Bakış
Font modülü, HUD ve GUI elementleri için özel fontlar seçmenizi sağlayan bir Client kategorisi modülüdür. Seçilen fontlar anında uygulanır ve tüm HUD elementlerinde kullanılır.

## Özellikler

### 1. Font Seçimi
- **HUD Font**: HUD elementlerinde kullanılacak fontu seçin
- **GUI Font**: ClickGUI ve diğer GUI elementlerinde kullanılacak fontu seçin
- **Anında Uygulama**: Font değişiklikleri seçildiği anda uygulanır

### 2. Kullanılabilir Fontlar
Modül aşağıdaki fontları destekler:
- Minecraft Default (Varsayılan)
- Poppins (Regular, Medium, SemiBold, Light)
- JetBrainsMono (Regular, Medium, Bold)
- Greycliff CF (Regular, Medium, Bold)
- Comfortaa
- Monsterrat
- SF (Medium, Bold)
- MuseoSans 700

### 3. Kullanım

#### Font Seçim Ekranını Açma
1. ClickGUI'yi açın (varsayılan: Right Shift)
2. Client kategorisine gidin
3. **Font** modülüne **sağ tıklayın**
4. Font seçim ekranı açılacak

#### Font Seçme
1. Font seçim ekranında iki sekme vardır:
   - **HUD Font**: HUD elementleri için
   - **GUI Font**: GUI elementleri için
2. İstediğiniz sekmeye tıklayın
3. Listeden bir font seçin
4. Seçilen font otomatik olarak uygulanır
5. "Close" butonuna tıklayarak ekranı kapatın

### 4. Font Dosyaları
Fontlar şu dizinde bulunur:
```
src/client/resources/assets/absolute-client/fonts/
```

Desteklenen formatlar:
- `.ttf` (TrueType Font)
- `.otf` (OpenType Font)

## Teknik Detaylar

### Modül Bilgileri
- **Kategori**: CLIENT
- **Varsayılan Tuş**: Yok
- **Sağ Tık Aksiyonu**: Font seçim ekranını açar

### Font Sistemi
Font modülü üç katmanlı bir sistem kullanır:

1. **FontManagerModule**: Font seçimini yönetir ve değişiklikleri uygular
2. **CustomFontRenderer**: TrueType/OpenType fontları yükler ve render eder
3. **SmoothFontRenderer**: HUD elementleri için font rendering'i sağlar

### Entegrasyon
Font sistemi otomatik olarak şu bileşenlerle entegre olur:
- Tüm HUD modülleri (SmoothFontRenderer kullananlar)
- Modern HUD elementleri
- Font değişiklikleri anında uygulanır (oyunu yeniden başlatmaya gerek yok)

### API Kullanımı
```java
// FontManager instance'ını al
FontManagerModule fontManager = FontManagerModule.getInstance();

// Seçili HUD fontunu al
String hudFont = fontManager.getHudFontName();

// Seçili GUI fontunu al
String guiFont = fontManager.getGuiFontName();

// Varsayılan font kullanılıyor mu kontrol et
boolean usingDefault = fontManager.isUsingDefaultHudFont();

// Font dosya yolunu al
String fontPath = fontManager.getFontPath("Poppins-Medium");

// Custom font renderer'ı al
CustomFontRenderer renderer = fontManager.getFontRenderer();
```

### Font Ekleme
Yeni font eklemek için:

1. Font dosyasını `src/client/resources/assets/absolute-client/fonts/` dizinine ekleyin
2. `FontManagerModule.java` dosyasında:
   - `hudFont` ve `guiFont` ModeSetting'lerine yeni font adını ekleyin
   - `getFontPath()` metoduna yeni font için case ekleyin
3. `FontSelectionScreen.java` dosyasında:
   - `availableFonts` listesine yeni font adını ekleyin

## Örnek Kullanım

### HUD Modüllerinde Font Kullanımı
Font sistemi otomatik olarak çalışır. SmoothFontRenderer kullanan tüm HUD modülleri seçilen fontu kullanır:

```java
// HUD modülünde
SmoothFontRenderer font = SmoothFontRenderer.getInstance();
font.drawString(context, text, x, y, color, true);
// Otomatik olarak seçili custom font veya Minecraft default kullanılır
```

### Custom Font Renderer Kullanımı
Doğrudan CustomFontRenderer kullanmak için:

```java
CustomFontRenderer renderer = CustomFontRenderer.getInstance();
renderer.drawString(context, text, x, y, color, shadow);
float width = renderer.getStringWidth(text);
float height = renderer.getFontHeight();
```

## Notlar
- Font değişiklikleri anında uygulanır
- Her HUD ve GUI elementi için farklı fontlar seçilebilir
- Minecraft Default seçeneği her zaman mevcuttur
- Font seçim ekranı oyunu duraklatmaz
- Fontlar ilk kullanımda yüklenir ve cache'lenir
- Console'da font yükleme logları görülebilir

## Sorun Giderme

### Font Yüklenmiyor
- Font dosyasının `src/client/resources/assets/absolute-client/fonts/` dizininde olduğundan emin olun
- Console'da hata mesajlarını kontrol edin
- "Minecraft Default" seçeneğini deneyin

### Font Değişmiyor
- Font seçimini yaptıktan sonra birkaç saniye bekleyin
- HUD modülünü kapatıp açmayı deneyin
- Console'da "Applied HUD font: [font-name]" mesajını kontrol edin
