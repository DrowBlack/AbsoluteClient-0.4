package com.absolute.client.ui.modernclickgui;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.util.RenderUtil2;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Modern ClickGUI with two-column layout
 * Left: Navigation sidebar with categories
 * Right: Module cards with search functionality
 * Theme: Dark mode with amber/orange accent
 */
public class ModernClickGUI extends Screen {
    
    // Colors - Modern Dark Theme with Vibrant Accent Colors
    private static final int PANEL_BG = 0xFF1E1E1E;          // Darker panel background
    private static final int TEXT_WHITE = 0xFFFFFFFF;        // Pure white text
    private static final int TEXT_GREY = 0xFFCCCCCC;         // Lighter grey text
    private static final int HOVER_BG = 0xFF2D2D2D;          // Subtle hover background
    private static final int CARD_BG = 0xFF252525;           // Card background
    private static final int SEARCH_BG = 0xFF353535;         // Lighter search bar background (was too dark)
    private static final int SEPARATOR = 0xFF404040;         // Visible separator
    private static final int ACCENT_AMBER = 0xFFFFAA00;      // Default accent (will be overridden by themeColor)
    
    // Layout dimensions
    private static final int SIDEBAR_WIDTH = 220;
    private static final int PADDING = 16;
    private static final int BORDER_RADIUS = 10;
    private static final int CARD_HEIGHT = 60;
    private static final int CARD_SPACING = 8;
    
    // State
    private Category selectedCategory = Category.COMBAT;
    private String searchQuery = "";
    private float scrollOffset = 0;
    private float targetScrollOffset = 0;
    private int hoveredCategoryIndex = -1;
    private int hoveredModuleIndex = -1;
    private float[] categoryHoverAnim = new float[7];  // Hover animation for categories (6 module categories + 1 config)
    private float searchBarAnim = 0;  // Search bar focus animation
    
    // Config panel state
    private boolean showConfigPanel = false;
    private String configNameInput = "";
    private boolean configInputFocused = false;
    private int hoveredConfigIndex = -1;
    private List<String> configList = new ArrayList<>();
    
    // Search bar
    private boolean searchFocused = false;
    
    // Settings (no panel, just stored values)
    private boolean showPlayerHead = true;
    
    // Module settings
    private Module expandedModule = null;  // Module with settings shown
    private com.absolute.client.settings.Setting<?> draggingSetting = null;  // Currently dragging setting
    private com.absolute.client.settings.StringSetting editingStringSetting = null;  // Currently editing string
    private String stringEditBuffer = "";  // Buffer for string editing
    
    // GUI Scale
    private static final float GUI_SCALE = 0.85f;  // 85% of original size
    
    // Get theme color from ClickGuiModule
    private int getThemeColor() {
        com.absolute.client.module.impl.client.ClickGuiModule clickGui = 
            com.absolute.client.module.impl.client.ClickGuiModule.getInstance();
        return clickGui != null ? clickGui.getThemeColor() : ACCENT_AMBER;
    }
    
    public ModernClickGUI() {
        super(Text.literal("Absolute Client - Modern GUI"));
    }
    
    @Override
    protected void init() {
        super.init();
        // Load config list
        refreshConfigList();
    }
    
    private void refreshConfigList() {
        configList = com.absolute.client.config.ConfigManager.INSTANCE.listConfigs();
    }
    
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Always transparent - no background
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Disable depth test for proper rendering
        RenderSystem.disableDepthTest();
        
        // Brighten shader color for better visibility
        RenderSystem.setShaderColor(1.5f, 1.5f, 1.5f, 1.0f);
        
        // No background - always transparent
        
        // Apply GUI scale
        context.getMatrices().push();
        context.getMatrices().scale(GUI_SCALE, GUI_SCALE, 1.0f);
        
        // Adjust mouse coordinates for scale
        int scaledMouseX = (int)(mouseX / GUI_SCALE);
        int scaledMouseY = (int)(mouseY / GUI_SCALE);
        
