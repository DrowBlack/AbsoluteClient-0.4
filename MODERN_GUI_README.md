# Modern ClickGUI - Absolute Client

## 🎨 Genel Bakış

Modern, iki kolonlu, amber/turuncu aksan renkli yeni bir ClickGUI oluşturuldu. Bu GUI, mevcut ClickGUI ile entegre çalışır ve aralarında geçiş yapabilirsiniz.

## 🔑 Kullanım

### Açma Yöntemleri:
1. **P Tuşu**: Doğrudan Modern GUI'yi açar
2. **Ana GUI'den**: RIGHT_SHIFT ile ana GUI'yi açın, sağ üstteki "Modern GUI" butonuna tıklayın

### Geçiş:
- **Modern GUI → Classic GUI**: Sağ üstteki "← Classic GUI" butonuna tıklayın
- **Classic GUI → Modern GUI**: Sağ üstteki "Modern GUI" butonuna tıklayın
- **Kapatma**: Her iki GUI'de de `ESC` tuşu

## 🎯 Özellikler

### Sol Panel (Sidebar)
- **Kullanıcı Profili**: Avatar ve kullanıcı adı
- **Kategoriler**: 
  - ⚔ Combat (Varsayılan seçili, amber arka plan)
  - ➤ Movement
  - ★ Fun
  - ⚙ Utils
  - ◆ Client
  - ◉ Render
- **Alt Seçenekler**: Settings ve Config
- **Footer**: "Absolute Client v1.0"

### Sağ Panel (İçerik)
- **Arama Çubuğu**: Modülleri isim veya açıklamaya göre filtrele
- **Modül Kartları**: Her modül için:
  - Modül adı (kalın)
  - Açıklama (gri)
  - Keybind butonu (sağda)
  - Toggle checkbox (amber renk aktif olduğunda)
- **Özel Scrollbar**: Amber-turuncu gradient

## 🎨 Renk Paleti

```java
BG_DARK = 0xFF1A1A1A           // Koyu arka plan
PANEL_BG = 0xFF242424          // Panel arka planı
ACCENT_AMBER = 0xFFFF9800      // Amber/turuncu aksan
TEXT_WHITE = 0xFFFFFFFF        // Beyaz metin
TEXT_GREY = 0xFFB0B0B0         // Gri metin
HOVER_BG = 0xFF2A2A2A          // Hover arka planı
CARD_BG = 0xFF2C2C2C           // Kart arka planı
SEARCH_BG = 0xFF1F1F1F         // Arama çubuğu arka planı
```

## 📁 Dosya Yapısı

```
src/client/java/com/absolute/client/
├── ui/
│   └── modernclickgui/
│       └── ModernClickGUI.java          # Ana GUI sınıfı
└── module/
    └── impl/
        └── client/
            └── ModernGuiModule.java     # P tuşu ile açılan modül
```

## 🔧 Teknik Detaylar

- **Yuvarlatılmış Köşeler**: 8-12px border-radius
- **Smooth Scroll**: Animasyonlu kaydırma
- **Hover Efektleri**: Tüm tıklanabilir elementlerde
- **Responsive**: Ekran boyutuna göre uyum sağlar
- **Performans**: Sadece görünür kartlar render edilir

## 🚀 Nasıl Çalışır?

1. Oyunda `P` tuşuna basın
2. Sol panelden bir kategori seçin
3. Sağ panelde modülleri görün
4. Arama çubuğuna tıklayıp modül arayın
5. Modül kartlarına tıklayarak aktif/pasif yapın
6. Mouse scroll ile yukarı/aşağı kaydırın

## ⚠️ Önemli Notlar

- Modern GUI ve Classic GUI arasında sorunsuz geçiş yapabilirsiniz
- Her iki GUI de aynı modül verilerini kullanır
- Geçiş butonları her iki GUI'de de sağ üst köşede bulunur
- ModernGUI modülü otomatik olarak ModuleManager'a eklenmiştir
- Oyun duraklamaz (shouldPause = false)

## 🔄 GUI Geçişleri

```
Ana Menü
   ↓
[RIGHT_SHIFT] → Classic ClickGUI
                    ↓
            [Modern GUI Butonu] → Modern ClickGUI
                                      ↓
                              [← Classic GUI Butonu] → Classic ClickGUI
                              
Veya doğrudan:
[P Tuşu] → Modern ClickGUI
```

## 🎮 Modül Bilgisi

**Modül Adı**: ModernGUI  
**Kategori**: CLIENT  
**Keybind**: P  
**Açıklama**: Opens the Modern ClickGUI with amber theme

## 📝 Geliştirme Notları

- RenderUtil2 kullanılarak yuvarlatılmış şekiller çizildi
- Scissor kullanılarak scroll alanı sınırlandırıldı
- Stream API ile modül filtreleme yapıldı
- GLFW key constants kullanıldı
