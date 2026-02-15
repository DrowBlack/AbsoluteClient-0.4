# Chams Modülü - Kurulum Tamamlandı

## Eklenen Özellikler

Chams modülü başarıyla güncellendi ve aşağıdaki özellikler eklendi:

### Entity Ayarları
- **Players**: Oyuncuları duvarların arkasından göster
- **Hostiles**: Düşman mobları göster (zombi, iskelet, vb.)
- **Passives**: Pasif mobları göster (inek, koyun, vb.)
- **Entity Mode**: Fill (Dolu), Outline (Çizgi), Both (İkisi)
- **Entity Fill Color**: Dolu renk ayarı
- **Entity Outline Color**: Çizgi renk ayarı
- **Entity Pulse**: Yanıp sönen efekt
- **Entity Shine**: Parlama efekti

### Friend Ayarları
- **Friend Mode**: Default, Custom, Sync
- **Friend Fill Color**: Arkadaş dolu rengi
- **Friend Outline Color**: Arkadaş çizgi rengi

### Damage Ayarları
- **Damage Modify**: Hasar alan entitylerin rengini değiştir
- **Damage Color**: Hasar rengi

### Crystal Ayarları
- **Crystals**: End crystalları göster
- **Crystal Mode**: Fill, Outline, Both
- **Crystal Fill Color**: Crystal dolu rengi
- **Crystal Outline Color**: Crystal çizgi rengi
- **Crystal Pulse**: Crystal yanıp sönme efekti
- **Crystal Shine**: Crystal parlama efekti

## Teknik Detaylar

### Eklenen/Güncellenen Dosyalar:
1. `src/client/java/com/absolute/client/module/impl/render/Chams.java` - Ana modül
2. `src/client/java/com/absolute/client/mixin/ChamsMixin.java` - Living entity rendering mixin
3. `src/client/java/com/absolute/client/mixin/EndCrystalChamsMixin.java` - Crystal rendering mixin
4. `src/client/resources/absolute-client.mixins.json` - Mixin config güncellendi

### Nasıl Çalışır:
- Modül, entity rendering sırasında OpenGL depth test'i devre dışı bırakır
- Polygon offset kullanarak entityleri duvarların üstünde render eder
- Her entity tipi için ayrı renk ve efekt ayarları
- Pulse efekti için sinüs dalgası kullanılır
- Hasar alan entityler için özel renk desteği

## Kullanım:
1. Oyunda ClickGUI'yi aç (varsayılan: RightShift)
2. Render kategorisine git
3. Chams modülünü aktifleştir
4. Ayarları istediğin gibi düzenle

## Notlar:
- Friend sistemi henüz implement edilmedi (TODO olarak işaretlendi)
- Frustum culling basit seviyede (geliştirilebilir)
- Tüm renkler ARGB formatında (Alpha, Red, Green, Blue)

Build başarılı! ✅
