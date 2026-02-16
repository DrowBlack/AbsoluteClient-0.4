# Scaffold Modülü Dokümantasyonu

## Hızlı Başlangıç

### İlk Kullanım
1. Modülü aktifleştirin (varsayılan tuş: V)
2. Envanterinizde blok olduğundan emin olun
3. İleri doğru yürüyün - otomatik olarak altınıza blok koyacak

### Rotasyon Kontrolü
- **Otomatik rotasyon istiyorsanız**: `Rotate: Enabled` (varsayılan)
- **Manuel kontrol istiyorsanız**: `Rotate: Disabled`
  - Bu modda baktığınız yöne blok koyar
  - Kamerayı siz kontrol edersiniz

### Temel Ayarlar (Güvenli ve Yavaş)
```
Rotate: Enabled
Rotation Mode: Smooth
Rotation Speed: 20 (dengeli)
Rotation Randomness: 1.0
Keep Rotation: Disabled
Placement Mode: Slow
Smart Delay: Enabled (ÖNEMLİ!)
Max Missed Placements: 3
Jump Scaffold: Enabled
Jump Height: 2
Auto Block: Enabled
Prefer Held Block: Enabled (YENİ!)
Place Delay: 50-70ms
Place Randomness: 20-30ms
```

**Not:** Smart Delay ile hem yavaş hem güvenilir - blok kaçırmaz!
**Prefer Held Block:** Önce elinizde tuttuğunuz bloğu kullanır!

## Genel Bakış

Scaffold modülü, oyuncunun altına otomatik olarak blok yerleştiren gelişmiş bir hareket modülüdür. Modern anti-cheat sistemlerini bypass etmek için tasarlanmış çeşitli özellikler içerir.

## Ana Özellikler

### 1. Rotasyon Sistemi

#### Ana Ayar
- **Rotate**: Rotasyonu tamamen açar/kapatır (varsayılan: Açık)
  - Kapalı olduğunda: Baktığınız yöne blok koyar, otomatik rotasyon yapmaz
  - Açık olduğunda: Otomatik olarak bloğa doğru döner

## Rotasyon Modları Açıklaması

### Instant (Anında)
- Hedef açıya anında döner
- En hızlı mod
- ⚠️ Çok tespit edilebilir - önerilmez
- Kullanım: Test amaçlı

### Smooth (Yumuşak) - ÖNERİLEN
- Hedef açıya yumuşak geçiş yapar
- Easing (yumuşatma) algoritması kullanır
- Doğal görünür
- Rotation Speed: Geçiş hızını kontrol eder
  - 10-20: Yavaş ve meşru
  - 20-40: Orta hız
  - 40+: Hızlı ama tespit edilebilir
- ✅ En dengeli mod

### Strict (Katı)
- Her tick'te maksimum rotasyon limiti vardır
- Çok yavaş ve kontrollü döner
- Anti-cheat bypass için optimize
- Rotation Speed maksimum 45 derece/tick ile sınırlı
- ✅ En güvenli mod (yavaş)

### Silent (Sessiz)
- Sadece sunucu tarafında rotasyon yapar
- Kameranız hareket etmez
- Görsel olarak hiç dönmüyormuş gibi görünür
- Sunucuya farklı rotasyon paketi gönderir
- ⚠️ Bazı anti-cheat'ler bunu tespit edebilir
- Kullanım: Ghost client modu için

## Rotasyon Ayarları Detayları

### Rotation Speed (Rotasyon Hızı)
- **5-10**: Çok yavaş, maksimum meşruiyet
- **10-20**: Yavaş, güvenli (önerilen)
- **20-40**: Orta hız, dengeli
- **40-90**: Hızlı, tespit riski var
- **90+**: Çok hızlı, kesinlikle tespit edilir

### Rotation Randomness (Rotasyon Rastgeleliği)
- Her rotasyona rastgele sapma ekler
- Robotik görünümü önler
- **0**: Rastgelelik yok (robotik)
- **0.5-1.5**: Az rastgelelik (önerilen)
- **1.5-3**: Orta rastgelelik
- **3+**: Çok fazla rastgelelik (kontrolsüz)

