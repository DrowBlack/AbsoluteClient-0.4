package com.absolute.client.ui.mapart;

import com.absolute.client.module.impl.misc.MapArtCollectModule;
import com.absolute.client.module.impl.misc.MapArtCollectModule.MapArtData;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * MapArt Screen - Gelişmiş harita yönetim GUI'si
 * 
 * Özellikler:
 * - Grid düzeninde harita önizlemeleri
 * - Drag-and-drop ile harita birleştirme
 * - Scrollbar desteği
 * - Sağ tık ile detaylı bilgi paneli
 * - Harita silme ve yönetim
 * 
 * @author Absolute Client
 * @version 1.0.0
 */
public class MapArtScreen extends Screen {
    
    private final MapArtCollectModule module;
    
    // Grid ayarları
    private static final int GRID_CELL_SIZE = 140; // Her harita için alan
    private static final int MAP_PREVIEW_SIZE = 128; // Harita önizleme boyutu
    private static final int GRID_COLUMNS = 5; // Satır başına harita sayısı
    private static final int MAPS_PER_PAGE = 15; // Sayfa başına harita (3 satır x 5 sütun)
    
    // Pagination
    private int currentPage = 0;
    private int totalPages = 0;
    
    // Drag-and-drop state
    private MapArtData draggingMap = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;
    
    // Info panel state
    private MapArtData selectedMap = null;
    private boolean showInfoPanel = false;
    
    // Texture cache
    private final Map<Integer, Identifier> textureCache = new HashMap<>();
    
    public MapArtScreen(MapArtCollectModule module) {
        super(Text.literal("MapArt Collection"));
        this.module = module;
        
        // Texture'ları hemen yükle
        loadTextures();
    }
    
