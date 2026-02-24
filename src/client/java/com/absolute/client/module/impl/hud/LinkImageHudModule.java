package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.StringSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.mixin.invoker.NativeImageInvoker;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.CompletableFuture;

public class LinkImageHudModule extends Module {
    // ProxyChanger gibi public final
    public final StringSetting imageUrl;
    public final NumberSetting scale;
    public final BooleanSetting autoRefresh;
    public final NumberSetting refreshInterval;
    
    private int x = 150;
    private int y = 150;
    private Identifier textureId;
    private int imageWidth = 0;
    private int imageHeight = 0;
    private boolean isLoading = false;
    private String lastLoadedUrl = "";
    private long lastRefreshTime = 0;
    
    public LinkImageHudModule() {
        super("Link Image", "Display image from URL", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        // ProxyChanger'daki gibi constructor'da initialize et
        this.imageUrl = new StringSetting("Image URL", "https://via.placeholder.com/256/FF0000/FFFFFF?text=Test");
        this.scale = new NumberSetting("Scale", 0.5, 0.05, 1.0, 0.05);
        this.autoRefresh = new BooleanSetting("Auto Refresh", false);
        this.refreshInterval = new NumberSetting("Refresh Interval (s)", 60, 10, 300, 10);
        
        addSetting(imageUrl);
        addSetting(scale);
        addSetting(autoRefresh);
        addSetting(refreshInterval);
        
        System.out.println("[LinkImage] Module initialized with URL: " + imageUrl.getValue());
    }
    
    @Override
    public void onEnable() {
        super.onEnable();
        System.out.println("[LinkImage] Enabled with URL: " + imageUrl.getValue());
        loadImageFromUrl();
    }
    
    @Override
    public void onDisable() {
        super.onDisable();
        if (textureId != null && mc.getTextureManager() != null) {
            mc.getTextureManager().destroyTexture(textureId);
            textureId = null;
        }
    }
    
    private void loadImageFromUrl() {
        String url = imageUrl.getValue();
        if (url == null || url.trim().isEmpty()) {
            System.out.println("[LinkImage] URL is empty");
            return;
        }
        
        // Don't reload if already loading or URL hasn't changed
        if (isLoading || url.equals(lastLoadedUrl)) {
            System.out.println("[LinkImage] Already loading or URL unchanged: " + url);
            return;
        }
        
        isLoading = true;
        lastLoadedUrl = url;
        System.out.println("[LinkImage] Loading image from: " + url);
        
        CompletableFuture.runAsync(() -> {
            try {
                // Download image
                URL imageUrl = new URL(url);
                HttpURLConnection connection = (HttpURLConnection) imageUrl.openConnection();
                connection.setRequestProperty("User-Agent", "Mozilla/5.0");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                
                System.out.println("[LinkImage] Connection response: " + connection.getResponseCode());
                
                try (InputStream inputStream = connection.getInputStream()) {
                    BufferedImage bufferedImage = ImageIO.read(inputStream);
                    
                    if (bufferedImage != null) {
                        System.out.println("[LinkImage] Image loaded: " + bufferedImage.getWidth() + "x" + bufferedImage.getHeight());
                        // Convert to NativeImage
                        imageWidth = bufferedImage.getWidth();
                        imageHeight = bufferedImage.getHeight();
                        NativeImage nativeImage = new NativeImage(imageWidth, imageHeight, true);
                        
                        for (int y = 0; y < imageHeight; y++) {
                            for (int x = 0; x < imageWidth; x++) {
                                int argb = bufferedImage.getRGB(x, y);
                                // Convert ARGB to ABGR for NativeImage
                                int a = (argb >> 24) & 0xFF;
                                int r = (argb >> 16) & 0xFF;
                                int g = (argb >> 8) & 0xFF;
                                int b = argb & 0xFF;
                                int abgr = (a << 24) | (b << 16) | (g << 8) | r;
                                ((NativeImageInvoker) (Object) nativeImage).invokeSetColor(x, y, abgr);
                            }
                        }
                        
                        // Register texture on main thread
                        mc.execute(() -> {
                            try {
                                if (textureId != null) {
                                    mc.getTextureManager().destroyTexture(textureId);
                                }
                                textureId = Identifier.of("absolute", "linkimage_" + System.currentTimeMillis());
                                mc.getTextureManager().registerTexture(textureId, new NativeImageBackedTexture(nativeImage));
                                System.out.println("[LinkImage] Texture registered: " + textureId);
                            } catch (Exception e) {
                                System.out.println("[LinkImage] Error registering texture: " + e.getMessage());
                                e.printStackTrace();
                            } finally {
                                isLoading = false;
                            }
                        });
                    } else {
                        System.out.println("[LinkImage] BufferedImage is null");
                        isLoading = false;
                    }
                }
            } catch (Exception e) {
                System.out.println("[LinkImage] Error loading image: " + e.getMessage());
                e.printStackTrace();
                isLoading = false;
            }
        });
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        // Check if URL changed
        String currentUrl = imageUrl.getValue();
        if (!currentUrl.equals(lastLoadedUrl) && !isLoading) {
            loadImageFromUrl();
        }
        
        // Auto refresh
        if (autoRefresh.getValue() && textureId != null) {
            long currentTime = System.currentTimeMillis();
            long intervalMs = refreshInterval.getValue().longValue() * 1000;
            if (currentTime - lastRefreshTime >= intervalMs) {
                lastRefreshTime = currentTime;
                lastLoadedUrl = ""; // Force reload
                loadImageFromUrl();
            }
        }
        
        // Render image
        if (textureId != null && imageWidth > 0 && imageHeight > 0) {
            double scaleValue = scale.getValue().doubleValue();
            int scaledWidth = (int)(imageWidth * scaleValue);
            int scaledHeight = (int)(imageHeight * scaleValue);
            
            context.getMatrices().push();
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            
            context.drawTexture(
                net.minecraft.client.render.RenderLayer::getGuiTextured,
                textureId,
                x, y,
                0, 0,
                scaledWidth, scaledHeight,
                scaledWidth, scaledHeight
            );
            
            com.mojang.blaze3d.systems.RenderSystem.disableBlend();
            context.getMatrices().pop();
        } else if (isLoading) {
            // Show loading text
            String loadingText = "Loading...";
            context.drawText(mc.textRenderer, loadingText, x, y, 0xFFFFFFFF, true);
        } else if (textureId == null && !lastLoadedUrl.isEmpty()) {
            // Show error text
            String errorText = "Failed to load image";
            context.drawText(mc.textRenderer, errorText, x, y, 0xFFFF0000, true);
        }
    }
    
    public int getWidth() {
        if (imageWidth > 0) {
            double scaleValue = scale.getValue().doubleValue();
            return (int)(imageWidth * scaleValue);
        }
        return 100;
    }
    
    public int getHeight() {
        if (imageHeight > 0) {
            double scaleValue = scale.getValue().doubleValue();
            return (int)(imageHeight * scaleValue);
        }
        return 100;
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() {
        return 150;
    }
    
    public int getDefaultY() {
        return 150;
    }
}