### Raytrace (Görüş Hattı Kontrolü)
- Bloğu görebildiğinizi doğrular
- Açık: Sadece görebildiğiniz yerlere blok koyar
- Kapalı: Her yere blok koyar (tespit edilir)
- ✅ Mutlaka açık tutun

### Keep Rotation (Rotasyonu Koru)
- Blok koyduktan sonra rotasyonu korur
- Açık: Rotasyonda kalır (robotik görünür)
- Kapalı: Hemen eski rotasyonunuza döner (önerilen)
- Keep Rotation Ticks: Kaç tick koruyacağı (1-20)

### 2. Yerleştirme Sistemi

#### Yerleştirme Modları
- **Fast**: Hızlı yerleştirme
  - Delay'i 30ms azaltır
  - En hızlı mod ama tespit edilebilir
  
- **Normal**: Standart yerleştirme
  - Ayarları olduğu gibi kullanır
  - Dengeli performans
  
- **Legit**: Daha meşru görünen yerleştirme
  - Delay'e +40ms ekler
  - Randomness'e +20ms ekler
  - Orta seviye güvenlik
  
- **Slow**: Çok yavaş ve meşru yerleştirme (ÖNERİLEN)
  - Delay'e +60ms ekler (Smart Delay açıksa)
  - Randomness'e +30ms ekler
  - %20 ihtimalle ekstra 0-40ms rastgele gecikme
  - İnsan gibi davranış simülasyonu
  - **Smart Delay**: Blok kaçırırsa otomatik hızlanır
    - Blok koyamazsa gecikmeyi azaltır
    - Başarılı yerleştirmede tekrar yavaşlar
    - Hem yavaş hem güvenilir
  - En güvenli mod

#### Yerleştirme Ayarları
- **Place Delay**: Yerleştirmeler arası temel gecikme (0-500ms)
  - Slow mode ile otomatik olarak artırılır
- **Place Randomness**: Gecikmeye rastgelelik ekler (0-100ms)
  - Slow mode ile otomatik olarak artırılır
- **Smart Delay**: Akıllı gecikme sistemi (Slow mode için)
  - Açık: Blok kaçırırsa otomatik hızlanır
  - Kapalı: Sabit gecikme kullanır
  - ✅ Önerilen: Açık
- **Max Missed Placements**: Maksimum kaçırılabilecek blok sayısı (1-10)
  - Smart Delay'in ne kadar hızlanacağını kontrol eder
  - Varsayılan: 3
- **Swing**: Kol sallamayı gösterir
- **Silent Switch**: Sessizce slot değiştirir

### 3. Hareket Özellikleri

#### Tower Modu
Dikey yükselme için kullanılır:
- **Vanilla**: Basit yukarı hareket
- **Jump**: Zıplama tabanlı
- **Motion**: Sabit hareket
- **Packet**: Paket tabanlı (bypass modu)

#### Jump Scaffold (YENİ!)
Zıpladığınızda otomatik olarak üst bloklara blok koyar:
- **Jump Scaffold**: Özelliği açar/kapatır
- **Jump Height**: Kaç blok yüksekliğe kadar koyacağı (1-3)
  - 1: Sadece 1 blok yukarı
  - 2: 2 blok yukarı (double jump gibi)
  - 3: 3 blok yukarı (triple jump)
- Zıpladığınızda gecikme otomatik azalır (-40ms)
- Hızlı ve akıcı blok yerleştirme
- Yüksekliğe göre akıllı yerleştirme

**Nasıl Çalışır:**
1. Zıpladığınızda sistem aktif olur
2. Yüksekliğinize göre hangi seviyeye blok koyacağını hesaplar
3. Hızlıca bloğu yerleştirir
4. Yere indiğinizde normal moda döner

#### Hareket Ayarları
- **Sprint**: Otomatik sprint
- **Sneak**: Otomatik sneak
- **Safe Walk**: Kenarlardan düşmeyi engeller

### 4. Gelişmiş Özellikler

