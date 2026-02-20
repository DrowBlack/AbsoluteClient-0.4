package com.absolute.client.ui.altmanager;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.session.Session;
import net.minecraft.text.Text;
import com.absolute.client.util.RenderUtil2;
import com.absolute.client.mixin.MinecraftClientAccessor;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AltManager extends Screen {
    private final Screen parent;
    private List<Alt> alts = new ArrayList<>();
    private int selectedIndex = -1;
    private int scrollOffset = 0;
    
    private TextFieldWidget usernameField;
    private ButtonWidget addButton, removeButton, loginButton, backButton;
    
    private static final int ALT_HEIGHT = 40;
    private static final int PANEL_WIDTH = 400;
    private static final int PANEL_HEIGHT = 300;
    
    // Selection animation
    private float selectionAlpha = 0.0f;
    private long lastFrameTime = 0;
    
    private static final String ALTS_FILE = "absolute_alts_advanced.txt";

    public AltManager(Screen parent) {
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
                        String[] parts = line.split(":");
                        String username = parts[0].trim();
                        AltType type = parts.length > 1 && parts[1].equals("PREMIUM") ? AltType.PREMIUM : AltType.CRACKED;
                        alts.add(new Alt(username, type));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Add defaults if empty
        if (alts.isEmpty()) {
            alts.add(new Alt("Player1", AltType.CRACKED));
            alts.add(new Alt("Player2", AltType.CRACKED));
            saveAlts();
        }
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        
        usernameField = new TextFieldWidget(this.textRenderer, centerX - PANEL_WIDTH / 2 + 10,
            centerY + PANEL_HEIGHT / 2 + 10, PANEL_WIDTH - 120, 20, Text.literal("Username"));
        usernameField.setPlaceholder(Text.literal("Enter username..."));
        usernameField.setMaxLength(16);
        usernameField.setFocused(false);
        this.addSelectableChild(usernameField);
        this.setInitialFocus(usernameField);
        
        addButton = ButtonWidget.builder(Text.literal("Add"), button -> {
            String username = usernameField.getText().trim();
            if (!username.isEmpty()) {
                alts.add(new Alt(username, AltType.CRACKED));
                usernameField.setText("");
                saveAlts();
            }
        }).dimensions(centerX + PANEL_WIDTH / 2 - 100, centerY + PANEL_HEIGHT / 2 + 10, 90, 20).build();
        this.addDrawableChild(addButton);
        
        removeButton = ButtonWidget.builder(Text.literal("Remove"), button -> {
            if (selectedIndex >= 0 && selectedIndex < alts.size()) {
                alts.remove(selectedIndex);
                selectedIndex = -1;
                saveAlts();
            }
        }).dimensions(centerX - PANEL_WIDTH / 2 + 10, centerY + PANEL_HEIGHT / 2 + 40, 90, 20).build();
        this.addDrawableChild(removeButton);
        
        loginButton = ButtonWidget.builder(Text.literal("Login"), button -> {
            if (selectedIndex >= 0 && selectedIndex < alts.size()) {
                loginWithAlt(alts.get(selectedIndex));
            }
        }).dimensions(centerX - PANEL_WIDTH / 2 + 110, centerY + PANEL_HEIGHT / 2 + 40, 90, 20).build();
        this.addDrawableChild(loginButton);
        
        backButton = ButtonWidget.builder(Text.literal("Back"), button -> {
            this.client.setScreen(parent);
        }).dimensions(centerX + PANEL_WIDTH / 2 - 100, centerY + PANEL_HEIGHT / 2 + 40, 90, 20).build();
        this.addDrawableChild(backButton);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, new Color(0, 0, 0, 255).getRGB());
        
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        
        context.drawCenteredTextWithShadow(this.textRenderer, "Alt Manager", 
            centerX, centerY - PANEL_HEIGHT / 2 - 30, new Color(100, 200, 255).getRGB());
        
        RenderUtil2.drawRoundedRect(context, centerX - PANEL_WIDTH / 2, centerY - PANEL_HEIGHT / 2, 
            PANEL_WIDTH, PANEL_HEIGHT, 8, new Color(30, 30, 30, 240).getRGB());
        RenderUtil2.drawRoundedRectOutline(context, centerX - PANEL_WIDTH / 2, centerY - PANEL_HEIGHT / 2,
            PANEL_WIDTH, PANEL_HEIGHT, 8, 2, new Color(60, 120, 200, 200).getRGB());
        
        renderAltList(context, mouseX, mouseY, centerX, centerY);
        usernameField.render(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        
        String currentUser = this.client.getSession().getUsername();
        String infoText = "Current: §a" + currentUser + " §7| Alts: " + alts.size() + " | Selected: " + 
            (selectedIndex >= 0 ? alts.get(selectedIndex).username : "None");
        context.drawText(this.textRenderer, Text.literal(infoText).getString(), 
            centerX - PANEL_WIDTH / 2 + 10, centerY - PANEL_HEIGHT / 2 + 10, 
            new Color(150, 150, 150).getRGB(), false);
    }
    
    private void renderAltList(DrawContext context, int mouseX, int mouseY, int centerX, int centerY) {
        int listX = centerX - PANEL_WIDTH / 2 + 10;
        int listY = centerY - PANEL_HEIGHT / 2 + 30;
        int listWidth = PANEL_WIDTH - 20;
        int listHeight = PANEL_HEIGHT - 100;
        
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
                
                int bgColor = selected ? new Color(60, 120, 200, 150).getRGB() :
                             hovered ? new Color(50, 50, 50, 150).getRGB() :
                             new Color(40, 40, 40, 100).getRGB();
                
                RenderUtil2.drawRoundedRect(context, listX, altY, listWidth, ALT_HEIGHT - 5, 4, bgColor);
                
                // White border animation for selected alt
                if (selected) {
                    int borderAlpha = (int)(255 * selectionAlpha);
                    int borderColor = new Color(255, 255, 255, borderAlpha).getRGB();
                    RenderUtil2.drawRoundedRectOutline(context, listX, altY, listWidth, ALT_HEIGHT - 5, 4, 2, borderColor);
                }
                
                // Username with selection indicator
                String displayName = alt.username;
                if (selected) {
                    displayName = "► " + displayName;
                }
                context.drawText(this.textRenderer, displayName, listX + 10, altY + 8, Color.WHITE.getRGB(), false);
                
                String typeText = alt.type == AltType.CRACKED ? "Cracked" : "Premium";
                int typeColor = alt.type == AltType.CRACKED ? 
                    new Color(255, 200, 100).getRGB() : new Color(100, 255, 100).getRGB();
                context.drawText(this.textRenderer, typeText, listX + 10, altY + 22, typeColor, false);
            }
            yOffset += ALT_HEIGHT;
        }
        RenderUtil2.endScissor(context);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (usernameField != null && usernameField.mouseClicked(mouseX, mouseY, button)) return true;
        
        int centerX = this.width / 2, centerY = this.height / 2;
        int listX = centerX - PANEL_WIDTH / 2 + 10, listY = centerY - PANEL_HEIGHT / 2 + 30;
        int listWidth = PANEL_WIDTH - 20, listHeight = PANEL_HEIGHT - 100;
        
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
            if (keyCode == 257) {
                String username = usernameField.getText().trim();
                if (!username.isEmpty()) {
                    alts.add(new Alt(username, AltType.CRACKED));
                    usernameField.setText("");
                    saveAlts();
                    return true;
                }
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
        int maxScroll = Math.max(0, alts.size() * ALT_HEIGHT - (PANEL_HEIGHT - 100));
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int)(verticalAmount * 20)));
        return true;
    }
    
    private void loginWithAlt(Alt alt) {
        try {
            UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + alt.username).getBytes());
            Session newSession = new Session(alt.username, uuid, "", Optional.empty(), 
                Optional.empty(), Session.AccountType.LEGACY);
            ((MinecraftClientAccessor) this.client).setSession(newSession);
            
            if (this.client.player != null) {
                this.client.player.sendMessage(Text.literal("§aSuccessfully logged in as §f" + alt.username), false);
            }
            this.client.setScreen(parent);
        } catch (Exception e) {
            e.printStackTrace();
            if (this.client.player != null) {
                this.client.player.sendMessage(Text.literal("§cFailed to login: " + e.getMessage()), false);
            }
        }
    }
    
    private void saveAlts() {
        try {
            List<String> lines = new ArrayList<>();
            for (Alt alt : alts) {
                lines.add(alt.username + ":" + alt.type.name());
            }
            Files.write(Paths.get(ALTS_FILE), lines);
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
        public AltType type;
        
        public Alt(String username, AltType type) {
            this.username = username;
            this.type = type;
        }
    }
    
    public enum AltType {
        CRACKED, PREMIUM
    }
}