    @Override
    protected void init() {
        super.init();
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Arka plan
        renderBackground(context, mouseX, mouseY, delta);
        
        // Başlık
        context.drawCenteredTextWithShadow(
            this.textRenderer,
            "MapArt Collection",
            this.width / 2,
            20,
            0xFFFFFFFF
        );
        
        // Sayfa bilgisi
        if (totalPages > 1) {
            String pageInfo = "Page " + (currentPage + 1) + "/" + totalPages;
            context.drawCenteredTextWithShadow(
                this.textRenderer,
                pageInfo,
                this.width / 2,
                35,
                0xFFAAAAAA
            );
        }
        
        // Grid render
        renderMapGrid(context, mouseX, mouseY);
        
        // Pagination buttons
        if (totalPages > 1) {
            renderPaginationButtons(context, mouseX, mouseY);
        }
        
        // Info panel
        if (showInfoPanel && selectedMap != null) {
            renderInfoPanel(context, mouseX, mouseY);
        }
        
        // Dragging map
        if (draggingMap != null) {
            renderDraggingMap(context, mouseX, mouseY);
        }
        
        // Instructions
        renderInstructions(context);
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    /**
     * Harita grid'ini render eder
     */
    private void renderMapGrid(DrawContext context, int mouseX, int mouseY) {
        int startX = (this.width - (GRID_COLUMNS * GRID_CELL_SIZE)) / 2;
        int startY = 60;
        
        List<MapArtData> maps = new ArrayList<>(module.getArchivedMaps().values());
        
        // Toplam sayfa sayısını hesapla
        totalPages = (int) Math.ceil((double) maps.size() / MAPS_PER_PAGE);
        if (totalPages == 0) totalPages = 1;
        
        // Sayfa sınırlarını kontrol et
        if (currentPage >= totalPages) currentPage = totalPages - 1;
        if (currentPage < 0) currentPage = 0;
        
        // Eğer hiç harita yoksa bilgi mesajı göster
        if (maps.isEmpty()) {
            String message = "No maps archived yet!";
            String hint = "Hold maps in your inventory with 'Auto Save' enabled";
            context.drawCenteredTextWithShadow(
                this.textRenderer,
                message,
                this.width / 2,
                this.height / 2 - 10,
                0xFFFFFFFF
            );
            context.drawCenteredTextWithShadow(
                this.textRenderer,
                hint,
                this.width / 2,
                this.height / 2 + 10,
                0xFFAAAAAA
            );
            return;
        }
        
        // Mevcut sayfadaki haritaları al
        int startIndex = currentPage * MAPS_PER_PAGE;
        int endIndex = Math.min(startIndex + MAPS_PER_PAGE, maps.size());
        List<MapArtData> pageMaps = maps.subList(startIndex, endIndex);
        
        int index = 0;
        for (MapArtData mapData : pageMaps) {
            if (mapData == draggingMap) continue; // Skip dragging map
            
            int col = index % GRID_COLUMNS;
            int row = index / GRID_COLUMNS;
            
            int x = startX + col * GRID_CELL_SIZE;
            int y = startY + row * GRID_CELL_SIZE;
            
            // Hover kontrolü
            boolean hovered = mouseX >= x && mouseX <= x + MAP_PREVIEW_SIZE &&
                            mouseY >= y && mouseY <= y + MAP_PREVIEW_SIZE;
            
            // Arka plan (karanlık)
            int bgColor = hovered ? 0x80444444 : 0x80222222;
            context.fill(x - 2, y - 2, x + MAP_PREVIEW_SIZE + 2, y + MAP_PREVIEW_SIZE + 2, bgColor);
            
            // Harita önizlemesi
            renderMapPreview(context, mapData, x, y);
            
            // Map ID
            String idText = "ID: " + mapData.mapId;
            context.drawText(
                this.textRenderer,
                idText,
                x + (MAP_PREVIEW_SIZE - this.textRenderer.getWidth(idText)) / 2,
                y + MAP_PREVIEW_SIZE + 5,
                0xFFFFFFFF,
                true
            );
            
            index++;
        }
    }
    
    /**
     * Harita önizlemesini render eder
     */
    private void renderMapPreview(DrawContext context, MapArtData mapData, int x, int y) {
        Identifier texture = textureCache.get(mapData.mapId);
        
        if (texture != null) {
            try {
                // Texture'ı çiz (RenderLayer ile)
                context.drawTexture(
                    id -> net.minecraft.client.render.RenderLayer.getGuiTextured(id),
                    texture,
                    x, y,
                    0.0f, 0.0f,
                    MAP_PREVIEW_SIZE, MAP_PREVIEW_SIZE,
                    MAP_PREVIEW_SIZE, MAP_PREVIEW_SIZE
                );
            } catch (Exception e) {
                // Hata durumunda placeholder göster
                System.err.println("[MapArtScreen] Texture render hatası: " + e.getMessage());
                renderPlaceholder(context, x, y, "Error");
            }
        } else {
            // Placeholder
            renderPlaceholder(context, x, y, "Loading...");
        }
    }
    
    /**
     * Placeholder render eder
     */
    private void renderPlaceholder(DrawContext context, int x, int y, String message) {
        // Karanlık arka plan
        context.fill(x, y, x + MAP_PREVIEW_SIZE, y + MAP_PREVIEW_SIZE, 0xFF333333);
        
        // Mesaj
        int textWidth = this.textRenderer.getWidth(message);
        context.drawText(
            this.textRenderer,
            message,
            x + (MAP_PREVIEW_SIZE - textWidth) / 2,
            y + MAP_PREVIEW_SIZE / 2 - 4,
            0xFFAAAAAA,
            false
        );
    }
    
    /**
     * Sürüklenen haritayı render eder
     */
    private void renderDraggingMap(DrawContext context, int mouseX, int mouseY) {
        int x = mouseX - dragOffsetX;
        int y = mouseY - dragOffsetY;
        
        // Semi-transparent background
        context.fill(x - 2, y - 2, x + MAP_PREVIEW_SIZE + 2, y + MAP_PREVIEW_SIZE + 2, 0xC0CCCCCC);
        
        // Map preview
        renderMapPreview(context, draggingMap, x, y);
    }
    
    /**
     * Sayfalama butonlarını render eder
     */
    private void renderPaginationButtons(DrawContext context, int mouseX, int mouseY) {
        int buttonWidth = 80;
        int buttonHeight = 25;
        int buttonY = this.height - 60;
        
        // Previous button
        int prevX = this.width / 2 - buttonWidth - 10;
        boolean prevHovered = mouseX >= prevX && mouseX <= prevX + buttonWidth &&
                             mouseY >= buttonY && mouseY <= buttonY + buttonHeight;
        boolean prevEnabled = currentPage > 0;
        
        int prevBgColor = !prevEnabled ? 0xFFAAAAAA : (prevHovered ? 0xFF8A2BE2 : 0xFF6A1BB2);
        context.fill(prevX, buttonY, prevX + buttonWidth, buttonY + buttonHeight, prevBgColor);
        context.drawCenteredTextWithShadow(
            this.textRenderer,
            "< Previous",
            prevX + buttonWidth / 2,
            buttonY + 8,
            0xFFFFFFFF
        );
        
        // Next button
        int nextX = this.width / 2 + 10;
        boolean nextHovered = mouseX >= nextX && mouseX <= nextX + buttonWidth &&
                             mouseY >= buttonY && mouseY <= buttonY + buttonHeight;
        boolean nextEnabled = currentPage < totalPages - 1;
        
        int nextBgColor = !nextEnabled ? 0xFFAAAAAA : (nextHovered ? 0xFF8A2BE2 : 0xFF6A1BB2);
        context.fill(nextX, buttonY, nextX + buttonWidth, buttonY + buttonHeight, nextBgColor);
        context.drawCenteredTextWithShadow(
            this.textRenderer,
            "Next >",
            nextX + buttonWidth / 2,
            buttonY + 8,
            0xFFFFFFFF
        );
    }
    
    /**
     * Info panelini render eder
     */
    private void renderInfoPanel(DrawContext context, int mouseX, int mouseY) {
        int panelWidth = 300;
        int panelHeight = 250; // Yüksekliği artırdık
        int panelX = this.width - panelWidth - 20;
        int panelY = 60;
        
        // Panel background (karanlık)
        context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xE0000000);
        context.fill(panelX, panelY, panelX + panelWidth, panelY + 2, 0xFF8A2BE2); // Purple border
        
        // Title
        context.drawText(this.textRenderer, "Map Information", panelX + 10, panelY + 10, 0xFFFFFFFF, true);
        
        // Close button
        String closeText = "X";
        int closeX = panelX + panelWidth - 20;
        int closeY = panelY + 8;
        boolean closeHovered = mouseX >= closeX && mouseX <= closeX + 10 &&
                              mouseY >= closeY && mouseY <= closeY + 10;
        context.drawText(this.textRenderer, closeText, closeX, closeY, closeHovered ? 0xFFFF4444 : 0xFFFFFFFF, true);
        
        // Map info
        int infoY = panelY + 30;
        int lineHeight = 14;
        
        context.drawText(this.textRenderer, "Map ID: " + selectedMap.mapId, panelX + 10, infoY, 0xFFAAAAAA, false);
        infoY += lineHeight;
        
        context.drawText(this.textRenderer, "Created: " + selectedMap.createdDate, panelX + 10, infoY, 0xFFAAAAAA, false);
        infoY += lineHeight;
        
        context.drawText(this.textRenderer, "Scale: 1:" + (1 << selectedMap.scale), panelX + 10, infoY, 0xFFAAAAAA, false);
        infoY += lineHeight;
        
        context.drawText(this.textRenderer, "Locked: " + (selectedMap.locked ? "Yes" : "No"), panelX + 10, infoY, 0xFFAAAAAA, false);
        infoY += lineHeight;
        
        context.drawText(this.textRenderer, "Dimension: " + selectedMap.dimension, panelX + 10, infoY, 0xFFAAAAAA, false);
        infoY += lineHeight;
        
        context.drawText(this.textRenderer, "Center X: " + selectedMap.centerX, panelX + 10, infoY, 0xFFAAAAAA, false);
        infoY += lineHeight;
        
        context.drawText(this.textRenderer, "Center Z: " + selectedMap.centerZ, panelX + 10, infoY, 0xFFAAAAAA, false);
        infoY += lineHeight + 5;
        
        // Sunucu bilgisi
        String serverInfo = getServerInfo();
        context.drawText(this.textRenderer, "Server: " + serverInfo, panelX + 10, infoY, 0xFF8A2BE2, false);
        infoY += lineHeight + 15;
        
        // Delete button
        int deleteButtonX = panelX + 10;
        int deleteButtonY = infoY;
        int deleteButtonWidth = 100;
        int deleteButtonHeight = 25;
        
        boolean deleteHovered = mouseX >= deleteButtonX && mouseX <= deleteButtonX + deleteButtonWidth &&
                               mouseY >= deleteButtonY && mouseY <= deleteButtonY + deleteButtonHeight;
        
        int deleteBgColor = deleteHovered ? 0xFFFF4444 : 0xFFCC3333;
        context.fill(deleteButtonX, deleteButtonY, deleteButtonX + deleteButtonWidth, deleteButtonY + deleteButtonHeight, deleteBgColor);
        context.drawCenteredTextWithShadow(this.textRenderer, "Delete Map", deleteButtonX + deleteButtonWidth / 2, deleteButtonY + 8, 0xFFFFFFFF);
    }
    
