package com.absolute.client.hud;

import com.absolute.client.hud.impl.FpsHud;
import com.absolute.client.hud.impl.PositionHud;
import net.minecraft.client.gui.DrawContext;
import java.util.ArrayList;
import java.util.List;

public class HudManager {
    private static final HudManager INSTANCE = new HudManager();
    private final List<HudElement> elements = new ArrayList<>();
    private final HudConfig config = new HudConfig();
    
    private HudManager() {
        // Register default HUD elements
        registerElement(new PositionHud());
        registerElement(new FpsHud());
        
        // Load saved configuration
        config.load(elements);
    }
    
    public static HudManager getInstance() {
        return INSTANCE;
    }
    
    public void registerElement(HudElement element) {
        if (!elements.contains(element)) {
            elements.add(element);
        }
    }
    
    public void renderElements(DrawContext context, int screenWidth, int screenHeight) {
        for (HudElement element : elements) {
            if (element.isEnabled()) {
                element.render(context, screenWidth, screenHeight);
            }
        }
    }
    
    public List<HudElement> getElements() {
        return new ArrayList<>(elements);
    }
    
    public void saveConfig() {
        config.save(elements);
    }
}
