package com.absolute.client.ui.altmanager;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.session.Session;
import net.minecraft.text.Text;
import com.absolute.client.util.RenderUtil2;
import com.absolute.client.mixin.MinecraftClientAccessor;
import com.absolute.client.ui.SnowParticleSystem;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class SimpleAltManager extends Screen {
    private final Screen parent;
    private List<Alt> alts = new ArrayList<>();
    private int selectedIndex = -1;
    private int scrollOffset = 0;
    
    private TextFieldWidget usernameField;
    private ButtonWidget addButton;
    private ButtonWidget removeButton;
    private ButtonWidget loginButton;
    private ButtonWidget backButton;
    
    private SnowParticleSystem snowSystem;
    
    private static final int ALT_HEIGHT = 45;
    private static final int PANEL_WIDTH = 450;
    private static final int PANEL_HEIGHT = 350;
    
    // Selection animation
    private float selectionAlpha = 0.0f;
    private long lastFrameTime = 0;
    
    private static final String ALTS_FILE = "absolute_alts.txt";

    public SimpleAltManager(Screen parent) {
        super(Text.literal("Alt Manager"));
        this.parent = parent;
        this.lastFrameTime = System.currentTimeMillis();
        loadAlts();
    }
    
    private void loadAlts() {
        alts.clear();
        try {
            Path altsPath = Paths.get(ALTS_FILE);
            if (Files.exists(altsPath)) {
                List<String> lines = Files.readAllLines(altsPath);
                for (String line : lines) {
                    if (!line.trim().isEmpty()) {
                        alts.add(new Alt(line.trim()));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Add defaults if empty
        if (alts.isEmpty()) {
            alts.add(new Alt("Steve"));
            alts.add(new Alt("Alex"));
            saveAlts();
        }
    }
    
    private void saveAlts() {
        try {
            List<String> lines = new ArrayList<>();
            for (Alt alt : alts) {
                lines.add(alt.username);
            }
            Files.write(Paths.get(ALTS_FILE), lines);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        
        snowSystem = new SnowParticleSystem(this.width, this.height);
        
        // Username input
        usernameField = new TextFieldWidget(this.textRenderer, 
            centerX - 150, centerY + PANEL_HEIGHT / 2 + 20, 200, 20, Text.literal("Username"));
        usernameField.setPlaceholder(Text.literal("Enter username..."));
        usernameField.setMaxLength(16);
        this.addSelectableChild(usernameField);
        this.setInitialFocus(usernameField);
        
        // Add button
        addButton = ButtonWidget.builder(Text.literal("Add"), button -> {
            String username = usernameField.getText().trim();
            if (!username.isEmpty()) {
                alts.add(new Alt(username));
                usernameField.setText("");
                saveAlts();
            }
        }).dimensions(centerX + 60, centerY + PANEL_HEIGHT / 2 + 20, 80, 20).build();
        this.addDrawableChild(addButton);
        
        // Remove button
        removeButton = ButtonWidget.builder(Text.literal("Remove"), button -> {
            if (selectedIndex >= 0 && selectedIndex < alts.size()) {
                alts.remove(selectedIndex);
                selectedIndex = -1;
                saveAlts();
            }
        }).dimensions(centerX - 150, centerY + PANEL_HEIGHT / 2 + 50, 80, 20).build();
        this.addDrawableChild(removeButton);
        
        // Login button
        loginButton = ButtonWidget.builder(Text.literal("Login"), button -> {
            if (selectedIndex >= 0 && selectedIndex < alts.size()) {
                loginWithAlt(alts.get(selectedIndex));
            }
        }).dimensions(centerX - 60, centerY + PANEL_HEIGHT / 2 + 50, 80, 20).build();
        this.addDrawableChild(loginButton);
        
        // Back button
        backButton = ButtonWidget.builder(Text.literal("Back"), button -> {
            this.client.setScreen(parent);
        }).dimensions(centerX + 30, centerY + PANEL_HEIGHT / 2 + 50, 80, 20).build();
        this.addDrawableChild(backButton);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Black background
        context.fill(0, 0, this.width, this.height, new Color(0, 0, 0, 255).getRGB());
        
        // Snow particles
        snowSystem.update(this.width, this.height);
        snowSystem.render(context);
        
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        
        // Title
        context.drawCenteredTextWithShadow(this.textRenderer, "Alt Manager", 
            centerX, centerY - PANEL_HEIGHT / 2 - 30, new Color(100, 200, 255).getRGB());
        
        // Main panel
        RenderUtil2.drawRoundedRect(context, centerX - PANEL_WIDTH / 2, centerY - PANEL_HEIGHT / 2, 
            PANEL_WIDTH, PANEL_HEIGHT, 8, new Color(25, 25, 25, 240).getRGB());
        RenderUtil2.drawRoundedRectOutline(context, centerX - PANEL_WIDTH / 2, centerY - PANEL_HEIGHT / 2,
            PANEL_WIDTH, PANEL_HEIGHT, 8, 2, new Color(70, 130, 210, 200).getRGB());
        
        // Current user info
        String currentUser = this.client.getSession().getUsername();
        String info = "Current: " + currentUser + " | Alts: " + alts.size();
        context.drawCenteredTextWithShadow(this.textRenderer, info, 
            centerX, centerY - PANEL_HEIGHT / 2 + 15, new Color(180, 180, 180).getRGB());
        
        // Alt list
        renderAltList(context, mouseX, mouseY, centerX, centerY);
        
        // Input field
        usernameField.render(context, mouseX, mouseY, delta);
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    private void renderAltList(DrawContext context, int mouseX, int mouseY, int centerX, int centerY) {
        int listX = centerX - PANEL_WIDTH / 2 + 15;
        int listY = centerY - PANEL_HEIGHT / 2 + 45;
        int listWidth = PANEL_WIDTH - 30;
        int listHeight = PANEL_HEIGHT - 120;
        
        // Update selection animation every frame
        if (selectedIndex >= 0) {
            long currentTime = System.currentTimeMillis();
            float deltaTime = (currentTime - lastFrameTime) / 1000.0f;
            selectionAlpha = Math.min(1.0f, selectionAlpha + deltaTime * 4.0f);
        } else {
            selectionAlpha = 0.0f;
        }
        lastFrameTime = System.currentTimeMillis();
        
        RenderUtil2.scissor(context, listX, listY, listWidth, listHeight);
        
        int yOffset = 0;
        for (int i = 0; i < alts.size(); i++) {
            Alt alt = alts.get(i);
            int altY = listY + yOffset - scrollOffset;
            
            if (altY + ALT_HEIGHT > listY && altY < listY + listHeight) {
                boolean hovered = mouseX >= listX && mouseX <= listX + listWidth &&
                                mouseY >= altY && mouseY <= altY + ALT_HEIGHT;
                boolean selected = i == selectedIndex;
                
                int bgColor;
                if (selected) {
                    bgColor = new Color(70, 130, 210, 200).getRGB();
                } else if (hovered) {
                    bgColor = new Color(45, 45, 45, 180).getRGB();
                } else {
                    bgColor = new Color(35, 35, 35, 140).getRGB();
                }
                
                RenderUtil2.drawRoundedRect(context, listX, altY, listWidth, ALT_HEIGHT - 5, 5, bgColor);
                
                // White border animation for selected alt
                if (selected) {
                    int borderAlpha = (int)(255 * selectionAlpha);
                    int borderColor = new Color(255, 255, 255, borderAlpha).getRGB();
                    RenderUtil2.drawRoundedRectOutline(context, listX, altY, listWidth, ALT_HEIGHT - 5, 5, 2, borderColor);
                }
                
                // Username with selection indicator
                String displayName = alt.username;
                if (selected) {
                    displayName = "► " + displayName;
                }
                context.drawText(this.textRenderer, displayName, 
                    listX + 15, altY + 15, Color.WHITE.getRGB(), true);
                
                // Type badge
                int badgeColor = new Color(255, 200, 100, 220).getRGB();
                RenderUtil2.drawRoundedRect(context, listX + listWidth - 85, altY + 12, 70, 18, 4, badgeColor);
                context.drawText(this.textRenderer, "CRACKED", 
                    listX + listWidth - 78, altY + 16, new Color(0, 0, 0).getRGB(), false);
            }
            yOffset += ALT_HEIGHT;
        }
        RenderUtil2.endScissor(context);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (usernameField != null && usernameField.mouseClicked(mouseX, mouseY, button)) return true;
        
        int centerX = this.width / 2, centerY = this.height / 2;
        int listX = centerX - PANEL_WIDTH / 2 + 15, listY = centerY - PANEL_HEIGHT / 2 + 45;
        int listWidth = PANEL_WIDTH - 30, listHeight = PANEL_HEIGHT - 120;
        
        if (mouseX >= listX && mouseX <= listX + listWidth && mouseY >= listY && mouseY <= listY + listHeight) {
            int yOffset = 0;
            for (int i = 0; i < alts.size(); i++) {
                int altY = listY + yOffset - scrollOffset;
                if (mouseY >= altY && mouseY <= altY + ALT_HEIGHT) {
                    selectedIndex = i;
                    selectionAlpha = 0.0f; // Reset animation
                    return true;
                }
                yOffset += ALT_HEIGHT;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (usernameField != null && usernameField.isFocused()) {
            if (keyCode == 257) { // Enter
                addButton.onPress();
                return true;
            }
            return usernameField.keyPressed(keyCode, scanCode, modifiers);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (usernameField != null && usernameField.isFocused()) {
            return usernameField.charTyped(chr, modifiers);
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxScroll = Math.max(0, alts.size() * ALT_HEIGHT - (PANEL_HEIGHT - 120));
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int)(verticalAmount * 20)));
        return true;
    }
    
    private void loginWithAlt(Alt alt) {
        try {
            UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + alt.username).getBytes());
            Session newSession = new Session(alt.username, uuid, "", Optional.empty(), 
                Optional.empty(), Session.AccountType.LEGACY);
            
            ((MinecraftClientAccessor) this.client).setSession(newSession);
            this.client.setScreen(parent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
    
    public static class Alt {
        public String username;
        
        public Alt(String username) {
            this.username = username;
        }
    }
}
