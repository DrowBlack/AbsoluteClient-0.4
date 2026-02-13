package com.absolute.client.ui;

import com.absolute.client.module.impl.client.FontManagerModule;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Font Selection Screen
 * Allows users to select fonts for HUD and GUI elements
 */
public class FontSelectionScreen extends Screen {
    
    private static final int PANEL_WIDTH = 400;
    private static final int PANEL_HEIGHT = 500;
    private static final int BUTTON_HEIGHT = 30;
    private static final int PADDING = 10;
    
    private final FontManagerModule fontManager;
    private final List<String> availableFonts;
    
    private int scrollOffset = 0;
    private int maxScroll = 0;
    private boolean selectingHudFont = true; // true = HUD, false = GUI
    
    public FontSelectionScreen() {
        super(Text.literal("Font Selection"));
        
        // Get FontManager instance with null check
        this.fontManager = FontManagerModule.getInstance();
        if (this.fontManager == null) {
            throw new IllegalStateException("FontManagerModule not initialized!");
        }
        
        // Available fonts
        this.availableFonts = new ArrayList<>();
        availableFonts.add("Minecraft Default");
        availableFonts.add("Poppins-Regular");
        availableFonts.add("Poppins-Medium");
        availableFonts.add("Poppins-SemiBold");
        availableFonts.add("Poppins-Light");
        availableFonts.add("JetBrainsMono-Regular");
        availableFonts.add("JetBrainsMono-Medium");
        availableFonts.add("JetBrainsMono-Bold");
        availableFonts.add("Greycliff CF Regular");
        availableFonts.add("Greycliff CF Medium");
        availableFonts.add("Greycliff CF Bold");
        availableFonts.add("Comfortaa");
        availableFonts.add("Monsterrat");
        availableFonts.add("SF Medium");
        availableFonts.add("SF Bold");
        availableFonts.add("MuseoSans 700");
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Background - use renderBackgroundTexture if available, otherwise fill with dark color
        try {
            this.renderBackground(context, mouseX, mouseY, delta);
        } catch (Exception e) {
            // Fallback: simple dark background
            context.fill(0, 0, this.width, this.height, 0xCC000000);
        }
        
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int panelX = centerX - PANEL_WIDTH / 2;
        int panelY = centerY - PANEL_HEIGHT / 2;
        
        // Main panel background
        RenderUtil.drawRoundedRect(context, panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, 8, 0xEE0E0E1E);
        
        // Title
        String title = "Font Selection";
        int titleWidth = this.textRenderer.getWidth(title);
        context.drawText(this.textRenderer, title, centerX - titleWidth / 2, panelY + 15, 0xFFFFFFFF, true);
        
        // Tab buttons
        int tabY = panelY + 40;
        int tabWidth = (PANEL_WIDTH - PADDING * 3) / 2;
        
        // HUD Font tab
        int hudTabColor = selectingHudFont ? 0xFF6C63FF : 0xFF2A2A4A;
        RenderUtil.drawRoundedRect(context, panelX + PADDING, tabY, tabWidth, 30, 5, hudTabColor);
        String hudText = "HUD Font";
        int hudTextWidth = this.textRenderer.getWidth(hudText);
        context.drawText(this.textRenderer, hudText, 
            panelX + PADDING + tabWidth / 2 - hudTextWidth / 2, 
            tabY + 10, 0xFFFFFFFF, true);
        
        // GUI Font tab
        int guiTabColor = !selectingHudFont ? 0xFF6C63FF : 0xFF2A2A4A;
        RenderUtil.drawRoundedRect(context, panelX + PADDING * 2 + tabWidth, tabY, tabWidth, 30, 5, guiTabColor);
        String guiText = "GUI Font";
        int guiTextWidth = this.textRenderer.getWidth(guiText);
        context.drawText(this.textRenderer, guiText, 
            panelX + PADDING * 2 + tabWidth + tabWidth / 2 - guiTextWidth / 2, 
            tabY + 10, 0xFFFFFFFF, true);
        
        // Font list
        int listY = tabY + 40;
        int listHeight = PANEL_HEIGHT - 120;
        
        // Scissor for scrolling
        RenderUtil.scissor(context, panelX + PADDING, listY, PANEL_WIDTH - PADDING * 2, listHeight);
        
        String currentFont = selectingHudFont ? fontManager.getHudFontName() : fontManager.getGuiFontName();
        int yOffset = listY + scrollOffset;
        
        for (String font : availableFonts) {
            boolean isSelected = font.equals(currentFont);
            boolean isHovered = mouseX >= panelX + PADDING && 
                               mouseX <= panelX + PANEL_WIDTH - PADDING &&
                               mouseY >= yOffset && 
                               mouseY <= yOffset + BUTTON_HEIGHT;
            
            // Only render if visible
            if (yOffset + BUTTON_HEIGHT >= listY && yOffset <= listY + listHeight) {
                int buttonColor = isSelected ? 0xFF6C63FF : (isHovered ? 0xFF2A2A4A : 0xFF16162A);
                RenderUtil.drawRoundedRect(context, panelX + PADDING, yOffset, 
                    PANEL_WIDTH - PADDING * 2, BUTTON_HEIGHT, 5, buttonColor);
                
                int textColor = isSelected ? 0xFFFFFFFF : 0xFFCCCCCC;
                context.drawText(this.textRenderer, font, panelX + PADDING + 10, yOffset + 10, textColor, true);
                
                // Checkmark for selected
                if (isSelected) {
                    context.drawText(this.textRenderer, "✓", 
                        panelX + PANEL_WIDTH - PADDING - 20, yOffset + 10, 0xFFFFFFFF, true);
                }
            }
            
            yOffset += BUTTON_HEIGHT + 5;
        }
        
        RenderUtil.endScissor(context);
        
        // Calculate max scroll
        int totalHeight = availableFonts.size() * (BUTTON_HEIGHT + 5);
        maxScroll = Math.max(0, totalHeight - listHeight);
        
        // Close button
        int closeY = panelY + PANEL_HEIGHT - 45;
        RenderUtil.drawRoundedRect(context, panelX + PADDING, closeY, PANEL_WIDTH - PADDING * 2, 35, 5, 0xFF6C63FF);
        String closeText = "Close";
        int closeTextWidth = this.textRenderer.getWidth(closeText);
        context.drawText(this.textRenderer, closeText, centerX - closeTextWidth / 2, closeY + 12, 0xFFFFFFFF, true);
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int panelX = centerX - PANEL_WIDTH / 2;
        int panelY = centerY - PANEL_HEIGHT / 2;
        
        // Tab clicks
        int tabY = panelY + 40;
        int tabWidth = (PANEL_WIDTH - PADDING * 3) / 2;
        
        if (mouseY >= tabY && mouseY <= tabY + 30) {
            if (mouseX >= panelX + PADDING && mouseX <= panelX + PADDING + tabWidth) {
                selectingHudFont = true;
                return true;
            }
            if (mouseX >= panelX + PADDING * 2 + tabWidth && mouseX <= panelX + PANEL_WIDTH - PADDING) {
                selectingHudFont = false;
                return true;
            }
        }
        
        // Font selection
        int listY = tabY + 40;
        int listHeight = PANEL_HEIGHT - 120;
        
        if (mouseX >= panelX + PADDING && mouseX <= panelX + PANEL_WIDTH - PADDING &&
            mouseY >= listY && mouseY <= listY + listHeight) {
            
            int yOffset = listY + scrollOffset;
            for (String font : availableFonts) {
                if (mouseY >= yOffset && mouseY <= yOffset + BUTTON_HEIGHT) {
                    if (selectingHudFont) {
                        fontManager.hudFont.setValue(font);
                    } else {
                        fontManager.guiFont.setValue(font);
                    }
                    return true;
                }
                yOffset += BUTTON_HEIGHT + 5;
            }
        }
        
        // Close button
        int closeY = panelY + PANEL_HEIGHT - 45;
        if (mouseX >= panelX + PADDING && mouseX <= panelX + PANEL_WIDTH - PADDING &&
            mouseY >= closeY && mouseY <= closeY + 35) {
            this.close();
            return true;
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollOffset += (int)(verticalAmount * 20);
        scrollOffset = Math.min(0, Math.max(-maxScroll, scrollOffset));
        return true;
    }
    
    @Override
    public boolean shouldPause() {
        return false;
    }
}
