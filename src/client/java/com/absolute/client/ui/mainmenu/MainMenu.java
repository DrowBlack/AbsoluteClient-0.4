package com.absolute.client.ui.mainmenu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import com.absolute.client.util.RenderUtil2;
import com.absolute.client.ui.altmanager.SimpleAltManager;
import com.absolute.client.ui.SnowParticleSystem;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainMenu extends Screen {
    private Button singleplayerButton;
    private Button multiplayerButton;
    private Button altmanagerButton;
    private CombinedButton optionsQuitButton;
    
    private final String title = "1.21.4";
    private final String[] asciiArt = {
        "   ___   __         __     __       ",
        "  / _ | / /  ___ __/ /__  / /____ ",
        " / __ |/ _ \\(_-</ _  / _ \\/ __/ -_)",
        "/_/ |_/_.__/___/\\_,_/\\___/\\__/\\__/ ",
        "                    ___   __      __        ",
        "                   / _ | / /__  / /  ___ _ ",
        "                  / __ |/ / _ \\/ _ \\/ _ `/",
        "                 /_/ |_/_/ .__/_//_/\\_,_/ ",
        "                        /_/               "
    };
    
    private int shakeTime = 0;
    private float shakeOffsetY = 0f;
    
    private List<Particle> particles = new ArrayList<>();
    private Random random = new Random();
    private SnowParticleSystem snowSystem;

    public MainMenu() {
        super(Text.literal("Custom Main Menu"));
        initParticles();
    }
    
    private void initParticles() {
        for (int i = 0; i < 50; i++) { // Reduced from 100 to 50
            particles.add(new Particle(random));
        }
    }

    @Override
    protected void init() {
        int buttonWidth = 200;
        int buttonHeight = 30;
        
        singleplayerButton = new Button("Singleplayer", 0, 0, buttonWidth, buttonHeight);
        multiplayerButton = new Button("Multiplayer", 0, 0, buttonWidth, buttonHeight);
        altmanagerButton = new Button("Alt Manager", 0, 0, buttonWidth, buttonHeight);
        optionsQuitButton = new CombinedButton(0, 0, buttonWidth, buttonHeight, "Options", "Quit");
        
        snowSystem = new SnowParticleSystem(this.width, this.height);
        
        particles.clear();
        for (int i = 0; i < 50; i++) { // Reduced from 100 to 50
            particles.add(new Particle(random, this.width, this.height));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, new Color(0, 0, 0, 255).getRGB());
        
        for (Particle particle : particles) {
            particle.update(this.width, this.height);
            particle.render(context);
        }
        
        int asciiX = 10;
        int asciiY = 10;
        
        for (int i = 0; i < asciiArt.length; i++) {
            float progress = (float) i / asciiArt.length;
            int color = getGradientColor(progress);
            context.drawText(this.textRenderer, asciiArt[i], asciiX, asciiY + (i * 9), color, false);
        }
        
        if (shakeTime > 0) {
            shakeTime--;
            shakeOffsetY = (float)(Math.sin(shakeTime * 0.5) * 3);
        } else {
            shakeOffsetY = 0f;
        }

        float titleBaseY = this.height / 5f;
        float titleY = titleBaseY + shakeOffsetY;
        float titleX = this.width / 2f;
        
        context.getMatrices().push();
        context.getMatrices().translate(titleX, titleY, 0);
        context.getMatrices().scale(3f, 3f, 1f);
        context.drawText(this.textRenderer, title, -(this.textRenderer.getWidth(title) / 2), 0, 
            getAnimatedGradientColor(), true);
        context.getMatrices().pop();

        float titleHeight = 20;
        int spacing = 12;
        int buttonWidth = 200;
        int buttonHeight = 30;
        float buttonsStartY = titleBaseY + titleHeight + spacing * 2;
        int centerX = this.width / 2 - buttonWidth / 2;

        singleplayerButton.x = centerX;
        singleplayerButton.y = (int)buttonsStartY;
        
        multiplayerButton.x = centerX;
        multiplayerButton.y = (int)(buttonsStartY + buttonHeight + spacing);
        
        altmanagerButton.x = centerX;
        altmanagerButton.y = (int)(buttonsStartY + 2 * (buttonHeight + spacing));
        
        optionsQuitButton.x = centerX;
        optionsQuitButton.y = (int)(buttonsStartY + 3 * (buttonHeight + spacing));
        optionsQuitButton.width = buttonWidth;

        singleplayerButton.render(context, mouseX, mouseY, delta);
        multiplayerButton.render(context, mouseX, mouseY, delta);
        altmanagerButton.render(context, mouseX, mouseY, delta);
        optionsQuitButton.render(context, mouseX, mouseY, delta);
    }
    
    private int getGradientColor(float progress) {
        int r = (int)(100 + progress * 155);
        int g = (int)(200 - progress * 100);
        int b = (int)(255);
        return new Color(r, g, b, 255).getRGB();
    }

    private int getAnimatedGradientColor() {
        float time = (System.currentTimeMillis() % 4000L) / 4000f;
        int hue1 = 180;
        int hue2 = 280;
        float hue = hue1 + (hue2 - hue1) * time;
        return Color.HSBtoRGB(hue / 360f, 0.8f, 1.0f);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float titleX = this.width / 2f - this.textRenderer.getWidth(title) / 2f;
        float titleY = this.height / 5f;
        if (mouseX >= titleX && mouseX <= titleX + this.textRenderer.getWidth(title) && 
            mouseY >= titleY && mouseY <= titleY + 20) {
            shakeTime = 20;
            return true;
        }

        if (singleplayerButton.isHovered(mouseX, mouseY)) {
            this.client.setScreen(new SelectWorldScreen(this));
            return true;
        }
        
        if (multiplayerButton.isHovered(mouseX, mouseY)) {
            this.client.setScreen(new MultiplayerScreen(this));
            return true;
        }
        
        if (altmanagerButton.isHovered(mouseX, mouseY)) {
            this.client.setScreen(new SimpleAltManager(this));
            return true;
        }
        
        if (optionsQuitButton.isOptionHovered(mouseX, mouseY)) {
            this.client.setScreen(new OptionsScreen(this, client.options));
            return true;
        }
        
        if (optionsQuitButton.isQuitHovered(mouseX, mouseY)) {
            this.client.scheduleStop();
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    private class Particle {
        float x, y, vx, vy, size, alpha, targetAlpha, hue, life;
        
        Particle(Random random) {
            this(random, 800, 600);
        }
        
        Particle(Random random, int screenWidth, int screenHeight) {
            this.x = random.nextFloat() * screenWidth;
            this.y = random.nextFloat() * screenHeight;
            this.vx = (random.nextFloat() - 0.5f) * 0.3f;
            this.vy = (random.nextFloat() - 0.5f) * 0.3f;
            this.size = random.nextFloat() * 1.5f + 0.5f; // Smaller: 0.5-2 instead of 1-4
            this.alpha = 0;
            this.targetAlpha = random.nextFloat() * 0.6f + 0.2f;
            this.hue = random.nextFloat() * 60 + 180;
            this.life = random.nextFloat();
        }
        
        void update(int screenWidth, int screenHeight) {
            x += vx;
            y += vy;
            life += 0.005f;
            
            if (alpha < targetAlpha) {
                alpha = Math.min(targetAlpha, alpha + 0.02f);
            }
            
            if (x < -10) x = screenWidth + 10;
            if (x > screenWidth + 10) x = -10;
            if (y < -10) y = screenHeight + 10;
            if (y > screenHeight + 10) y = -10;
        }
        
        void render(DrawContext context) {
            float pulse = (float)(Math.sin(life * 2) * 0.2 + 0.8);
            float currentAlpha = alpha * pulse;
            
            int rgb = Color.HSBtoRGB(hue / 360f, 0.7f, 1.0f);
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            
            int color = new Color(r, g, b, (int)(currentAlpha * 255)).getRGB();
            float glowSize = size * 2;
            int glowColor = new Color(r, g, b, (int)(currentAlpha * 100)).getRGB();
            
            context.fill((int)(x - glowSize/2), (int)(y - glowSize/2), 
                        (int)(x + glowSize/2), (int)(y + glowSize/2), glowColor);
            context.fill((int)(x - size/2), (int)(y - size/2), 
                        (int)(x + size/2), (int)(y + size/2), color);
        }
    }

    private class Button {
        final String name;
        int x, y, width, height;
        private float hoverAnim = 0f;
        private float scale = 1f;

        Button(String name, int x, int y, int width, int height) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        void render(DrawContext context, int mouseX, int mouseY, float delta) {
            boolean hovered = isHovered(mouseX, mouseY);
            float animSpeed = 0.04f;
            
            if (hovered) {
                hoverAnim = Math.min(1f, hoverAnim + animSpeed);
                scale = Math.min(1.02f, scale + animSpeed * 0.5f);
            } else {
                hoverAnim = Math.max(0f, hoverAnim - animSpeed);
                scale = Math.max(1f, scale - animSpeed * 0.5f);
            }

            int baseColor = new Color(35, 35, 35).getRGB();
            int hoverColor = new Color(55, 55, 55).getRGB();
            int bgColor = blendColors(baseColor, hoverColor, hoverAnim);
            int outlineColor = new Color(60, 60, 60, 180).getRGB();

            context.getMatrices().push();
            context.getMatrices().translate(x + width / 2f, y + height / 2f, 0);
            context.getMatrices().scale(scale, scale, 1);
            context.getMatrices().translate(-(x + width / 2f), -(y + height / 2f), 0);

            RenderUtil2.drawRoundedRect(context, x, y, width, height, 4, bgColor);
            RenderUtil2.drawRoundedRectOutline(context, x, y, width, height, 4, 1, outlineColor);
            context.drawCenteredTextWithShadow(textRenderer, name, x + width / 2, 
                y + (height - 8) / 2, Color.WHITE.getRGB());

            context.getMatrices().pop();
        }

        boolean isHovered(double mouseX, double mouseY) {
            return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        }
    }

    private class CombinedButton {
        int x, y, width, height;
        final String leftName, rightName;
        private float leftHoverAnim = 0f, rightHoverAnim = 0f;
        private float leftScale = 1f, rightScale = 1f;

        CombinedButton(int x, int y, int width, int height, String leftName, String rightName) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.leftName = leftName;
            this.rightName = rightName;
        }

        void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int buttonGap = 2, halfWidth = width / 2, shrink = 4;
            boolean leftHovered = isOptionHovered(mouseX, mouseY);
            boolean rightHovered = isQuitHovered(mouseX, mouseY);
            float animSpeed = 0.04f;
            
            if (leftHovered) {
                leftHoverAnim = Math.min(1f, leftHoverAnim + animSpeed);
                leftScale = Math.min(1.02f, leftScale + animSpeed * 0.5f);
            } else {
                leftHoverAnim = Math.max(0f, leftHoverAnim - animSpeed);
                leftScale = Math.max(1f, leftScale - animSpeed * 0.5f);
            }
            
            if (rightHovered) {
                rightHoverAnim = Math.min(1f, rightHoverAnim + animSpeed);
                rightScale = Math.min(1.02f, rightScale + animSpeed * 0.5f);
            } else {
                rightHoverAnim = Math.max(0f, rightHoverAnim - animSpeed);
                rightScale = Math.max(1f, rightScale - animSpeed * 0.5f);
            }

            int baseColor = new Color(35, 35, 35).getRGB();
            int hoverColor = new Color(55, 55, 55).getRGB();
            int outlineColor = new Color(60, 60, 60, 180).getRGB();
            int buttonWidth = halfWidth - shrink;
            
            int leftX = x + buttonGap;
            int leftBg = blendColors(baseColor, hoverColor, leftHoverAnim);
            context.getMatrices().push();
            context.getMatrices().translate(leftX + buttonWidth / 2f, y + height / 2f, 0);
            context.getMatrices().scale(leftScale, leftScale, 1);
            context.getMatrices().translate(-(leftX + buttonWidth / 2f), -(y + height / 2f), 0);
            RenderUtil2.drawRoundedRect(context, leftX, y, buttonWidth, height, 4, leftBg);
            RenderUtil2.drawRoundedRectOutline(context, leftX, y, buttonWidth, height, 4, 1, outlineColor);
            context.drawCenteredTextWithShadow(textRenderer, leftName, leftX + buttonWidth / 2, 
                y + (height - 8) / 2, Color.WHITE.getRGB());
            context.getMatrices().pop();

            int rightX = x + halfWidth + buttonGap;
            int rightBg = blendColors(baseColor, hoverColor, rightHoverAnim);
            context.getMatrices().push();
            context.getMatrices().translate(rightX + buttonWidth / 2f, y + height / 2f, 0);
            context.getMatrices().scale(rightScale, rightScale, 1);
            context.getMatrices().translate(-(rightX + buttonWidth / 2f), -(y + height / 2f), 0);
            RenderUtil2.drawRoundedRect(context, rightX, y, buttonWidth, height, 4, rightBg);
            RenderUtil2.drawRoundedRectOutline(context, rightX, y, buttonWidth, height, 4, 1, outlineColor);
            context.drawCenteredTextWithShadow(textRenderer, rightName, rightX + buttonWidth / 2, 
                y + (height - 8) / 2, Color.WHITE.getRGB());
            context.getMatrices().pop();
        }

        boolean isOptionHovered(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + width / 2 - 1 && mouseY >= y && mouseY <= y + height;
        }

        boolean isQuitHovered(double mouseX, double mouseY) {
            return mouseX > x + width / 2 + 1 && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        }
    }

    private int blendColors(int c1, int c2, float ratio) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        return ((int)(a1 + (a2 - a1) * ratio) << 24) | ((int)(r1 + (r2 - r1) * ratio) << 16) | 
               ((int)(g1 + (g2 - g1) * ratio) << 8) | (int)(b1 + (b2 - b1) * ratio);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, new Color(0, 0, 0, 255).getRGB());
    }
}
