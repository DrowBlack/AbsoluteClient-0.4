package com.absolute.client.ui.shadergui;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.settings.*;
import com.absolute.client.util.RenderUtil2;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimalist Frosted Glass ClickGUI
 * "Less is more" philosophy - Floating glass dashboard aesthetic
 * 
 * Features:
 * - No solid header blocks - just category text
 * - Obsidian glass panels (rgba 10, 10, 15, 180)
 * - Frosted glass blur effect
 * - Thin subtle borders (1px white 20% alpha)
 * - Soft outer shadows
 * - Pill-style buttons for settings
 * - Electric purple accents (#8A2BE2)
 */
public class ShaderClickGUI extends Screen {
    
    // Minimalist Color Palette
    private static final Color ELECTRIC_PURPLE = new Color(138, 43, 226, 255); // #8A2BE2
    private static final Color PILL_ACTIVE = new Color(138, 43, 226, 255);
    private static final Color PILL_INACTIVE = new Color(35, 35, 40, 210);
    private static final Color TEXT_WHITE = new Color(255, 255, 255, 255);
    private static final Color TEXT_GRAY = new Color(160, 160, 165, 255);
    private static final Color BORDER_SUBTLE = new Color(255, 255, 255, 25); // Hafif görünür
    
    // Minimalist Layout (Smaller scale)
    private static final float PANEL_WIDTH = 150f; // Küçültüldü
    private static final float PANEL_SPACING = 10f;
    private static final float TITLE_HEIGHT = 30f; // Küçültüldü
    private static final float MODULE_HEIGHT = 24f; // Küçültüldü
    private static final float SETTING_HEIGHT = 22f; // Biraz artırıldı (text overlap için)
    private static final float BORDER_RADIUS = 10f;
    private static final float PILL_RADIUS = 10f;
    private static final float PADDING = 6f;
    
    // State
    private final List<CategoryPanel> panels = new ArrayList<>();
    private CategoryPanel draggedPanel = null;
    private float dragOffsetX, dragOffsetY;
    
    // Dragging state for sliders
    private NumberSetting draggingSlider = null;
    
    // Color picker state
    private ColorSetting editingColor = null;
    private boolean showColorPicker = false;
    
    // StringSetting editing
    private StringSetting editingStringSetting = null;
    private String stringEditBuffer = "";
    
    public ShaderClickGUI() {
        super(Text.literal("Absolute Client"));
    }
    
    @Override
    protected void init() {
        super.init();
        
        if (!panels.isEmpty()) return;
        
        // Create frosted glass panels
        Category[] categories = {Category.COMBAT, Category.MOVEMENT, Category.RENDER, Category.CLIENT, Category.MISC};
        
        float totalWidth = (PANEL_WIDTH * categories.length) + (PANEL_SPACING * (categories.length - 1));
        float startX = (this.width - totalWidth) / 2f;
        float startY = 60f;
        
        for (int i = 0; i < categories.length; i++) {
            Category category = categories[i];
            float x = startX + (i * (PANEL_WIDTH + PANEL_SPACING));
            
            CategoryPanel panel = new CategoryPanel(category, x, startY);
            
            List<Module> modules = ModuleManager.INSTANCE.getModulesByCategory(category);
            for (Module module : modules) {
                panel.addModule(module);
            }
            
            panels.add(panel);
        }
    }
    
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // No background - transparent
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        
        // Get settings from ClickGuiModule
        com.absolute.client.module.impl.client.ClickGuiModule clickGui = 
            com.absolute.client.module.impl.client.ClickGuiModule.getInstance();
        
        boolean animationsEnabled = clickGui != null && clickGui.shaderAnimations.getValue();
        
        // Dark overlay
        context.fill(0, 0, this.width, this.height, new Color(0, 0, 0, 60).getRGB());
        
        // Update animations
        for (CategoryPanel panel : panels) {
            panel.updateAnimations(delta, animationsEnabled);
        }
        
        // Render frosted glass panels
        for (CategoryPanel panel : panels) {
            panel.render(context, mouseX, mouseY, this.textRenderer, clickGui);
        }
        
        // Render color picker if active
        if (showColorPicker && editingColor != null) {
            renderColorPicker(context, mouseX, mouseY);
        }
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Color picker handling
        if (showColorPicker && editingColor != null) {
            if (handleColorPickerClick((float)mouseX, (float)mouseY, button)) {
                return true;
            }
        }
        
        for (CategoryPanel panel : panels) {
            if (panel.handleClick((float)mouseX, (float)mouseY, button)) {
                if (button == 0 && panel.isTitleHovered((float)mouseX, (float)mouseY)) {
                    draggedPanel = panel;
                    dragOffsetX = (float)mouseX - panel.x;
                    dragOffsetY = (float)mouseY - panel.y;
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggedPanel = null;
        draggingSlider = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Handle StringSetting editing
        if (editingStringSetting != null) {
            if (keyCode == 256) { // ESC
                editingStringSetting = null;
                stringEditBuffer = "";
                return true;
            } else if (keyCode == 259 && !stringEditBuffer.isEmpty()) { // BACKSPACE
                stringEditBuffer = stringEditBuffer.substring(0, stringEditBuffer.length() - 1);
                return true;
            } else if (keyCode == 257) { // ENTER
                editingStringSetting.setValue(stringEditBuffer);
                editingStringSetting = null;
                stringEditBuffer = "";
                return true;
            }
            return true;
        }
        
        // ESC to close GUI with animation
        if (keyCode == 256) { // ESC key
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (editingStringSetting != null) {
            if (Character.isLetterOrDigit(chr) || chr == ' ' || chr == '_' || chr == '-' || chr == '&') {
                stringEditBuffer += chr;
                return true;
            }
        }
        return super.charTyped(chr, modifiers);
    }
    
    private void renderColorPicker(DrawContext context, int mouseX, int mouseY) {
        float pickerWidth = 200;
        float pickerHeight = 150;
        
        // Center on screen
        float x = (this.width - pickerWidth) / 2;
        float y = (this.height - pickerHeight) / 2;
        
        // Background
        RenderUtil2.drawRoundedRect(context, x, y, pickerWidth, pickerHeight, 10, new Color(25, 25, 30, 240).getRGB());
        RenderUtil2.drawRoundedRectOutline(context, x, y, pickerWidth, pickerHeight, 10, 1, BORDER_SUBTLE.getRGB());
        
        // Title
        context.drawTextWithShadow(this.textRenderer, "Color Picker", (int)(x + 10), (int)(y + 10), TEXT_WHITE.getRGB());
        
        // Current color preview
        float previewSize = 30;
        float previewX = x + pickerWidth - previewSize - 10;
        float previewY = y + 10;
        RenderUtil2.drawRoundedRect(context, previewX, previewY, previewSize, previewSize, 5, editingColor.getRGB());
        
        // RGB Sliders
        Color currentColor = new Color(editingColor.getRGB(), true);
        float sliderY = y + 50;
        float sliderWidth = pickerWidth - 60;
        float sliderX = x + 50;
        
        // Red slider
        context.drawTextWithShadow(this.textRenderer, "R: " + currentColor.getRed(), (int)(x + 10), (int)sliderY, new Color(255, 100, 100).getRGB());
        renderColorSlider(context, sliderX, sliderY, sliderWidth, currentColor.getRed() / 255f, new Color(255, 0, 0));
        
        // Green slider
        sliderY += 25;
        context.drawTextWithShadow(this.textRenderer, "G: " + currentColor.getGreen(), (int)(x + 10), (int)sliderY, new Color(100, 255, 100).getRGB());
        renderColorSlider(context, sliderX, sliderY, sliderWidth, currentColor.getGreen() / 255f, new Color(0, 255, 0));
        
        // Blue slider
        sliderY += 25;
        context.drawTextWithShadow(this.textRenderer, "B: " + currentColor.getBlue(), (int)(x + 10), (int)sliderY, new Color(100, 100, 255).getRGB());
        renderColorSlider(context, sliderX, sliderY, sliderWidth, currentColor.getBlue() / 255f, new Color(0, 0, 255));
        
        // Close button
        float buttonWidth = 60;
        float buttonHeight = 20;
        float buttonX = x + (pickerWidth - buttonWidth) / 2;
        float buttonY = y + pickerHeight - buttonHeight - 10;
        
        boolean buttonHovered = mouseX >= buttonX && mouseX <= buttonX + buttonWidth && 
                                mouseY >= buttonY && mouseY <= buttonY + buttonHeight;
        
        RenderUtil2.drawRoundedRect(context, buttonX, buttonY, buttonWidth, buttonHeight, 5, 
            buttonHovered ? ELECTRIC_PURPLE.getRGB() : PILL_INACTIVE.getRGB());
        
        String closeText = "Done";
        int textWidth = this.textRenderer.getWidth(closeText);
        context.drawTextWithShadow(this.textRenderer, closeText, 
            (int)(buttonX + (buttonWidth - textWidth) / 2), 
            (int)(buttonY + 6), TEXT_WHITE.getRGB());
    }
    
    private void renderColorSlider(DrawContext context, float x, float y, float width, float value, Color color) {
        float height = 5;
        
        // Background with gradient
        RenderUtil2.drawRoundedRect(context, x, y, width, height, 2, new Color(35, 35, 40, 210).getRGB());
        
        // Filled part with color
        float filledWidth = width * value;
        if (filledWidth > 0) {
            RenderUtil2.drawRoundedRect(context, x, y, filledWidth, height, 2, color.getRGB());
        }
        
        // Knob with shadow
        float knobSize = 12;
        float knobX = x + filledWidth - knobSize / 2;
        float knobY = y + height / 2 - knobSize / 2;
        
        // Shadow
        RenderUtil2.drawRoundedRect(context, knobX + 1, knobY + 1, knobSize, knobSize, 6, 
            new Color(0, 0, 0, 100).getRGB());
        
        // Knob
        RenderUtil2.drawRoundedRect(context, knobX, knobY, knobSize, knobSize, 6, TEXT_WHITE.getRGB());
        
        // Inner ring
        RenderUtil2.drawRoundedRect(context, knobX + 2, knobY + 2, knobSize - 4, knobSize - 4, 4, color.getRGB());
    }
    
    private boolean handleColorPickerClick(float mouseX, float mouseY, int button) {
        float pickerWidth = 200;
        float pickerHeight = 150;
        float x = (this.width - pickerWidth) / 2;
        float y = (this.height - pickerHeight) / 2;
        
        // Close button
        float buttonWidth = 60;
        float buttonHeight = 20;
        float buttonX = x + (pickerWidth - buttonWidth) / 2;
        float buttonY = y + pickerHeight - buttonHeight - 10;
        
        if (mouseX >= buttonX && mouseX <= buttonX + buttonWidth && 
            mouseY >= buttonY && mouseY <= buttonY + buttonHeight) {
            showColorPicker = false;
            editingColor = null;
            return true;
        }
        
        // RGB Sliders
        Color currentColor = new Color(editingColor.getRGB(), true);
        float sliderY = y + 50;
        float sliderWidth = pickerWidth - 60;
        float sliderX = x + 50;
        
        // Check each slider
        for (int i = 0; i < 3; i++) {
            float currentSliderY = sliderY + (i * 25);
            if (mouseY >= currentSliderY - 5 && mouseY <= currentSliderY + 9 &&
                mouseX >= sliderX && mouseX <= sliderX + sliderWidth) {
                
                float percentage = (mouseX - sliderX) / sliderWidth;
                percentage = Math.max(0, Math.min(1, percentage));
                int value = (int)(percentage * 255);
                
                int r = i == 0 ? value : currentColor.getRed();
                int g = i == 1 ? value : currentColor.getGreen();
                int b = i == 2 ? value : currentColor.getBlue();
                
                editingColor.setValue(new Color(r, g, b, currentColor.getAlpha()).getRGB());
                return true;
            }
        }
        
        // Click outside closes picker
        if (mouseX < x || mouseX > x + pickerWidth || mouseY < y || mouseY > y + pickerHeight) {
            showColorPicker = false;
            editingColor = null;
            return true;
        }
        
        return false;
    }
    
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        // Color picker slider dragging
        if (showColorPicker && editingColor != null && button == 0) {
            if (handleColorPickerDrag((float)mouseX, (float)mouseY)) {
                return true;
            }
        }
        
        if (draggedPanel != null && button == 0) {
            draggedPanel.x = (float)mouseX - dragOffsetX;
            draggedPanel.y = (float)mouseY - dragOffsetY;
            return true;
        }
        
        // Handle slider dragging
        if (draggingSlider != null && button == 0) {
            for (CategoryPanel panel : panels) {
                if (panel.handleSliderDrag(draggingSlider, (float)mouseX)) {
                    return true;
                }
            }
        }
        
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }
    
    private boolean handleColorPickerDrag(float mouseX, float mouseY) {
        float pickerWidth = 200;
        float pickerHeight = 150;
        float x = (this.width - pickerWidth) / 2;
        float y = (this.height - pickerHeight) / 2;
        
        Color currentColor = new Color(editingColor.getRGB(), true);
        float sliderY = y + 50;
        float sliderWidth = pickerWidth - 60;
        float sliderX = x + 50;
        
        // Check each slider
        for (int i = 0; i < 3; i++) {
            float currentSliderY = sliderY + (i * 25);
            if (mouseY >= currentSliderY - 8 && mouseY <= currentSliderY + 13 &&
                mouseX >= sliderX && mouseX <= sliderX + sliderWidth) {
                
                float percentage = (mouseX - sliderX) / sliderWidth;
                percentage = Math.max(0, Math.min(1, percentage));
                int value = (int)(percentage * 255);
                
                int r = i == 0 ? value : currentColor.getRed();
                int g = i == 1 ? value : currentColor.getGreen();
                int b = i == 2 ? value : currentColor.getBlue();
                
                editingColor.setValue(new Color(r, g, b, currentColor.getAlpha()).getRGB());
                return true;
            }
        }
        
        return false;
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        for (CategoryPanel panel : panels) {
            if (panel.isHovered((float)mouseX, (float)mouseY)) {
                panel.scroll((float)verticalAmount * 20f);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }
    
    @Override
    public boolean shouldPause() {
        return false;
    }
    
    // Frosted Glass Panel - Minimalist Design
    private class CategoryPanel {
        private final Category category;
        private float x, y;
        private final List<Module> modules = new ArrayList<>();
        private boolean open = true;
        private float scrollOffset = 0f;
        private float targetScrollOffset = 0f;
        
        // Animation states
        private float openAnimation = 1f;
        private final java.util.Map<Module, Float> moduleExpandAnimations = new java.util.HashMap<>();
        private final java.util.Map<Module, Float> moduleToggleAnimations = new java.util.HashMap<>();
        private final java.util.Map<Module, Float> moduleHoverAnimations = new java.util.HashMap<>();
        private final java.util.Map<Setting<?>, Float> settingToggleAnimations = new java.util.HashMap<>();
        
        public CategoryPanel(Category category, float x, float y) {
            this.category = category;
            this.x = x;
            this.y = y;
        }
        
        public void addModule(Module module) {
            modules.add(module);
            moduleExpandAnimations.put(module, 0f);
            moduleToggleAnimations.put(module, module.isEnabled() ? 1f : 0f);
            moduleHoverAnimations.put(module, 0f);
        }
        
        public void updateAnimations(float delta, boolean animationsEnabled) {
            // Smooth scroll with better easing
            float scrollDiff = targetScrollOffset - scrollOffset;
            if (Math.abs(scrollDiff) > 0.1f) {
                scrollOffset += scrollDiff * 0.25f;
            } else {
                scrollOffset = targetScrollOffset;
            }
            
            if (animationsEnabled) {
                // Panel open/close animation
                float targetOpen = open ? 1f : 0f;
                openAnimation += (targetOpen - openAnimation) * 0.15f;
                
                // Module animations
                for (Module module : modules) {
                    // Expand animation
                    float targetExpand = module.expanded ? 1f : 0f;
                    float currentExpand = moduleExpandAnimations.getOrDefault(module, 0f);
                    moduleExpandAnimations.put(module, currentExpand + (targetExpand - currentExpand) * 0.2f);
                    
                    // Toggle animation (pill slide)
                    float targetToggle = module.isEnabled() ? 1f : 0f;
                    float currentToggle = moduleToggleAnimations.getOrDefault(module, 0f);
                    moduleToggleAnimations.put(module, currentToggle + (targetToggle - currentToggle) * 0.25f);
                    
                    // Hover animation
                    float currentHover = moduleHoverAnimations.getOrDefault(module, 0f);
                    moduleHoverAnimations.put(module, currentHover * 0.85f); // Decay
                }
                
                // Setting toggle animations
                for (Module module : modules) {
                    for (Setting<?> setting : module.getSettings()) {
                        if (setting instanceof BooleanSetting) {
                            BooleanSetting bool = (BooleanSetting) setting;
                            float targetToggle = bool.getValue() ? 1f : 0f;
                            float currentToggle = settingToggleAnimations.getOrDefault(setting, 0f);
                            settingToggleAnimations.put(setting, currentToggle + (targetToggle - currentToggle) * 0.25f);
                        }
                    }
                }
            } else {
                // Instant (no animation)
                openAnimation = open ? 1f : 0f;
                for (Module module : modules) {
                    moduleExpandAnimations.put(module, module.expanded ? 1f : 0f);
                    moduleToggleAnimations.put(module, module.isEnabled() ? 1f : 0f);
                    moduleHoverAnimations.put(module, 0f);
                }
                for (Module module : modules) {
                    for (Setting<?> setting : module.getSettings()) {
                        if (setting instanceof BooleanSetting) {
                            settingToggleAnimations.put(setting, ((BooleanSetting) setting).getValue() ? 1f : 0f);
                        }
                    }
                }
            }
        }
        
        public void render(DrawContext context, int mouseX, int mouseY, net.minecraft.client.font.TextRenderer textRenderer, com.absolute.client.module.impl.client.ClickGuiModule clickGui) {
            // Get dynamic settings
            Color panelColorBase = new Color(clickGui.shaderPanelColor.getRGB(), false);
            int alpha = (int) clickGui.shaderAlpha.getValue().doubleValue();
            int shadowStrength = (int) clickGui.shaderShadowStrength.getValue().doubleValue();
            double borderWidth = clickGui.shaderBorderWidth.getValue();
            
            // Dynamic panel background color (use color picker + alpha)
            Color panelBg = new Color(panelColorBase.getRed(), panelColorBase.getGreen(), panelColorBase.getBlue(), alpha);
            Color shadowColor = new Color(0, 0, 0, shadowStrength);
            
            // Calculate content height with animation
            float contentHeight = 0;
            if (open || openAnimation > 0.01f) {
                for (Module module : modules) {
                    contentHeight += MODULE_HEIGHT;
                    
                    float expandAnim = moduleExpandAnimations.getOrDefault(module, 0f);
                    if (module.expanded || expandAnim > 0.01f) {
                        for (Setting<?> setting : module.getSettings()) {
                            if (!setting.isVisible()) continue;
                            contentHeight += SETTING_HEIGHT * expandAnim;
                        }
                    }
                }
            }
            
            // Apply open animation to content height
            contentHeight *= openAnimation;
            
            float totalHeight = TITLE_HEIGHT + Math.min(contentHeight, 450 * openAnimation);
            
            // Soft outer shadow (dynamic strength)
            RenderUtil2.drawRoundedRect(context, 
                x + 3, y + 3, 
                PANEL_WIDTH, totalHeight, 
                BORDER_RADIUS, 
                shadowColor.getRGB());
            
            // Frosted glass background (dynamic darkness & alpha)
            RenderUtil2.drawRoundedRect(context, x, y, PANEL_WIDTH, totalHeight, BORDER_RADIUS, panelBg.getRGB());
            
            // Subtle border (dynamic width)
            if (borderWidth > 0) {
                RenderUtil2.drawRoundedRectOutline(context, x, y, PANEL_WIDTH, totalHeight, BORDER_RADIUS, (int)borderWidth, BORDER_SUBTLE.getRGB());
            }
            
            // Category name ONLY (no background block) - centered, white
            String categoryName = getCategoryDisplayName();
            int nameWidth = textRenderer.getWidth(categoryName);
            context.drawTextWithShadow(textRenderer, categoryName, 
                (int)(x + (PANEL_WIDTH - nameWidth) / 2), 
                (int)(y + 10), 
                TEXT_WHITE.getRGB());
            
            if (open || openAnimation > 0.01f) {
                // Scissor for scrolling
                RenderUtil2.scissor(context, (int)x, (int)(y + TITLE_HEIGHT), (int)PANEL_WIDTH, (int)(totalHeight - TITLE_HEIGHT));
                
                float moduleY = y + TITLE_HEIGHT + scrollOffset;
                
                for (Module module : modules) {
                    if (moduleY > y + totalHeight || moduleY + MODULE_HEIGHT < y + TITLE_HEIGHT) {
                        moduleY += MODULE_HEIGHT;
                        
                        float expandAnim = moduleExpandAnimations.getOrDefault(module, 0f);
                        if (module.expanded || expandAnim > 0.01f) {
                            for (Setting<?> setting : module.getSettings()) {
                                if (!setting.isVisible()) continue;
                                moduleY += SETTING_HEIGHT * expandAnim;
                            }
                        }
                        continue;
                    }
                    
                    renderModule(context, module, x, moduleY, PANEL_WIDTH, mouseX, mouseY, textRenderer);
                    moduleY += MODULE_HEIGHT;
                    
                    // Render settings if expanded (with animation)
                    float expandAnim = moduleExpandAnimations.getOrDefault(module, 0f);
                    if (module.expanded || expandAnim > 0.01f) {
                        for (Setting<?> setting : module.getSettings()) {
                            if (!setting.isVisible()) continue;
                            
                            float settingHeight = SETTING_HEIGHT * expandAnim;
                            if (settingHeight > 0.5f) {
                                renderSetting(context, setting, x, moduleY, PANEL_WIDTH, mouseX, mouseY, textRenderer);
                            }
                            moduleY += settingHeight;
                        }
                    }
                }
                
                RenderUtil2.endScissor(context);
            }
        }
        
        private void renderModule(DrawContext context, Module module, float x, float y, float width, int mouseX, int mouseY, net.minecraft.client.font.TextRenderer textRenderer) {
            boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + MODULE_HEIGHT;
            
            // Update hover animation
            if (hovered) {
                float currentHover = moduleHoverAnimations.getOrDefault(module, 0f);
                moduleHoverAnimations.put(module, Math.min(1f, currentHover + 0.15f));
            }
            
            float hoverAnim = moduleHoverAnimations.getOrDefault(module, 0f);
            
            // Animated hover effect
            if (hoverAnim > 0.01f) {
                int hoverAlpha = (int)(15 * hoverAnim);
                RenderUtil2.drawRoundedRect(context, x + PADDING, y + 2, width - PADDING * 2, MODULE_HEIGHT - 4, 6, 
                    new Color(255, 255, 255, hoverAlpha).getRGB());
            }
            
            // Get toggle animation
            float toggleAnim = moduleToggleAnimations.getOrDefault(module, module.isEnabled() ? 1f : 0f);
            
            // Module name with animated color
            int enabledColor = ELECTRIC_PURPLE.getRGB();
            int disabledColor = TEXT_GRAY.getRGB();
            int textColor = interpolateColor(disabledColor, enabledColor, toggleAnim);
            context.drawTextWithShadow(textRenderer, module.getName(), (int)(x + PADDING + 5), (int)(y + 7), textColor);
            
            // Animated pill-style toggle
            float pillWidth = 30;
            float pillHeight = 16;
            float pillX = x + width - pillWidth - PADDING - 5;
            float pillY = y + (MODULE_HEIGHT - pillHeight) / 2;
            
            // Animated pill background color
            Color pillColor = interpolateColor(PILL_INACTIVE, PILL_ACTIVE, toggleAnim);
            RenderUtil2.drawRoundedRect(context, pillX, pillY, pillWidth, pillHeight, PILL_RADIUS, pillColor.getRGB());
            
            // Animated pill indicator circle position
            float circleSize = 10;
            float circleXOff = pillX + 3;
            float circleXOn = pillX + pillWidth - circleSize - 3;
            float circleX = circleXOff + (circleXOn - circleXOff) * toggleAnim;
            float circleY = pillY + 3;
            RenderUtil2.drawRoundedRect(context, circleX, circleY, circleSize, circleSize, 5, TEXT_WHITE.getRGB());
            
            // Expand arrow if has settings
            if (!module.getSettings().isEmpty()) {
                float expandAnim = moduleExpandAnimations.getOrDefault(module, 0f);
                String arrow = "▶";
                
                // Rotate arrow based on animation (fake rotation with different chars)
                if (expandAnim > 0.75f) arrow = "▼";
                else if (expandAnim > 0.5f) arrow = "▽";
                else if (expandAnim > 0.25f) arrow = "▷";
                
                context.drawTextWithShadow(textRenderer, arrow, (int)(pillX - 16), (int)(y + 7), TEXT_GRAY.getRGB());
            }
        }
        
        private void renderSetting(DrawContext context, Setting<?> setting, float x, float y, float width, int mouseX, int mouseY, net.minecraft.client.font.TextRenderer textRenderer) {
            if (setting instanceof BooleanSetting) {
                BooleanSetting bool = (BooleanSetting) setting;
                
                // Setting name (indented, left-aligned, smaller)
                context.drawTextWithShadow(textRenderer, setting.getName(), (int)(x + PADDING + 15), (int)(y + 5), TEXT_GRAY.getRGB());
                
                // Get toggle animation
                float toggleAnim = settingToggleAnimations.getOrDefault(setting, bool.getValue() ? 1f : 0f);
                
                // Animated small pill toggle
                float pillWidth = 26;
                float pillHeight = 14;
                float pillX = x + width - pillWidth - PADDING - 5;
                float pillY = y + (SETTING_HEIGHT - pillHeight) / 2;
                
                Color pillColor = interpolateColor(PILL_INACTIVE, PILL_ACTIVE, toggleAnim);
                RenderUtil2.drawRoundedRect(context, pillX, pillY, pillWidth, pillHeight, PILL_RADIUS, pillColor.getRGB());
                
                // Animated pill circle position
                float circleSize = 8;
                float circleXOff = pillX + 3;
                float circleXOn = pillX + pillWidth - circleSize - 3;
                float circleX = circleXOff + (circleXOn - circleXOff) * toggleAnim;
                float circleY = pillY + 3;
                RenderUtil2.drawRoundedRect(context, circleX, circleY, circleSize, circleSize, 4, TEXT_WHITE.getRGB());
                
            } else if (setting instanceof NumberSetting) {
                NumberSetting num = (NumberSetting) setting;
                
                // Setting name on the left (compact)
                String shortName = setting.getName();
                if (shortName.length() > 8) {
                    shortName = shortName.substring(0, 7) + ".";
                }
                context.drawTextWithShadow(textRenderer, shortName, (int)(x + PADDING + 15), (int)(y + 7), TEXT_GRAY.getRGB());
                
                // Slider area
                float sliderWidth = 50;
                float sliderHeight = 4;
                float sliderX = x + width - sliderWidth - PADDING - 5;
                float sliderY = y + (SETTING_HEIGHT / 2) - (sliderHeight / 2);
                
                // Check if hovering over slider
                boolean sliderHovered = mouseX >= sliderX - 5 && mouseX <= sliderX + sliderWidth + 5 &&
                                       mouseY >= y && mouseY <= y + SETTING_HEIGHT;
                
                // Background track (thicker when hovered)
                float trackHeight = sliderHovered ? sliderHeight + 1 : sliderHeight;
                float trackY = y + (SETTING_HEIGHT / 2) - (trackHeight / 2);
                RenderUtil2.drawRoundedRect(context, sliderX, trackY, sliderWidth, trackHeight, 2, 
                    sliderHovered ? new Color(45, 45, 50, 220).getRGB() : PILL_INACTIVE.getRGB());
                
                // Calculate filled percentage
                double percentage = (num.getValue() - num.getMin()) / (num.getMax() - num.getMin());
                float filledWidth = (float)(sliderWidth * percentage);
                
                // Filled track (purple, glowing when hovered)
                if (filledWidth > 0) {
                    Color fillColor = sliderHovered ? 
                        new Color(158, 63, 246, 255) : // Brighter purple
                        ELECTRIC_PURPLE;
                    RenderUtil2.drawRoundedRect(context, sliderX, trackY, filledWidth, trackHeight, 2, fillColor.getRGB());
                }
                
                // Slider knob (bigger when hovered)
                float knobSize = sliderHovered ? 11 : 9;
                float knobX = sliderX + filledWidth - knobSize / 2;
                float knobY = y + (SETTING_HEIGHT / 2) - knobSize / 2;
                
                // Knob shadow
                if (sliderHovered) {
                    RenderUtil2.drawRoundedRect(context, knobX + 1, knobY + 1, knobSize, knobSize, knobSize / 2, 
                        new Color(0, 0, 0, 80).getRGB());
                }
                
                // Knob
                RenderUtil2.drawRoundedRect(context, knobX, knobY, knobSize, knobSize, knobSize / 2, TEXT_WHITE.getRGB());
                
                // Value display (compact, positioned smartly)
                String value;
                if (num.getValue() % 1 == 0) {
                    value = String.format("%.0f", num.getValue());
                } else {
                    value = String.format("%.1f", num.getValue());
                }
                
                // Show value above slider when hovering
                if (sliderHovered) {
                    int valueWidth = textRenderer.getWidth(value);
                    float valueX = sliderX + filledWidth - valueWidth / 2f;
                    float valueY = y - 2;
                    
                    // Value background
                    RenderUtil2.drawRoundedRect(context, valueX - 3, valueY - 2, valueWidth + 6, 10, 3, 
                        new Color(25, 25, 30, 240).getRGB());
                    context.drawTextWithShadow(textRenderer, value, (int)valueX, (int)valueY, ELECTRIC_PURPLE.getRGB());
                } else {
                    // Show value next to name when not hovering
                    context.drawTextWithShadow(textRenderer, value, (int)(x + PADDING + 55), (int)(y + 7), 
                        new Color(138, 43, 226, 180).getRGB());
                }
                
            } else if (setting instanceof ModeSetting) {
                ModeSetting mode = (ModeSetting) setting;
                
                // Setting name
                context.drawTextWithShadow(textRenderer, setting.getName(), (int)(x + PADDING + 15), (int)(y + 5), TEXT_GRAY.getRGB());
                
                // Current mode as pill button (smaller)
                String currentMode = mode.getValue();
                int modeWidth = textRenderer.getWidth(currentMode) + 12;
                float modeX = x + width - modeWidth - PADDING - 5;
                float modeY = y + 2;
                
                RenderUtil2.drawRoundedRect(context, modeX, modeY, modeWidth, 16, PILL_RADIUS, PILL_ACTIVE.getRGB());
                context.drawTextWithShadow(textRenderer, currentMode, (int)(modeX + 6), (int)(modeY + 4), TEXT_WHITE.getRGB());
                
            } else if (setting instanceof StringSetting) {
                StringSetting str = (StringSetting) setting;
                boolean isEditing = (editingStringSetting == str);
                String displayValue = isEditing ? stringEditBuffer + "_" : str.getValue();
                
                // Setting name
                context.drawTextWithShadow(textRenderer, setting.getName(), (int)(x + PADDING + 15), (int)(y + 5), TEXT_GRAY.getRGB());
                
                // Value
                int valueWidth = textRenderer.getWidth(displayValue);
                int valueColor = isEditing ? ELECTRIC_PURPLE.getRGB() : TEXT_WHITE.getRGB();
                context.drawTextWithShadow(textRenderer, "§7" + displayValue, (int)(x + width - valueWidth - PADDING - 5), (int)(y + 5), valueColor);
                
            } else if (setting instanceof ColorSetting) {
                ColorSetting color = (ColorSetting) setting;
                
                // Setting name
                context.drawTextWithShadow(textRenderer, setting.getName(), (int)(x + PADDING + 15), (int)(y + 5), TEXT_GRAY.getRGB());
                
                // Color preview pill (smaller)
                float colorWidth = 22;
                float colorHeight = 14;
                float colorX = x + width - colorWidth - PADDING - 5;
                float colorY = y + (SETTING_HEIGHT - colorHeight) / 2;
                
                RenderUtil2.drawRoundedRect(context, colorX, colorY, colorWidth, colorHeight, PILL_RADIUS, color.getRGB());
            }
        }
        
        public boolean handleClick(float mouseX, float mouseY, int button) {
            if (isTitleHovered(mouseX, mouseY)) {
                if (button == 1) {
                    open = !open;
                }
                return true;
            }
            
            if (!open) return false;
            
            float moduleY = y + TITLE_HEIGHT + scrollOffset;
            
            for (Module module : modules) {
                // Module click
                if (mouseY >= moduleY && mouseY <= moduleY + MODULE_HEIGHT && 
                    mouseX >= x && mouseX <= x + PANEL_WIDTH) {
                    if (button == 0) {
                        module.toggle();
                    } else if (button == 1 && !module.getSettings().isEmpty()) {
                        // Only toggle expand if module has settings
                        module.expanded = !module.expanded;
                    }
                    return true;
                }
                
                moduleY += MODULE_HEIGHT;
                
                // Settings click - only if expanded
                float expandAnim = moduleExpandAnimations.getOrDefault(module, 0f);
                if (module.expanded || expandAnim > 0.01f) {
                    for (Setting<?> setting : module.getSettings()) {
                        if (!setting.isVisible()) continue;
                        
                        float settingHeight = SETTING_HEIGHT * Math.max(expandAnim, module.expanded ? 1f : 0f);
                        
                        if (mouseY >= moduleY && mouseY <= moduleY + settingHeight && 
                            mouseX >= x && mouseX <= x + PANEL_WIDTH) {
                            
                            if (button == 0) {
                                if (setting instanceof BooleanSetting) {
                                    ((BooleanSetting) setting).toggle();
                                } else if (setting instanceof ModeSetting) {
                                    ((ModeSetting) setting).cycle();
                                } else if (setting instanceof StringSetting) {
                                    StringSetting strSet = (StringSetting) setting;
                                    if (editingStringSetting == strSet) {
                                        strSet.setValue(stringEditBuffer);
                                        editingStringSetting = null;
                                        stringEditBuffer = "";
                                    } else {
                                        editingStringSetting = strSet;
                                        stringEditBuffer = strSet.getValue();
                                    }
                                } else if (setting instanceof NumberSetting) {
                                    // Start dragging slider
                                    draggingSlider = (NumberSetting) setting;
                                } else if (setting instanceof ColorSetting) {
                                    // Open color picker
                                    editingColor = (ColorSetting) setting;
                                    showColorPicker = true;
                                }
                            }
                            return true;
                        }
                        
                        moduleY += settingHeight;
                    }
                } else {
                    // Skip settings if not expanded
                    moduleY += 0;
                }
            }
            
            return false;
        }
        
        public boolean isHovered(float mouseX, float mouseY) {
            float contentHeight = open ? 450 : 0;
            float totalHeight = TITLE_HEIGHT + contentHeight;
            return mouseX >= x && mouseX <= x + PANEL_WIDTH && mouseY >= y && mouseY <= y + totalHeight;
        }
        
        public boolean handleSliderDrag(NumberSetting setting, float mouseX) {
            if (!open) return false;
            
            float moduleY = y + TITLE_HEIGHT + scrollOffset;
            
            for (Module module : modules) {
                moduleY += MODULE_HEIGHT;
                
                float expandAnim = moduleExpandAnimations.getOrDefault(module, 0f);
                if (module.expanded || expandAnim > 0.01f) {
                    for (Setting<?> s : module.getSettings()) {
                        if (!s.isVisible()) continue;
                        
                        if (s == setting && s instanceof NumberSetting) {
                            NumberSetting num = (NumberSetting) s;
                            
                            // Calculate slider bounds (match render method)
                            float sliderWidth = 50;
                            float sliderX = x + PANEL_WIDTH - sliderWidth - PADDING - 5;
                            
                            // Calculate new value based on mouse position
                            float relativeX = mouseX - sliderX;
                            float percentage = Math.max(0, Math.min(1, relativeX / sliderWidth));
                            
                            double newValue = num.getMin() + (percentage * (num.getMax() - num.getMin()));
                            
                            // Round to increment
                            double increment = num.getIncrement();
                            newValue = Math.round(newValue / increment) * increment;
                            
                            num.setValue(newValue);
                            return true;
                        }
                        
                        float settingHeight = SETTING_HEIGHT * Math.max(expandAnim, module.expanded ? 1f : 0f);
                        moduleY += settingHeight;
                    }
                }
            }
            
            return false;
        }
        
        public boolean isTitleHovered(float mouseX, float mouseY) {
            return mouseX >= x && mouseX <= x + PANEL_WIDTH && mouseY >= y && mouseY <= y + TITLE_HEIGHT;
        }
        
        public void scroll(float amount) {
            // Calculate max scroll based on content
            float maxContentHeight = 0;
            for (Module module : modules) {
                maxContentHeight += MODULE_HEIGHT;
                if (module.expanded) {
                    for (Setting<?> setting : module.getSettings()) {
                        if (!setting.isVisible()) continue;
                        maxContentHeight += SETTING_HEIGHT;
                    }
                }
            }
            
            float maxScroll = Math.max(0, maxContentHeight - 420); // 420 = visible area
            
            targetScrollOffset += amount;
            targetScrollOffset = Math.max(-maxScroll, Math.min(0, targetScrollOffset));
        }
        
        private String getCategoryDisplayName() {
            return switch (category) {
                case COMBAT -> "Combat";
                case MOVEMENT -> "Movement";
                case MISC -> "Miscellaneous";
                case CLIENT -> "Player";
                case RENDER -> "Visuals";
                default -> category.name();
            };
        }
        
        // Color interpolation helper
        private Color interpolateColor(Color from, Color to, float progress) {
            int r = (int)(from.getRed() + (to.getRed() - from.getRed()) * progress);
            int g = (int)(from.getGreen() + (to.getGreen() - from.getGreen()) * progress);
            int b = (int)(from.getBlue() + (to.getBlue() - from.getBlue()) * progress);
            int a = (int)(from.getAlpha() + (to.getAlpha() - from.getAlpha()) * progress);
            return new Color(r, g, b, a);
        }
        
        private int interpolateColor(int from, int to, float progress) {
            Color fromColor = new Color(from, true);
            Color toColor = new Color(to, true);
            return interpolateColor(fromColor, toColor, progress).getRGB();
        }
    }
}