- **Auto Block**: Otomatik blok bulma
  - Açık: Envanterden otomatik blok seçer
  - Kapalı: Manuel slot kullanır
  
- **Prefer Held Block**: Elinizde tuttuğunuz bloğu tercih eder (YENİ!)
  - Açık: Önce elinizde tuttuğunuz bloğu kullanır
  - Bitince otomatik olarak diğer bloklara geçer
  - Daha doğal ve kullanışlı
  - ✅ Önerilen: Açık
  
- **Block Slot**: Manuel blok slot seçimi (1-9)
  - Auto Block kapalıyken kullanılır
  
- **Downwards**: Aşağı doğru yerleştirme
  - Sneak yapınca 2 blok aşağıya koyar
  
- **Expand**: İleriye doğru genişletme
  - Baktığınız yöne doğru uzatır
  
- **Expand Length**: Genişletme uzunluğu (1-6)

## Anti-Cheat Bypass Teknikleri

### 1. Rotasyon Bypass

Modül, anti-cheat sistemlerini atlatmak için çeşitli rotasyon teknikleri kullanır:

- **Smooth Rotation**: Aniden dönmek yerine yumuşak geçişler
- **Randomization**: Robotik görünümü önlemek için rastgele değişiklikler
- **Strict Mode**: Birden fazla tick'te rotasyon yaparak daha meşru görünür

### 2. Raytrace Validation

Sunucu tarafı raytrace kontrollerini geçmek için:
- Bloğa görüş hattı kontrolü
- Hit vector hesaplaması
- Rastgele hit point seçimi

### 3. Timing Bypass

Pattern detection'ı önlemek için:
- Configurable delay
- Random delay variation
- Natural timing simulation

### 4. Packet Optimization

Sunucu tarafı validasyonu için:
- Proper rotation packets
- Position synchronization
- OnGround state management

## Kullanım Önerileri

### Manuel Kontrol (Rotasyon Kapalı)
Eğer nereye blok koyacağınızı kendiniz kontrol etmek istiyorsanız:
```
Rotate: Disabled
```
Bu modda, baktığınız yöne blok koyar. Kamerayı siz kontrol edersiniz.

### Otomatik Mod (Önerilen - Güvenli)
```
Rotate: Enabled
Rotation Mode: Smooth
Rotation Speed: 20
Rotation Randomness: 1.0
Keep Rotation: Disabled
Placement Mode: Slow
Smart Delay: Enabled
Max Missed Placements: 3
Jump Scaffold: Enabled
Jump Height: 2
Place Delay: 50-70ms
Place Randomness: 20-30ms
```
**Toplam gecikme:** 110-160ms (akıllı ayarlama ile)
**Jump scaffold ile:** 30-90ms (zıplarken)

### Hızlı Mod (Riskli)
```
Rotate: Enabled
Rotation Mode: Smooth
Rotation Speed: 25
Placement Mode: Fast
Place Delay: 0-20ms
```
**Toplam gecikme:** 0-40ms (tespit edilebilir)

### Hypixel için Ayarlar
```
Rotate: Enabled
Rotation Mode: Strict
Rotation Speed: 12-18
Rotation Randomness: 1.5-2.5
Raytrace: Enabled
Keep Rotation: Disabled
Placement Mode: Slow
Smart Delay: Enabled
Max Missed Placements: 3
Place Delay: 40-60ms
Place Randomness: 20-30ms
Tower Mode: Jump
```
**Toplam gecikme:** 100-150ms (akıllı ayarlama)

### GrimAC için Ayarlar
```
Rotate: Enabled
Rotation Mode: Strict
Rotation Speed: 10-15
Rotation Randomness: 2-3
Raytrace: Enabled
Keep Rotation: Disabled
Placement Mode: Slow
Smart Delay: Enabled
Max Missed Placements: 4
Place Delay: 60-80ms
Place Randomness: 30-40ms
Tower Mode: Vanilla
```
**Toplam gecikme:** 150-210ms (maksimum güvenlik)

