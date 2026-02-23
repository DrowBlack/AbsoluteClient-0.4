package com.absolute.client.module.impl.misc;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.ui.mapart.MapArtScreen;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapState;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;
import org.lwjgl.glfw.GLFW;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * MapArtCollect Module - Minecraft 1.21.4 (Fabric)
 * 
 * Gelişmiş harita arşivleme ve yönetim modülü.
 * Envanterdeki haritaları tarar, arşivler ve özel bir GUI üzerinde yönetir.
 * 
 * Özellikler:
 * - Otomatik harita arşivleme (mapArtSave ayarı ile)
 * - Harita önizlemeleri ve grid görünümü
 * - Harita birleştirme (drag-and-drop)
 * - Detaylı harita bilgileri (Map ID, tarih, NBT, koordinatlar)
 * - Minecraft 1.21.4 Data Components API desteği
 * 
 * @author Absolute Client
 * @version 1.0.0
 */
public class MapArtCollectModule extends Module {
    
    private static MapArtCollectModule INSTANCE;
    
    // ========== Settings ==========
    private final BooleanSetting mapArtSave;
    
    // ========== Data Storage ==========
    private final Map<Integer, MapArtData> archivedMaps = new HashMap<>();
    private final Set<Integer> scannedMapIds = new HashSet<>();
    
    // ========== File Paths ==========
    private static final String DATA_FILE = "maparts.json";
    private static final String PREVIEW_DIR = "screenshots/maparts/";
    
    // ========== Gson Instance ==========
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    
    public MapArtCollectModule() {
        super("MapArtCollect", "Harita arşivleme ve yönetim sistemi", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);
        INSTANCE = this;
        
        // Settings
        mapArtSave = new BooleanSetting("Auto Save", true);
        addSetting(mapArtSave);
        
        // Klasör oluştur
        createDirectories();
        
        // Kayıtlı haritaları yükle
        loadArchivedMaps();
    }
    
    public static MapArtCollectModule getInstance() {
        return INSTANCE;
    }
    
    @Override
    public void onEnable() {
        // MapArt Screen'i aç
        if (mc.player != null) {
            mc.setScreen(new MapArtScreen(this));
        }
    }
    
    @Override
    public void onDisable() {
        // Screen kapalıysa modülü kapat
        if (mc.currentScreen instanceof MapArtScreen) {
            mc.setScreen(null);
        }
    }
    
    @Override
    public void onTick() {
        // Otomatik kayıt aktifse envanterdeki haritaları tara
        if (mapArtSave.getValue() && mc.player != null) {
            scanInventoryForMaps();
        }
    }
    
