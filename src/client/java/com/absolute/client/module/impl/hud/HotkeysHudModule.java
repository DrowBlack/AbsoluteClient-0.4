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
    private int width = 92;
    private int height = 18;

    private float alphaAnim = 0;
    private boolean isVisible = false;

    // Her modül için animasyon değeri
    private final Map<String, Float> moduleAnimations = new HashMap<>();

    public HotkeysHudModule() {
        super("KeyBinds", "Rockstar style keybinds HUD", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
    }

    private List<Module> getToggledModules() {
        return ModuleManager.INSTANCE.getModules().stream()
                .filter(Module::isEnabled)
                .filter(module -> module.getKey() != GLFW.GLFW_KEY_UNKNOWN)
                .filter(module -> module.getCategory() != Category.HUD)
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
        float currentY = y;
        float maxWidth = 92;

        Set<String> currentModuleNames = new HashSet<>();
        for (Module module : toggledModules) {
            currentModuleNames.add(module.getName());
        }
        
        for (String moduleName : currentModuleNames) {
            if (!moduleAnimations.containsKey(moduleName)) {
                moduleAnimations.put(moduleName, 0.0f);
            }
        }
        
        Iterator<Map.Entry<String, Float>> iterator = moduleAnimations.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Float> entry = iterator.next();
            String moduleName = entry.getKey();
            float currentAnim = entry.getValue();
            
            if (currentModuleNames.contains(moduleName)) {
                float newAnim = currentAnim + (1.0f - currentAnim) * 0.15f;
                entry.setValue(newAnim);
            } else {
                float newAnim = currentAnim + (0.0f - currentAnim) * 0.15f;
                entry.setValue(newAnim);
                if (newAnim < 0.01f) {
                    iterator.remove();
                }
            }
        }

        if (toggledModules.isEmpty() && (isInChatScreen || isInHudEditor)) {
            String moduleName = "AttackAura";
            String bind = getKeyName(GLFW.GLFW_KEY_R);
            int textColor = new Color(255, 255, 255, alpha).hashCode();

            RenderUtil2.drawText(context, moduleName, x + 7, currentY + 5, textColor, true);
            float bindWidth = RenderUtil2.getTextWidth(bind);
            RenderUtil2.drawText(context, bind, x + width - 7 - bindWidth, currentY + 5, textColor, true);

            float lineWidth = RenderUtil2.getTextWidth(moduleName) + bindWidth + 20;
            maxWidth = Math.max(maxWidth, lineWidth);
            currentY += 18;
        } else {
            List<Map.Entry<String, Float>> sortedEntries = new ArrayList<>(moduleAnimations.entrySet());
            sortedEntries.sort(Map.Entry.comparingByKey());
            
            for (Map.Entry<String, Float> entry : sortedEntries) {
                String moduleName = entry.getKey();
                float anim = entry.getValue();
                
                if (anim < 0.01f) continue;
                
                Module module = null;
                for (Module m : ModuleManager.INSTANCE.getModules()) {
                    if (m.getName().equals(moduleName)) {
                        module = m;
                        break;
                    }
                }
                if (module == null) continue;
                
                String bind = getKeyName(module.getKey());
                int moduleAlpha = (int)(alpha * anim);
                int textColor = new Color(255, 255, 255, moduleAlpha).hashCode();
                
                if (sortedEntries.indexOf(entry) > 0) {
                     RenderUtil2.drawRoundedRect(context, x, currentY, width, 0.5f, 0, new Color(255, 255, 255, Math.min(20, moduleAlpha)).hashCode());
                }

                RenderUtil2.drawText(context, moduleName, x + 7, currentY + 5, textColor, true);
                float bindWidth = RenderUtil2.getTextWidth(bind);
                
                float lineWidth = RenderUtil2.getTextWidth(moduleName) + bindWidth + 20;
                maxWidth = Math.max(maxWidth, lineWidth);
                
                RenderUtil2.drawText(context, bind, x + width - 7 - bindWidth, currentY + 5, textColor, true);
                currentY += 18 * anim;
            }
        }

        if (isVisible || alpha > 0) {
            width = (int) maxWidth;
            height = (int) (currentY - y);
        }

        context.getMatrices().pop();
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