    /**
     * Sunucu bilgisini döndürür
     */
    private String getServerInfo() {
        // Haritanın alındığı sunucuyu göster
        if (selectedMap.serverAddress != null && !selectedMap.serverAddress.isEmpty()) {
            return selectedMap.serverAddress;
        }
        
        // Eğer kayıtlı değilse mevcut sunucuyu göster
        net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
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
     * Talimatları render eder
     */
    private void renderInstructions(DrawContext context) {
        int y = this.height - 40;
        context.drawText(this.textRenderer, "Left Click & Drag: Move maps", 10, y, 0xFFAAAAAA, true);
        context.drawText(this.textRenderer, "Right Click: Show info", 10, y + 12, 0xFFAAAAAA, true);
        if (totalPages <= 1) {
            context.drawText(this.textRenderer, "ESC: Close", 10, y + 24, 0xFFAAAAAA, true);
        }
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Pagination buttons
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && totalPages > 1) {
            int buttonWidth = 80;
            int buttonHeight = 25;
            int buttonY = this.height - 60;
            
            // Previous button
            int prevX = this.width / 2 - buttonWidth - 10;
            if (mouseX >= prevX && mouseX <= prevX + buttonWidth &&
                mouseY >= buttonY && mouseY <= buttonY + buttonHeight && currentPage > 0) {
                currentPage--;
                return true;
            }
            
            // Next button
            int nextX = this.width / 2 + 10;
            if (mouseX >= nextX && mouseX <= nextX + buttonWidth &&
                mouseY >= buttonY && mouseY <= buttonY + buttonHeight && currentPage < totalPages - 1) {
                currentPage++;
                return true;
            }
        }
        
        // Info panel close button
        if (showInfoPanel && selectedMap != null) {
            int panelWidth = 300;
            int panelX = this.width - panelWidth - 20;
            int panelY = 60;
            int closeX = panelX + panelWidth - 20;
            int closeY = panelY + 8;
            
            if (mouseX >= closeX && mouseX <= closeX + 10 && mouseY >= closeY && mouseY <= closeY + 10) {
                showInfoPanel = false;
                selectedMap = null;
                return true;
            }
            
            // Delete button - Dinamik pozisyon hesaplama
            int infoY = panelY + 30;
            int lineHeight = 14;
            infoY += lineHeight * 7; // 7 satır bilgi
            infoY += lineHeight + 15; // Server bilgisi + boşluk
            
            int deleteButtonX = panelX + 10;
            int deleteButtonY = infoY;
            int deleteButtonWidth = 100;
            int deleteButtonHeight = 25;
            
            if (mouseX >= deleteButtonX && mouseX <= deleteButtonX + deleteButtonWidth &&
                mouseY >= deleteButtonY && mouseY <= deleteButtonY + deleteButtonHeight) {
                // Haritayı sil
                module.deleteMap(selectedMap.mapId);
                textureCache.remove(selectedMap.mapId);
                showInfoPanel = false;
                selectedMap = null;
                return true;
            }
        }
        
        // Grid interaction
        int startX = (this.width - (GRID_COLUMNS * GRID_CELL_SIZE)) / 2;
        int startY = 60;
        
        List<MapArtData> maps = new ArrayList<>(module.getArchivedMaps().values());
        
        // Mevcut sayfadaki haritaları al
        int startIndex = currentPage * MAPS_PER_PAGE;
        int endIndex = Math.min(startIndex + MAPS_PER_PAGE, maps.size());
        List<MapArtData> pageMaps = maps.subList(startIndex, endIndex);
        
        int index = 0;
        for (MapArtData mapData : pageMaps) {
            int col = index % GRID_COLUMNS;
            int row = index / GRID_COLUMNS;
            
            int x = startX + col * GRID_CELL_SIZE;
            int y = startY + row * GRID_CELL_SIZE;
            
            if (mouseX >= x && mouseX <= x + MAP_PREVIEW_SIZE &&
                mouseY >= y && mouseY <= y + MAP_PREVIEW_SIZE) {
                
                if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                    // Start dragging
                    draggingMap = mapData;
                    dragOffsetX = (int) (mouseX - x);
                    dragOffsetY = (int) (mouseY - y);
                    return true;
                } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                    // Show info panel
                    selectedMap = mapData;
                    showInfoPanel = true;
                    return true;
                }
            }
            