### Vulcan için Ayarlar
```
Rotate: Enabled
Rotation Mode: Smooth
Rotation Speed: 15-25
Rotation Randomness: 1.5-3
Raytrace: Enabled
Keep Rotation: Disabled
Placement Mode: Legit
Place Delay: 40-60ms
Place Randomness: 20-30ms
Tower Mode: Jump
```
**Toplam gecikme:** 100-150ms (dengeli)

### Ghost Mode (Görünmez Mod)
```
Rotate: Enabled
Rotation Mode: Silent
Rotation Speed: 20-30
Raytrace: Enabled
Keep Rotation: Disabled
Sprint: Disabled
Sneak: Disabled
```
Bu modda kameranız hareket etmez, sadece sunucu tarafında rotasyon olur.

## Tespit Edilme Riskleri

### Yüksek Risk
- Rotate: Disabled + Raytrace: Enabled (çelişkili)
- Rotation Mode: Instant
- Rotation Speed: >50
- Placement Mode: Fast
- Place Delay: 0ms
- Raytrace: Disabled (rotate açıkken)
- Tower Mode: Packet (bazı sunucularda)

### Orta Risk
- Rotation Speed: 30-50
- Placement Mode: Normal
- Place Randomness: 0
- Sprint: Enabled (bazı durumlarda)
- Keep Rotation: Enabled

### Düşük Risk
- Rotate: Enabled
- Rotation Mode: Smooth veya Strict
- Rotation Speed: 10-20
- Placement Mode: Legit
- Raytrace: Enabled
- Uygun delay ve randomness ayarları
- Tower Mode: Vanilla veya Jump
- Keep Rotation: Disabled

### Çok Düşük Risk (ÖNERİLEN)
- Rotation Mode: Strict veya Silent
- Rotation Speed: 10-15
- Placement Mode: Slow
- Place Delay: 40-80ms
- Place Randomness: 20-40ms
- Raytrace: Enabled
- Tüm ayarlar optimize edilmiş

## Teknik Detaylar

### Blok Yerleştirme Algoritması

1. **Hedef Pozisyon Bulma**: Oyuncunun altındaki boş pozisyonu bulur
2. **Komşu Blok Arama**: 6 yönde solid blok arar
3. **Rotasyon Hesaplama**: Hedef pozisyona bakış açısını hesaplar
4. **Raytrace Validation**: Görüş hattı kontrolü yapar
5. **Blok Yerleştirme**: BlockPlace paketi gönderir

### Rotasyon Sistemi

```java
// Hedef açıları hesapla
Vec3d diff = target.subtract(eyePos);
float yaw = atan2(diffZ, diffX) - 90°
float pitch = -atan2(diffY, diffXZ)

// Rastgelelik ekle
yaw += random(-randomness, +randomness)
pitch += random(-randomness, +randomness)

// Yumuşak geçiş
currentYaw += min(abs(yawDiff), speed) * sign(yawDiff)
currentPitch += min(abs(pitchDiff), speed) * sign(pitchDiff)
```

### Tower Algoritması

```java
if (jumpKey.isPressed() && !onGround) {
    switch (towerMode) {
        case "Vanilla":
            if (velocity.y < 0.1) {
                setVelocity(x, 0.42, z)
            }
        case "Jump":
            if (onGround) jump()
        case "Motion":
            setVelocity(x, 0.42, z)
        case "Packet":
            setPos(x, y + 0.42, z)
    }
}
```

## Sık Sorulan Sorular

### Nereye blok koyacağımı seçemiyorum?
- `Rotate` ayarını `Disabled` yapın
- Bu modda baktığınız yöne blok koyar
- Kamerayı siz kontrol edersiniz

### Rotasyonlar çok hızlı/kötü görünüyor?
- `Rotation Mode` olarak `Smooth` veya `Strict` seçin
- `Rotation Speed` değerini düşürün (10-20 arası deneyin)
  - Smooth mode: 15-25 önerilen
  - Strict mode: 10-20 önerilen
- `Rotation Randomness` değerini 0.5-1.5 arası ayarlayın
- `Keep Rotation: Disabled` yapın (daha doğal)