        // Push matrix for z-ordering
        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 100.0f);
        
        // Smooth scroll animation
        scrollOffset += (targetScrollOffset - scrollOffset) * 0.3f;
        
        // Update category hover animations
        for (int i = 0; i < categoryHoverAnim.length; i++) {
            float target = (i == hoveredCategoryIndex) ? 1.0f : 0.0f;
            categoryHoverAnim[i] += (target - categoryHoverAnim[i]) * 0.2f;
        }
        
        // Update search bar animation
        float searchTarget = searchFocused ? 1.0f : 0.0f;
        searchBarAnim += (searchTarget - searchBarAnim) * 0.2f;
        
        // Render sidebar
        renderSidebar(context, scaledMouseX, scaledMouseY);
        
        // Render content panel
        renderContentPanel(context, scaledMouseX, scaledMouseY);
        
        // Pop matrix
        context.getMatrices().pop();
        
        // Pop scale matrix
        context.getMatrices().pop();
        
        // Reset shader color to normal after rendering
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.enableDepthTest();
        
        // Call super to render tooltips and other screen elements
        super.render(context, mouseX, mouseY, delta);
    }

    
    private void renderSidebar(DrawContext context, int mouseX, int mouseY) {
        // Enable blending for transparency
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        
        int sidebarX = PADDING;
        int sidebarY = PADDING;
        int sidebarHeight = this.height - (PADDING * 2);
        
        // Sidebar background panel
        RenderUtil2.drawRoundedRect(context, sidebarX, sidebarY, SIDEBAR_WIDTH, sidebarHeight, BORDER_RADIUS, PANEL_BG);
        
        int currentY = sidebarY + PADDING;
        
        // User profile section
        currentY = renderUserProfile(context, sidebarX, currentY);
        
        // Separator
        currentY += 8;
        context.fill(sidebarX + PADDING, currentY, sidebarX + SIDEBAR_WIDTH - PADDING, currentY + 1, SEPARATOR);
        currentY += 12;
        
        // Categories
        currentY = renderCategories(context, sidebarX, currentY, mouseX, mouseY);
        
        // Separator
        currentY += 8;
        context.fill(sidebarX + PADDING, currentY, sidebarX + SIDEBAR_WIDTH - PADDING, currentY + 1, SEPARATOR);
        currentY += 12;
        
        // Settings and Config
        currentY = renderBottomOptions(context, sidebarX, currentY, mouseX, mouseY);
        
        // Footer
        renderFooter(context, sidebarX, sidebarY, sidebarHeight);
        
        RenderSystem.disableBlend();
    }
    
    private int renderBottomOptions(DrawContext context, int sidebarX, int startY, int mouseX, int mouseY) {
        // No bottom options - just return the Y position
        return startY;
    }
    
    private void renderFooter(DrawContext context, int sidebarX, int sidebarY, int sidebarHeight) {
        String footerText = "Absolute Client v1.0";
        int footerY = sidebarY + sidebarHeight - 20;
        int textWidth = this.textRenderer.getWidth(footerText);
        int footerX = sidebarX + (SIDEBAR_WIDTH - textWidth) / 2;
        
        context.drawTextWithShadow(this.textRenderer, footerText, footerX, footerY, 0xFF666666);
    }
    
    private int renderUserProfile(DrawContext context, int x, int y) {
        int avatarSize = 32;
        int avatarX = x + PADDING;
        int avatarY = y;
        
        MinecraftClient mc = MinecraftClient.getInstance();
        
        // Render player head using PlayerSkinDrawer
        if (showPlayerHead && mc.player != null) {
            try {
                // Background for player head
                RenderUtil2.drawRoundedRect(context, avatarX, avatarY, avatarSize, avatarSize, 6, 0xFF1A1A1A);
                
                // Enable blending for transparency
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
                
                int headSize = avatarSize - 8;
                int headX = avatarX + 4;
                int headY = avatarY + 4;
                
                // Use PlayerSkinDrawer to draw the head
                net.minecraft.client.gui.PlayerSkinDrawer.draw(context, mc.player.getSkinTextures(), headX, headY, headSize);
                
                RenderSystem.disableBlend();
                
                // Border with theme color
                RenderUtil2.drawRoundedRectOutline(context, avatarX, avatarY, avatarSize, avatarSize, 6, 2, getThemeColor());
                
            } catch (Exception e) {
                // Fallback to colored circle if rendering fails
                RenderUtil2.drawRoundedRect(context, avatarX, avatarY, avatarSize, avatarSize, 6, getThemeColor());
            }
        } else {
            // Show grey circle if disabled
            RenderUtil2.drawRoundedRect(context, avatarX, avatarY, avatarSize, avatarSize, 6, 0xFF444444);
        }
        
        // Username
        String username = MinecraftClient.getInstance().getSession().getUsername();
        context.drawTextWithShadow(this.textRenderer, username, avatarX + avatarSize + 8, avatarY + 10, TEXT_WHITE);
        
        return y + avatarSize + 12;
    }
    
    private int renderCategories(DrawContext context, int sidebarX, int startY, int mouseX, int mouseY) {
        int currentY = startY;
        
        // Doğru sıralama: Combat, Movement, Misc (Utils), Client, Render
        Category[] categories = {Category.COMBAT, Category.MOVEMENT, Category.MISC, Category.CLIENT, Category.RENDER};
        String[] categoryNames = {"Combat", "Movement", "Utils", "Client", "Render", "Config"};
        String[] categoryIcons = {"⚔", "➤", "⚙", "◆", "◉", "💾"};
        
        hoveredCategoryIndex = -1;
        
        for (int i = 0; i < categoryNames.length; i++) {
            String name = categoryNames[i];
            String icon = categoryIcons[i];
            
            int itemX = sidebarX + 8;
            int itemY = currentY;
            int itemWidth = SIDEBAR_WIDTH - 16;
            int itemHeight = 36;
            
            boolean isSelected = (i == 5) ? showConfigPanel : (i < 5 && categories[i] == selectedCategory && !showConfigPanel);
            boolean isHovered = mouseX >= itemX && mouseX <= itemX + itemWidth && 
                               mouseY >= itemY && mouseY <= itemY + itemHeight;
            
            if (isHovered) hoveredCategoryIndex = i;
            
            // Animated hover effect
            float hoverAmount = categoryHoverAnim[i];
            
            // Background with glow effect
            if (isSelected) {
                // Glow effect for selected category
                if (hoverAmount > 0.1f) {
                    int themeColor = getThemeColor();
                    RenderUtil2.drawRoundedRect(context, itemX - 2, itemY - 2, itemWidth + 4, itemHeight + 4, 10, 
                        (int)(themeColor & 0x00FFFFFF | ((int)(50 * hoverAmount) << 24)));
                }
                RenderUtil2.drawRoundedRect(context, itemX, itemY, itemWidth, itemHeight, 8, getThemeColor());
            } else if (hoverAmount > 0.01f) {
                // Animated hover background
                int hoverAlpha = (int)(255 * hoverAmount * 0.3f);
                int hoverColor = (HOVER_BG & 0x00FFFFFF) | (hoverAlpha << 24);
                RenderUtil2.drawRoundedRect(context, itemX, itemY, itemWidth, itemHeight, 8, hoverColor);
            }
            
            // Icon with slight offset on hover
            int iconOffset = (int)(hoverAmount * 2);
            int textColor = isSelected ? 0xFF000000 : TEXT_WHITE;
            context.drawTextWithShadow(this.textRenderer, icon, itemX + 12 + iconOffset, itemY + 12, textColor);
            
            // Category name
            context.drawTextWithShadow(this.textRenderer, name, itemX + 32, itemY + 12, textColor);
            
            // Module count indicator (only for module categories)
            if (i < 5) {
                Category cat = categories[i];
                int moduleCount = (int) ModuleManager.INSTANCE.getModules().stream()
                    .filter(m -> m.getCategory() == cat)
                    .count();
                String countText = String.valueOf(moduleCount);
                int countWidth = this.textRenderer.getWidth(countText);
                int countX = itemX + itemWidth - countWidth - 8;
                int countColor = isSelected ? 0xFF000000 : 0xFF666666;
                context.drawTextWithShadow(this.textRenderer, countText, countX, itemY + 12, countColor);
            } else {
                // Config count
                String countText = String.valueOf(configList.size());
                int countWidth = this.textRenderer.getWidth(countText);
                int countX = itemX + itemWidth - countWidth - 8;
                int countColor = isSelected ? 0xFF000000 : 0xFF666666;
                context.drawTextWithShadow(this.textRenderer, countText, countX, itemY + 12, countColor);
            }
            
            currentY += itemHeight + 4;
        }
        
        return currentY;
    }
    
    private void renderContentPanel(DrawContext context, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        
        int contentX = SIDEBAR_WIDTH + (PADDING * 2);
        int contentY = PADDING;
        int contentWidth = this.width - contentX - PADDING;
        int contentHeight = this.height - (PADDING * 2);
        
        // Content panel background
        RenderUtil2.drawRoundedRect(context, contentX, contentY, contentWidth, contentHeight, BORDER_RADIUS, PANEL_BG);
        
        if (showConfigPanel) {
            // Render config panel
            renderConfigPanel(context, contentX, contentY, contentWidth, contentHeight, mouseX, mouseY);
        } else {
            // Search bar
            int searchY = renderSearchBar(context, contentX, contentY, contentWidth, mouseX, mouseY);
            
            // Module cards
            renderModuleCards(context, contentX, searchY, contentWidth, contentHeight - (searchY - contentY), mouseX, mouseY);
            
            // Custom scrollbar
            renderScrollbar(context, contentX, contentY, contentWidth, contentHeight);
        }
        
        RenderSystem.disableBlend();
    }
    
    private int renderSearchBar(DrawContext context, int x, int y, int width, int mouseX, int mouseY) {
        int searchHeight = 40;
        int searchX = x + PADDING;
        int searchY = y + PADDING;
        int searchWidth = width - (PADDING * 2);
        
        // Animated border for focused search bar
        if (searchBarAnim > 0.01f) {
            int glowAlpha = (int)(100 * searchBarAnim);
            int themeColor = getThemeColor();
            int glowColor = (themeColor & 0x00FFFFFF) | (glowAlpha << 24);
            RenderUtil2.drawRoundedRect(context, searchX - 1, searchY - 1, searchWidth + 2, searchHeight + 2, 9, glowColor);
        }
        
        // Search bar background
        RenderUtil2.drawRoundedRect(context, searchX, searchY, searchWidth, searchHeight, 8, SEARCH_BG);
        
        // Search icon
        context.drawTextWithShadow(this.textRenderer, "🔍", searchX + 12, searchY + 13, TEXT_GREY);
        
        // Search text
        String displayText = searchQuery.isEmpty() ? "Search modules..." : searchQuery;
        int textColor = searchQuery.isEmpty() ? TEXT_GREY : TEXT_WHITE;
        context.drawTextWithShadow(this.textRenderer, displayText, searchX + 32, searchY + 13, textColor);
        
        // Cursor
        if (searchFocused && System.currentTimeMillis() % 1000 < 500) {
            int cursorX = searchX + 32 + this.textRenderer.getWidth(searchQuery);
            context.fill(cursorX, searchY + 10, cursorX + 1, searchY + searchHeight - 10, TEXT_WHITE);
        }
        
        // Result count
        if (!searchQuery.isEmpty()) {
            int resultCount = getFilteredModules().size();
            String resultText = resultCount + " result" + (resultCount != 1 ? "s" : "");
            int resultWidth = this.textRenderer.getWidth(resultText);
            context.drawTextWithShadow(this.textRenderer, resultText, searchX + searchWidth - resultWidth - 12, searchY + 13, TEXT_GREY);
        }
        
        return searchY + searchHeight + PADDING;
    }
    
    private void renderModuleCards(DrawContext context, int x, int startY, int width, int height, int mouseX, int mouseY) {
        // Get filtered modules
        List<Module> modules = getFilteredModules();
        
        // Enable scissor for scrolling
        RenderUtil2.scissor(context, x + PADDING, startY, width - PADDING - 12, height - PADDING);
        
        int currentY = startY + (int)scrollOffset;
        hoveredModuleIndex = -1;
        
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            
            int cardX = x + PADDING;
            int cardY = currentY;
            int cardWidth = width - (PADDING * 2) - 12; // Space for scrollbar
            
            // Calculate card height (base + settings if expanded)
            int cardHeight = CARD_HEIGHT;
            if (module == expandedModule && !module.getSettings().isEmpty()) {
                // Calculate settings height
                for (com.absolute.client.settings.Setting<?> setting : module.getSettings()) {
                    if (!setting.isVisible()) continue;
                    
                    if (setting instanceof com.absolute.client.settings.NumberSetting) {
                        cardHeight += 24;
                    } else if (setting instanceof com.absolute.client.settings.ColorSetting) {
                        com.absolute.client.settings.ColorSetting colorSet = (com.absolute.client.settings.ColorSetting) setting;
                        cardHeight += colorSet.isOpen() ? 70 : 20;
                    } else if (setting instanceof com.absolute.client.settings.ModeSetting) {
                        com.absolute.client.settings.ModeSetting modeSet = (com.absolute.client.settings.ModeSetting) setting;
                        cardHeight += modeSet.isOpen() ? 20 + (modeSet.getModes().size() * 18) : 20;
                    } else if (setting instanceof com.absolute.client.settings.StringSetting) {
                        cardHeight += 20;
                    } else {
                        cardHeight += 20; // BooleanSetting and others
                    }
                }
            }
            
            // Check if card is visible
            if (cardY + cardHeight < startY || cardY > startY + height) {
                currentY += cardHeight + CARD_SPACING;
                continue;
            }
            
            // Check if mouse is over this card (including settings area)
            boolean isHovered = mouseX >= cardX && mouseX <= cardX + cardWidth && 
                               mouseY >= cardY && mouseY <= cardY + cardHeight;
            
            if (isHovered) hoveredModuleIndex = i;
            
            // Card background
            int cardBg = (mouseX >= cardX && mouseX <= cardX + cardWidth && 
                         mouseY >= cardY && mouseY <= cardY + CARD_HEIGHT) ? HOVER_BG : CARD_BG;
            RenderUtil2.drawRoundedRect(context, cardX, cardY, cardWidth, cardHeight, 8, cardBg);
            
            // Module name
            context.drawTextWithShadow(this.textRenderer, module.getName(), cardX + 12, cardY + 12, TEXT_WHITE);
            
            // Module description
            context.drawTextWithShadow(this.textRenderer, module.getDescription(), cardX + 12, cardY + 28, TEXT_GREY);
            
            // Right-click indicator (small arrow)
            if (!module.getSettings().isEmpty()) {
                String arrow = module == expandedModule ? "▼" : "▶";
                context.drawTextWithShadow(this.textRenderer, arrow, cardX + cardWidth - 80, cardY + 12, TEXT_GREY);
            }
            
            // Keybind button
            String keybind = "None";
            if (module.getKey() != GLFW.GLFW_KEY_UNKNOWN) {
                String keyName = GLFW.glfwGetKeyName(module.getKey(), 0);
                if (keyName != null && !keyName.isEmpty()) {
                    keybind = keyName.toUpperCase();
                } else {
                    // Fallback for special keys
                    keybind = getKeyName(module.getKey());
                }
            }
            
            int keybindWidth = Math.max(40, this.textRenderer.getWidth(keybind) + 16);
            int keybindX = cardX + cardWidth - keybindWidth - 50;
            int keybindY = cardY + 18;
            
            RenderUtil2.drawRoundedRect(context, keybindX, keybindY, keybindWidth, 24, 6, SEARCH_BG);
            context.drawTextWithShadow(this.textRenderer, keybind, keybindX + 8, keybindY + 8, TEXT_GREY);
            
            // Toggle checkbox
            int toggleSize = 24;
            int toggleX = cardX + cardWidth - toggleSize - 12;
            int toggleY = cardY + 18;
            
            if (module.isEnabled()) {
                RenderUtil2.drawRoundedRect(context, toggleX, toggleY, toggleSize, toggleSize, 6, getThemeColor());
                // Checkmark
                context.drawTextWithShadow(this.textRenderer, "✓", toggleX + 7, toggleY + 6, 0xFF000000);
            } else {
                RenderUtil2.drawRoundedRect(context, toggleX, toggleY, toggleSize, toggleSize, 6, SEARCH_BG);
            }
            
            // Render settings if expanded
            if (module == expandedModule && !module.getSettings().isEmpty()) {
                int settingY = cardY + CARD_HEIGHT;
                
                for (com.absolute.client.settings.Setting<?> setting : module.getSettings()) {
                    if (!setting.isVisible()) continue;
                    
                    settingY = renderSetting(context, setting, cardX, settingY, cardWidth, mouseX, mouseY);
                }
            }
            
            currentY += cardHeight + CARD_SPACING;
        }
        
        RenderUtil2.endScissor(context);
    }
    
    private void renderScrollbar(DrawContext context, int x, int y, int width, int height) {
        List<Module> modules = getFilteredModules();
        int totalContentHeight = modules.size() * (CARD_HEIGHT + CARD_SPACING);
        int visibleHeight = height - 80; // Subtract search bar height
        
        if (totalContentHeight <= visibleHeight) return;
        
        int scrollbarWidth = 6;
        int scrollbarX = x + width - scrollbarWidth - 6;
        int scrollbarY = y + 60;
        int scrollbarHeight = height - 80;
        
        // Scrollbar track
        RenderUtil2.drawRoundedRect(context, scrollbarX, scrollbarY, scrollbarWidth, scrollbarHeight, 3, 0xFF1A1A1A);
        
        // Scrollbar thumb
        float scrollPercentage = Math.abs(scrollOffset) / (totalContentHeight - visibleHeight);
        int thumbHeight = Math.max(30, (int)(scrollbarHeight * ((float)visibleHeight / totalContentHeight)));
        int thumbY = scrollbarY + (int)((scrollbarHeight - thumbHeight) * scrollPercentage);
        
        // Gradient scrollbar with theme color
        RenderUtil2.drawRoundedRect(context, scrollbarX, thumbY, scrollbarWidth, thumbHeight, 3, getThemeColor());
    }
    
    private List<Module> getFilteredModules() {
        List<Module> allModules = ModuleManager.INSTANCE.getModules();
        
        return allModules.stream()
            .filter(m -> m.getCategory() == selectedCategory)
            .filter(m -> searchQuery.isEmpty() || 
                        m.getName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                        m.getDescription().toLowerCase().contains(searchQuery.toLowerCase()))
            .collect(Collectors.toList());
    }
    
    private void renderConfigPanel(DrawContext context, int x, int y, int width, int height, int mouseX, int mouseY) {
        int startY = y + PADDING;
        
        // Title
        context.drawTextWithShadow(this.textRenderer, "Config Manager", x + PADDING, startY, TEXT_WHITE);
        startY += 24;
        
        // Save new config section
        RenderUtil2.drawRoundedRect(context, x + PADDING, startY, width - (PADDING * 2), 80, 8, CARD_BG);
        
        context.drawTextWithShadow(this.textRenderer, "Save New Config", x + PADDING + 12, startY + 8, TEXT_GREY);
        
        // Input field
        int inputY = startY + 24;
        int inputWidth = width - (PADDING * 2) - 24;
        
        // Input background with focus animation
        if (configInputFocused) {
            int glowAlpha = 100;
            int glowColor = (getThemeColor() & 0x00FFFFFF) | (glowAlpha << 24);
            RenderUtil2.drawRoundedRect(context, x + PADDING + 11, inputY - 1, inputWidth + 2, 26, 7, glowColor);
        }
        RenderUtil2.drawRoundedRect(context, x + PADDING + 12, inputY, inputWidth, 24, 6, SEARCH_BG);
        
        String displayText = configNameInput.isEmpty() ? "Enter config name..." : configNameInput;
        int textColor = configNameInput.isEmpty() ? TEXT_GREY : TEXT_WHITE;
        context.drawTextWithShadow(this.textRenderer, displayText, x + PADDING + 20, inputY + 8, textColor);
        
        // Cursor
        if (configInputFocused && System.currentTimeMillis() % 1000 < 500) {
            int cursorX = x + PADDING + 20 + this.textRenderer.getWidth(configNameInput);
            context.fill(cursorX, inputY + 6, cursorX + 1, inputY + 18, TEXT_WHITE);
        }
        
        // Save button
        int buttonY = inputY + 32;
        int buttonWidth = 80;
        boolean saveHovered = mouseX >= x + PADDING + 12 && mouseX <= x + PADDING + 12 + buttonWidth &&
                             mouseY >= buttonY && mouseY <= buttonY + 24;
        
        int buttonColor = saveHovered ? getThemeColor() : HOVER_BG;
        RenderUtil2.drawRoundedRect(context, x + PADDING + 12, buttonY, buttonWidth, 24, 6, buttonColor);
        
        String buttonText = "Save";
        int buttonTextX = x + PADDING + 12 + (buttonWidth - this.textRenderer.getWidth(buttonText)) / 2;
        context.drawTextWithShadow(this.textRenderer, buttonText, buttonTextX, buttonY + 8, saveHovered ? 0xFF000000 : TEXT_WHITE);
        
        startY += 92;
        
        // Config list
        context.drawTextWithShadow(this.textRenderer, "Saved Configs (" + configList.size() + ")", x + PADDING, startY, TEXT_GREY);
        startY += 20;
        
        hoveredConfigIndex = -1;
        
        for (int i = 0; i < configList.size(); i++) {
            String configName = configList.get(i);
            
            int cardY = startY + (i * 48);
            int cardHeight = 44;
            
            boolean isHovered = mouseX >= x + PADDING && mouseX <= x + width - PADDING &&
                               mouseY >= cardY && mouseY <= cardY + cardHeight;
            
            if (isHovered) hoveredConfigIndex = i;
            
            // Card background
            int cardBg = isHovered ? HOVER_BG : CARD_BG;
            RenderUtil2.drawRoundedRect(context, x + PADDING, cardY, width - (PADDING * 2), cardHeight, 8, cardBg);
            
            // Config name
            context.drawTextWithShadow(this.textRenderer, configName, x + PADDING + 12, cardY + 8, TEXT_WHITE);
            
            // Buttons
            int btnY = cardY + 8;
            int btnWidth = 60;
            int btnHeight = 24;
            int btnSpacing = 8;
            
            // Load button
            int loadBtnX = x + width - PADDING - (btnWidth * 3) - (btnSpacing * 2) - 12;
            boolean loadHovered = mouseX >= loadBtnX && mouseX <= loadBtnX + btnWidth &&
                                 mouseY >= btnY && mouseY <= btnY + btnHeight;
            
            RenderUtil2.drawRoundedRect(context, loadBtnX, btnY, btnWidth, btnHeight, 4, loadHovered ? 0xFF4CAF50 : SEARCH_BG);
            String loadText = "Load";
            int loadTextX = loadBtnX + (btnWidth - this.textRenderer.getWidth(loadText)) / 2;
            context.drawTextWithShadow(this.textRenderer, loadText, loadTextX, btnY + 8, loadHovered ? TEXT_WHITE : TEXT_GREY);
            
            // Refresh button
            int refreshBtnX = loadBtnX + btnWidth + btnSpacing;
            boolean refreshHovered = mouseX >= refreshBtnX && mouseX <= refreshBtnX + btnWidth &&
                                    mouseY >= btnY && mouseY <= btnY + btnHeight;
            
            RenderUtil2.drawRoundedRect(context, refreshBtnX, btnY, btnWidth, btnHeight, 4, refreshHovered ? 0xFF2196F3 : SEARCH_BG);
            String refreshText = "Save";
            int refreshTextX = refreshBtnX + (btnWidth - this.textRenderer.getWidth(refreshText)) / 2;
            context.drawTextWithShadow(this.textRenderer, refreshText, refreshTextX, btnY + 8, refreshHovered ? TEXT_WHITE : TEXT_GREY);
            
            // Delete button
            int deleteBtnX = refreshBtnX + btnWidth + btnSpacing;
            boolean deleteHovered = mouseX >= deleteBtnX && mouseX <= deleteBtnX + btnWidth &&
                                   mouseY >= btnY && mouseY <= btnY + btnHeight;
            
            RenderUtil2.drawRoundedRect(context, deleteBtnX, btnY, btnWidth, btnHeight, 4, deleteHovered ? 0xFFF44336 : SEARCH_BG);
            String deleteText = "Delete";
            int deleteTextX = deleteBtnX + (btnWidth - this.textRenderer.getWidth(deleteText)) / 2;
            context.drawTextWithShadow(this.textRenderer, deleteText, deleteTextX, btnY + 8, deleteHovered ? TEXT_WHITE : TEXT_GREY);
        }
    }
    
    private int renderSetting(DrawContext context, com.absolute.client.settings.Setting<?> setting, int x, int y, int width, int mouseX, int mouseY) {
        int settingHeight = 20;
        
        // Setting background
        RenderUtil2.drawRoundedRect(context, x + 8, y, width - 16, settingHeight, 4, 0xFF1A1A1A);
        
        if (setting instanceof com.absolute.client.settings.BooleanSetting) {
            com.absolute.client.settings.BooleanSetting boolSet = (com.absolute.client.settings.BooleanSetting) setting;
            
            // Setting name
            context.drawTextWithShadow(this.textRenderer, boolSet.getName(), x + 16, y + 6, TEXT_GREY);
            
            // Toggle box
            int boxSize = 12;
            int boxX = x + width - boxSize - 20;
            int boxY = y + 4;
            
            RenderUtil2.drawRoundedRect(context, boxX, boxY, boxSize, boxSize, 3, SEARCH_BG);
            if (boolSet.getValue()) {
                RenderUtil2.drawRoundedRect(context, boxX + 2, boxY + 2, boxSize - 4, boxSize - 4, 2, getThemeColor());
            }
            
            return y + settingHeight;
            
        } else if (setting instanceof com.absolute.client.settings.NumberSetting) {
            com.absolute.client.settings.NumberSetting numSet = (com.absolute.client.settings.NumberSetting) setting;
            settingHeight = 24;
            
            // Redraw background with correct height
            RenderUtil2.drawRoundedRect(context, x + 8, y, width - 16, settingHeight, 4, 0xFF1A1A1A);
            
            // Setting name and value
            String text = numSet.getName() + ": " + String.format("%.1f", numSet.getValue());
            context.drawTextWithShadow(this.textRenderer, text, x + 16, y + 4, TEXT_GREY);
            
            // Slider
            int sliderX = x + 16;
            int sliderY = y + 16;
            int sliderW = width - 32;
            int sliderH = 3;
            
            RenderUtil2.drawRoundedRect(context, sliderX, sliderY, sliderW, sliderH, 2, SEARCH_BG);
            
            // Slider fill
            float percent = (float)((numSet.getValue() - numSet.getMin()) / (numSet.getMax() - numSet.getMin()));
            int fillW = (int)(sliderW * percent);
            RenderUtil2.drawRoundedRect(context, sliderX, sliderY, fillW, sliderH, 2, getThemeColor());
            
            return y + settingHeight;
            
        } else if (setting instanceof com.absolute.client.settings.ModeSetting) {
            com.absolute.client.settings.ModeSetting modeSet = (com.absolute.client.settings.ModeSetting) setting;
            
            // Setting name and current value
            String text = modeSet.getName() + ": " + modeSet.getValue();
            context.drawTextWithShadow(this.textRenderer, text, x + 16, y + 6, TEXT_GREY);
            
            // Dropdown arrow
            String arrow = modeSet.isOpen() ? "▼" : "▶";
            context.drawTextWithShadow(this.textRenderer, arrow, x + width - 24, y + 6, TEXT_GREY);
            
            int currentY = y + settingHeight;
            
            // Render mode options if open
            if (modeSet.isOpen()) {
                for (String mode : modeSet.getModes()) {
                    int modeHeight = 18;
                    boolean isSelected = mode.equals(modeSet.getValue());
                    
                    // Mode background
                    if (isSelected) {
                        RenderUtil2.drawRoundedRect(context, x + 16, currentY, width - 32, modeHeight, 4, HOVER_BG);
                    }
                    
                    // Mode text
                    int modeColor = isSelected ? getThemeColor() : TEXT_GREY;
                    context.drawTextWithShadow(this.textRenderer, "  " + mode, x + 20, currentY + 5, modeColor);
                    
                    currentY += modeHeight;
                }
            }
            
            return currentY;
            
        } else if (setting instanceof com.absolute.client.settings.StringSetting) {
            com.absolute.client.settings.StringSetting strSet = (com.absolute.client.settings.StringSetting) setting;
            
            boolean isEditing = (editingStringSetting == strSet);
            String displayValue = isEditing ? stringEditBuffer + "_" : strSet.getValue();
            
            // Setting name and value
            String text = strSet.getName() + ": " + displayValue;
            int textColor = isEditing ? getThemeColor() : TEXT_GREY;
            context.drawTextWithShadow(this.textRenderer, text, x + 16, y + 6, textColor);
            
            // Edit icon
            String icon = isEditing ? "✓" : "✎";
            context.drawTextWithShadow(this.textRenderer, icon, x + width - 24, y + 6, getThemeColor());
            
            return y + settingHeight;
            
        } else if (setting instanceof com.absolute.client.settings.ColorSetting) {
            com.absolute.client.settings.ColorSetting colorSet = (com.absolute.client.settings.ColorSetting) setting;
            
            // Setting name
            context.drawTextWithShadow(this.textRenderer, colorSet.getName(), x + 16, y + 6, TEXT_GREY);
            
            // Color preview box
            int colorBoxSize = 12;
            int colorBoxX = x + width - colorBoxSize - 20;
            int colorBoxY = y + 4;
            RenderUtil2.drawRoundedRect(context, colorBoxX, colorBoxY, colorBoxSize, colorBoxSize, 3, colorSet.getRGB());
            
            // Dropdown arrow
            String arrow = colorSet.isOpen() ? "▼" : "▶";
            context.drawTextWithShadow(this.textRenderer, arrow, x + width - 36, y + 6, TEXT_GREY);
            
            int currentY = y + settingHeight;
            
            // Render color picker if open
            if (colorSet.isOpen()) {
                int pickerHeight = 50;
                RenderUtil2.drawRoundedRect(context, x + 16, currentY, width - 32, pickerHeight, 4, 0xFF0F0F0F);
                
                int rgb = colorSet.getRGB();
                float[] hsb = java.awt.Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
                float hue = hsb[0], sat = hsb[1], bri = hsb[2];
                
                int pickerWidth = width - 48;
                
                // Hue slider
                for (int i = 0; i < pickerWidth; i++) {
                    int hColor = java.awt.Color.HSBtoRGB(i / (float)pickerWidth, 1f, 1f);
                    context.fill(x + 24 + i, currentY + 5, x + 24 + i + 1, currentY + 11, hColor);
                }
                context.fill(x + 24 + (int)(hue * pickerWidth) - 1, currentY + 3, x + 24 + (int)(hue * pickerWidth) + 1, currentY + 12, 0xFFFFFFFF);
                
                // Saturation slider
                for (int i = 0; i < pickerWidth; i++) {
                    int sColor = java.awt.Color.HSBtoRGB(hue, i / (float)pickerWidth, 1f);
                    context.fill(x + 24 + i, currentY + 20, x + 24 + i + 1, currentY + 26, sColor);
                }
                context.fill(x + 24 + (int)(sat * pickerWidth) - 1, currentY + 18, x + 24 + (int)(sat * pickerWidth) + 1, currentY + 27, 0xFFFFFFFF);
                
                // Brightness slider
                for (int i = 0; i < pickerWidth; i++) {
                    int bColor = java.awt.Color.HSBtoRGB(hue, sat, i / (float)pickerWidth);
                    context.fill(x + 24 + i, currentY + 35, x + 24 + i + 1, currentY + 41, bColor);
                }
                context.fill(x + 24 + (int)(bri * pickerWidth) - 1, currentY + 33, x + 24 + (int)(bri * pickerWidth) + 1, currentY + 42, 0xFFFFFFFF);
                
                currentY += pickerHeight;
            }
            
            return currentY;
        }
        
        return y + settingHeight;
    }

    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Adjust mouse coordinates for scale
        int mx = (int) (mouseX / GUI_SCALE);
        int my = (int) (mouseY / GUI_SCALE);
        
        // Check category clicks
        if (button == 0 && hoveredCategoryIndex != -1) {
            if (hoveredCategoryIndex == 5) {
                // Config category
                showConfigPanel = true;
                refreshConfigList();
            } else {
                // Module category - doğru sıralama
                Category[] categories = {Category.COMBAT, Category.MOVEMENT, Category.MISC, Category.CLIENT, Category.RENDER};
                selectedCategory = categories[hoveredCategoryIndex];
                showConfigPanel = false;
                scrollOffset = 0;
                targetScrollOffset = 0;
                expandedModule = null;
            }
            return true;
        }
        
        // Check if clicking on settings first (if module is expanded)
        if (button == 0 && expandedModule != null && !showConfigPanel) {
            if (handleSettingClick(expandedModule, mx, my)) {
                return true;
            }
        }
        
        // Check config panel clicks
        if (button == 0 && showConfigPanel) {
            if (handleConfigPanelClick(mx, my)) {
                return true;
            }
        }
        
        // Check module clicks
        if (hoveredModuleIndex != -1) {
            List<Module> modules = getFilteredModules();
            if (hoveredModuleIndex < modules.size()) {
                Module module = modules.get(hoveredModuleIndex);
                
                if (button == 0) {
                    // Left click - toggle module
                    module.toggle();
                    return true;
                } else if (button == 1) {
                    // Right click - expand/collapse settings
                    if (expandedModule == module) {
                        expandedModule = null;  // Collapse
                    } else {
                        expandedModule = module;  // Expand
                    }
                    return true;
                }
            }
        }
        
        // Check search bar click (only if not in config panel)
        if (button == 0 && !showConfigPanel) {
            int contentX = SIDEBAR_WIDTH + (PADDING * 2);
            int searchX = contentX + PADDING;
            int searchY = PADDING + PADDING;
            int searchWidth = this.width - contentX - PADDING - (PADDING * 2);
            int searchHeight = 40;
            
            if (mx >= searchX && mx <= searchX + searchWidth && my >= searchY && my <= searchY + searchHeight) {
                searchFocused = true;
                configInputFocused = false;
                return true;
            } else {
                searchFocused = false;
            }
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    private boolean handleConfigPanelClick(int mouseX, int mouseY) {
        int contentX = SIDEBAR_WIDTH + (PADDING * 2);
        int contentY = PADDING;
        int contentWidth = this.width - contentX - PADDING;
        
        int startY = contentY + PADDING + 24;
        
        // Check input field click
        int inputY = startY + 24;
        int inputWidth = contentWidth - (PADDING * 2) - 24;
        
        if (mouseX >= contentX + PADDING + 12 && mouseX <= contentX + PADDING + 12 + inputWidth &&
            mouseY >= inputY && mouseY <= inputY + 24) {
            configInputFocused = true;
            searchFocused = false;
            return true;
        } else {
            configInputFocused = false;
        }
        
        // Check save button click
        int buttonY = inputY + 32;
        int buttonWidth = 80;
        
        if (mouseX >= contentX + PADDING + 12 && mouseX <= contentX + PADDING + 12 + buttonWidth &&
            mouseY >= buttonY && mouseY <= buttonY + 24) {
            if (!configNameInput.isEmpty()) {
                boolean success = com.absolute.client.config.ConfigManager.INSTANCE.saveConfig(configNameInput);
                if (success) {
                    configNameInput = "";
                    refreshConfigList();
                }
            }
            return true;
        }
        
        // Check config list button clicks
        startY += 92 + 20;
        
        for (int i = 0; i < configList.size(); i++) {
            String configName = configList.get(i);
            int cardY = startY + (i * 48);
            int btnY = cardY + 8;
            int btnWidth = 60;
            int btnHeight = 24;
            int btnSpacing = 8;
            
            int loadBtnX = contentX + contentWidth - PADDING - (btnWidth * 3) - (btnSpacing * 2) - 12;
            int refreshBtnX = loadBtnX + btnWidth + btnSpacing;
            int deleteBtnX = refreshBtnX + btnWidth + btnSpacing;
            
            // Load button
            if (mouseX >= loadBtnX && mouseX <= loadBtnX + btnWidth &&
                mouseY >= btnY && mouseY <= btnY + btnHeight) {
                com.absolute.client.config.ConfigManager.INSTANCE.loadConfig(configName);
                return true;
            }
            
            // Save/Refresh button (overwrite existing config)
            if (mouseX >= refreshBtnX && mouseX <= refreshBtnX + btnWidth &&
                mouseY >= btnY && mouseY <= btnY + btnHeight) {
                com.absolute.client.config.ConfigManager.INSTANCE.saveConfig(configName);
                return true;
            }
            
            // Delete button
            if (mouseX >= deleteBtnX && mouseX <= deleteBtnX + btnWidth &&
                mouseY >= btnY && mouseY <= btnY + btnHeight) {
                com.absolute.client.config.ConfigManager.INSTANCE.deleteConfig(configName);
                refreshConfigList();
                return true;
            }
        }
        
        return false;
    }
    
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingSetting != null && draggingSetting instanceof com.absolute.client.settings.NumberSetting) {
            int mx = (int) (mouseX / GUI_SCALE);
            
            int contentX = SIDEBAR_WIDTH + (PADDING * 2);
            int contentWidth = this.width - contentX - PADDING;
            int cardX = contentX + PADDING;
            int cardWidth = contentWidth - (PADDING * 2) - 12;
            
            int sliderX = cardX + 16;
            int sliderW = cardWidth - 32;
            
            com.absolute.client.settings.NumberSetting numSet = (com.absolute.client.settings.NumberSetting) draggingSetting;
            float percent = (float)(mx - sliderX) / sliderW;
            percent = Math.max(0, Math.min(1, percent));
            double newValue = numSet.getMin() + (numSet.getMax() - numSet.getMin()) * percent;
            
            // Round to increment
            double increment = numSet.getIncrement();
            newValue = Math.round(newValue / increment) * increment;
            
            numSet.setValue(newValue);
            return true;
        }
        
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingSetting = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    private boolean handleSettingClick(Module module, int mouseX, int mouseY) {
        if (module != expandedModule || module.getSettings().isEmpty()) {
            return false;
        }
        
        int contentX = SIDEBAR_WIDTH + (PADDING * 2);
        int contentY = PADDING;
        int contentWidth = this.width - contentX - PADDING;
        
        int searchBarHeight = 40 + PADDING + PADDING;
        int startY = contentY + searchBarHeight;
        
        // Find module card position
        List<Module> modules = getFilteredModules();
        int moduleIndex = modules.indexOf(module);
        if (moduleIndex == -1) return false;
        
        int cardX = contentX + PADDING;
        int cardY = startY + (int)scrollOffset;
        int cardWidth = contentWidth - (PADDING * 2) - 12;
        
        // Calculate Y position of this module
        for (int i = 0; i < moduleIndex; i++) {
            Module m = modules.get(i);
            cardY += CARD_HEIGHT + CARD_SPACING;
            
            // Add settings height if expanded
            if (m == expandedModule && !m.getSettings().isEmpty()) {
                for (com.absolute.client.settings.Setting<?> setting : m.getSettings()) {
                    if (!setting.isVisible()) continue;
                    
                    if (setting instanceof com.absolute.client.settings.NumberSetting) {
                        cardY += 24;
                    } else if (setting instanceof com.absolute.client.settings.ColorSetting) {
                        com.absolute.client.settings.ColorSetting colorSet = (com.absolute.client.settings.ColorSetting) setting;
                        cardY += colorSet.isOpen() ? 70 : 20;
                    } else if (setting instanceof com.absolute.client.settings.ModeSetting) {
                        com.absolute.client.settings.ModeSetting modeSet = (com.absolute.client.settings.ModeSetting) setting;
                        cardY += modeSet.isOpen() ? 20 + (modeSet.getModes().size() * 18) : 20;
                    } else {
                        cardY += 20;
                    }
                }
            }
        }
        
        // Settings start after the module card
        int settingY = cardY + CARD_HEIGHT;
        
        // Check each setting
        for (com.absolute.client.settings.Setting<?> setting : module.getSettings()) {
            if (!setting.isVisible()) continue;
            
            int settingX = cardX + 8;
            int settingWidth = cardWidth - 16;
            int settingHeight = 20;
            
            if (setting instanceof com.absolute.client.settings.BooleanSetting) {
                // Check if clicking on boolean setting
                if (mouseY >= settingY && mouseY <= settingY + settingHeight &&
                    mouseX >= settingX && mouseX <= settingX + settingWidth) {
                    ((com.absolute.client.settings.BooleanSetting) setting).toggle();
                    return true;
                }
                settingY += settingHeight;
                
            } else if (setting instanceof com.absolute.client.settings.NumberSetting) {
                settingHeight = 24;
                com.absolute.client.settings.NumberSetting numSet = (com.absolute.client.settings.NumberSetting) setting;
                
                // Check if clicking on slider area
                int sliderX = cardX + 16;
                int sliderY = settingY + 16;
                int sliderW = cardWidth - 32;
                
                if (mouseX >= sliderX && mouseX <= sliderX + sliderW && 
                    mouseY >= settingY && mouseY <= settingY + settingHeight) {
                    // Calculate new value
                    float percent = (float)(mouseX - sliderX) / sliderW;
                    percent = Math.max(0, Math.min(1, percent));
                    double newValue = numSet.getMin() + (numSet.getMax() - numSet.getMin()) * percent;
                    
                    // Round to increment
                    double increment = numSet.getIncrement();
                    newValue = Math.round(newValue / increment) * increment;
                    
                    numSet.setValue(newValue);
                    draggingSetting = setting;  // Enable dragging
                    return true;
                }
                settingY += settingHeight;
                
            } else if (setting instanceof com.absolute.client.settings.ModeSetting) {
                com.absolute.client.settings.ModeSetting modeSet = (com.absolute.client.settings.ModeSetting) setting;
                
                // Check if clicking on mode setting header
                if (mouseY >= settingY && mouseY <= settingY + settingHeight &&
                    mouseX >= settingX && mouseX <= settingX + settingWidth) {
                    modeSet.setOpen(!modeSet.isOpen());
                    return true;
                }
                
                settingY += settingHeight;
                
                // Check mode options if open
                if (modeSet.isOpen()) {
                    for (String mode : modeSet.getModes()) {
                        int modeHeight = 18;
                        int modeX = cardX + 16;
                        int modeWidth = cardWidth - 32;
                        
                        if (mouseY >= settingY && mouseY <= settingY + modeHeight &&
                            mouseX >= modeX && mouseX <= modeX + modeWidth) {
                            modeSet.setValue(mode);
                            return true;
                        }
                        settingY += modeHeight;
                    }
                }
                
            } else if (setting instanceof com.absolute.client.settings.StringSetting) {
                com.absolute.client.settings.StringSetting strSet = (com.absolute.client.settings.StringSetting) setting;
                
                // Check if clicking on string setting
                if (mouseY >= settingY && mouseY <= settingY + settingHeight &&
                    mouseX >= settingX && mouseX <= settingX + settingWidth) {
                    
                    if (editingStringSetting == strSet) {
                        // Save and stop editing
                        strSet.setValue(stringEditBuffer);
                        editingStringSetting = null;
                        stringEditBuffer = "";
                    } else {
                        // Start editing
                        editingStringSetting = strSet;
                        stringEditBuffer = strSet.getValue();
                    }
                    return true;
                }
                
                settingY += settingHeight;
                
            } else if (setting instanceof com.absolute.client.settings.ColorSetting) {
                com.absolute.client.settings.ColorSetting colorSet = (com.absolute.client.settings.ColorSetting) setting;
                
                // Check if clicking on color setting header
                if (mouseY >= settingY && mouseY <= settingY + settingHeight &&
                    mouseX >= settingX && mouseX <= settingX + settingWidth) {
                    colorSet.setOpen(!colorSet.isOpen());
                    return true;
                }
                
                settingY += settingHeight;
                
                // Check color picker if open
                if (colorSet.isOpen()) {
                    int pickerX = cardX + 24;
                    int pickerWidth = cardWidth - 48;
                    
                    int rgb = colorSet.getRGB();
                    float[] hsb = java.awt.Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
                    
                    // Hue slider (Y: settingY + 3 to settingY + 12)
                    if (mouseX >= pickerX && mouseX <= pickerX + pickerWidth && 
                        mouseY >= settingY + 3 && mouseY <= settingY + 12) {
                        float newHue = Math.max(0, Math.min(1, (float)(mouseX - pickerX) / pickerWidth));
                        int newColor = java.awt.Color.HSBtoRGB(newHue, hsb[1], hsb[2]);
                        colorSet.setColor(newColor | 0xFF000000);
                        return true;
                    }
                    
                    // Saturation slider (Y: settingY + 18 to settingY + 27)
                    if (mouseX >= pickerX && mouseX <= pickerX + pickerWidth && 
                        mouseY >= settingY + 18 && mouseY <= settingY + 27) {
                        float newSat = Math.max(0, Math.min(1, (float)(mouseX - pickerX) / pickerWidth));
                        int newColor = java.awt.Color.HSBtoRGB(hsb[0], newSat, hsb[2]);
                        colorSet.setColor(newColor | 0xFF000000);
                        return true;
                    }
                    
                    // Brightness slider (Y: settingY + 33 to settingY + 42)
                    if (mouseX >= pickerX && mouseX <= pickerX + pickerWidth && 
                        mouseY >= settingY + 33 && mouseY <= settingY + 42) {
                        float newBri = Math.max(0, Math.min(1, (float)(mouseX - pickerX) / pickerWidth));
                        int newColor = java.awt.Color.HSBtoRGB(hsb[0], hsb[1], newBri);
                        colorSet.setColor(newColor | 0xFF000000);
                        return true;
                    }
                    
                    settingY += 50;
                }
            }
        }
        
        return false;
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        List<Module> modules = getFilteredModules();
        int totalContentHeight = modules.size() * (CARD_HEIGHT + CARD_SPACING);
        int visibleHeight = this.height - 80 - (PADDING * 2);
        
        if (totalContentHeight > visibleHeight) {
            targetScrollOffset += verticalAmount * 20;
            targetScrollOffset = Math.min(0, Math.max(targetScrollOffset, -(totalContentHeight - visibleHeight)));
        }
        
        return true;
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (configInputFocused) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                configInputFocused = false;
                return true;
            } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !configNameInput.isEmpty()) {
                configNameInput = configNameInput.substring(0, configNameInput.length() - 1);
                return true;
            } else if (keyCode == GLFW.GLFW_KEY_ENTER) {
                if (!configNameInput.isEmpty()) {
                    boolean success = com.absolute.client.config.ConfigManager.INSTANCE.saveConfig(configNameInput);
                    if (success) {
                        configNameInput = "";
                        refreshConfigList();
                    }
                }
                configInputFocused = false;
                return true;
            }
        } else if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                return true;
            } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                return true;
            } else if (keyCode == GLFW.GLFW_KEY_ENTER) {
                searchFocused = false;
                return true;
            }
        } else if (editingStringSetting != null) {
            // Handle StringSetting editing
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                editingStringSetting = null;
                stringEditBuffer = "";
                return true;
            } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !stringEditBuffer.isEmpty()) {
                stringEditBuffer = stringEditBuffer.substring(0, stringEditBuffer.length() - 1);
                return true;
            } else if (keyCode == GLFW.GLFW_KEY_ENTER) {
                editingStringSetting.setValue(stringEditBuffer);
                editingStringSetting = null;
                stringEditBuffer = "";
                return true;
            }
        }
        
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (configInputFocused) {
            if (Character.isLetterOrDigit(chr) || chr == '_' || chr == '-') {
                configNameInput += chr;
                return true;
            }
        } else if (searchFocused) {
            if (Character.isLetterOrDigit(chr) || chr == ' ') {
                searchQuery += chr;
                return true;
            }
        } else if (editingStringSetting != null) {
            // Allow letters, digits, spaces, underscores, hyphens, and & for color codes
            if (Character.isLetterOrDigit(chr) || chr == ' ' || chr == '_' || chr == '-' || chr == '&') {
                stringEditBuffer += chr;
                return true;
            }
        }
        return super.charTyped(chr, modifiers);
    }
    
    @Override
    public boolean shouldPause() {
        return false;
    }
    
    
    private String getKeyName(int keyCode) {
        // Fallback for special keys that GLFW.glfwGetKeyName returns null
        switch (keyCode) {
            case GLFW.GLFW_KEY_SPACE: return "SPACE";
            case GLFW.GLFW_KEY_ESCAPE: return "ESC";
            case GLFW.GLFW_KEY_ENTER: return "ENTER";
            case GLFW.GLFW_KEY_TAB: return "TAB";
            case GLFW.GLFW_KEY_BACKSPACE: return "BACK";
            case GLFW.GLFW_KEY_INSERT: return "INS";
            case GLFW.GLFW_KEY_DELETE: return "DEL";
            case GLFW.GLFW_KEY_RIGHT: return "→";
            case GLFW.GLFW_KEY_LEFT: return "←";
            case GLFW.GLFW_KEY_DOWN: return "↓";
            case GLFW.GLFW_KEY_UP: return "↑";
            case GLFW.GLFW_KEY_PAGE_UP: return "PGUP";
            case GLFW.GLFW_KEY_PAGE_DOWN: return "PGDN";
            case GLFW.GLFW_KEY_HOME: return "HOME";
            case GLFW.GLFW_KEY_END: return "END";
            case GLFW.GLFW_KEY_CAPS_LOCK: return "CAPS";
            case GLFW.GLFW_KEY_LEFT_SHIFT: return "LSHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT: return "RSHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL: return "LCTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL: return "RCTRL";
            case GLFW.GLFW_KEY_LEFT_ALT: return "LALT";
            case GLFW.GLFW_KEY_RIGHT_ALT: return "RALT";
            default: return "KEY" + keyCode;
        }
    }
}
