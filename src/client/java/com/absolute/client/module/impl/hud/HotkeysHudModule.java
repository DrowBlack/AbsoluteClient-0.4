package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.*;
import java.util.stream.Collectors;

public class HotkeysHudModule extends Module {
    private int x = 50;
    private int y = 50;
    private int width = 100;
    private int height = 20;

    private float alphaAnim = 0;
    private boolean isVisible = false;
    
    // Her modül için animasyon değeri
    private final Map<String, Float> moduleAnimations = new HashMap<>();

    public HotkeysHudModule() {
        super("KeyBinds", "Shows keybinds", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
    }

    private List<Module> getToggledModules() {
        return ModuleManager.INSTANCE.getModules().stream()
                .filter(Module::isEnabled)
                .filter(module -> module.getKey() != GLFW.GLFW_KEY_UNKNOWN)
                .filter(module -> module.getCategory() != Category.HUD) // HUD modüllerini filtrele
                .sorted(Comparator.comparing(Module::getName))
                .collect(Collectors.toList());
    }

    private String getKeyName(int key) {
        if (key == GLFW.GLFW_KEY_UNKNOWN) return "NONE";
        String name = InputUtil.fromKeyCode(key, 0).getLocalizedText().getString().toUpperCase();
        if (name.length() > 6) name = name.substring(0, 5) + ".";
        return name;
    }

    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        List<Module> toggledModules = getToggledModules();
        boolean isInChatScreen = mc.currentScreen instanceof ChatScreen;
        boolean isInHudEditor = mc.currentScreen instanceof com.absolute.client.ui.clickgui.HudEditorScreen;
        boolean shouldBeVisible = !toggledModules.isEmpty() || isInChatScreen || isInHudEditor;

        if (shouldBeVisible != isVisible) {
            isVisible = shouldBeVisible;
        }

        if (isVisible) {
            alphaAnim += (255 - alphaAnim) * 0.1f;
        } else {
            alphaAnim += (0 - alphaAnim) * 0.1f;
        }

        if (alphaAnim < 1.0f && !isVisible) return;
        int alpha = (int) Math.min(255, Math.max(0, alphaAnim));
        if (alpha == 0 && !isVisible) return;

        context.getMatrices().push();

        float padding = 3f;
        int fontHeight = RenderUtil2.getFontHeight();
        float headerHeight = fontHeight + padding * 2;
        int headerBgColor = new Color(0, 0, 0, (int) (170 * (alpha / 255f))).hashCode();
        int bodyBgColor = new Color(0, 0, 0, (int) (170 * (alpha / 255f))).hashCode();
        int textColor = new Color(255, 255, 255, alpha).hashCode();
        int bindColor = new Color(235, 85, 105, alpha).hashCode();

        RenderUtil2.drawRoundedRect(context, x, y, width, headerHeight, 5, headerBgColor);

        String headerText = "KeyBinds";
        float headerTextWidth = RenderUtil2.getTextWidth(headerText);
        RenderUtil2.drawText(context, "C", x + 5, y + padding - 0.5f, textColor, false);
        RenderUtil2.drawText(context, headerText, x + padding + 15, y + padding - 0.2f, textColor, false);

        float currentY = y + headerHeight + padding + 0.1f;
        float maxWidth = headerTextWidth + padding * 2;

        // Animasyonları güncelle
        Set<String> currentModuleNames = new HashSet<>();
        for (Module module : toggledModules) {
            currentModuleNames.add(module.getName());
        }
        
        // Yeni modüller için animasyon başlat
        for (String moduleName : currentModuleNames) {
            if (!moduleAnimations.containsKey(moduleName)) {
                moduleAnimations.put(moduleName, 0.0f);
            }
        }
        
        // Animasyonları güncelle
        Iterator<Map.Entry<String, Float>> iterator = moduleAnimations.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Float> entry = iterator.next();
            String moduleName = entry.getKey();
            float currentAnim = entry.getValue();
            
            if (currentModuleNames.contains(moduleName)) {
                // Modül aktif - animasyonu artır
                float newAnim = currentAnim + (1.0f - currentAnim) * 0.15f;
                entry.setValue(newAnim);
            } else {
                // Modül inaktif - animasyonu azalt
                float newAnim = currentAnim + (0.0f - currentAnim) * 0.15f;
                entry.setValue(newAnim);
                
                // Animasyon bittiyse kaldır
                if (newAnim < 0.01f) {
                    iterator.remove();
                }
            }
        }