**Sorun devam ediyorsa:**
- Strict mode deneyin (en yavaş ve kontrollü)
- Rotation Speed'i 10'a düşürün
- Raytrace'i açık tutun
- `Placement Mode` olarak `Slow` seçin (ÖNERİLEN)
- Bu mod otomatik olarak gecikmeyi artırır
- `Place Delay` değerini artırın (60-100ms)
- `Place Randomness` değerini artırın (30-50ms)

**Slow Mode Detayları:**
- Temel gecikmeye +80ms ekler
- Randomness'e +40ms ekler
- %30 ihtimalle ekstra 0-50ms rastgele gecikme
- İnsan gibi davranış simülasyonu
- Örnek: Place Delay 50ms → Slow mode ile 130-180ms arası

### Blokları daha hızlı koymak istiyorum?
- `Placement Mode` olarak `Fast` seçin (RİSKLİ)
- `Place Delay` değerini düşürün (0-30ms)
- Ancak tespit edilme riski artar!
- `Rotation Speed` değerini düşürün (10-15 arası deneyin)
- `Rotation Mode` olarak `Smooth` veya `Strict` seçin
- `Rotation Randomness` değerini 1.5-2.5 arası ayarlayın

### Rotasyonlar çok hızlı/kötü görünüyor?
- `Rotation Mode` olarak `Silent` seçin
- Bu modda sadece sunucu tarafında rotasyon olur
- Kameranız hareket etmez

### Bazı ayarlar çalışmıyor?
- `Rotate: Disabled` ise rotasyon ayarları çalışmaz
- `Raytrace: Enabled` ise görüş hattınızda olmayan yerlere blok koyamaz
- `Auto Block: Disabled` ise `Block Slot` ayarını kullanır

### Tower modu çalışmıyor?
- Space tuşuna basılı tutun
- Havadayken çalışır
- Farklı tower modları deneyin (Vanilla, Jump, Motion)

### Blok koymuyor?
- Envanterinizde blok olduğundan emin olun
- `Auto Block: Enabled` yapın
- `Place Delay` değerini düşürün

## Bilinen Sorunlar

1. **Hızlı Hareket**: Çok hızlı hareket ederken bazı bloklar atlanabilir
2. **Lag**: Yüksek ping'de yerleştirme sorunları olabilir
3. **Blok Eksikliği**: Envanterde blok biterse modül çalışmaz

## Gelecek Geliştirmeler

- [ ] Eagle mode (kenardan asılı kalma)
- [ ] Diagonal scaffold
- [ ] Multi-block placement
- [ ] Advanced tower modes
- [ ] Custom block patterns
- [ ] Automatic anti-cheat detection
- [ ] Per-server config profiles

## Kaynaklar

Bu modül, aşağıdaki kaynaklardan esinlenerek geliştirilmiştir:
- LiquidBounce Scaffold implementasyonu
- GrimAC bypass teknikleri
- Vulcan anti-cheat analizi
- Modern Minecraft hacked client araştırmaları

## Lisans

Bu modül Absolute Client'ın bir parçasıdır ve proje lisansı altındadır.


### Zıpladığımda blok koymuyor?
- `Jump Scaffold: Enabled` yapın
- `Jump Height` değerini ayarlayın (1-3)
  - 1: Sadece 1 blok yukarı
  - 2: 2 blok yukarı (önerilen)
  - 3: 3 blok yukarı
- `Rotation Speed` değerini artırın (25-30)
- `Place Delay` değerini düşürün (20-40ms)

**Jump Scaffold nasıl çalışır?**
1. Zıpladığınızı tespit eder
2. Yüksekliğinize göre hangi seviyeye blok koyacağını hesaplar
3. Gecikmeyi otomatik azaltır (-40ms)
4. Hızlıca bloğu yerleştirir
5. Yere indiğinizde normal moda döner

### Elinizde tuttuğum bloğu kullanmıyor?
- `Prefer Held Block: Enabled` yapın (varsayılan açık)
- `Auto Block: Enabled` olduğundan emin olun
- Elinizde solid ve full cube blok tutun
- Blok bitince otomatik olarak diğer bloklara geçer