    /**
     * Envanterdeki tüm haritaları tarar ve yeni olanları arşivler
     */
    private void scanInventoryForMaps() {
        if (mc.player == null || mc.world == null) return;
        
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            
            // Harita kontrolü
            if (stack.getItem() == Items.FILLED_MAP) {
                processMapItem(stack);
            }
        }
    }
    
    /**
     * Harita item'ını işler ve arşivler (Minecraft 1.21.4 Data Components API)
     */
    private void processMapItem(ItemStack stack) {
        try {
            // Minecraft 1.21.4: Data Components API kullanımı
            MapIdComponent mapIdComponent = stack.get(DataComponentTypes.MAP_ID);
            
            if (mapIdComponent == null) return;
            
            int mapId = mapIdComponent.id();
            
            // Daha önce tarandıysa atla
            if (scannedMapIds.contains(mapId)) return;
            
            // MapState'i al
            MapState mapState = mc.world.getMapState(mapIdComponent);
            
            if (mapState == null) return;
            
            // Harita verisini oluştur
            MapArtData mapData = createMapData(mapId, mapState);
            
            // Arşive ekle
            archivedMaps.put(mapId, mapData);
            scannedMapIds.add(mapId);
            
            // Önizleme görselini kaydet
            saveMapPreview(mapId, mapState);
            
            // JSON'a kaydet
            saveArchivedMaps();
            
        } catch (Exception e) {
            System.err.println("[MapArtCollect] Harita işlenirken hata: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * MapState'den MapArtData oluşturur
     */
    private MapArtData createMapData(int mapId, MapState mapState) {
        MapArtData data = new MapArtData();
        data.mapId = mapId;
        data.createdDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        // NBT Verileri (1.21.4 uyumlu)
        data.scale = mapState.scale;
        data.locked = mapState.locked;
        // unlimitedTracking field'ı private olabilir, reflection kullanmadan atla
        data.unlimitedTracking = false; // Varsayılan değer
        
        // Dimension bilgisi
        RegistryKey<World> dimension = mapState.dimension;
        data.dimension = dimension.getValue().toString();
        
        // Merkez koordinatları
        data.centerX = mapState.centerX;
        data.centerZ = mapState.centerZ;
        
        // Sunucu bilgisi (haritanın alındığı sunucu)
        data.serverAddress = getCurrentServerAddress();
        
        return data;
    }
    
    /**
     * Mevcut sunucu adresini döndürür
     */
    private String getCurrentServerAddress() {
        if (mc == null) return "Unknown";
        
        if (mc.isInSingleplayer()) {
            return "Singleplayer";
        } else if (mc.getCurrentServerEntry() != null) {
            return mc.getCurrentServerEntry().address;
        } else {
            return "Unknown Server";
        }
    }
    
    /**
     * Harita önizlemesini PNG olarak kaydeder
     */
    private void saveMapPreview(int mapId, MapState mapState) {
        try {
            // MapState'den renk verisini al
            byte[] colors = mapState.colors;
            
            if (colors == null || colors.length != 128 * 128) return;
            
            // BufferedImage oluştur
            BufferedImage image = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            
            for (int x = 0; x < 128; x++) {
                for (int y = 0; y < 128; y++) {
                    int index = x + y * 128;
                    byte colorId = colors[index];
                    
                    // MapColor'dan RGB değerini al
                    int rgb = getMapColorRGB(colorId);
                    image.setRGB(x, y, rgb);
                }
            }
            
            // Dosyaya kaydet
            File previewFile = new File(PREVIEW_DIR + mapId + ".png");
            ImageIO.write(image, "PNG", previewFile);
            
        } catch (IOException e) {
            System.err.println("[MapArtCollect] Önizleme kaydedilemedi: " + e.getMessage());
        }
    }
    
    /**
     * MapColor ID'sinden RGB değerini döndürür
     * Minecraft 1.21.4 MapColor sistemi
     */
    private int getMapColorRGB(byte colorId) {
        if (colorId == 0) {
            return 0x00000000; // Transparent
        }
        
        // MapColor sisteminden renk al
        int id = colorId & 0xFF;
        
        // Basit renk dönüşümü (MapColor.get() metodu kullanılabilir)
        try {
            if (id >= 4) {
                int baseId = id / 4;
                int shade = id % 4;
                
                // MapColor.get() metodunu kullan
                net.minecraft.block.MapColor mapColor = net.minecraft.block.MapColor.get(baseId);
                
                if (mapColor != null) {
                    int baseRgb = mapColor.color;
                    
                    // Shade uygula (0=180, 1=220, 2=255, 3=135)
                    double multiplier = switch (shade) {
                        case 0 -> 180.0 / 255.0;
                        case 1 -> 220.0 / 255.0;
                        case 2 -> 1.0;
                        case 3 -> 135.0 / 255.0;
                        default -> 1.0;
                    };
                    
                    int r = (int) (((baseRgb >> 16) & 0xFF) * multiplier);
                    int g = (int) (((baseRgb >> 8) & 0xFF) * multiplier);
                    int b = (int) ((baseRgb & 0xFF) * multiplier);
                    
                    return 0xFF000000 | (r << 16) | (g << 8) | b;
                }
            }
        } catch (Exception e) {
            // Hata durumunda varsayılan renk
        }
        
        return 0xFFFFFFFF; // Varsayılan beyaz
    }
    
    /**
     * Arşivlenmiş haritaları JSON'dan yükler
     */
    private void loadArchivedMaps() {
        File dataFile = new File(DATA_FILE);
        
        if (!dataFile.exists()) return;
        
        try (FileReader reader = new FileReader(dataFile)) {
            Type type = new TypeToken<Map<Integer, MapArtData>>(){}.getType();
            Map<Integer, MapArtData> loaded = gson.fromJson(reader, type);
            
            if (loaded != null) {
                archivedMaps.putAll(loaded);
                scannedMapIds.addAll(loaded.keySet());
            }
            
        } catch (IOException e) {
            System.err.println("[MapArtCollect] Veriler yüklenemedi: " + e.getMessage());
        }
    }
    
    /**
     * Arşivlenmiş haritaları JSON'a kaydeder
     */
    private void saveArchivedMaps() {
        try (FileWriter writer = new FileWriter(DATA_FILE)) {
            gson.toJson(archivedMaps, writer);
        } catch (IOException e) {
            System.err.println("[MapArtCollect] Veriler kaydedilemedi: " + e.getMessage());
        }
    }
    
    /**
     * Gerekli klasörleri oluşturur
     */
    private void createDirectories() {
        File previewDir = new File(PREVIEW_DIR);
        if (!previewDir.exists()) {
            previewDir.mkdirs();
        }
    }
    
    // ========== Public Getters ==========
    
    public Map<Integer, MapArtData> getArchivedMaps() {
        return archivedMaps;
    }
    
    public File getPreviewFile(int mapId) {
        return new File(PREVIEW_DIR + mapId + ".png");
    }
    
    /**
     * Harita verisini siler
     */
    public void deleteMap(int mapId) {
        archivedMaps.remove(mapId);
        scannedMapIds.remove(mapId);
        
        // Önizleme dosyasını sil
        File previewFile = getPreviewFile(mapId);
        if (previewFile.exists()) {
            previewFile.delete();
        }
        
        saveArchivedMaps();
    }
    
    /**
     * Harita verisi sınıfı
     */
    public static class MapArtData {
        public int mapId;
        public String createdDate;
        public byte scale;
        public boolean locked;
        public boolean unlimitedTracking;
        public String dimension;
        public int centerX;
        public int centerZ;
        public String serverAddress; // Haritanın alındığı sunucu
        
        // Birleştirme için pozisyon bilgisi (GUI'de kullanılacak)
        public transient int gridX = 0;
        public transient int gridY = 0;
    }
}
