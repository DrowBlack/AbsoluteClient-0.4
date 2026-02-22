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
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AltManagerAdvanced extends Screen {
    private final Screen parent;
    private List<Alt> alts = new ArrayList<>();
    private int selectedIndex = -1;
    private int scrollOffset = 0;
    
    private TextFieldWidget usernameField;
    private TextFieldWidget authCodeField;
    private ButtonWidget addCrackedButton;
    private ButtonWidget addPremiumButton;
    private ButtonWidget removeButton;
    private ButtonWidget loginButton;
    private ButtonWidget backButton;
    private ButtonWidget copyAuthUrlButton;
    
    private SnowParticleSystem snowSystem;
    private String statusMessage = "";
    private int statusColor = Color.WHITE.getRGB();
    private long statusTime = 0;
    
    private static final int ALT_HEIGHT = 50;
    private static final int PANEL_WIDTH = 500;
    private static final int PANEL_HEIGHT = 400;

    public AltManagerAdvanced(Screen parent) {
        super(Text.literal("Alt Manager"));
        this.parent = parent;
        loadAlts();
    }
    
    private void loadAlts() {
        // Load from config in future
        alts.add(new Alt("Player1", AltType.CRACKED, null));
        alts.add(new Alt("Player2", AltType.CRACKED, null));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        
        snowSystem = new SnowParticleSystem(this.width, this.height);
        
        // Username field for cracked accounts
        usernameField = new TextFieldWidget(this.textRenderer, centerX - PANEL_WIDTH / 2 + 10,
            centerY + PANEL_HEIGHT / 2 + 10, 180, 20, Text.literal("Username"));
        usernameField.setPlaceholder(Text.literal("Cracked username..."));
        usernameField.setMaxLength(16);
        this.addSelectableChild(usernameField);
        
        // Auth code field for premium accounts
        authCodeField = new TextFieldWidget(this.textRenderer, centerX - PANEL_WIDTH / 2 + 10,
            centerY + PANEL_HEIGHT / 2 + 40, 180, 20, Text.literal("Auth Code"));
        authCodeField.setPlaceholder(Text.literal("Microsoft auth code..."));
        authCodeField.setMaxLength(200);
        this.addSelectableChild(authCodeField);
        
        // Add Cracked button
        addCrackedButton = ButtonWidget.builder(Text.literal("Add Cracked"), button -> {
            String username = usernameField.getText().trim();
            if (!username.isEmpty()) {
                alts.add(new Alt(username, AltType.CRACKED, null));
                usernameField.setText("");
                setStatus("§aAdded cracked account: " + username, new Color(100, 255, 100).getRGB());
                saveAlts();
            }
        }).dimensions(centerX - PANEL_WIDTH / 2 + 200, centerY + PANEL_HEIGHT / 2 + 10, 90, 20).build();
        this.addDrawableChild(addCrackedButton);
        
        // Copy Auth URL button
        copyAuthUrlButton = ButtonWidget.builder(Text.literal("Copy Auth URL"), button -> {
            String authUrl = MicrosoftAuth.getAuthUrl();
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(authUrl), null);
                setStatus("§aAuth URL copied to clipboard!", new Color(100, 255, 100).getRGB());
            } catch (Exception e) {
                setStatus("§cFailed to copy URL", new Color(255, 100, 100).getRGB());
            }
        }).dimensions(centerX - PANEL_WIDTH / 2 + 300, centerY + PANEL_HEIGHT / 2 + 10, 90, 20).build();
        this.addDrawableChild(copyAuthUrlButton);
        
        // Add Premium button
        addPremiumButton = ButtonWidget.builder(Text.literal("Add Premium"), button -> {
            String authCode = authCodeField.getText().trim();
            if (!authCode.isEmpty()) {
                setStatus("§eAuthenticating...", new Color(255, 255, 100).getRGB());
                new Thread(() -> {
                    MicrosoftAuth.AuthResult result = MicrosoftAuth.authenticate(authCode);
                    if (result.success) {
                        alts.add(new Alt(result.username, AltType.PREMIUM, result.accessToken));
                        authCodeField.setText("");
                        setStatus("§aAdded premium account: " + result.username, new Color(100, 255, 100).getRGB());
                        saveAlts();
                    } else {
                        setStatus("§c" + result.error, new Color(255, 100, 100).getRGB());
                    }
                }).start();
            }
        }).dimensions(centerX - PANEL_WIDTH / 2 + 200, centerY + PANEL_HEIGHT / 2 + 40, 90, 20).build();
        this.addDrawableChild(addPremiumButton);
        
        // Remove button
        removeButton = ButtonWidget.builder(Text.literal("Remove"), button -> {
            if (selectedIndex >= 0 && selectedIndex < alts.size()) {
                Alt removed = alts.remove(selectedIndex);
                selectedIndex = -1;
                setStatus("§eRemoved: " + removed.username, new Color(255, 200, 100).getRGB());
                saveAlts();
            }
        }).dimensions(centerX - PANEL_WIDTH / 2 + 300, centerY + PANEL_HEIGHT / 2 + 40, 90, 20).build();
        this.addDrawableChild(removeButton);
        
        // Login button
        loginButton = ButtonWidget.builder(Text.literal("Login"), button -> {
            if (selectedIndex >= 0 && selectedIndex < alts.size()) {
                loginWithAlt(alts.get(selectedIndex));
            }
        }).dimensions(centerX + PANEL_WIDTH / 2 - 190, centerY + PANEL_HEIGHT / 2 + 70, 90, 20).build();
        this.addDrawableChild(loginButton);
        
        // Back button
        backButton = ButtonWidget.builder(Text.literal("Back"), button -> {
            this.client.setScreen(parent);
        }).dimensions(centerX + PANEL_WIDTH / 2 - 90, centerY + PANEL_HEIGHT / 2 + 70, 80, 20).build();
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
        
        // Draw title
        context.drawCenteredTextWithShadow(this.textRenderer, "Alt Manager", 
            centerX, centerY - PANEL_HEIGHT / 2 - 40, new Color(100, 200, 255).getRGB());
        
        // Draw main panel
        RenderUtil2.drawRoundedRect(context, centerX - PANEL_WIDTH / 2, centerY - PANEL_HEIGHT / 2, 
            PANEL_WIDTH, PANEL_HEIGHT, 10, new Color(20, 20, 20, 240).getRGB());
        RenderUtil2.drawRoundedRectOutline(context, centerX - PANEL_WIDTH / 2, centerY - PANEL_HEIGHT / 2,
            PANEL_WIDTH, PANEL_HEIGHT, 10, 2, new Color(60, 120, 200, 200).getRGB());
        
        // Draw info text
        String currentUser = this.client.getSession().getUsername();
        String infoText = "Current: §a" + currentUser + " §7| Alts: " + alts.size();
        context.drawText(this.textRenderer, Text.literal(infoText).getString(), 
            centerX - PANEL_WIDTH / 2 + 10, centerY - PANEL_HEIGHT / 2 + 10, 
            new Color(200, 200, 200).getRGB(), false);
        
        // Draw alt list
        renderAltList(context, mouseX, mouseY, centerX, centerY);
        
        // Draw input fields
        usernameField.render(context, mouseX, mouseY, delta);
        authCodeField.render(context, mouseX, mouseY, delta);
        
        // Draw labels
        context.drawText(this.textRenderer, "Cracked:", 
            centerX - PANEL_WIDTH / 2 + 10, centerY + PANEL_HEIGHT / 2 - 5, 
            new Color(150, 150, 150).getRGB(), false);
        context.drawText(this.textRenderer, "Premium:", 
            centerX - PANEL_WIDTH / 2 + 10, centerY + PANEL_HEIGHT / 2 + 25, 
            new Color(150, 150, 150).getRGB(), false);
        
        super.render(context, mouseX, mouseY, delta);
        
        // Draw status message
        if (System.currentTimeMillis() - statusTime < 5000 && !statusMessage.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(statusMessage).getString(),
                centerX, centerY + PANEL_HEIGHT / 2 + 100, statusColor);
        }
    }
    
    private void renderAltList(DrawContext context, int mouseX, int mouseY, int centerX, int centerY) {
        int listX = centerX - PANEL_WIDTH / 2 + 10;
        int listY = centerY - PANEL_HEIGHT / 2 + 35;
        int listWidth = PANEL_WIDTH - 20;
        int listHeight = PANEL_HEIGHT - 150;
        
        RenderUtil2.scissor(context, listX, listY, listWidth, listHeight);
        
        int yOffset = 0;
        for (int i = 0; i < alts.size(); i++) {
            Alt alt = alts.get(i);
            int altY = listY + yOffset - scrollOffset;
            
            if (altY + ALT_HEIGHT > listY && altY < listY + listHeight) {
                boolean hovered = mouseX >= listX && mouseX <= listX + listWidth &&
                                mouseY >= altY && mouseY <= altY + ALT_HEIGHT;
                boolean selected = i == selectedIndex;
                
                int bgColor = selected ? new Color(60, 120, 200, 180).getRGB() :
                             hovered ? new Color(50, 50, 50, 180).getRGB() :
                             new Color(30, 30, 30, 120).getRGB();
                
                RenderUtil2.drawRoundedRect(context, listX, altY, listWidth, ALT_HEIGHT - 5, 6, bgColor);
                
                // Draw username
                context.drawText(this.textRenderer, alt.username, 
                    listX + 15, altY + 10, Color.WHITE.getRGB(), true);
                
                // Draw type badge
                String typeText = alt.type == AltType.CRACKED ? "CRACKED" : "PREMIUM";
                int typeColor = alt.type == AltType.CRACKED ? 
                    new Color(255, 200, 100, 200).getRGB() : 
                    new Color(100, 255, 100, 200).getRGB();
                
                int badgeWidth = this.textRenderer.getWidth(typeText) + 10;
                RenderUtil2.drawRoundedRect(context, listX + 15, altY + 28, badgeWidth, 14, 3, typeColor);
                context.drawText(this.textRenderer, typeText, 
                    listX + 20, altY + 30, new Color(0, 0, 0).getRGB(), false);
            }
            yOffset += ALT_HEIGHT;
        }
        RenderUtil2.endScissor(context);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (usernameField != null && usernameField.mouseClicked(mouseX, mouseY, button)) return true;
        if (authCodeField != null && authCodeField.mouseClicked(mouseX, mouseY, button)) return true;
        
        int centerX = this.width / 2, centerY = this.height / 2;
        int listX = centerX - PANEL_WIDTH / 2 + 10, listY = centerY - PANEL_HEIGHT / 2 + 35;
        int listWidth = PANEL_WIDTH - 20, listHeight = PANEL_HEIGHT - 150;
        
        if (mouseX >= listX && mouseX <= listX + listWidth && mouseY >= listY && mouseY <= listY + listHeight) {
            int yOffset = 0;
            for (int i = 0; i < alts.size(); i++) {
                int altY = listY + yOffset - scrollOffset;
                if (mouseY >= altY && mouseY <= altY + ALT_HEIGHT) {
                    selectedIndex = i;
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
                addCrackedButton.onPress();
                return true;
            }
            return usernameField.keyPressed(keyCode, scanCode, modifiers);
        }
        if (authCodeField != null && authCodeField.isFocused()) {
            if (keyCode == 257) {
                addPremiumButton.onPress();
                return true;
            }
            return authCodeField.keyPressed(keyCode, scanCode, modifiers);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (usernameField != null && usernameField.isFocused()) {
            return usernameField.charTyped(chr, modifiers);
        }
        if (authCodeField != null && authCodeField.isFocused()) {
            return authCodeField.charTyped(chr, modifiers);
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxScroll = Math.max(0, alts.size() * ALT_HEIGHT - (PANEL_HEIGHT - 150));
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int)(verticalAmount * 20)));
        return true;
    }
    
    private void loginWithAlt(Alt alt) {
        try {
            UUID uuid;
            String accessToken = "";
            
            if (alt.type == AltType.CRACKED) {
                uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + alt.username).getBytes());
            } else {
                uuid = UUID.randomUUID(); // Will be set by premium auth
                accessToken = alt.accessToken != null ? alt.accessToken : "";
            }
            
            Session newSession = new Session(alt.username, uuid, accessToken, 
                Optional.empty(), Optional.empty(), 
                alt.type == AltType.PREMIUM ? Session.AccountType.MSA : Session.AccountType.LEGACY);
            
            ((MinecraftClientAccessor) this.client).setSession(newSession);
            
            setStatus("§aLogged in as: " + alt.username, new Color(100, 255, 100).getRGB());
            
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    this.client.execute(() -> this.client.setScreen(parent));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
            
        } catch (Exception e) {
            e.printStackTrace();
            setStatus("§cFailed to login", new Color(255, 100, 100).getRGB());
        }
    }
    
    private void setStatus(String message, int color) {
        this.statusMessage = message;
        this.statusColor = color;
        this.statusTime = System.currentTimeMillis();
    }
    
    private void saveAlts() {
        // TODO: Save to config file
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
    
    public static class Alt {
        public String username;
        public AltType type;
        public String accessToken;
        
        public Alt(String username, AltType type, String accessToken) {
            this.username = username;
            this.type = type;
            this.accessToken = accessToken;
        }
    }
    
    public enum AltType {
        CRACKED, PREMIUM
    }
}