**Hangi bloklar kullanılır?**
1. Önce elinizde tuttuğunuz blok (Prefer Held Block açıksa)
2. Solid ve full cube bloklar
3. Yaygın yapı blokları (stone, dirt, cobblestone, netherrack)
4. Blok sayısı fazla olanlar

### Sneak ayarı çalışmıyor?
- Sneak artık düzgün çalışıyor (mixin ile implement edildi)
- `Sneak: Enabled` yapın
- Otomatik olarak sneak moduna geçer
- Görsel olarak sneak yapıyormuş gibi görünür

**Sneak nasıl çalışır?**
- ClientPlayerEntity'nin `isSneaking` metodunu override eder
- Oyun sizi sürekli sneak yapıyormuş gibi algılar
- Yavaş hareket eder ve kenarlardan düşmezsiniz

### Safe Walk çalışmıyor?
- SafeWalk artık düzgün çalışıyor (mixin ile implement edildi)
- `Safe Walk: Enabled` yapın
- Kenarlardan otomatik olarak düşmeyeceksiniz
- Sneak moduna geçer gibi davranır (ama görsel olarak sneak yapmaz)

**SafeWalk nasıl çalışır?**
- Entity'nin `isInSneakingPose` metodunu override eder
- Oyun sizi kenarda sanki sneak yapıyormuş gibi tutar
- Görsel olarak normal durursunuz ama kenardan düşmezsiniz

## Yapılan İyileştirmeler (Son Güncelleme)

### Prefer Held Block Özelliği (YENİ!)
- ✅ Önce elinizde tuttuğunuz bloğu kullanır
- Bitince otomatik olarak envanterden diğer bloklara geçer
- Daha doğal ve kullanışlı
- Auto Block ile birlikte çalışır

**Nasıl Çalışır:**
1. Elinizde blok tutun
2. Scaffold'u aktifleştirin
3. Önce elinizde tuttuğunuz bloğu kullanır
4. Bitince otomatik olarak hotbar'daki diğer bloklara geçer
5. Blok önceliği: Held Block > Solid Blocks > Common Building Blocks

### Sneak İmplementasyonu
- ✅ Sneak artık çalışıyor
- Mixin ile ClientPlayerEntity.isSneaking override edildi
- Otomatik sneak modu
- Görsel olarak sneak yapıyormuş gibi görünür

### Jump Scaffold Özelliği
- ✅ Zıpladığınızda otomatik olarak üst bloklara blok koyar
- Yüksekliğe göre akıllı yerleştirme (1-3 blok)
- Zıplarken gecikme otomatik azalır (-40ms)
- Hızlı ve akıcı blok yerleştirme
- Ayarlanabilir jump height (1-3)

**Kullanım:**
- Jump Scaffold: Enabled
- Jump Height: 2 (önerilen)
- Zıplayın ve otomatik olarak üst bloklara blok koyar
- Yere indiğinizde normal moda döner

### SafeWalk İmplementasyonu
- ✅ SafeWalk artık çalışıyor
- Mixin ile Entity.isInSneakingPose override edildi
- Kenarlardan düşmeyi engeller
- Görsel olarak sneak yapmaz

### Akıllı Blok Seçimi
- Blokları öncelik sırasına göre seçer
- Solid ve full cube blokları tercih eder
- Blok sayısını dikkate alır
- Yaygın yapı bloklarına öncelik verir (stone, dirt, cobblestone)

### Optimize Edilmiş Yerleştirme
- Yerleştirme yönü önceliği: DOWN > NORTH/SOUTH/EAST/WEST > UP
- Aşağıya yerleştirme en stabil
- Solid block kontrolü eklendi
- Daha güvenilir yerleştirme

### Smart Delay Sistemi
- Blok kaçırırsa otomatik hızlanır
- Başarılı yerleştirmede tekrar yavaşlar
- Hem yavaş hem güvenilir
- Maksimum kaçırılabilecek blok sayısı ayarlanabilir