            index++;
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && draggingMap != null) {
            // Stop dragging
            draggingMap = null;
            return true;
        }
        
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        super.mouseMoved(mouseX, mouseY);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        // Scroll ile sayfa değiştir
        if (totalPages > 1) {
            if (verticalAmount > 0 && currentPage > 0) {
                currentPage--;
                return true;
            } else if (verticalAmount < 0 && currentPage < totalPages - 1) {
                currentPage++;
                return true;
            }
        }
        
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean shouldPause() {
        return false;
    }
    
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Şeffaf - Minecraft dünyasını görmek için
        // Hiçbir şey render etme
    }
    
    /**
     * Texture'ları yükler
     */
    private void loadTextures() {
        // MinecraftClient'ı al
        net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
        if (mc == null) return;
        
        for (MapArtData mapData : module.getArchivedMaps().values()) {
            File previewFile = module.getPreviewFile(mapData.mapId);
            
            if (previewFile.exists()) {
                try {
                    BufferedImage image = ImageIO.read(previewFile);
                    
                    // NativeImage'e dönüştür
                    net.minecraft.client.texture.NativeImage nativeImage = 
                        new net.minecraft.client.texture.NativeImage(image.getWidth(), image.getHeight(), true);
                    
                    for (int x = 0; x < image.getWidth(); x++) {
                        for (int y = 0; y < image.getHeight(); y++) {
                            int argb = image.getRGB(x, y);
                            ((com.absolute.client.mixin.invoker.NativeImageInvoker) (Object) nativeImage).invokeSetColor(x, y, argbToAbgr(argb));
                        }
                    }
                    
                    // Texture oluştur ve kaydet
                    net.minecraft.client.texture.NativeImageBackedTexture texture = 
                        new net.minecraft.client.texture.NativeImageBackedTexture(nativeImage);
                    
                    Identifier textureId = Identifier.of("absolute", "mapart_" + mapData.mapId);
                    mc.getTextureManager().registerTexture(textureId, texture);
                    
                    // Texture'ı hemen upload et
                    texture.upload();
                    
                    textureCache.put(mapData.mapId, textureId);
                    
                } catch (IOException e) {
                    System.err.println("[MapArtScreen] Texture yüklenemedi: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * ARGB'yi ABGR'ye dönüştürür
     */
    private int argbToAbgr(int argb) {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }
    
    @Override
    public void close() {
        // Texture'ları temizle
        net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
        if (mc != null) {
            for (Identifier texture : textureCache.values()) {
                try {
                    mc.getTextureManager().destroyTexture(texture);
                } catch (Exception e) {
                    // Ignore cleanup errors
                }
            }
        }
        textureCache.clear();
        
        super.close();
    }
}