        if (toggledModules.isEmpty() && (isInChatScreen || isInHudEditor)) {
            String moduleName = "AttackAura";
            String bind = getKeyName(GLFW.GLFW_KEY_R);
            float rowHeight = fontHeight + padding * 2 - 1;

            RenderUtil2.drawRoundedRect(context, x, currentY - padding, width, rowHeight, 5, bodyBgColor);
            RenderUtil2.drawText(context, moduleName, x + padding + 2, currentY - 0.3f, textColor, false);

            float bindWidth = RenderUtil2.getTextWidth(bind);
            float bindX = x + width - bindWidth - padding;
            RenderUtil2.drawRoundedRect(context, bindX - 4, currentY - padding + 1.5f, 1, 11, 1, -1);
            RenderUtil2.drawText(context, bind, bindX, currentY - 0.7f, bindColor, false);

            currentY += fontHeight + 4;
            float lineWidth = RenderUtil2.getTextWidth(moduleName) + bindWidth + padding * 10;
            maxWidth = Math.max(maxWidth, lineWidth);
        } else {
            // Tüm animasyonlu modülleri render et (aktif ve çıkış animasyonundakiler)
            List<Map.Entry<String, Float>> sortedEntries = new ArrayList<>(moduleAnimations.entrySet());
            sortedEntries.sort(Map.Entry.comparingByKey());
            
            for (Map.Entry<String, Float> entry : sortedEntries) {
                String moduleName = entry.getKey();
                float anim = entry.getValue();
                
                if (anim < 0.01f) continue; // Çok küçük animasyonları atla
                
                // Modül bilgilerini al - isimle ara
                Module module = null;
                for (Module m : ModuleManager.INSTANCE.getModules()) {
                    if (m.getName().equals(moduleName)) {
                        module = m;
                        break;
                    }
                }
                if (module == null) continue;
                
                String bind = getKeyName(module.getKey());
                float rowHeight = fontHeight + padding * 2 - 1;
                
                // Animasyonlu alpha
                int moduleAlpha = (int)(alpha * anim);
                int animTextColor = new Color(255, 255, 255, moduleAlpha).hashCode();
                int animBindColor = new Color(235, 85, 105, moduleAlpha).hashCode();
                int animBodyBg = new Color(0, 0, 0, (int)(170 * (moduleAlpha / 255f))).hashCode();
                
                // Animasyonlu offset (yukarıdan aşağı kayma)
                float yOffset = (1.0f - anim) * -10;

                RenderUtil2.drawRoundedRect(context, x, currentY - padding + yOffset, width, rowHeight, 5, animBodyBg);
                
                RenderUtil2.drawText(context, moduleName, x + padding + 2, currentY - 0.3f + yOffset, animTextColor, false);

                float bindWidth = RenderUtil2.getTextWidth(bind);
                float bindX = x + width - bindWidth - padding;
                RenderUtil2.drawRoundedRect(context, bindX - 4, currentY - padding + 1.5f + yOffset, 1, 11, 1, 
                    new Color(255, 255, 255, moduleAlpha).hashCode());
                RenderUtil2.drawText(context, bind, bindX, currentY - 0.7f + yOffset, animBindColor, false);

                currentY += (fontHeight + 5) * anim; // Animasyonlu yükseklik
                float lineWidth = RenderUtil2.getTextWidth(moduleName) + bindWidth + padding * 10;
                maxWidth = Math.max(maxWidth, lineWidth);
            }
        }

        if (isVisible || alpha > 0) {
            width = (int) (maxWidth + padding * 2) + 15;
            height = (int) (currentY - y + padding);
        }

        context.getMatrices().pop();
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
