package com.absolute.client.ui;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.settings.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ClickGUI extends Screen {
    private final List<Frame> frames = new ArrayList<>();
    private final ThemeMenu themeMenu = new ThemeMenu();
    private final List<SnowParticle> snowParticles = new ArrayList<>();
    private final List<ParticleEffect> particles = new ArrayList<>();
    private boolean snowEnabled = false;
    private boolean particlesEnabled = false;
    private long lastParticleSpawn = 0;
    private long lastSnowSpawn = 0;
    private float openAnimation = 0f;
    private long animationStartTime = 0;
    private int backgroundColor = 0xFF800080;
    private HudEditorButton hudEditorButton;
    private TetrisPanel tetrisPanel;
    private SnakePanel snakePanel;
    private TerminalButton terminalButton;
    private TerminalPanel terminalPanel;

    public ClickGUI() {
        super(Text.of(getThemeTitle()));
        int x = 20;
        for (Category category : Category.values()) {
            // Skip HUD category - only show in HUD Editor
            if (category != Category.HUD) {
                frames.add(new Frame(category, x, 20));
                x += 110;
            }
        }
        
        // Initialize with just a few snow particles
        for (int i = 0; i < 5; i++) {
            snowParticles.add(new SnowParticle(this.width, this.height));
        }
        
        // Enable snow by default
        this.snowEnabled = true;
        this.lastSnowSpawn = System.currentTimeMillis();
        
        // Start animation
        this.animationStartTime = System.currentTimeMillis();
        
        // Initialize HUD Editor button
        this.hudEditorButton = new HudEditorButton(10, this.height - 30, 100, 20);
        
        // Initialize Tetris panel (even smaller size)
        this.tetrisPanel = new TetrisPanel(this.width - 140, 20, 130, 280);
        
        // Initialize Snake panel (next to Tetris, smaller size)
        this.snakePanel = new SnakePanel(this.width - 270, 20, 120, 260);
        
        // Initialize Terminal button (bottom-right corner)
        this.terminalButton = new TerminalButton(this.width - 120, this.height - 30, 100, 20);
        
        // Initialize Terminal panel
        this.terminalPanel = new TerminalPanel(100, 100, 600, 400);
    }

    private static String getThemeTitle() {
        Theme currentTheme = ThemeManager.getCurrentTheme();
        return currentTheme.getName() + " ClickGUI";
    }
    
    @Override
    protected void init() {
        super.init();
        // Update HUD Editor button position with correct screen dimensions
        this.hudEditorButton = new HudEditorButton(10, this.height - 30, 100, 20);
        
        // Update Tetris panel position (even smaller size)
        this.tetrisPanel = new TetrisPanel(this.width - 140, 20, 130, 280);
        
        // Update Snake panel position (smaller size)
        this.snakePanel = new SnakePanel(this.width - 270, 20, 120, 260);
        
        // Update Terminal button position
        this.terminalButton = new TerminalButton(this.width - 120, this.height - 30, 100, 20);
        
        // Update Terminal panel (keep existing instance to preserve state)
        if (this.terminalPanel == null) {
            this.terminalPanel = new TerminalPanel(100, 100, 600, 400);
        }
    }

    public void setSnowEnabled(boolean enabled) {
        this.snowEnabled = enabled;
    }

    public void setParticlesEnabled(boolean enabled) {
        this.particlesEnabled = enabled;
        if (!enabled) {
            particles.clear();
        }
    }

    public void setThemeColor(int color) {
        // Update all frames' theme color
        for (Frame frame : frames) {
            frame.setThemeColor(color);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Update animation
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - animationStartTime;
        openAnimation = Math.min(1.0f, elapsed / 300.0f); // 300ms animation
        
        // Gradient background with fade-in animation
        int bgAlpha = (int)(0x88 * openAnimation);
        context.fillGradient(0, 0, this.width, this.height, (bgAlpha << 24) | 0x000000, (bgAlpha << 24) | 0x000000);

        // Update and render snow particles
        if (snowEnabled) {
            // Ã–lÃ¼ parÃ§acÄ±klarÄ± kaldÄ±r
            snowParticles.removeIf(p -> !p.isAlive());
            
            // Kademeli olarak yeni kar taneleri ekle (her 300ms'de 1-2 tane)
            if (currentTime - lastSnowSpawn > 300 && snowParticles.size() < 50) {
                int toAdd = Math.min(2, 50 - snowParticles.size());
                for (int i = 0; i < toAdd; i++) {
                    snowParticles.add(new SnowParticle(this.width, this.height));
                }
                lastSnowSpawn = currentTime;
            }
            
            for (SnowParticle particle : snowParticles) {
                particle.update(this.height);
                int baseColor = particle.getColor();
                int alpha = (int)(particle.getAlpha() * 255);
                int color = (alpha << 24) | (baseColor & 0xFFFFFF);
                
                float size = particle.getSize();
                context.fill((int)particle.getX(), (int)particle.getY(), 
                           (int)(particle.getX() + size), 
                           (int)(particle.getY() + size), color);
            }
        }

        // Update and render particle effects
        if (particlesEnabled) {
            long time = System.currentTimeMillis();
            if (time - lastParticleSpawn > 50) {
                particles.add(new ParticleEffect(this.width, this.height));
                lastParticleSpawn = time;
            }
            
            particles.removeIf(p -> !p.isAlive());
            
            for (ParticleEffect particle : particles) {
                particle.update();
                int baseColor = particle.getColor();
                int alpha = (int)(particle.getAlpha() * openAnimation * 255);
                int color = (alpha << 24) | (baseColor & 0xFFFFFF);
                
                float size = particle.getSize();
                context.fill((int)particle.getX(), (int)particle.getY(), 
                           (int)(particle.getX() + size), 
                           (int)(particle.getY() + size), color);
            }
        }

        // Render frames on top
        for (Frame frame : frames) {
            frame.render(context, mouseX, mouseY, delta);
            frame.updatePosition(mouseX, mouseY);
        }
        
        // Render theme menu on top
        themeMenu.render(context, mouseX, mouseY);
        
        // Render HUD Editor button
        if (hudEditorButton != null) {
            hudEditorButton.render(context, mouseX, mouseY, delta);
        }
        
        // Update and render Tetris panel
        if (tetrisPanel != null) {
            tetrisPanel.updatePosition(mouseX, mouseY);
            tetrisPanel.render(context, mouseX, mouseY, delta);
        }
        
        // Update and render Snake panel
        if (snakePanel != null) {
            snakePanel.updatePosition(mouseX, mouseY);
            snakePanel.render(context, mouseX, mouseY, delta);
        }
        
        // Render Terminal button
        if (terminalButton != null) {
            terminalButton.render(context, mouseX, mouseY, delta);
        }
        
        // Render Terminal panel (on top of everything)
        if (terminalPanel != null && terminalPanel.isVisible()) {
            terminalPanel.updatePosition(mouseX, mouseY);
            terminalPanel.render(context, mouseX, mouseY, delta);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Terminal panel click (check first if visible)
        if (terminalPanel != null && terminalPanel.isVisible() && terminalPanel.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        
        // Terminal button click
        if (terminalButton != null && terminalButton.mouseClicked(mouseX, mouseY, button)) {
            if (terminalPanel != null) {
                terminalPanel.toggle();
            }
            return true;
        }
        
        // HUD Editor button click
        if (hudEditorButton != null && hudEditorButton.mouseClicked(mouseX, mouseY, button)) {
            client.setScreen(new com.absolute.client.hud.core.HudEditorScreen());
            return true;
        }
        
        // Tetris panel click
        if (tetrisPanel != null && tetrisPanel.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        
        // Snake panel click
        if (snakePanel != null && snakePanel.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        
        // Theme menu click
        if (themeMenu.isVisible()) {
            return themeMenu.mouseClicked(mouseX, mouseY, button);
        }
        
        for (Frame frame : frames) {
            if (frame.mouseClicked(mouseX, mouseY, button)) return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        // Terminal panel mouse release
        if (terminalPanel != null && terminalPanel.isVisible() && terminalPanel.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        
        // Tetris panel mouse release
        if (tetrisPanel != null) {
            tetrisPanel.mouseReleased(mouseX, mouseY, button);
        }
        
        // Snake panel mouse release
        if (snakePanel != null) {
            snakePanel.mouseReleased(mouseX, mouseY, button);
        }
        
        for (Frame frame : frames) {
            frame.mouseReleased(mouseX, mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        // Terminal panel scroll
        if (terminalPanel != null && terminalPanel.isVisible() && terminalPanel.mouseScrolled(mouseX, mouseY, verticalAmount)) {
            return true;
        }
        
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Terminal panel key input (check first if visible)
        if (terminalPanel != null && terminalPanel.isVisible() && terminalPanel.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        
        // Tetris panel key input
        if (tetrisPanel != null && tetrisPanel.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        
        // Snake panel key input
        if (snakePanel != null && snakePanel.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        
        for (Frame frame : frames) {
            if (frame.keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean charTyped(char chr, int modifiers) {
        // Terminal panel character input
        if (terminalPanel != null && terminalPanel.isVisible() && terminalPanel.charTyped(chr, modifiers)) {
            return true;
        }
        
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        super.close();
        com.absolute.client.module.impl.client.ClickGuiModule clickGui = (com.absolute.client.module.impl.client.ClickGuiModule) ModuleManager.INSTANCE.getModules().stream().filter(m -> m instanceof com.absolute.client.module.impl.client.ClickGuiModule).findFirst().orElse(null);
        if (clickGui != null) clickGui.disable();
    }

    private class Frame {
        // ... (Frame logic is fine, but we need to verify ModuleButton uses dynamic height in render loop if we change it)
        // Actually, ModuleButton.render iterates components. We need to check ModuleButton.getHeight and render loop.
        
        // Wait, I can't easily replace just 'ModuleButton' logic without Context.
        // I will replace ModuleButton and Component classes entirely.
        
        private final Category category;
        private int x, y, width, height;
        private int dragX, dragY;
        private boolean dragging, open;
        private final List<ModuleButton> buttons = new ArrayList<>();
        private int themeColor = 0xFF800080;

        public Frame(Category category, int x, int y) {
            this.category = category;
            this.x = x;
            this.y = y;
            this.width = 100;
            this.height = 16;
            this.open = true;
            this.dragging = false;

            int offset = height;
            for (Module module : ModuleManager.INSTANCE.getModulesByCategory(category)) {
                buttons.add(new ModuleButton(module, this, offset));
                offset += 16;
            }
        }

        public void setThemeColor(int color) {
            this.themeColor = color;
        }

        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            // Get current theme color dynamically (supports animated themes like Rainbow)
            int color = ThemeManager.getCurrentThemeColor();
            this.themeColor = color; // Update stored color
            
            // Header
            context.fill(x, y, x + width, y + height, 0xFF000000);
            drawBorder(context, x, y, width, height, color);
            context.drawText(textRenderer, category.name, x + 4, y + 4, color, false);
            context.drawText(textRenderer, open ? "-" : "+", x + width - 12, y + 4, color, false);

            if (open) {
                int offset = height;
                for (ModuleButton button : buttons) {
                    button.offset = offset;
                    button.render(context, mouseX, mouseY, delta);
                    offset += button.getHeight();
                }
                drawBorder(context, x, y + height, width, offset - height, color);
            }
        }
        
        private void drawBorder(DrawContext context, int x, int y, int width, int height, int color) {
            context.fill(x, y, x + width, y + 1, color);
            context.fill(x, y + height - 1, x + width, y + height, color);
            context.fill(x, y, x + 1, y + height, color);
            context.fill(x + width - 1, y, x + width, y + height, color);
        }

        public void updatePosition(int mouseX, int mouseY) {
            if (dragging) {
                x = mouseX - dragX;
                y = mouseY - dragY;
            }
        }

        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (isHovered(mouseX, mouseY)) {
                if (button == 0) {
                    dragging = true;
                    dragX = (int) mouseX - x;
                    dragY = (int) mouseY - y;
                    return true;
                } else if (button == 1) {
                    open = !open;
                    return true;
                }
            }
            if (open) {
                for (ModuleButton moduleButton : buttons) {
                    if (moduleButton.mouseClicked(mouseX, mouseY, button)) return true;
                }
            }
            return false;
        }
        
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (open) {
                for (ModuleButton moduleButton : buttons) {
                    if (moduleButton.keyPressed(keyCode, scanCode, modifiers)) return true;
                }
            }
            return false;
        }

        public void mouseReleased(double mouseX, double mouseY, int button) {
            dragging = false;
            if (open) {
                for (ModuleButton moduleButton : buttons) {
                    moduleButton.mouseReleased(mouseX, mouseY, button);
                }
            }
        }

        public boolean isHovered(double mouseX, double mouseY) {
            return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        }
    }

    private class ModuleButton {
        private final Module module;
        private final Frame parent;
        private int offset;
        private boolean open;
        private final List<Component> components = new ArrayList<>();
        private float animationProgress = 0f;
        private long lastTime = 0;

        public ModuleButton(Module module, Frame parent, int offset) {
            this.module = module;
            this.parent = parent;
            this.offset = offset;
            this.open = false;

            components.add(new BindComponent(module, this, 16));
            int settingOffset = 32;
            for (Setting<?> setting : module.getSettings()) {
                if (setting instanceof BooleanSetting) {
                    components.add(new BooleanComponent((BooleanSetting) setting, this, settingOffset));
                } else if (setting instanceof ModeSetting) {
                    components.add(new ModeComponent((ModeSetting) setting, this, settingOffset));
                } else if (setting instanceof NumberSetting) {
                    components.add(new NumberComponent((NumberSetting) setting, this, settingOffset));
                } else if (setting instanceof ColorSetting) {
                    components.add(new ColorComponent((ColorSetting) setting, this, settingOffset));
                } else if (setting instanceof StringSetting) {
                    components.add(new StringComponent((StringSetting) setting, this, settingOffset));
                } else if (setting instanceof ButtonSetting) {
                    components.add(new ButtonComponent((ButtonSetting) setting, this, settingOffset));
                }
                // We won't increment settingOffset here because we calculate it dynamically now
                // Wait, logic check: in render() we recalculate offset based on heights.
                // In constructor we pass an initial offset.
                // The BindComponent has 16.
                // The next has 32.
                // If we rely on render() to layout, the 'offset' passed to constructor is less critical, 
                // BUT ModuleButton.render loop logic:
                /*
                for (Component comp : components) {
                    comp.offset = compOffset;
                    ...
                    compOffset += comp.getHeight();
                }
                */
                // So constructor offsets are overridden.
                // But we must ensure 'settingOffset' increment logic is correct if used elsewhere? 
                // It seems unused inside the loop except for passing to constructor.
                // So adding it is fine.
            }
        }

        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = parent.x;
            int y = parent.y + offset;
            int width = parent.width;
            
            long time = System.currentTimeMillis();
            if (lastTime == 0) lastTime = time;
            long diff = time - lastTime;
            lastTime = time;
            
            float speed = 0.01f * diff;
            if (open) animationProgress = Math.min(1.0f, animationProgress + speed);
            else animationProgress = Math.max(0.0f, animationProgress - speed);

            int activeColor = parent.themeColor;
            context.fill(x, y, x + width, y + 16, module.isEnabled() ? (activeColor & 0x00FFFFFF) | 0x99000000 : 0x99000000);
            context.drawText(textRenderer, module.getName(), x + 4, y + 4, module.isEnabled() ? 0xFFFFFFFF : 0xFFAAAAAA, false);

            if (animationProgress > 0) {
                int compOffset = 16;
                double totalCompHeight = 0;
                for (Component comp : components) totalCompHeight += comp.getHeight();
                
                double expandedHeight = totalCompHeight * animationProgress;
                
                for (Component comp : components) {
                    comp.offset = compOffset;
                    if (compOffset < 16 + expandedHeight) {
                        comp.render(context, mouseX, mouseY, delta);
                    }
                    compOffset += comp.getHeight();
                }
            }
        }

        public int getHeight() {
            double totalCompHeight = 0;
            for (Component comp : components) totalCompHeight += comp.getHeight();
            return 16 + (int)(totalCompHeight * animationProgress);
        }

        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = parent.x;
            int y = parent.y + offset;
            if (mouseX >= x && mouseX <= x + parent.width && mouseY >= y && mouseY <= y + 16) {
                if (button == 0) {
                    module.toggle();
                    return true;
                } else if (button == 1) {
                    // Right-click: Show volume menu for MusicPlayer
                    if (module instanceof com.absolute.client.module.impl.client.MusicPlayerModule) {
                        com.absolute.client.module.impl.client.MusicPlayerModule musicModule = 
                            (com.absolute.client.module.impl.client.MusicPlayerModule) module;
                        
                        // Create a simple volume selection screen
                        net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
                        mc.setScreen(new VolumeScreen(musicModule, ClickGUI.this));
                        return true;
                    }
                    
                    if (module instanceof com.absolute.client.module.impl.render.Xray || module instanceof com.absolute.client.module.impl.render.BlockESP) {
                        net.minecraft.client.MinecraftClient.getInstance().setScreen(new BlockSelectionScreen(module, ClickGUI.this));
                        return true;
                    }
                    if (!components.isEmpty()) {
                        open = !open;
                        return true;
                    }
                }
            }
            if (open) {
                for (Component comp : components) {
                    if (comp.mouseClicked(mouseX, mouseY, button)) return true;
                }
            }
            return false;
        }
        
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (open) {
                for (Component comp : components) {
                    if (comp.keyPressed(keyCode, scanCode, modifiers)) return true;
                }
            }
            return false;
        }

        public void mouseReleased(double mouseX, double mouseY, int button) {
            if (open) {
                for (Component comp : components) {
                    comp.mouseReleased(mouseX, mouseY, button);
                }
            }
        }
    }

    private abstract class Component {
        protected final Setting<?> setting;
        protected final ModuleButton parent;
        protected int offset;

        public Component(Setting<?> setting, ModuleButton parent, int offset) {
            this.setting = setting;
            this.parent = parent;
            this.offset = offset;
        }

        public abstract void render(DrawContext context, int mouseX, int mouseY, float delta);
        public abstract boolean mouseClicked(double mouseX, double mouseY, int button);
        public void mouseReleased(double mouseX, double mouseY, int button) {}
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) { return false; }
        public boolean charTyped(char chr, int modifiers) { return false; }
        public int getHeight() { return 16; }
    }

    private class ColorComponent extends Component {
        private final ColorSetting colorSetting;
        private boolean expanded;
        private boolean draggingR, draggingG, draggingB;

        public ColorComponent(ColorSetting setting, ModuleButton parent, int offset) {
            super(setting, parent, offset);
            this.colorSetting = setting;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int width = parent.parent.width;
            int themeColor = parent.parent.themeColor;
            
            context.fill(x, y, x + width, y + 16, 0x99111111);
            
            // Trim text to fit
            String displayText = textRenderer.trimToWidth(colorSetting.getName(), width - 20);
            context.drawText(textRenderer, displayText, x + 4, y + 4, 0xFFAAAAAA, false);
            
            // Draw color preview box with theme color border
            int boxX = x + width - 14;
            int boxY = y + 2;
            int boxW = 12;
            int boxH = 12;
            context.fill(boxX, boxY, boxX + boxW, boxY + boxH, colorSetting.getRGB());
            // Draw border with theme color
            context.fill(boxX, boxY, boxX + boxW, boxY + 1, themeColor);
            context.fill(boxX, boxY + boxH - 1, boxX + boxW, boxY + boxH, themeColor);
            context.fill(boxX, boxY, boxX + 1, boxY + boxH, themeColor);
            context.fill(boxX + boxW - 1, boxY, boxX + boxW, boxY + boxH, themeColor);

            if (expanded) {
                int rgb = colorSetting.getRGB();
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                if (draggingR) r = getValue(mouseX, x, width);
                if (draggingG) g = getValue(mouseX, x, width);
                if (draggingB) b = getValue(mouseX, x, width);
                
                if (draggingR || draggingG || draggingB) {
                    colorSetting.setColor((0xFF << 24) | (r << 16) | (g << 8) | b);
                }

                drawSlider(context, x, y + 16, width, r, 0xFFFF0000, "R");
                drawSlider(context, x, y + 32, width, g, 0xFF00FF00, "G");
                drawSlider(context, x, y + 48, width, b, 0xFF0000FF, "B");
            }
        }
        
        private int getValue(double mouseX, int x, int width) {
            double percent = (mouseX - (x + 4)) / (width - 8);
            if (percent < 0) percent = 0;
            if (percent > 1) percent = 1;
            return (int)(255 * percent);
        }
        
        private void drawSlider(DrawContext context, int x, int y, int width, int value, int color, String label) {
            int themeColor = parent.parent.themeColor;
            context.fill(x, y, x + width, y + 16, 0x99000000);
            
            // Trim text to fit
            String displayText = textRenderer.trimToWidth(label + ": " + value, width - 44);
            context.drawText(textRenderer, displayText, x + 4, y + 4, 0xFFCCCCCC, false);
            
            double percent = value / 255.0;
            int barWidth = width - 40;
            context.fill(x + 36, y + 6, x + 36 + barWidth, y + 10, 0x55555555);
            context.fill(x + 36, y + 6, x + 36 + (int)(barWidth * percent), y + 10, themeColor);
        }

        @Override
        public int getHeight() {
            return expanded ? 64 : 16;
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int width = parent.parent.width;
            
            if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + 16) {
                if (button == 1) { // Right click to expand
                    expanded = !expanded;
                    return true;
                }
            }
            
            if (expanded) {
                // Check sliders
                if (isHoveredSlider(mouseX, mouseY, x, y + 16, width)) { draggingR = true; return true; }
                if (isHoveredSlider(mouseX, mouseY, x, y + 32, width)) { draggingG = true; return true; }
                if (isHoveredSlider(mouseX, mouseY, x, y + 48, width)) { draggingB = true; return true; }
            }
            return false;
        }
        
        private boolean isHoveredSlider(double mouseX, double mouseY, int x, int y, int width) {
            return mouseX >= x + 36 && mouseX <= x + width - 4 && mouseY >= y && mouseY <= y + 16;
        }

        @Override
        public void mouseReleased(double mouseX, double mouseY, int button) {
            draggingR = draggingG = draggingB = false;
        }
    }

    private class BooleanComponent extends Component {
        private final BooleanSetting boolSetting;

        public BooleanComponent(BooleanSetting setting, ModuleButton parent, int offset) {
            super(setting, parent, offset);
            this.boolSetting = setting;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int width = parent.parent.width;
            
            context.fill(x, y, x + width, y + 16, 0x99111111);
            
            // Trim text to fit
            String displayText = textRenderer.trimToWidth(boolSetting.getName(), width - 20);
            context.drawText(textRenderer, displayText, x + 4, y + 4, 0xFFAAAAAA, false);
            
            // Draw border manual
            int bx = x + width - 14;
            int by = y + 2;
            int bw = 12;
            int bh = 12;
            int borderColor = parent.parent.themeColor;
            
            context.fill(bx, by, bx + bw, by + 1, borderColor);
            context.fill(bx, by + bh - 1, bx + bw, by + bh, borderColor);
            context.fill(bx, by, bx + 1, by + bh, borderColor);
            context.fill(bx + bw - 1, by, bx + bw, by + bh, borderColor);
            
            if (boolSetting.getValue()) {
                 context.fill(x + width - 12, y + 4, x + width - 4, y + 12, borderColor);
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            if (mouseX >= x && mouseX <= x + parent.parent.width && mouseY >= y && mouseY <= y + 16 && button == 0) {
                boolSetting.toggle();
                return true;
            }
            return false;
        }
    }

    private class ModeComponent extends Component {
        private final ModeSetting modeSetting;
        private boolean open = false;
        private float animationProgress = 0f;
        private long lastTime = 0;
        private boolean customColorExpanded = false;
        private boolean draggingR, draggingG, draggingB;

        public ModeComponent(ModeSetting setting, ModuleButton parent, int offset) {
            super(setting, parent, offset);
            this.modeSetting = setting;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int width = parent.parent.width;
            
            // Update animation
            long time = System.currentTimeMillis();
            if (lastTime == 0) lastTime = time;
            long diff = time - lastTime;
            lastTime = time;
            
            float speed = 0.01f * diff;
            if (open) animationProgress = Math.min(1.0f, animationProgress + speed);
            else animationProgress = Math.max(0.0f, animationProgress - speed);
            
            context.fill(x, y, x + width, y + 16, 0x99111111);
            
            // Trim text to fit within panel width (already done below)
            String fullText = modeSetting.getName() + ": " + modeSetting.getValue();
            String displayText = textRenderer.trimToWidth(fullText, width - 12);
            context.drawText(textRenderer, displayText, x + 4, y + 4, 0xFFAAAAAA, false);
            
            // Render expanded options if Theme setting
            if (modeSetting.getName().equals("Theme") && animationProgress > 0) {
                List<String> modes = modeSetting.getModes();
                
                for (int i = 0; i < modes.size(); i++) {
                    String mode = modes.get(i);
                    int itemY = y + 16 + (i * 16);
                    
                    // Calculate animation offset - items slide down
                    float itemProgress = Math.max(0, animationProgress - (i * 0.08f));
                    if (itemProgress <= 0) continue;
                    
                    int displayY = (int)(itemY - (16 * (1 - itemProgress)));
                    
                    // Hover effect
                    boolean hovered = mouseX >= x && mouseX <= x + width && 
                                    mouseY >= displayY && mouseY <= displayY + 16;
                    
                    if (hovered) {
                        context.fill(x + 1, displayY, x + width - 1, displayY + 16, 0x44FFFFFF);
                    }
                    
                    // Theme color indicator
                    Theme theme = ThemeManager.getTheme(mode);
                    int themeColor = theme != null ? (theme.isAnimated() ? theme.getAnimatedColor() : theme.getPrimaryColor()) : 0xFFFFFFFF;
                    context.fill(x + 3, displayY + 2, x + 8, displayY + 14, themeColor);
                    
                    // Mode name
                    context.drawText(textRenderer, mode, x + 12, displayY + 4, 0xFFFFFFFF, false);
                    
                    // If this is Custom and it's expanded, render sliders below it
                    if (mode.equals("Custom") && customColorExpanded) {
                        Theme customTheme = ThemeManager.getTheme("Custom");
                        if (customTheme != null) {
                            int rgb = customTheme.getPrimaryColor();
                            int r = (rgb >> 16) & 0xFF;
                            int g = (rgb >> 8) & 0xFF;
                            int b = rgb & 0xFF;

                            if (draggingR) r = getColorValue(mouseX, x, width);
                            if (draggingG) g = getColorValue(mouseX, x, width);
                            if (draggingB) b = getColorValue(mouseX, x, width);
                            
                            if (draggingR || draggingG || draggingB) {
                                customTheme.setPrimaryColor((0xFF << 24) | (r << 16) | (g << 8) | b);
                                if (modeSetting.getValue().equals("Custom")) {
                                    parent.parent.setThemeColor((0xFF << 24) | (r << 16) | (g << 8) | b);
                                }
                            }

                            int sliderY = displayY + 16;
                            drawColorSlider(context, x, sliderY, width, r, 0xFFFF0000, "R");
                            drawColorSlider(context, x, sliderY + 16, width, g, 0xFF00FF00, "G");
                            drawColorSlider(context, x, sliderY + 32, width, b, 0xFF0000FF, "B");
                        }
                    }
                }
            }
        }
        
        private int getColorValue(double mouseX, int x, int width) {
            double percent = (mouseX - (x + 4)) / (width - 8);
            if (percent < 0) percent = 0;
            if (percent > 1) percent = 1;
            return (int)(255 * percent);
        }
        
        private void drawColorSlider(DrawContext context, int x, int y, int width, int value, int color, String label) {
            int themeColor = parent.parent.themeColor;
            context.fill(x, y, x + width, y + 16, 0x99000000);
            
            // Trim text to fit
            String displayText = textRenderer.trimToWidth(label + ": " + value, width - 44);
            context.drawText(textRenderer, displayText, x + 4, y + 4, 0xFFCCCCCC, false);
            
            double percent = value / 255.0;
            int barWidth = width - 40;
            context.fill(x + 36, y + 6, x + 36 + barWidth, y + 10, 0x55555555);
            context.fill(x + 36, y + 6, x + 36 + (int)(barWidth * percent), y + 10, themeColor);
        }

        @Override
        public int getHeight() {
            if (modeSetting.getName().equals("Theme")) {
                List<String> modes = modeSetting.getModes();
                int totalHeight = modes.size() * 16;
                int baseHeight = 16 + (int)(totalHeight * animationProgress);
                
                // Add extra height for custom color picker if Custom is expanded
                if (customColorExpanded) {
                    baseHeight += 48; // R, G, B sliders
                }
                
                return baseHeight;
            }
            return 16;
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int width = parent.parent.width;
            
            if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + 16) {
                // Check if this is the Theme setting
                if (modeSetting.getName().equals("Theme")) {
                    if (button == 0) {
                        // Left click - cycle theme
                        modeSetting.cycle();
                        customColorExpanded = false;
                        return true;
                    } else if (button == 1) {
                        // Right click - expand/collapse
                        open = !open;
                        lastTime = 0;
                        return true;
                    }
                } else {
                    // Other mode settings - cycle on left click
                    if (button == 0) {
                        modeSetting.cycle();
                        return true;
                    }
                }
            }
            
            // Check if clicked on expanded items
            if (modeSetting.getName().equals("Theme") && open) {
                List<String> modes = modeSetting.getModes();
                
                for (int i = 0; i < modes.size(); i++) {
                    String mode = modes.get(i);
                    int itemY = y + 16 + (i * 16);
                    
                    float itemProgress = Math.max(0, animationProgress - (i * 0.08f));
                    if (itemProgress <= 0) continue;
                    
                    int displayY = (int)(itemY - (16 * (1 - itemProgress)));
                    
                    if (mouseX >= x && mouseX <= x + width && mouseY >= displayY && mouseY <= displayY + 16) {
                        if (button == 0) {
                            // Left click - select theme
                            modeSetting.setValue(mode);
                            customColorExpanded = false;
                            open = false;
                            lastTime = 0;
                            return true;
                        } else if (button == 1 && mode.equals("Custom")) {
                            // Right click on Custom - expand color picker
                            customColorExpanded = !customColorExpanded;
                            return true;
                        }
                    }
                    
                    // Check if clicked on custom color sliders
                    if (mode.equals("Custom") && customColorExpanded) {
                        int sliderY = displayY + 16;
                        if (isHoveredColorSlider(mouseX, mouseY, x, sliderY, width)) { draggingR = true; return true; }
                        if (isHoveredColorSlider(mouseX, mouseY, x, sliderY + 16, width)) { draggingG = true; return true; }
                        if (isHoveredColorSlider(mouseX, mouseY, x, sliderY + 32, width)) { draggingB = true; return true; }
                    }
                }
            }
            
            return false;
        }
        
        private boolean isHoveredColorSlider(double mouseX, double mouseY, int x, int y, int width) {
            return mouseX >= x + 36 && mouseX <= x + width - 4 && mouseY >= y && mouseY <= y + 16;
        }
        
        @Override
        public void mouseReleased(double mouseX, double mouseY, int button) {
            draggingR = draggingG = draggingB = false;
        }
    }

    private class NumberComponent extends Component {
        private final NumberSetting numSetting;
        private boolean dragging;
        private boolean collapsed = false; // FIXED: Varsayılan olarak AÇIK (sliderlar görünsün)

        public NumberComponent(NumberSetting setting, ModuleButton parent, int offset) {
            super(setting, parent, offset);
            this.numSetting = setting;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int width = parent.parent.width;

            if (dragging) {
                setValue(mouseX, x, width);
            }

            context.fill(x, y, x + width, y + 16, 0x99111111);
            
            // Trim text to fit
            String fullText = numSetting.getName() + ": " + String.format("%.2f", numSetting.getValue());
            String displayText = textRenderer.trimToWidth(fullText, width - 12);
            context.drawText(textRenderer, displayText, x + 4, y + 4, 0xFFAAAAAA, false);

            // Show slider if not collapsed
            if (!collapsed) {
                double sliderWidth = width - 8;
                double percent = (numSetting.getValue() - numSetting.getMin()) / (numSetting.getMax() - numSetting.getMin());
                int activeColor = parent.parent.themeColor;
                context.fill(x + 4, y + 14, x + width - 4, y + 15, (activeColor & 0x00FFFFFF) | 0x55000000);
                context.fill(x + 4, y + 14, x + 4 + (int)(sliderWidth * percent), y + 15, activeColor);
            }
        }

        private void setValue(double mouseX, int x, int width) {
            double percent = (mouseX - (x + 4)) / (width - 8);
            if (percent < 0) percent = 0;
            if (percent > 1) percent = 1;
            double val = numSetting.getMin() + (numSetting.getMax() - numSetting.getMin()) * percent;
            numSetting.setValue(val);
        }

        @Override
        public int getHeight() {
            if (collapsed) {
                return 0;
            }
            return 16;
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            
            if (button == 1) {
                collapsed = !collapsed;
                return true;
            }
            
            if (mouseX >= x && mouseX <= x + parent.parent.width && mouseY >= y && mouseY <= y + 16 && button == 0) {
                dragging = true;
                return true;
            }
            return false;
        }

        @Override
        public void mouseReleased(double mouseX, double mouseY, int button) {
            dragging = false;
        }
    }

    private class BindComponent extends Component {
        private final Module module;
        private boolean binding;

        public BindComponent(Module module, ModuleButton parent, int offset) {
            super(null, parent, offset);
            this.module = module;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int width = parent.parent.width;
            
            context.fill(x, y, x + width, y + 16, 0x99111111);
            
            String keyName = binding ? "..." : (module.getKey() == GLFW.GLFW_KEY_UNKNOWN ? "None" : GLFW.glfwGetKeyName(module.getKey(), 0));
            if (keyName == null) keyName = "Key " + module.getKey();
            if (binding) keyName = "Listening...";
            
            context.drawText(textRenderer, "Bind: " + keyName, x + 4, y + 4, 0xFFAAAAAA, false);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            if (mouseX >= x && mouseX <= x + parent.parent.width && mouseY >= y && mouseY <= y + 16 && button == 0) {
                binding = !binding;
                return true;
            }
            return false;
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (binding) {
                if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                    module.setKey(GLFW.GLFW_KEY_UNKNOWN);
                } else {
                    module.setKey(keyCode);
                }
                binding = false;
                return true;
            }
            return false;
        }
    }
    
    private class StringComponent extends Component {
        private final StringSetting stringSetting;
        private boolean editing = false;
        private String tempValue = "";
        private long cursorBlinkTime = 0;
        private int cursorPosition = 0;

        public StringComponent(StringSetting setting, ModuleButton parent, int offset) {
            super(setting, parent, offset);
            this.stringSetting = setting;
            this.tempValue = setting.getValue();
            this.cursorPosition = tempValue.length();
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int width = parent.parent.width;
            
            context.fill(x, y, x + width, y + 32, 0x99111111);
            
            // Trim text to fit
            String labelText = textRenderer.trimToWidth(stringSetting.getName() + ":", width - 12);
            context.drawText(textRenderer, labelText, x + 4, y + 4, 0xFFAAAAAA, false);
            
            // Input box
            int boxX = x + 4;
            int boxY = y + 16;
            int boxW = width - 8;
            int boxH = 12;
            
            int borderColor = editing ? 0xFF00FF00 : parent.parent.themeColor;
            context.fill(boxX, boxY, boxX + boxW, boxY + 1, borderColor);
            context.fill(boxX, boxY + boxH - 1, boxX + boxW, boxY + boxH, borderColor);
            context.fill(boxX, boxY, boxX + 1, boxY + boxH, borderColor);
            context.fill(boxX + boxW - 1, boxY, boxX + boxW, boxY + boxH, borderColor);
            
            context.fill(boxX + 1, boxY + 1, boxX + boxW - 1, boxY + boxH - 1, 0xFF000000);
            
            String displayText = editing ? tempValue : stringSetting.getValue();
            if (displayText.isEmpty() && !editing) {
                displayText = "Click to edit...";
            }
            
            // Calculate visible portion of text (scroll if needed)
            int maxWidth = boxW - 10;
            String visibleText = displayText;
            int textWidth = textRenderer.getWidth(visibleText);
            int scrollOffset = 0;
            
            if (editing && textWidth > maxWidth) {
                // Calculate cursor position in pixels
                String textBeforeCursor = tempValue.substring(0, Math.min(cursorPosition, tempValue.length()));
                int cursorX = textRenderer.getWidth(textBeforeCursor);
                
                // Scroll to keep cursor visible
                if (cursorX > maxWidth) {
                    scrollOffset = cursorX - maxWidth + 20;
                }
                
                // Find visible portion
                int startIndex = 0;
                int currentWidth = 0;
                for (int i = 0; i < visibleText.length(); i++) {
                    int charWidth = textRenderer.getWidth(String.valueOf(visibleText.charAt(i)));
                    if (currentWidth + charWidth > scrollOffset) {
                        startIndex = i;
                        break;
                    }
                    currentWidth += charWidth;
                }
                
                visibleText = visibleText.substring(startIndex);
                while (textRenderer.getWidth(visibleText) > maxWidth && visibleText.length() > 0) {
                    visibleText = visibleText.substring(0, visibleText.length() - 1);
                }
            } else if (!editing) {
                // Truncate if too long when not editing
                while (textRenderer.getWidth(visibleText) > maxWidth && visibleText.length() > 0) {
                    visibleText = visibleText.substring(0, visibleText.length() - 1);
                }
            }
            
            context.drawText(textRenderer, visibleText, boxX + 3, boxY + 2, editing ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            
            // Blinking cursor
            if (editing && System.currentTimeMillis() - cursorBlinkTime < 500) {
                String textBeforeCursor = tempValue.substring(0, Math.min(cursorPosition, tempValue.length()));
                int cursorX = boxX + 3 + textRenderer.getWidth(textBeforeCursor) - scrollOffset;
                if (cursorX >= boxX + 3 && cursorX <= boxX + boxW - 3) {
                    context.fill(cursorX, boxY + 2, cursorX + 1, boxY + 10, 0xFFFFFFFF);
                }
            }
            if (System.currentTimeMillis() - cursorBlinkTime > 1000) {
                cursorBlinkTime = System.currentTimeMillis();
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int boxX = x + 4;
            int boxY = y + 16;
            int boxW = parent.parent.width - 8;
            int boxH = 12;
            
            if (mouseX >= boxX && mouseX <= boxX + boxW && mouseY >= boxY && mouseY <= boxY + boxH && button == 0) {
                editing = !editing;
                if (editing) {
                    tempValue = stringSetting.getValue();
                    cursorPosition = tempValue.length();
                    cursorBlinkTime = System.currentTimeMillis();
                } else {
                    stringSetting.setValue(tempValue);
                }
                return true;
            }
            return false;
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (editing) {
                if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_ESCAPE) {
                    if (keyCode == GLFW.GLFW_KEY_ENTER) {
                        stringSetting.setValue(tempValue);
                    } else {
                        tempValue = stringSetting.getValue();
                    }
                    editing = false;
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                    if (cursorPosition > 0 && !tempValue.isEmpty()) {
                        tempValue = tempValue.substring(0, cursorPosition - 1) + 
                                   tempValue.substring(cursorPosition);
                        cursorPosition--;
                    }
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_DELETE) {
                    if (cursorPosition < tempValue.length()) {
                        tempValue = tempValue.substring(0, cursorPosition) + 
                                   tempValue.substring(cursorPosition + 1);
                    }
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_LEFT) {
                    if (cursorPosition > 0) {
                        cursorPosition--;
                    }
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_RIGHT) {
                    if (cursorPosition < tempValue.length()) {
                        cursorPosition++;
                    }
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_HOME) {
                    cursorPosition = 0;
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_END) {
                    cursorPosition = tempValue.length();
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_A && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                    // Select all (clear for simplicity)
                    tempValue = "";
                    cursorPosition = 0;
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_V && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                    // Paste from clipboard
                    String clipboard = GLFW.glfwGetClipboardString(MinecraftClient.getInstance().getWindow().getHandle());
                    if (clipboard != null) {
                        tempValue = tempValue.substring(0, cursorPosition) + clipboard + 
                                   tempValue.substring(cursorPosition);
                        cursorPosition += clipboard.length();
                    }
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_C && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                    // Copy to clipboard
                    GLFW.glfwSetClipboardString(MinecraftClient.getInstance().getWindow().getHandle(), tempValue);
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_X && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                    // Cut to clipboard
                    GLFW.glfwSetClipboardString(MinecraftClient.getInstance().getWindow().getHandle(), tempValue);
                    tempValue = "";
                    cursorPosition = 0;
                    return true;
                }
                return true;
            }
            return false;
        }

        @Override
        public boolean charTyped(char chr, int modifiers) {
            if (editing) {
                if (chr >= 32 && chr < 127) { // Printable ASCII
                    tempValue = tempValue.substring(0, cursorPosition) + chr + 
                               tempValue.substring(cursorPosition);
                    cursorPosition++;
                }
                return true;
            }
            return false;
        }

        @Override
        public int getHeight() {
            return 32; // Taller to accommodate input box
        }
    }
    
    private class ButtonComponent extends Component {
        private final ButtonSetting buttonSetting;
        
        public ButtonComponent(ButtonSetting setting, ModuleButton parent, int offset) {
            super(setting, parent, offset);
            this.buttonSetting = setting;
        }
        
        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int width = parent.parent.width;
            
            boolean hovered = mouseX >= x + 4 && mouseX <= x + width - 4 && 
                            mouseY >= y + 2 && mouseY <= y + 18;
            
            int buttonColor = hovered ? parent.parent.themeColor : 0xFF444444;
            context.fill(x + 4, y + 2, x + width - 4, y + 18, buttonColor);
            
            // Button text centered
            String text = buttonSetting.getName();
            int textWidth = textRenderer.getWidth(text);
            int textX = x + (width - textWidth) / 2;
            context.drawText(textRenderer, text, textX, y + 6, 0xFFFFFFFF, false);
        }
        
        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int width = parent.parent.width;
            
            if (mouseX >= x + 4 && mouseX <= x + width - 4 && 
                mouseY >= y + 2 && mouseY <= y + 18 && button == 0) {
                buttonSetting.click();
                return true;
            }
            return false;
        }
        
        @Override
        public int getHeight() {
            return 20;
        }
    }
    
    private class HudEditorButton {
        private final int x, y, width, height;
        
        public HudEditorButton(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
        
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            boolean hovered = isHovered(mouseX, mouseY);
            int bgColor = hovered ? 0xBB111111 : 0x99111111;
            int themeColor = ThemeManager.getCurrentThemeColor();
            
            context.fill(x, y, x + width, y + height, bgColor);
            drawBorder(context, x, y, width, height, themeColor);
            context.drawText(textRenderer, "HUD Editor", x + 5, y + 6, themeColor, true);
        }
        
        private void drawBorder(DrawContext context, int x, int y, int width, int height, int color) {
            context.fill(x, y, x + width, y + 1, color);
            context.fill(x, y + height - 1, x + width, y + height, color);
            context.fill(x, y, x + 1, y + height, color);
            context.fill(x + width - 1, y, x + width, y + height, color);
        }
        
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return button == 0 && isHovered(mouseX, mouseY);
        }
        
        private boolean isHovered(double mouseX, double mouseY) {
            return mouseX >= x && mouseX <= x + width && 
                   mouseY >= y && mouseY <= y + height;
        }
    }
    
    private class TerminalButton {
        private final int x, y, width, height;
        
        public TerminalButton(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
        
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            boolean hovered = isHovered(mouseX, mouseY);
            int bgColor = hovered ? 0xBB111111 : 0x99111111;
            int themeColor = ThemeManager.getCurrentThemeColor();
            
            context.fill(x, y, x + width, y + height, bgColor);
            drawBorder(context, x, y, width, height, themeColor);
            context.drawText(textRenderer, "Terminal", x + 5, y + 6, themeColor, true);
        }
        
        private void drawBorder(DrawContext context, int x, int y, int width, int height, int color) {
            context.fill(x, y, x + width, y + 1, color);
            context.fill(x, y + height - 1, x + width, y + height, color);
            context.fill(x, y, x + 1, y + height, color);
            context.fill(x + width - 1, y, x + width, y + height, color);
        }
        
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return button == 0 && isHovered(mouseX, mouseY);
        }
        
        private boolean isHovered(double mouseX, double mouseY) {
            return mouseX >= x && mouseX <= x + width && 
                   mouseY >= y && mouseY <= y + height;
        }
    }
    
    private class TerminalPanel {
        private int x, y, width, height;
        private int dragX, dragY;
        private boolean dragging;
        private boolean visible;
        private float openAnimation = 0f;
        private long animationStartTime = 0;
        private static TerminalSimulator sharedSimulator = null; // Shared across all instances
        private static final int TITLE_BAR_HEIGHT = 20;
        private static final int ANIMATION_DURATION = 200; // 200ms animation
        
        public TerminalPanel(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.dragging = false;
            this.visible = false;
            this.openAnimation = 0f;
            
            // Initialize shared simulator only once
            if (sharedSimulator == null) {
                sharedSimulator = new TerminalSimulator();
            }
        }
        
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            if (!visible && openAnimation <= 0) return;
            
            // Update animation
            if (visible && openAnimation < 1.0f) {
                long currentTime = System.currentTimeMillis();
                if (animationStartTime == 0) {
                    animationStartTime = currentTime;
                }
                long elapsed = currentTime - animationStartTime;
                openAnimation = Math.min(1.0f, elapsed / (float)ANIMATION_DURATION);
            } else if (!visible && openAnimation > 0) {
                long currentTime = System.currentTimeMillis();
                if (animationStartTime == 0) {
                    animationStartTime = currentTime;
                }
                long elapsed = currentTime - animationStartTime;
                openAnimation = Math.max(0f, 1.0f - (elapsed / (float)ANIMATION_DURATION));
            }
            
            // Apply animation scale
            int animHeight = (int)(height * openAnimation);
            if (animHeight <= 0) return;
            
            int themeColor = ThemeManager.getCurrentThemeColor();
            
            // Draw panel background with animation
            context.fill(x, y, x + width, y + animHeight, 0xDD000000);
            drawBorder(context, x, y, width, animHeight, themeColor);
            
            // Draw title bar
            context.fill(x, y, x + width, y + TITLE_BAR_HEIGHT, 0x99000000);
            drawBorder(context, x, y, width, TITLE_BAR_HEIGHT, themeColor);
            context.drawText(textRenderer, "Terminal", x + 5, y + 5, themeColor, true);
            
            // Draw close button
            drawCloseButton(context, x + width - 17, y + 4, 12, themeColor);
            
            // Render terminal simulator in content area
            sharedSimulator.render(context, x, y + TITLE_BAR_HEIGHT, width, height - TITLE_BAR_HEIGHT, textRenderer);
        }
        
        private void drawBorder(DrawContext context, int x, int y, int width, int height, int color) {
            context.fill(x, y, x + width, y + 1, color);
            context.fill(x, y + height - 1, x + width, y + height, color);
            context.fill(x, y, x + 1, y + height, color);
            context.fill(x + width - 1, y, x + width, y + height, color);
        }
        
        private void drawCloseButton(DrawContext context, int x, int y, int size, int color) {
            // Draw X
            context.fill(x + 2, y + 2, x + 3, y + size - 2, color);
            context.fill(x + size - 3, y + 2, x + size - 2, y + size - 2, color);
            context.fill(x + 4, y + 4, x + 5, y + size - 4, color);
            context.fill(x + size - 5, y + 4, x + size - 4, y + size - 4, color);
        }
        
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (!visible) return false;
            
            if (button == 0) {
                // Check close button
                if (isHoveredCloseButton(mouseX, mouseY)) {
                    visible = false;
                    return true;
                }
                
                // Check title bar for dragging
                if (isHoveredTitleBar(mouseX, mouseY) && !isHoveredCloseButton(mouseX, mouseY)) {
                    dragging = true;
                    dragX = (int) mouseX - x;
                    dragY = (int) mouseY - y;
                    return true;
                }
            }
            
            return false;
        }
        
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            if (dragging) {
                dragging = false;
                return true;
            }
            return false;
        }
        
        public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
            if (!visible) return false;
            
            // Check if mouse is over panel
            if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
                sharedSimulator.handleScroll(amount);
                return true;
            }
            
            return false;
        }
        
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (!visible) return false;
            
            // Handle Escape to close
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                visible = false;
                return true;
            }
            
            sharedSimulator.handleKeyPress(keyCode);
            return true;
        }
        
        public boolean charTyped(char chr, int modifiers) {
            if (!visible) return false;
            
            sharedSimulator.handleCharTyped(chr);
            return true;
        }
        
        public void toggle() {
            visible = !visible;
            animationStartTime = 0; // Reset animation timer
        }
        
        public boolean isVisible() {
            return visible;
        }
        
        public void updatePosition(int mouseX, int mouseY) {
            if (dragging) {
                x = mouseX - dragX;
                y = mouseY - dragY;
                
                // Constrain to screen boundaries
                x = Math.max(0, Math.min(x, ClickGUI.this.width - width));
                y = Math.max(0, Math.min(y, ClickGUI.this.height - height));
            }
        }
        
        private boolean isHoveredTitleBar(double mouseX, double mouseY) {
            return mouseX >= x && mouseX <= x + width && 
                   mouseY >= y && mouseY <= y + TITLE_BAR_HEIGHT;
        }
        
        private boolean isHoveredCloseButton(double mouseX, double mouseY) {
            int closeX = x + width - 17;
            int closeY = y + 4;
            return mouseX >= closeX && mouseX <= closeX + 12 && 
                   mouseY >= closeY && mouseY <= closeY + 12;
        }
    }
    
    private class TerminalSimulator {
        private final List<String> outputLines;
        private final List<String> commandHistory;
        private static java.util.Map<String, String> waypoints = null; // Shared waypoints
        private String currentInput;
        private int historyIndex;
        private int scrollOffset;
        private long lastCursorBlink;
        private boolean cursorVisible;
        private int maxVisibleLines;
        private int currentLogoIndex;
        private int cursorPosition; // Cursor position in currentInput
        private int selectionStart = -1; // Selection start position (-1 = no selection)
        private int selectionEnd = -1; // Selection end position
        private long sessionStartTime; // Track when terminal was first created
        
        private static final int LINE_HEIGHT = 12;
        private static final int CURSOR_BLINK_PERIOD = 1000;
        private static final int CYAN = 0xFF00FFFF;
        private static final int WHITE = 0xFFFFFFFF;
        private static final int GREEN = 0xFF00FF00;
        
        // All 21 ASCII logos
        private static final String[][] ASCII_LOGOS = {
            // Logo 1: Arch Linux (default)
            {
                "      /\\      ",
                "     /  \\     ",
                "    /\\   \\    ",
                "   /      \\   ",
                "  /   ,,   \\  ",
                " /   |  |  -\\ ",
                "/_-''    ''-_\\"
            },
            // Logo 2: Saturn
            {
                "       ___     ",
                "   ---'   '--- ",
                "  /           \\",
                " |    ( )      |",
                "  \\___________/",
                "   ---.___.--- ",
                "              "
            },
            // Logo 3: Tux (Linux Penguin)
            {
                "    .--.    ",
                "   |o_o |   ",
                "   |:_/ |   ",
                "  //   \\ \\  ",
                " (|     | ) ",
                "/'\\_   _/`\\",
                "\\___)=(___/"
            },
            // Logo 4: Debian
            {
                "  _____   ",
                " /  __ \\  ",
                "|  /    | ",
                "|  \\___-  ",
                "-_        ",
                "  --_     ",
                "          "
            },
            // Logo 5: Ubuntu
            {
                "         _     ",
                "     ---(_)    ",
                " _/  ---  \\_   ",
                "(_) |   |  (_) ",
                "  \\  --- _/    ",
                "     ---(_)    ",
                "               "
            },
            // Logo 6: Fedora
            {
                "      _____    ",
                "     /   __)\\  ",
                "     |  /  \\ \\ ",
                "  ___|  |__/ / ",
                " / (_    _)_/  ",
                "/ /  |  |      ",
                "\\ \\__/  |      "
            },
            // Logo 7: Gentoo
            {
                "  _-----_   ",
                " (       \\  ",
                " \\    0   \\ ",
                "  \\        )",
                "  /      _/ ",
                " (     _-   ",
                " \\____-     "
            },
            // Logo 8: Manjaro
            {
                " ||||||||| ||",
                " ||||||||| ||",
                " ||||      ||",
                " |||| |||| ||",
                " |||| |||| ||",
                " |||| |||| ||",
                " |||| |||| ||"
            },
            // Logo 9: Kali Linux
            {
                "      __      ",
                "  ,.  \\  \\    ",
                " (\\ \\  \\ /    ",
                "  \\ \\  /      ",
                "   \\ \\/       ",
                "    \\/        ",
                "              "
            },
            // Logo 10: OpenSUSE
            {
                "  _______   ",
                " /  ___  \\  ",
                "|  /   \\  | ",
                "|  \\___/  | ",
                " \\_______/  ",
                "   _____    ",
                "            "
            },
            // Logo 11: Absolute Client (special)
            {
                "     _    ____  ____   ___  _    _   _ _____ _____ ",
                "    / \\  | __ )/ ___| / _ \\| |  | | | |_   _| ____|",
                "   / _ \\ |  _ \\\\___ \\| | | | |  | | | | | | |  _|  ",
                "  / ___ \\| |_) |___) | |_| | |__| |_| | | | | |___ ",
                " /_/   \\_\\____/|____/ \\___/|_____\\___/  |_| |_____|",
                "                                                    ",
                "           >> MINECRAFT HACKED CLIENT <<            "
            },
            // Logo 12: CentOS
            {
                "   ____  ___  ",
                "  / ___||__ \\ ",
                " | |       ) |",
                " | |      / / ",
                " | |___  / /_ ",
                "  \\____|____|",
                "             "
            },
            // Logo 13: Red Hat
            {
                "      .---.   ",
                "     /     \\  ",
                "    | .   . | ",
                "    |  \\_/  | ",
                "     \\     /  ",
                "      '---'   ",
                "              "
            },
            // Logo 14: Alpine Linux
            {
                "       /\\      ",
                "      /  \\     ",
                "     / /\\ \\    ",
                "    / /  \\ \\   ",
                "   /_/    \\_\\  ",
                "              ",
                "              "
            },
            // Logo 15: FreeBSD
            {
                "   /\\___/\\   ",
                "  (  o.o  )  ",
                "   > ^ <     ",
                "  /|   |\\    ",
                " (_|   |_)   ",
                "             ",
                "             "
            },
            // Logo 16: Slackware
            {
                "   ________   ",
                "  /  ____  \\  ",
                " |  /    \\  | ",
                " | |      | | ",
                " | |      | | ",
                " |  \\____/  | ",
                "  \\_______/   "
            },
            // Logo 17: Void Linux
            {
                "    _______   ",
                "    \\___  /   ",
                "     /  /     ",
                "    /  /      ",
                "   /__/       ",
                "              ",
                "              "
            },
            // Logo 18: NixOS
            {
                "  \\\\  \\\\ //  ",
                " ==\\\\__\\\\/ // ",
                "   //   \\\\//  ",
                "==//     //== ",
                " //\\\\___//    ",
                "// /\\\\  \\\\==  ",
                "  // \\\\  \\\\   "
            },
            // Logo 19: Solus
            {
                "    ______    ",
                "   / ____ \\   ",
                "  | |    | |  ",
                "  | |____| |  ",
                "   \\______/   ",
                "              ",
                "              "
            },
            // Logo 20: Elementary OS
            {
                "    _____     ",
                "   /  _  \\    ",
                "  /  /_\\  \\   ",
                " /    |    \\  ",
                "/_____|_____\\ ",
                "              ",
                "              "
            },
            // Logo 21: Pop!_OS
            {
                " ______  ___  ",
                "|  _ \\ \\/ _ \\ ",
                "| |_) | | | |",
                "|  __/| |_| |",
                "|_|    \\___/ ",
                "             ",
                "             "
            }
        };
        
        private static final String[] SYSTEM_INFO = {
            "OS: Arch Linux x86_64",
            "Kernel: 6.6.10-arch1-1",
            "Packages: 1337 (pacman)",
            "Shell: bash 5.2.21",
            "DE: KDE Plasma 5.27.10",
            "Theme: Breeze Dark",
            "Font: Hack Nerd Font 11",
            "Uptime: 2 hours, 34 mins",
            "Memory: 2.1 GiB / 16.0 GiB",
            "Resolution: 1920x1080"
        };
        
        public TerminalSimulator() {
            this.outputLines = new ArrayList<>();
            this.commandHistory = new ArrayList<>();
            this.currentInput = "";
            this.historyIndex = -1;
            this.scrollOffset = 0;
            this.lastCursorBlink = System.currentTimeMillis();
            this.cursorVisible = true;
            this.cursorPosition = 0;
            this.maxVisibleLines = 20;
            this.currentLogoIndex = 0; // Default to Arch Linux
            this.sessionStartTime = System.currentTimeMillis(); // Track session start
            
            // Initialize waypoints only once
            if (waypoints == null) {
                waypoints = new java.util.HashMap<>();
                // Add some default waypoints
                waypoints.put("Home", "100, 64, 200");
                waypoints.put("Base", "500, 70, -300");
                waypoints.put("Mine", "-250, 12, 450");
            }
            
            initializeSystemInfo();
        }
        
        private long getSessionStartTime() {
            return sessionStartTime;
        }
        
        private void initializeSystemInfo() {
            // Add ASCII art using current logo
            String[] asciiArt = ASCII_LOGOS[currentLogoIndex];
            for (String line : asciiArt) {
                outputLines.add(line);
            }
            
            outputLines.add(""); // Empty line
            
            // Add system info
            for (String line : SYSTEM_INFO) {
                outputLines.add(line);
            }
            
            outputLines.add(""); // Empty line
        }
        
        public void render(DrawContext context, int x, int y, int width, int height, net.minecraft.client.font.TextRenderer textRenderer) {
            if (textRenderer == null || context == null) return;
            
            // Update cursor blink
            updateCursorBlink();
            
            // Calculate max visible lines
            maxVisibleLines = getMaxVisibleLines(height);
            
            // Render output lines
            int totalLines = outputLines.size();
            int startLine = Math.max(0, totalLines - maxVisibleLines - scrollOffset);
            int endLine = Math.min(totalLines, startLine + maxVisibleLines);
            
            int renderY = y + 5;
            for (int i = startLine; i < endLine; i++) {
                String line = outputLines.get(i);
                int color = WHITE;
                
                // Color ASCII art and labels in cyan
                // ASCII art is at the beginning of output, system info lines contain ":"
                if (line.contains(":") || (!line.isEmpty() && !line.startsWith("user@") && i < 20)) {
                    color = CYAN;
                }
                
                context.drawText(textRenderer, line, x + 5, renderY, color, false);
                renderY += LINE_HEIGHT;
            }
            
            // Render command prompt
            String prompt = getCurrentPrompt();
            int themeColor = ThemeManager.getCurrentThemeColor();
            context.drawText(textRenderer, prompt, x + 5, renderY, themeColor, false);
            
            // Render current input
            int inputX = x + 5 + textRenderer.getWidth(prompt) + 5;
            context.drawText(textRenderer, currentInput, inputX, renderY, WHITE, false);
            
            // Render cursor at cursor position
            if (cursorVisible) {
                String beforeCursor = currentInput.substring(0, cursorPosition);
                int cursorX = inputX + textRenderer.getWidth(beforeCursor);
                context.drawText(textRenderer, "|", cursorX, renderY, WHITE, false);
            }
        }
        
        private String getCurrentPrompt() {
            // Get current time
            java.time.LocalTime time = java.time.LocalTime.now();
            String timeStr = String.format("%02d:%02d", time.getHour(), time.getMinute());
            return "user@arch ~ " + timeStr + " $ ";
        }
        
        private void updateCursorBlink() {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastCursorBlink >= CURSOR_BLINK_PERIOD / 2) {
                cursorVisible = !cursorVisible;
                lastCursorBlink = currentTime;
            }
        }
        
        private int getMaxVisibleLines(int height) {
            return (height - 40) / LINE_HEIGHT; // Leave space for prompt
        }
        
        public void handleCharTyped(char chr) {
            // Only accept printable characters
            if (chr >= 32 && chr <= 126) {
                // Delete selected text first if any
                if (selectionStart >= 0 && selectionEnd >= 0) {
                    int start = Math.min(selectionStart, selectionEnd);
                    int end = Math.max(selectionStart, selectionEnd);
                    String before = currentInput.substring(0, start);
                    String after = currentInput.substring(end);
                    currentInput = before + after;
                    cursorPosition = start;
                    selectionStart = -1;
                    selectionEnd = -1;
                }
                
                // Insert character at cursor position
                String before = currentInput.substring(0, cursorPosition);
                String after = currentInput.substring(cursorPosition);
                currentInput = before + chr + after;
                cursorPosition++;
            }
        }
        
        public void handleKeyPress(int keyCode) {
            // Check for Ctrl+A (select all)
            if (keyCode == GLFW.GLFW_KEY_A && (GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS || 
                                                GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS)) {
                // Select all text
                if (!currentInput.isEmpty()) {
                    selectionStart = 0;
                    selectionEnd = currentInput.length();
                }
                return;
            }
            
            // Check for Ctrl+C (copy)
            if (keyCode == GLFW.GLFW_KEY_C && (GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS || 
                                                GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS)) {
                // Copy selected text or all text
                if (selectionStart >= 0 && selectionEnd >= 0) {
                    int start = Math.min(selectionStart, selectionEnd);
                    int end = Math.max(selectionStart, selectionEnd);
                    String selected = currentInput.substring(start, end);
                    GLFW.glfwSetClipboardString(client.getWindow().getHandle(), selected);
                } else if (!currentInput.isEmpty()) {
                    GLFW.glfwSetClipboardString(client.getWindow().getHandle(), currentInput);
                }
                return;
            }
            
            // Check for Ctrl+X (cut)
            if (keyCode == GLFW.GLFW_KEY_X && (GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS || 
                                                GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS)) {
                // Cut selected text
                if (selectionStart >= 0 && selectionEnd >= 0) {
                    int start = Math.min(selectionStart, selectionEnd);
                    int end = Math.max(selectionStart, selectionEnd);
                    String selected = currentInput.substring(start, end);
                    GLFW.glfwSetClipboardString(client.getWindow().getHandle(), selected);
                    // Remove selected text
                    String before = currentInput.substring(0, start);
                    String after = currentInput.substring(end);
                    currentInput = before + after;
                    cursorPosition = start;
                    selectionStart = -1;
                    selectionEnd = -1;
                }
                return;
            }
            
            // Check for Ctrl+V (paste)
            if (keyCode == GLFW.GLFW_KEY_V && (GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS || 
                                                GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS)) {
                // Delete selected text first if any
                if (selectionStart >= 0 && selectionEnd >= 0) {
                    int start = Math.min(selectionStart, selectionEnd);
                    int end = Math.max(selectionStart, selectionEnd);
                    String before = currentInput.substring(0, start);
                    String after = currentInput.substring(end);
                    currentInput = before + after;
                    cursorPosition = start;
                    selectionStart = -1;
                    selectionEnd = -1;
                }
                
                // Paste from clipboard
                String clipboard = GLFW.glfwGetClipboardString(client.getWindow().getHandle());
                if (clipboard != null && !clipboard.isEmpty()) {
                    // Insert clipboard content at cursor position
                    String before = currentInput.substring(0, cursorPosition);
                    String after = currentInput.substring(cursorPosition);
                    currentInput = before + clipboard + after;
                    cursorPosition += clipboard.length();
                }
                return;
            }
            
            // Clear selection on any key press (except Ctrl combinations)
            boolean isCtrlPressed = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS || 
                                    GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
            if (!isCtrlPressed && keyCode != GLFW.GLFW_KEY_LEFT_CONTROL && keyCode != GLFW.GLFW_KEY_RIGHT_CONTROL) {
                selectionStart = -1;
                selectionEnd = -1;
            }
            
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                // Remove character before cursor
                if (cursorPosition > 0) {
                    String before = currentInput.substring(0, cursorPosition - 1);
                    String after = currentInput.substring(cursorPosition);
                    currentInput = before + after;
                    cursorPosition--;
                }
            } else if (keyCode == GLFW.GLFW_KEY_DELETE) {
                // Remove character at cursor
                if (cursorPosition < currentInput.length()) {
                    String before = currentInput.substring(0, cursorPosition);
                    String after = currentInput.substring(cursorPosition + 1);
                    currentInput = before + after;
                }
            } else if (keyCode == GLFW.GLFW_KEY_LEFT) {
                // Move cursor left
                if (cursorPosition > 0) {
                    cursorPosition--;
                }
            } else if (keyCode == GLFW.GLFW_KEY_RIGHT) {
                // Move cursor right
                if (cursorPosition < currentInput.length()) {
                    cursorPosition++;
                }
            } else if (keyCode == GLFW.GLFW_KEY_HOME) {
                // Move cursor to start
                cursorPosition = 0;
            } else if (keyCode == GLFW.GLFW_KEY_END) {
                // Move cursor to end
                cursorPosition = currentInput.length();
            } else if (keyCode == GLFW.GLFW_KEY_ENTER) {
                // Process command
                if (!currentInput.trim().isEmpty()) {
                    processCommand(currentInput.trim());
                    commandHistory.add(currentInput.trim());
                }
                currentInput = "";
                cursorPosition = 0;
                historyIndex = -1;
                
                // Auto-scroll to bottom if already at bottom
                if (scrollOffset == 0) {
                    scrollOffset = 0;
                }
            } else if (keyCode == GLFW.GLFW_KEY_UP) {
                // Navigate to previous command
                if (!commandHistory.isEmpty()) {
                    if (historyIndex == -1) {
                        historyIndex = commandHistory.size() - 1;
                    } else if (historyIndex > 0) {
                        historyIndex--;
                    }
                    if (historyIndex >= 0 && historyIndex < commandHistory.size()) {
                        currentInput = commandHistory.get(historyIndex);
                        cursorPosition = currentInput.length();
                    }
                }
            } else if (keyCode == GLFW.GLFW_KEY_DOWN) {
                // Navigate to next command
                if (!commandHistory.isEmpty() && historyIndex != -1) {
                    historyIndex++;
                    if (historyIndex >= commandHistory.size()) {
                        historyIndex = -1;
                        currentInput = "";
                        cursorPosition = 0;
                    } else {
                        currentInput = commandHistory.get(historyIndex);
                        cursorPosition = currentInput.length();
                    }
                }
            }
        }
        
        public void handleScroll(double amount) {
            int totalLines = outputLines.size();
            int maxScroll = Math.max(0, totalLines - maxVisibleLines);
            
            scrollOffset -= (int) amount;
            scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));
        }
        
        private void processCommand(String command) {
            // Add command to output
            addOutput(getCurrentPrompt() + command);
            
            // Execute command
            executeCommand(command);
        }
        
        private void executeCommand(String command) {
            String[] parts = command.split(" ");
            String cmd = parts[0].toLowerCase();
            
            switch (cmd) {
                case "help":
                    addOutput("Available commands:");
                    addOutput("");
                    addOutput("Temel Kontrol:");
                    addOutput("  help              - Show this help message");
                    addOutput("  t <module>        - Toggle module on/off");
                    addOutput("  bind <mod> <key>  - Bind module to key");
                    addOutput("  say <message>     - Send chat message");
                    addOutput("");
                    addOutput("SavaÅŸ ve Oyuncu:");
                    addOutput("  friend add <name> - Add friend");
                    addOutput("  friend del <name> - Remove friend");
                    addOutput("  kill              - Kill yourself");
                    addOutput("");
                    addOutput("Hareket ve DÃ¼nya:");
                    addOutput("  clear             - Clear terminal");
                    addOutput("  panic             - Disable all modules");
                    addOutput("  desktop           - Show desktop view");
                    addOutput("  waypoint / wp     - Manage waypoints");
                    addOutput("");
                    addOutput("Sistem KomutlarÄ±:");
                    addOutput("  ps                - Show processes");
                    addOutput("  whoami            - Show current user");
                    addOutput("  uname [-a]        - Show system info");
                    addOutput("  date              - Show current date");
                    addOutput("  uptime            - Show system uptime");
                    addOutput("  free              - Show memory usage");
                    addOutput("  ping <host>       - Ping a host");
                    addOutput("");
                    addOutput("EÄŸlence:");
                    addOutput("  cowsay <msg>      - Cow says message");
                    addOutput("  banner            - Show client banner");
                    addOutput("  games             - Show mini games");
                    addOutput("  joke              - Random joke");
                    addOutput("  matrix            - Enter the Matrix");
                    addOutput("  hack              - Hacker simulator");
                    addOutput("");
                    addOutput("DiÄŸer:");
                    addOutput("  echo <text>       - Echo text back");
                    addOutput("  neofetch          - Display system info");
                    addOutput("  neofetch logo <n> - Change logo (1-21 or 'absolute')");
                    addOutput("  modules / mods    - List all modules");
                    addOutput("  info              - Client & player info");
                    addOutput("  ascii <type>      - Show ASCII art");
                    addOutput("  calc <expr>       - Calculator");
                    addOutput("  time              - Show current time");
                    addOutput("  weather           - Weather forecast");
                    addOutput("  theme <1-5>       - Change GUI theme");
                    addOutput("  ai / chat <msg>   - Chat with AI (Ollama)");
                    addOutput("");
                    addOutput("ğŸ’¡ AI kullanmak iÃ§in Ollama'yÄ± yÃ¼kleyin:");
                    addOutput("   1. https://ollama.com adresinden indirin");
                    addOutput("   2. Terminal: ollama pull llama3.2");
                    addOutput("   3. Terminal: ollama serve");
                    break;
                    
                case "clear":
                    outputLines.clear();
                    initializeSystemInfo();
                    scrollOffset = 0;
                    break;
                    
                case "echo":
                    if (parts.length > 1) {
                        // Join all parts after "echo"
                        String text = command.substring(5);
                        addOutput(text);
                    } else {
                        addOutput("");
                    }
                    break;
                    
                case "neofetch":
                    // Check if this is "neofetch logo <n>" or "neofetch logo absolute"
                    if (parts.length >= 3 && parts[1].equalsIgnoreCase("logo")) {
                        if (parts[2].equalsIgnoreCase("absolute")) {
                            // Show Absolute Client logo
                            currentLogoIndex = 10; // Index 10 is Absolute Client
                            addOutput("Logo changed to Absolute Client");
                            addOutput("");
                            for (String line : ASCII_LOGOS[10]) {
                                addOutput(line);
                            }
                            addOutput("");
                            addOutput("Client: Absolute Client v1.0.0");
                            addOutput("Minecraft: 1.21.1");
                            addOutput("Modules: " + ModuleManager.INSTANCE.getModules().size());
                            addOutput("Author: Absolute Team");
                            addOutput("Status: Premium Edition");
                            addOutput("");
                        } else {
                            try {
                                int logoNum = Integer.parseInt(parts[2]);
                                if (logoNum >= 1 && logoNum <= 21) {
                                    currentLogoIndex = logoNum - 1;
                                    addOutput("Logo changed to #" + logoNum);
                                    addOutput("");
                                    for (String line : ASCII_LOGOS[currentLogoIndex]) {
                                        addOutput(line);
                                    }
                                    addOutput("");
                                    for (String line : SYSTEM_INFO) {
                                        addOutput(line);
                                    }
                                    addOutput("");
                                } else {
                                    addOutput("Invalid logo number. Use 1-21 or 'absolute'");
                                }
                            } catch (NumberFormatException e) {
                                addOutput("Invalid logo number. Use 1-21 or 'absolute'");
                            }
                        }
                    } else {
                        // Regular neofetch - display system info with current logo
                        addOutput("");
                        for (String line : ASCII_LOGOS[currentLogoIndex]) {
                            addOutput(line);
                        }
                        addOutput("");
                        for (String line : SYSTEM_INFO) {
                            addOutput(line);
                        }
                        addOutput("");
                    }
                    break;
                
                case "t":
                    // Toggle module
                    if (parts.length > 1) {
                        String moduleName = parts[1];
                        Module foundModule = null;
                        for (Module m : ModuleManager.INSTANCE.getModules()) {
                            if (m.getName().equalsIgnoreCase(moduleName)) {
                                foundModule = m;
                                break;
                            }
                        }
                        if (foundModule != null) {
                            foundModule.toggle();
                            addOutput("Module " + foundModule.getName() + " is now " + (foundModule.isEnabled() ? "enabled" : "disabled"));
                        } else {
                            addOutput("Module not found: " + moduleName);
                        }
                    } else {
                        addOutput("Usage: t <module>");
                    }
                    break;
                
                case "bind":
                    // Bind module to key
                    if (parts.length > 2) {
                        String moduleName = parts[1];
                        String keyName = parts[2].toUpperCase();
                        Module foundModule = null;
                        for (Module m : ModuleManager.INSTANCE.getModules()) {
                            if (m.getName().equalsIgnoreCase(moduleName)) {
                                foundModule = m;
                                break;
                            }
                        }
                        if (foundModule != null) {
                            try {
                                int keyCode = GLFW.class.getField("GLFW_KEY_" + keyName).getInt(null);
                                foundModule.setKey(keyCode);
                                addOutput("Module " + foundModule.getName() + " bound to key " + keyName);
                            } catch (Exception e) {
                                addOutput("Invalid key: " + keyName);
                            }
                        } else {
                            addOutput("Module not found: " + moduleName);
                        }
                    } else {
                        addOutput("Usage: bind <module> <key>");
                    }
                    break;
                
                case "say":
                    // Send chat message
                    if (parts.length > 1) {
                        String message = command.substring(4);
                        if (client != null && client.player != null) {
                            client.player.networkHandler.sendChatMessage(message);
                            addOutput("Message sent: " + message);
                        } else {
                            addOutput("Cannot send message: not in game");
                        }
                    } else {
                        addOutput("Usage: say <message>");
                    }
                    break;
                
                case "friend":
                    // Friend management
                    if (parts.length > 2) {
                        String action = parts[1].toLowerCase();
                        String playerName = parts[2];
                        if (action.equals("add")) {
                            addOutput("Friend added: " + playerName + " (feature not implemented)");
                        } else if (action.equals("del") || action.equals("remove")) {
                            addOutput("Friend removed: " + playerName + " (feature not implemented)");
                        } else {
                            addOutput("Usage: friend <add|del> <name>");
                        }
                    } else {
                        addOutput("Usage: friend <add|del> <name>");
                    }
                    break;
                
                case "kill":
                    // Kill player
                    if (client != null && client.player != null) {
                        client.player.setHealth(0.0f);
                        addOutput("You have been killed");
                    } else {
                        addOutput("Cannot kill: not in game");
                    }
                    break;
                
                case "panic":
                    // Disable all modules
                    int disabledCount = 0;
                    for (Module module : ModuleManager.INSTANCE.getModules()) {
                        if (module.isEnabled()) {
                            module.disable();
                            disabledCount++;
                        }
                    }
                    addOutput("Panic mode activated! Disabled " + disabledCount + " modules");
                    break;
                
                case "desktop":
                    // Show modern KDE Plasma-style desktop view
                    addOutput("");
                    addOutput("â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”");
                    addOutput("â”‚ â—‰ â—‰ â—‰  Absolute Desktop - KDE Plasma                    ğŸ”‹ ğŸ“¶ ğŸ”Š â”‚");
                    addOutput("â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜");
                    addOutput("");
                    addOutput("  Desktop Icons:");
                    addOutput("  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”");
                    addOutput("  â”‚ ğŸ“       â”‚  â”‚ ğŸ–¥ï¸       â”‚  â”‚ ğŸŒ       â”‚  â”‚ ğŸ“§       â”‚");
                    addOutput("  â”‚ Home     â”‚  â”‚ Computer â”‚  â”‚ Firefox  â”‚  â”‚ Mail     â”‚");
                    addOutput("  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜");
                    addOutput("");
                    addOutput("  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”");
                    addOutput("  â”‚ ğŸ’»       â”‚  â”‚ ğŸ“       â”‚  â”‚ ğŸµ       â”‚  â”‚ ğŸ®       â”‚");
                    addOutput("  â”‚ Terminal â”‚  â”‚ Editor   â”‚  â”‚ Music    â”‚  â”‚ Games    â”‚");
                    addOutput("  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜");
                    addOutput("");
                    addOutput("  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”  â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”");
                    addOutput("  â”‚ ğŸ—‚ï¸       â”‚  â”‚ âš™ï¸       â”‚  â”‚ ğŸ“Š       â”‚  â”‚ ğŸ—‘ï¸       â”‚");
                    addOutput("  â”‚ Files    â”‚  â”‚ Settings â”‚  â”‚ Monitor  â”‚  â”‚ Trash    â”‚");
                    addOutput("  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜  â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜");
                    addOutput("");
                    addOutput("â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”");
                    addOutput("â”‚ [â‰¡] Applications  [ğŸ“] Files  [ğŸŒ] Web  [âš™ï¸] System  [?] Help   â”‚");
                    addOutput("â”‚                                                                 â”‚");
                    addOutput("â”‚ Running: Terminal, Firefox, Dolphin          " + new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date()) + " â”‚");
                    addOutput("â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜");
                    addOutput("");
                    addOutput("  System Tray: [ğŸ”Š Volume] [ğŸ“¶ Network] [ğŸ”‹ Battery 87%] [ğŸŒ™ Night]");
                    addOutput("");
                    break;
                
                case "games":
                    // Show available mini games
                    addOutput("");
                    addOutput("â•”â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•—");
                    addOutput("â•‘              ğŸ® TERMINAL MINI GAMES ğŸ®                    â•‘");
                    addOutput("â•šâ•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•");
                    addOutput("");
                    addOutput("  Available Games:");
                    addOutput("");
                    addOutput("  1. ğŸ² dice       - Roll the dice (1-6)");
                    addOutput("  2. ğŸª™ coinflip   - Flip a coin (Heads/Tails)");
                    addOutput("  3. ğŸ° slots      - Slot machine (777)");
                    addOutput("  4. ğŸ”¢ guess      - Guess the number (1-100)");
                    addOutput("  5. ğŸ¯ rps        - Rock Paper Scissors");
                    addOutput("  6. ğŸƒ card       - Draw a random card");
                    addOutput("  7. ğŸ± 8ball      - Magic 8-Ball fortune");
                    addOutput("  8. ğŸ² roll       - Roll custom dice (e.g., roll 2d6)");
                    addOutput("  9. ğŸ”® fortune    - Get your fortune");
                    addOutput("  10. ğŸª roulette  - Roulette wheel (0-36)");
                    addOutput("");
                    addOutput("  Usage: Type the game name to play!");
                    addOutput("");
                    break;
                
                case "dice":
                    int diceRoll = new java.util.Random().nextInt(6) + 1;
                    addOutput("ğŸ² Rolling the dice...");
                    addOutput("You rolled: " + diceRoll);
                    String[] diceFaces = {"âš€", "âš", "âš‚", "âšƒ", "âš„", "âš…"};
                    addOutput("   " + diceFaces[diceRoll - 1]);
                    break;
                
                case "coinflip":
                    boolean heads = new java.util.Random().nextBoolean();
                    addOutput("ğŸª™ Flipping coin...");
                    addOutput("Result: " + (heads ? "HEADS" : "TAILS"));
                    addOutput(heads ? "   (H)" : "   (T)");
                    break;
                
                case "slots":
                    String[] symbols = {"ğŸ’", "ğŸ‹", "ğŸŠ", "ğŸ””", "â­", "7ï¸âƒ£"};
                    java.util.Random slotRand = new java.util.Random();
                    String s1 = symbols[slotRand.nextInt(symbols.length)];
                    String s2 = symbols[slotRand.nextInt(symbols.length)];
                    String s3 = symbols[slotRand.nextInt(symbols.length)];
                    addOutput("ğŸ° Spinning slots...");
                    addOutput("â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”");
                    addOutput("â”‚ " + s1 + " â”‚ " + s2 + " â”‚ " + s3 + " â”‚");
                    addOutput("â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜");
                    if (s1.equals(s2) && s2.equals(s3)) {
                        addOutput("ğŸ‰ JACKPOT! Three matching symbols!");
                    } else if (s1.equals(s2) || s2.equals(s3) || s1.equals(s3)) {
                        addOutput("âœ¨ Two matching! Small win!");
                    } else {
                        addOutput("Try again!");
                    }
                    break;
                
                case "guess":
                    addOutput("ğŸ”¢ Number Guessing Game!");
                    addOutput("I'm thinking of a number between 1-100");
                    addOutput("(This is a demo - the number is: " + (new java.util.Random().nextInt(100) + 1) + ")");
                    break;
                
                case "rps":
                    if (parts.length > 1) {
                        String[] choices = {"rock", "paper", "scissors"};
                        String playerChoice = parts[1].toLowerCase();
                        String cpuChoice = choices[new java.util.Random().nextInt(3)];
                        addOutput("ğŸ¯ Rock Paper Scissors!");
                        addOutput("You chose: " + playerChoice);
                        addOutput("CPU chose: " + cpuChoice);
                        if (playerChoice.equals(cpuChoice)) {
                            addOutput("It's a TIE!");
                        } else if ((playerChoice.equals("rock") && cpuChoice.equals("scissors")) ||
                                   (playerChoice.equals("paper") && cpuChoice.equals("rock")) ||
                                   (playerChoice.equals("scissors") && cpuChoice.equals("paper"))) {
                            addOutput("ğŸ‰ YOU WIN!");
                        } else {
                            addOutput("ğŸ˜¢ YOU LOSE!");
                        }
                    } else {
                        addOutput("Usage: rps <rock|paper|scissors>");
                    }
                    break;
                
                case "card":
                    String[] suits = {"â™ ", "â™¥", "â™¦", "â™£"};
                    String[] ranks = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
                    java.util.Random cardRand = new java.util.Random();
                    String suit = suits[cardRand.nextInt(suits.length)];
                    String rank = ranks[cardRand.nextInt(ranks.length)];
                    addOutput("ğŸƒ Drawing a card...");
                    addOutput("â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”");
                    addOutput("â”‚ " + rank + "       â”‚");
                    addOutput("â”‚    " + suit + "    â”‚");
                    addOutput("â”‚       " + rank + " â”‚");
                    addOutput("â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜");
                    break;
                
                case "8ball":
                    String[] answers = {
                        "Yes, definitely!", "It is certain", "Without a doubt",
                        "Reply hazy, try again", "Ask again later", "Cannot predict now",
                        "Don't count on it", "My sources say no", "Outlook not so good"
                    };
                    addOutput("ğŸ± Magic 8-Ball says:");
                    addOutput("   " + answers[new java.util.Random().nextInt(answers.length)]);
                    break;
                
                case "roll":
                    if (parts.length > 1) {
                        try {
                            String[] dice = parts[1].split("d");
                            int count = Integer.parseInt(dice[0]);
                            int sides = Integer.parseInt(dice[1]);
                            addOutput("ğŸ² Rolling " + count + "d" + sides + "...");
                            int total = 0;
                            StringBuilder rolls = new StringBuilder("Rolls: ");
                            for (int i = 0; i < count; i++) {
                                int roll = new java.util.Random().nextInt(sides) + 1;
                                total += roll;
                                rolls.append(roll).append(" ");
                            }
                            addOutput(rolls.toString());
                            addOutput("Total: " + total);
                        } catch (Exception e) {
                            addOutput("Usage: roll <count>d<sides> (e.g., roll 2d6)");
                        }
                    } else {
                        addOutput("Usage: roll <count>d<sides> (e.g., roll 2d6)");
                    }
                    break;
                
                case "fortune":
                    String[] fortunes = {
                        "A pleasant surprise is waiting for you.",
                        "Your hard work will soon pay off.",
                        "Good things come to those who wait.",
                        "Adventure awaits you around the corner.",
                        "You will make new friends today.",
                        "Success is in your near future.",
                        "A smile is your passport into hearts.",
                        "The best is yet to come."
                    };
                    addOutput("ğŸ”® Your Fortune:");
                    addOutput("   " + fortunes[new java.util.Random().nextInt(fortunes.length)]);
                    break;
                
                case "roulette":
                    int number = new java.util.Random().nextInt(37);
                    addOutput("ğŸª Spinning the roulette wheel...");
                    addOutput("The ball lands on: " + number);
                    String color = (number == 0) ? "GREEN" : 
                                  ((number % 2 == 0) ? "BLACK" : "RED");
                    addOutput("Color: " + color);
                    break;
                
                // Client utility commands
                case "modules":
                case "mods":
                    addOutput("ğŸ“¦ Loaded Modules:");
                    addOutput("");
                    int enabledCount = 0;
                    for (Module m : ModuleManager.INSTANCE.getModules()) {
                        if (m.isEnabled()) enabledCount++;
                    }
                    addOutput("Total: " + ModuleManager.INSTANCE.getModules().size() + " | Enabled: " + enabledCount);
                    addOutput("");
                    for (Category cat : Category.values()) {
                        List<Module> catMods = ModuleManager.INSTANCE.getModulesByCategory(cat);
                        if (!catMods.isEmpty()) {
                            addOutput("  " + cat.name + " (" + catMods.size() + "):");
                            for (Module m : catMods) {
                                String status = m.isEnabled() ? "[âœ“]" : "[ ]";
                                addOutput("    " + status + " " + m.getName());
                            }
                        }
                    }
                    break;
                
                case "info":
                    addOutput("â„¹ï¸  Client Information:");
                    addOutput("");
                    addOutput("  Name: Absolute Client");
                    addOutput("  Version: 1.0.0");
                    addOutput("  Minecraft: 1.21.1");
                    if (client != null && client.player != null) {
                        addOutput("  Player: " + client.player.getName().getString());
                        addOutput("  Health: " + (int)client.player.getHealth() + " HP");
                        addOutput("  Position: " + (int)client.player.getX() + ", " + (int)client.player.getY() + ", " + (int)client.player.getZ());
                    }
                    addOutput("  FPS: " + client.getCurrentFps());
                    addOutput("  Memory: " + (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1024 / 1024 + " MB");
                    break;
                
                case "ascii":
                    if (parts.length > 1) {
                        String asciiType = parts[1].toLowerCase();
                        switch (asciiType) {
                            case "logo":
                                addOutput("     _    _                 _       _       ");
                                addOutput("    / \\  | |__  ___  ___ | |_   _| |_ ___ ");
                                addOutput("   / _ \\ | '_ \\/ __|/ _ \\| | | | | __/ _ \\");
                                addOutput("  / ___ \\| |_) \\__ \\ (_) | | |_| | ||  __/");
                                addOutput(" /_/   \\_\\_.__/|___/\\___/|_|\\__,_|\\__\\___|");
                                break;
                            case "cat":
                                addOutput("  /\\_/\\  ");
                                addOutput(" ( o.o ) ");
                                addOutput("  > ^ <  ");
                                break;
                            case "dog":
                                addOutput("  / \\__");
                                addOutput(" (    @\\___");
                                addOutput(" /         O");
                                addOutput("/   (_____/");
                                addOutput("/_____/   U");
                                break;
                            case "rocket":
                                addOutput("       /\\");
                                addOutput("      /  \\");
                                addOutput("     |    |");
                                addOutput("     |NASA|");
                                addOutput("    /| || |\\");
                                addOutput("   /_|_||_|_\\");
                                break;
                            default:
                                addOutput("Available: logo, cat, dog, rocket");
                        }
                    } else {
                        addOutput("Usage: ascii <logo|cat|dog|rocket>");
                    }
                    break;
                
                case "calc":
                    if (parts.length > 1) {
                        try {
                            String expr = command.substring(5).trim();
                            // Simple calculator
                            if (expr.contains("+")) {
                                String[] nums = expr.split("\\+");
                                double result = Double.parseDouble(nums[0].trim()) + Double.parseDouble(nums[1].trim());
                                addOutput("ğŸ”¢ " + expr + " = " + result);
                            } else if (expr.contains("-")) {
                                String[] nums = expr.split("-");
                                double result = Double.parseDouble(nums[0].trim()) - Double.parseDouble(nums[1].trim());
                                addOutput("ğŸ”¢ " + expr + " = " + result);
                            } else if (expr.contains("*")) {
                                String[] nums = expr.split("\\*");
                                double result = Double.parseDouble(nums[0].trim()) * Double.parseDouble(nums[1].trim());
                                addOutput("ğŸ”¢ " + expr + " = " + result);
                            } else if (expr.contains("/")) {
                                String[] nums = expr.split("/");
                                double result = Double.parseDouble(nums[0].trim()) / Double.parseDouble(nums[1].trim());
                                addOutput("ğŸ”¢ " + expr + " = " + result);
                            } else {
                                addOutput("Usage: calc <num> <+|-|*|/> <num>");
                            }
                        } catch (Exception e) {
                            addOutput("Error: Invalid expression");
                        }
                    } else {
                        addOutput("Usage: calc <expression> (e.g., calc 5 + 3)");
                    }
                    break;
                
                case "time":
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm:ss");
                    java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("EEEE, MMMM dd, yyyy");
                    addOutput("ğŸ• Current Time: " + sdf.format(new java.util.Date()));
                    addOutput("ğŸ“… Date: " + dateFormat.format(new java.util.Date()));
                    break;
                
                case "weather":
                    String[] weathers = {"â˜€ï¸ Sunny", "â›… Partly Cloudy", "â˜ï¸ Cloudy", "ğŸŒ§ï¸ Rainy", "â›ˆï¸ Stormy", "ğŸŒ¨ï¸ Snowy"};
                    String[] temps = {"25Â°C", "18Â°C", "12Â°C", "8Â°C", "15Â°C", "-2Â°C"};
                    int idx = new java.util.Random().nextInt(weathers.length);
                    addOutput("ğŸŒ¤ï¸  Weather Forecast:");
                    addOutput("  Condition: " + weathers[idx]);
                    addOutput("  Temperature: " + temps[idx]);
                    addOutput("  Humidity: " + (new java.util.Random().nextInt(40) + 40) + "%");
                    break;
                
                case "joke":
                    String[] jokes = {
                        "Why do programmers prefer dark mode? Because light attracts bugs!",
                        "Why did the developer go broke? Because he used up all his cache!",
                        "How many programmers does it take to change a light bulb? None, that's a hardware problem!",
                        "Why do Java developers wear glasses? Because they don't C#!",
                        "What's a programmer's favorite hangout place? Foo Bar!",
                        "Why did the programmer quit his job? He didn't get arrays!",
                        "What do you call a programmer from Finland? Nerdic!",
                        "Why do programmers always mix up Halloween and Christmas? Because Oct 31 == Dec 25!"
                    };
                    addOutput("ğŸ˜„ " + jokes[new java.util.Random().nextInt(jokes.length)]);
                    break;
                
                case "matrix":
                    addOutput("Wake up, Neo...");
                    addOutput("The Matrix has you...");
                    addOutput("Follow the white rabbit.");
                    addOutput("");
                    addOutput("01001101 01100001 01110100 01110010 01101001 01111000");
                    break;
                
                case "hack":
                    addOutput("ğŸ”“ Initiating hack sequence...");
                    addOutput("[â–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆâ–ˆ] 100%");
                    addOutput("âœ“ Firewall bypassed");
                    addOutput("âœ“ Encryption cracked");
                    addOutput("âœ“ Access granted");
                    addOutput("âš ï¸  Just kidding! This is a simulation ğŸ˜„");
                    break;
                
                // Waypoint management
                case "waypoint":
                case "wp":
                    if (parts.length > 1) {
                        String action = parts[1].toLowerCase();
                        if (action.equals("add") && parts.length > 2) {
                            String name = parts[2];
                            if (client != null && client.player != null) {
                                int wpX = (int) client.player.getX();
                                int wpY = (int) client.player.getY();
                                int wpZ = (int) client.player.getZ();
                                String coords = wpX + ", " + wpY + ", " + wpZ;
                                waypoints.put(name, coords);
                                addOutput("ğŸ“ Waypoint '" + name + "' added at " + coords);
                            } else {
                                addOutput("âš ï¸  Not in game!");
                            }
                        } else if (action.equals("remove") || action.equals("del")) {
                            if (parts.length > 2) {
                                String name = parts[2];
                                if (waypoints.containsKey(name)) {
                                    waypoints.remove(name);
                                    addOutput("ğŸ“ Waypoint '" + name + "' removed");
                                } else {
                                    addOutput("âš ï¸  Waypoint '" + name + "' not found");
                                }
                            } else {
                                addOutput("Usage: waypoint remove <name>");
                            }
                        } else if (action.equals("list")) {
                            if (waypoints.isEmpty()) {
                                addOutput("ğŸ“ No waypoints saved");
                            } else {
                                addOutput("ğŸ“ Saved Waypoints:");
                                for (java.util.Map.Entry<String, String> entry : waypoints.entrySet()) {
                                    addOutput("  â€¢ " + entry.getKey() + " (" + entry.getValue() + ")");
                                }
                            }
                        } else {
                            addOutput("Usage: waypoint <add|remove|list> [name]");
                        }
                    } else {
                        addOutput("Usage: waypoint <add|remove|list> [name]");
                        addOutput("Shortcut: wp");
                    }
                    break;
                
                // System commands
                case "ps":
                    addOutput("PID  USER     CPU%  MEM%  COMMAND");
                    addOutput("1    root     0.0   0.1   /sbin/init");
                    if (client != null && client.player != null) {
                        addOutput("420  " + client.player.getName().getString() + "     2.3   4.5   minecraft");
                    } else {
                        addOutput("420  user     2.3   4.5   minecraft");
                    }
                    addOutput("1337 user     0.5   1.2   absolute-client");
                    addOutput("2048 user     0.1   0.3   bash");
                    break;
                
                case "whoami":
                    if (client != null && client.player != null) {
                        addOutput(client.player.getName().getString());
                    } else {
                        addOutput("absolute-user");
                    }
                    break;
                
                case "uname":
                    String osName = System.getProperty("os.name");
                    String osVersion = System.getProperty("os.version");
                    String osArch = System.getProperty("os.arch");
                    if (parts.length > 1 && parts[1].equals("-a")) {
                        addOutput(osName + " " + osVersion + " " + osArch);
                    } else {
                        addOutput(osName);
                    }
                    break;
                
                case "date":
                    java.text.SimpleDateFormat fullDate = new java.text.SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy");
                    addOutput(fullDate.format(new java.util.Date()));
                    break;
                
                case "uptime":
                    long uptimeMs = System.currentTimeMillis() - getSessionStartTime();
                    long hours = uptimeMs / 3600000;
                    long mins = (uptimeMs % 3600000) / 60000;
                    long secs = (uptimeMs % 60000) / 1000;
                    if (hours > 0) {
                        addOutput("up " + hours + " hours, " + mins + " minutes");
                    } else if (mins > 0) {
                        addOutput("up " + mins + " minutes, " + secs + " seconds");
                    } else {
                        addOutput("up " + secs + " seconds");
                    }
                    break;
                
                case "free":
                    Runtime runtime = Runtime.getRuntime();
                    long maxMem = runtime.maxMemory() / 1024 / 1024;
                    long totalMem = runtime.totalMemory() / 1024 / 1024;
                    long freeMem = runtime.freeMemory() / 1024 / 1024;
                    long usedMem = totalMem - freeMem;
                    addOutput("              total        used        free        max");
                    addOutput("Mem:          " + totalMem + "M        " + usedMem + "M        " + freeMem + "M        " + maxMem + "M");
                    break;
                
                case "ping":
                    if (parts.length > 1) {
                        String host = parts[1];
                        addOutput("PING " + host + " (127.0.0.1) 56(84) bytes of data.");
                        addOutput("64 bytes from " + host + ": icmp_seq=1 ttl=64 time=0.042 ms");
                        addOutput("64 bytes from " + host + ": icmp_seq=2 ttl=64 time=0.038 ms");
                        addOutput("--- " + host + " ping statistics ---");
                        addOutput("2 packets transmitted, 2 received, 0% packet loss");
                    } else {
                        addOutput("Usage: ping <host>");
                    }
                    break;
                
                case "cowsay":
                    if (parts.length > 1) {
                        String msg = command.substring(7).trim();
                        int len = msg.length();
                        addOutput(" " + "_".repeat(len + 2));
                        addOutput("< " + msg + " >");
                        addOutput(" " + "-".repeat(len + 2));
                        addOutput("        \\   ^__^");
                        addOutput("         \\  (oo)\\_______");
                        addOutput("            (__)\\       )\\/\\");
                        addOutput("                ||----w |");
                        addOutput("                ||     ||");
                    } else {
                        addOutput("Usage: cowsay <message>");
                    }
                    break;
                
                case "banner":
                    addOutput("  ___  _                 _       _       ");
                    addOutput(" / _ \\| |__  ___  ___  | |_   _| |_ ___ ");
                    addOutput("/ /_\\/| '_ \\/ __|/ _ \\ | | | | | __/ _ \\");
                    addOutput("/ /_\\ | |_) \\__ \\ (_) || | |_| | ||  __/");
                    addOutput("\\____/|_.__/|___/\\___/ |_|\\__,_|\\__\\___|");
                    addOutput("");
                    addOutput("        Minecraft Hacked Client v1.0");
                    break;
                
                case "theme":
                    if (parts.length > 1) {
                        String themeArg = parts[1];
                        
                        // Map numbers to theme names
                        String[] themeOptions = {"Dark", "Cyan", "Red", "Rainbow", "Orange"};
                        String selectedTheme = null;
                        
                        // Check if it's a number (1-5)
                        try {
                            int themeNum = Integer.parseInt(themeArg);
                            if (themeNum >= 1 && themeNum <= 5) {
                                selectedTheme = themeOptions[themeNum - 1];
                            } else {
                                addOutput("âŒ GeÃ§ersiz numara! 1-5 arasÄ± seÃ§.");
                                break;
                            }
                        } catch (NumberFormatException e) {
                            // Not a number, try as theme name
                            selectedTheme = themeArg;
                        }
                        
                        // Apply theme
                        if (selectedTheme != null) {
                            ThemeManager.applyTheme(selectedTheme);
                            addOutput("âœ“ Theme deÄŸiÅŸtirildi: " + selectedTheme);
                            addOutput("");
                            
                            // Show preview with colored box
                            int themeColor = ThemeManager.getCurrentThemeColor();
                            String colorHex = String.format("#%06X", themeColor & 0xFFFFFF);
                            addOutput("Renk: " + colorHex);
                        }
                    } else {
                        addOutput("ğŸ¨ Mevcut Theme'ler:");
                        addOutput("");
                        addOutput("  1. Dark     - Mor/Purple (VarsayÄ±lan)");
                        addOutput("  2. Cyan     - Turkuaz/Cyan");
                        addOutput("  3. Red      - KÄ±rmÄ±zÄ±/Red");
                        addOutput("  4. Rainbow  - GÃ¶kkuÅŸaÄŸÄ± (Animasyonlu)");
                        addOutput("  5. Orange   - Turuncu/Orange");
                        addOutput("");
                        addOutput("KullanÄ±m: theme <1-5>");
                        addOutput("Ã–rnek: theme 4");
                        addOutput("");
                        addOutput("Åu anki theme: " + ThemeManager.getCurrentThemeName());
                    }
                    break;
                
                case "ai":
                case "chat":
                    if (parts.length > 1) {
                        String userMessage = command.substring(command.indexOf(" ") + 1).trim();
                        addOutput("You: " + userMessage);
                        addOutput("");
                        
                        // AI response simulator with keyword-based responses
                        String response = generateAIResponse(userMessage);
                        addOutput("AI: " + response);
                    } else {
                        addOutput("Usage: ai <message> or chat <message>");
                        addOutput("Example: ai Merhaba, nasÄ±lsÄ±n?");
                    }
                    break;
                    
                default:
                    addOutput("Command not found: " + command);
                    break;
            }
        }
        
        private void addOutput(String line) {
            outputLines.add(line);
            
            // Auto-scroll to bottom if already at bottom
            if (scrollOffset == 0) {
                scrollOffset = 0;
            }
        }
        
        private String generateAIResponse(String userMessage) {
            // Try Ollama API first (if running locally)
            try {
                String ollamaResponse = callOllamaAPI(userMessage);
                if (ollamaResponse != null && !ollamaResponse.isEmpty()) {
                    return ollamaResponse;
                }
            } catch (Exception e) {
                // Ollama not available, fall back to keyword-based responses
                addOutput("âš  Ollama baÄŸlantÄ±sÄ± kurulamadÄ±. SimÃ¼le edilmiÅŸ yanÄ±t kullanÄ±lÄ±yor.");
                addOutput("  Ollama'yÄ± baÅŸlatmak iÃ§in: ollama serve");
            }
            
            // Fallback to keyword-based responses
            String lower = userMessage.toLowerCase();
            
            // Greeting responses
            if (lower.contains("merhaba") || lower.contains("selam") || lower.contains("hello") || lower.contains("hi")) {
                String[] greetings = {
                    "Merhaba! Sana nasÄ±l yardÄ±mcÄ± olabilirim?",
                    "Selam! HoÅŸ geldin. Ne yapabilirim?",
                    "Hey! BugÃ¼n nasÄ±lsÄ±n?",
                    "Merhaba dostum! ğŸ‘‹"
                };
                return greetings[(int)(Math.random() * greetings.length)];
            }
            
            // How are you responses
            if (lower.contains("nasÄ±lsÄ±n") || lower.contains("how are you") || lower.contains("nasÄ±l gidiyor")) {
                String[] responses = {
                    "Ä°yiyim, teÅŸekkÃ¼r ederim! Sen nasÄ±lsÄ±n?",
                    "Harika! Sende nasÄ±lsÄ±n?",
                    "Ã‡ok iyi, sana yardÄ±mcÄ± olmaktan mutluyum!",
                    "MÃ¼kemmel! Sende nasÄ±l gidiyor?"
                };
                return responses[(int)(Math.random() * responses.length)];
            }
            
            // Help/assistance responses
            if (lower.contains("yardÄ±m") || lower.contains("help") || lower.contains("ne yapabilirim")) {
                String[] helps = {
                    "Komutlar hakkÄ±nda bilgi almak iÃ§in 'help' yazabilirsin.",
                    "ModÃ¼ller hakkÄ±nda bilgi iÃ§in 'modules' komutunu dene.",
                    "Waypoint eklemek iÃ§in 'waypoint add <name>' komutunu kullan.",
                    "Terminal komutlarÄ±: ps, whoami, uname, date, uptime, free, ping, cowsay, banner"
                };
                return helps[(int)(Math.random() * helps.length)];
            }
            
            // Minecraft related
            if (lower.contains("minecraft") || lower.contains("oyun") || lower.contains("game")) {
                String[] minecraft = {
                    "Minecraft harika bir oyun! Åu anda hangi sÃ¼rÃ¼mÃ¼ oynuyorsun?",
                    "Minecraft'ta ne yapÄ±yorsun? Survival mi Creative mi?",
                    "Absolute Client ile Minecraft daha eÄŸlenceli! ğŸ®",
                    "Minecraft'ta baÅŸarÄ±lar dilerim!"
                };
                return minecraft[(int)(Math.random() * minecraft.length)];
            }
            
            // Client related
            if (lower.contains("client") || lower.contains("absolute")) {
                String[] client = {
                    "Absolute Client harika bir hacked client! TÃ¼m Ã¶zellikleri keÅŸfettin mi?",
                    "Bu client Ã§ok gÃ¼Ã§lÃ¼! Hangi modÃ¼lÃ¼ en Ã§ok kullanÄ±yorsun?",
                    "Absolute Client ile oyun daha eÄŸlenceli hale geliyor!",
                    "Client hakkÄ±nda sorularÄ±nÄ±z varsa sorabilirsiniz!"
                };
                return client[(int)(Math.random() * client.length)];
            }
            
            // Joke/Fun responses
            if (lower.contains("ÅŸaka") || lower.contains("joke") || lower.contains("komik")) {
                String[] jokes = {
                    "Neden programcÄ± kahve iÃ§er? Ã‡Ã¼nkÃ¼ Java'sÄ± soÄŸumuÅŸ! â˜•",
                    "Bir programcÄ± evden Ã§Ä±kÄ±yor, eÅŸine 'Gidiyorum' diyor. EÅŸi 'DÃ¶n' diyor. ProgramcÄ± hala dÄ±ÅŸarÄ±da! ğŸ˜„",
                    "Neden programcÄ±lar Ä±ÅŸÄ±ÄŸÄ± sevmez? Ã‡Ã¼nkÃ¼ bugs'lar karanlÄ±kta yaÅŸar! ğŸ›",
                    "Bir programcÄ± Ã¶lÃ¼yor ve cennete gidiyor. Melek soruyor: 'Cehennemi mi yoksa cenneti mi seÃ§ersin?' ProgramcÄ±: 'Hangisinde daha iyi internet var?' ğŸŒ"
                };
                return jokes[(int)(Math.random() * jokes.length)];
            }
            
            // Time related
            if (lower.contains("saat") || lower.contains("zaman") || lower.contains("time")) {
                String[] time = {
                    "Zaman hÄ±zlÄ± geÃ§iyor! Åu anda " + new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date()),
                    "Saatin kaÃ§ olduÄŸunu merak mÄ± ediyorsun? 'date' komutunu dene!",
                    "Zaman gÃ¶receli bir kavram... ama saat 'date' komutuyla gÃ¶rebilirsin!"
                };
                return time[(int)(Math.random() * time.length)];
            }
            
            // Default responses
            String[] defaults = {
                "Ä°lginÃ§ bir soru! Daha fazla bilgi verebilir misin?",
                "Hmm, bunu dÃ¼ÅŸÃ¼nmeliyim... ğŸ¤”",
                "Harika bir konu! Sende ne dÃ¼ÅŸÃ¼nÃ¼yorsun?",
                "Evet, katÄ±lÄ±yorum! BaÅŸka bir ÅŸey soruyor musun?",
                "Bunu bilmiyorum ama Ã¶ÄŸrenebilirim! ğŸ“š",
                "Ã‡ok iyi bir soru! Devam et! ğŸ’¡",
                "AnladÄ±m! BaÅŸka bir ÅŸey var mÄ±?",
                "Evet, tamamen haklÄ±sÄ±n! ğŸ‘"
            };
            return defaults[(int)(Math.random() * defaults.length)];
        }
        
        private String callOllamaAPI(String userMessage) {
            try {
                // Create connection
                java.net.URL url = new java.net.URL("http://localhost:11434/api/chat");
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                conn.setConnectTimeout(3000); // 3 second timeout
                conn.setReadTimeout(10000); // 10 second timeout
                
                // Build JSON request
                String jsonRequest = String.format(
                    "{\"model\":\"llama3.2\",\"messages\":[{\"role\":\"user\",\"content\":\"%s\"}],\"stream\":false}",
                    userMessage.replace("\"", "\\\"").replace("\n", "\\n")
                );
                
                // Send request
                try (java.io.OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonRequest.getBytes("utf-8");
                    os.write(input, 0, input.length);
                }
                
                // Read response
                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
                    try (java.io.BufferedReader br = new java.io.BufferedReader(
                            new java.io.InputStreamReader(conn.getInputStream(), "utf-8"))) {
                        StringBuilder response = new StringBuilder();
                        String responseLine;
                        while ((responseLine = br.readLine()) != null) {
                            response.append(responseLine.trim());
                        }
                        
                        // Parse JSON response
                        String jsonResponse = response.toString();
                        // Simple JSON parsing (looking for "content":"...")
                        int contentStart = jsonResponse.indexOf("\"content\":\"");
                        if (contentStart != -1) {
                            contentStart += 11; // Length of "content":"
                            int contentEnd = jsonResponse.indexOf("\"", contentStart);
                            if (contentEnd != -1) {
                                String content = jsonResponse.substring(contentStart, contentEnd);
                                // Unescape JSON string
                                content = content.replace("\\n", "\n")
                                               .replace("\\\"", "\"")
                                               .replace("\\\\", "\\");
                                return content;
                            }
                        }
                    }
                }
                
                conn.disconnect();
            } catch (java.net.ConnectException e) {
                // Ollama not running
                return null;
            } catch (java.net.SocketTimeoutException e) {
                // Timeout
                return null;
            } catch (Exception e) {
                // Other errors
                return null;
            }
            
            return null;
        }
    }
    
    private class TetrisPanel {
        private int x, y;
        private final int width, height;
        private com.absolute.client.module.impl.games.TetrisModule tetrisModule;
        private com.absolute.client.game.tetris.TetrisInputHandler inputHandler;
        private boolean dragging;
        private int dragX, dragY;
        
        public TetrisPanel(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.dragging = false;
        }
        
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            // Get Tetris module
            if (tetrisModule == null) {
                tetrisModule = (com.absolute.client.module.impl.games.TetrisModule) ModuleManager.INSTANCE.getModule(com.absolute.client.module.impl.games.TetrisModule.class);
            }
            
            // Only render panel if Tetris module is enabled
            if (tetrisModule == null || !tetrisModule.isEnabled()) {
                return;
            }
            
            int themeColor = ThemeManager.getCurrentThemeColor();
            
            // Draw panel background
            context.fill(x, y, x + width, y + height, 0xDD000000);
            drawBorder(context, x, y, width, height, themeColor);
            
            // Draw title
            context.drawText(textRenderer, "Tetris", x + 5, y + 5, themeColor, true);
            
            com.absolute.client.game.tetris.TetrisGame game = tetrisModule.getGame();
            com.absolute.client.game.tetris.TetrisRenderer renderer = tetrisModule.getRenderer();
            
            if (game != null && renderer != null) {
                // Initialize or update input handler when game changes
                if (inputHandler == null || inputHandler.getGame() != game) {
                    inputHandler = new com.absolute.client.game.tetris.TetrisInputHandler(game);
                }
                
                // Update game
                game.update();
                
                // Render game in panel
                renderGameInPanel(context, game, x + 5, y + 20);
            } else {
                // Show "Starting..." message
                context.drawText(textRenderer, "Starting...", x + width / 2 - 25, y + height / 2, 0xFFFFFFFF, false);
            }
        }
        
        private void renderGameInPanel(DrawContext context, com.absolute.client.game.tetris.TetrisGame game, int offsetX, int offsetY) {
            final int CELL_SIZE = 12;  // Even smaller cells for compact panel
            final int[] COLORS = {
                0xFF000000,  // Empty (black)
                0xFF00FFFF,  // I - Cyan
                0xFFFFFF00,  // O - Yellow
                0xFFFF00FF,  // T - Magenta
                0xFF00FF00,  // S - Green
                0xFFFF0000,  // Z - Red
                0xFF0000FF,  // J - Blue
                0xFFFF8800   // L - Orange
            };
            
            // Render board
            int[][] board = game.getBoard();
            for (int row = 0; row < board.length; row++) {
                for (int col = 0; col < board[row].length; col++) {
                    int cellX = offsetX + col * CELL_SIZE;
                    int cellY = offsetY + row * CELL_SIZE;
                    int colorId = board[row][col];
                    
                    context.fill(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, COLORS[colorId]);
                    context.fill(cellX, cellY, cellX + CELL_SIZE, cellY + 1, 0xFF333333);
                    context.fill(cellX, cellY, cellX + 1, cellY + CELL_SIZE, 0xFF333333);
                }
            }
            
            // Render current piece
            com.absolute.client.game.tetris.Tetromino piece = game.getCurrentPiece();
            if (piece != null) {
                int[][] shape = piece.getShape();
                int colorId = piece.getColorId();
                
                for (int row = 0; row < shape.length; row++) {
                    for (int col = 0; col < shape[row].length; col++) {
                        if (shape[row][col] != 0) {
                            int cellX = offsetX + (piece.getX() + col) * CELL_SIZE;
                            int cellY = offsetY + (piece.getY() + row) * CELL_SIZE;
                            context.fill(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, COLORS[colorId]);
                        }
                    }
                }
            }
            
            // Draw board border
            int boardWidth = 10 * CELL_SIZE;
            int boardHeight = 20 * CELL_SIZE;
            int themeColor = ThemeManager.getCurrentThemeColor();
            drawBorder(context, offsetX, offsetY, boardWidth, boardHeight, themeColor);
            
            // Draw score and level in title area (right side)
            int titleY = y + 5;
            context.drawText(textRenderer, "S:" + game.getScore(), x + width - 60, titleY, 0xFFFFFFFF, false);
            context.drawText(textRenderer, "L:" + game.getLevel(), x + width - 25, titleY, 0xFFFFFFFF, false);
            
            // Draw game state overlay
            if (game.getState() == com.absolute.client.game.tetris.TetrisGame.GameState.PAUSED) {
                context.fill(offsetX, offsetY, offsetX + boardWidth, offsetY + boardHeight, 0x88000000);
                String pausedText = "PAUSED";
                int textWidth = textRenderer.getWidth(pausedText);
                context.drawText(textRenderer, pausedText, 
                    offsetX + (boardWidth - textWidth) / 2, offsetY + boardHeight / 2, 
                    0xFFFFFFFF, true);
            } else if (game.getState() == com.absolute.client.game.tetris.TetrisGame.GameState.GAME_OVER) {
                context.fill(offsetX, offsetY, offsetX + boardWidth, offsetY + boardHeight, 0x88000000);
                String gameOverText = "GAME OVER";
                int textWidth = textRenderer.getWidth(gameOverText);
                context.drawText(textRenderer, gameOverText, 
                    offsetX + (boardWidth - textWidth) / 2, offsetY + boardHeight / 2 - 10, 
                    0xFFFF0000, true);
                
                String restartText = "Press R";
                int restartWidth = textRenderer.getWidth(restartText);
                context.drawText(textRenderer, restartText, 
                    offsetX + (boardWidth - restartWidth) / 2, offsetY + boardHeight / 2 + 10, 
                    0xFFAAAAAA, false);
            }
        }
        
        private void drawBorder(DrawContext context, int x, int y, int width, int height, int color) {
            context.fill(x, y, x + width, y + 1, color);
            context.fill(x, y + height - 1, x + width, y + height, color);
            context.fill(x, y, x + 1, y + height, color);
            context.fill(x + width - 1, y, x + width, y + height, color);
        }
        
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            // Only handle clicks if Tetris module is enabled
            if (tetrisModule == null || !tetrisModule.isEnabled()) {
                return false;
            }
            
            // Check if clicking on header (first 20 pixels for dragging)
            if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + 20) {
                if (button == 0) { // Left click to drag
                    dragging = true;
                    dragX = (int) mouseX - x;
                    dragY = (int) mouseY - y;
                    return true;
                }
            }
            return false;
        }
        
        public void mouseReleased(double mouseX, double mouseY, int button) {
            dragging = false;
        }
        
        public void updatePosition(int mouseX, int mouseY) {
            if (dragging) {
                x = mouseX - dragX;
                y = mouseY - dragY;
            }
        }
        
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            // Only handle input if Tetris is enabled and panel is active
            if (tetrisModule != null && tetrisModule.isEnabled() && inputHandler != null) {
                return inputHandler.handleKeyPress(keyCode);
            }
            return false;
        }
    }
    
    private class SnakePanel {
        private int x, y;
        private final int width, height;
        private com.absolute.client.module.impl.games.SnakeModule snakeModule;
        private com.absolute.client.game.snake.SnakeInputHandler inputHandler;
        private boolean dragging;
        private int dragX, dragY;
        
        public SnakePanel(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.dragging = false;
        }
        
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            // Get Snake module
            if (snakeModule == null) {
                snakeModule = (com.absolute.client.module.impl.games.SnakeModule) ModuleManager.INSTANCE.getModule(com.absolute.client.module.impl.games.SnakeModule.class);
            }
            
            // Only render panel if Snake module is enabled
            if (snakeModule == null || !snakeModule.isEnabled()) {
                return;
            }
            
            int themeColor = ThemeManager.getCurrentThemeColor();
            
            // Draw panel background
            context.fill(x, y, x + width, y + height, 0xDD000000);
            drawBorder(context, x, y, width, height, themeColor);
            
            // Draw title
            context.drawText(textRenderer, "Snake", x + 5, y + 5, themeColor, true);
            
            com.absolute.client.game.snake.SnakeGame game = snakeModule.getGame();
            
            if (game != null) {
                // Initialize or update input handler when game changes
                if (inputHandler == null || inputHandler.getGame() != game) {
                    inputHandler = new com.absolute.client.game.snake.SnakeInputHandler(game);
                }
                
                // Update game
                game.update();
                
                // Render game in panel
                renderGameInPanel(context, game, x + 5, y + 20);
            } else {
                // Show "Starting..." message
                context.drawText(textRenderer, "Starting...", x + width / 2 - 25, y + height / 2, 0xFFFFFFFF, false);
            }
        }
        
        private void renderGameInPanel(DrawContext context, com.absolute.client.game.snake.SnakeGame game, int offsetX, int offsetY) {
            final int CELL_SIZE = 10;  // Smaller cells for compact panel
            final int SNAKE_COLOR = 0xFF00FF00;  // Green
            final int FOOD_COLOR = 0xFFFF0000;   // Red
            final int GRID_COLOR = 0xFF222222;   // Dark gray
            
            int gridWidth = game.getGridWidth();
            int gridHeight = game.getGridHeight();
            int boardWidth = gridWidth * CELL_SIZE;
            int boardHeight = gridHeight * CELL_SIZE;
            
            // Draw grid background
            context.fill(offsetX, offsetY, offsetX + boardWidth, offsetY + boardHeight, 0xFF000000);
            
            // Draw grid lines
            for (int x = 0; x <= gridWidth; x++) {
                int lineX = offsetX + x * CELL_SIZE;
                context.fill(lineX, offsetY, lineX + 1, offsetY + boardHeight, GRID_COLOR);
            }
            for (int y = 0; y <= gridHeight; y++) {
                int lineY = offsetY + y * CELL_SIZE;
                context.fill(offsetX, lineY, offsetX + boardWidth, lineY + 1, GRID_COLOR);
            }
            
            // Draw food
            com.absolute.client.game.snake.SnakeGame.Position food = game.getFood();
            if (food != null) {
                int foodX = offsetX + food.x * CELL_SIZE;
                int foodY = offsetY + food.y * CELL_SIZE;
                context.fill(foodX + 1, foodY + 1, foodX + CELL_SIZE - 1, foodY + CELL_SIZE - 1, FOOD_COLOR);
            }
            
            // Draw snake
            java.util.List<com.absolute.client.game.snake.SnakeGame.Position> snake = game.getSnake();
            for (int i = 0; i < snake.size(); i++) {
                com.absolute.client.game.snake.SnakeGame.Position segment = snake.get(i);
                int segmentX = offsetX + segment.x * CELL_SIZE;
                int segmentY = offsetY + segment.y * CELL_SIZE;
                
                // Head is brighter
                int color = i == 0 ? 0xFF00FF00 : 0xFF00AA00;
                context.fill(segmentX + 1, segmentY + 1, segmentX + CELL_SIZE - 1, segmentY + CELL_SIZE - 1, color);
            }
            
            // Draw board border
            int themeColor = ThemeManager.getCurrentThemeColor();
            drawBorder(context, offsetX, offsetY, boardWidth, boardHeight, themeColor);
            
            // Draw score below board
            int infoY = offsetY + boardHeight + 5;
            context.drawText(textRenderer, "Score: " + game.getScore(), offsetX, infoY, 0xFFFFFFFF, false);
            context.drawText(textRenderer, "Length: " + snake.size(), offsetX, infoY + 12, 0xFFFFFFFF, false);
            
            // Draw game state overlay
            if (game.getState() == com.absolute.client.game.snake.SnakeGame.GameState.PAUSED) {
                context.fill(offsetX, offsetY, offsetX + boardWidth, offsetY + boardHeight, 0x88000000);
                String pausedText = "PAUSED";
                int textWidth = textRenderer.getWidth(pausedText);
                context.drawText(textRenderer, pausedText, 
                    offsetX + (boardWidth - textWidth) / 2, offsetY + boardHeight / 2, 
                    0xFFFFFFFF, true);
            } else if (game.getState() == com.absolute.client.game.snake.SnakeGame.GameState.GAME_OVER) {
                context.fill(offsetX, offsetY, offsetX + boardWidth, offsetY + boardHeight, 0x88000000);
                String gameOverText = "GAME OVER";
                int textWidth = textRenderer.getWidth(gameOverText);
                context.drawText(textRenderer, gameOverText, 
                    offsetX + (boardWidth - textWidth) / 2, offsetY + boardHeight / 2 - 10, 
                    0xFFFF0000, true);
                
                String restartText = "Press R";
                int restartWidth = textRenderer.getWidth(restartText);
                context.drawText(textRenderer, restartText, 
                    offsetX + (boardWidth - restartWidth) / 2, offsetY + boardHeight / 2 + 10, 
                    0xFFAAAAAA, false);
            }
        }
        
        private void drawBorder(DrawContext context, int x, int y, int width, int height, int color) {
            context.fill(x, y, x + width, y + 1, color);
            context.fill(x, y + height - 1, x + width, y + height, color);
            context.fill(x, y, x + 1, y + height, color);
            context.fill(x + width - 1, y, x + width, y + height, color);
        }
        
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            // Only handle clicks if Snake module is enabled
            if (snakeModule == null || !snakeModule.isEnabled()) {
                return false;
            }
            
            // Check if clicking on header (first 20 pixels for dragging)
            if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + 20) {
                if (button == 0) { // Left click to drag
                    dragging = true;
                    dragX = (int) mouseX - x;
                    dragY = (int) mouseY - y;
                    return true;
                }
            }
            return false;
        }
        
        public void mouseReleased(double mouseX, double mouseY, int button) {
            dragging = false;
        }
        
        public void updatePosition(int mouseX, int mouseY) {
            if (dragging) {
                x = mouseX - dragX;
                y = mouseY - dragY;
            }
        }
        
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            // Only handle input if Snake is enabled and panel is active
            if (snakeModule != null && snakeModule.isEnabled() && inputHandler != null) {
                return inputHandler.handleKeyPress(keyCode);
            }
            return false;
        }
    }
    

    private static class VolumeScreen extends Screen {
        private final com.absolute.client.module.impl.client.MusicPlayerModule musicModule;
        private final Screen parent;
        private int volume;
        private boolean editingUrl = false;
        private String tempUrl = "";
        private int cursorPosition = 0;
        private long cursorBlinkTime = 0;
        private boolean draggingSlider = false;
        private boolean draggingSeek = false;
        private int seekSeconds = 0;
        private int playlistScroll = 0;
        
        public VolumeScreen(com.absolute.client.module.impl.client.MusicPlayerModule musicModule, Screen parent) {
            super(Text.of("Music Player Control"));
            this.musicModule = musicModule;
            this.parent = parent;
            this.volume = (int)(musicModule.getVolume() * 100);
            this.tempUrl = musicModule.getSettings().stream()
                .filter(s -> s.getName().equals("URL"))
                .findFirst()
                .map(s -> ((com.absolute.client.settings.StringSetting)s).getValue())
                .orElse("");
            this.cursorPosition = tempUrl.length();
            
            com.sedmelluq.discord.lavaplayer.track.AudioTrack track = 
                com.absolute.client.audio.AudioPlayerManager.getInstance().getCurrentTrack();
            if (track != null) {
                this.seekSeconds = (int)(track.getPosition() / 1000);
            }
        }

        
        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            context.fill(0, 0, this.width, this.height, 0x80000000);
            
            int centerX = this.width / 2;
            int centerY = this.height / 2;
            int panelWidth = 700;
            int panelHeight = 400;
            
            int leftPanelWidth = 400;
            int rightPanelWidth = 280;
            
            // Get theme color
            int themeColor = ThemeManager.getCurrentThemeColor();
            // Darker version for hover effects
            int themeColorDark = darkenColor(themeColor, 0.7f);
            
            // Main panel
            context.fill(centerX - panelWidth / 2, centerY - panelHeight / 2, 
                        centerX + panelWidth / 2, centerY + panelHeight / 2, 0xFF1A1A1A);
            context.fill(centerX - panelWidth / 2, centerY - panelHeight / 2, 
                        centerX + panelWidth / 2, centerY - panelHeight / 2 + 1, themeColor);
            
            // Title
            String title = "Music Player Control";
            int titleWidth = textRenderer.getWidth(title);
            context.drawText(textRenderer, title, centerX - titleWidth / 2, centerY - 185, 0xFFFFFFFF, false);
            
            // LEFT PANEL: Controls
            int leftX = centerX - panelWidth / 2 + 10;
            int startY = centerY - 160;
            
            // Volume
            context.drawText(textRenderer, "Volume: " + volume + "%", leftX, startY, 0xFFAAAAAA, false);
            int volSliderX = leftX;
            int volSliderY = startY + 15;
            int sliderWidth = leftPanelWidth - 20;
            int sliderHeight = 4;
            
            context.fill(volSliderX, volSliderY, volSliderX + sliderWidth, volSliderY + sliderHeight, 0xFF444444);
            int volFillWidth = (int)(sliderWidth * (volume / 100.0f));
            context.fill(volSliderX, volSliderY, volSliderX + volFillWidth, volSliderY + sliderHeight, themeColor);
            context.fill(volSliderX + volFillWidth - 3, volSliderY - 4, volSliderX + volFillWidth + 3, volSliderY + sliderHeight + 4, 0xFFFFFFFF);

            
            // Seek
            com.absolute.client.audio.AudioPlayerManager audioManager = 
                com.absolute.client.audio.AudioPlayerManager.getInstance();
            com.sedmelluq.discord.lavaplayer.track.AudioTrack track = audioManager.getCurrentTrack();
            
            int seekY = startY + 35;
            if (track != null) {
                if (!draggingSeek) {
                    seekSeconds = (int)(track.getPosition() / 1000);
                }
                
                long duration = track.getDuration() / 1000;
                String seekLabel = String.format("Seek: %d:%02d / %d:%02d", 
                    seekSeconds / 60, seekSeconds % 60, duration / 60, duration % 60);
                context.drawText(textRenderer, seekLabel, leftX, seekY, 0xFFAAAAAA, false);
                
                int seekSliderX = leftX;
                int seekSliderY = seekY + 15;
                context.fill(seekSliderX, seekSliderY, seekSliderX + sliderWidth, seekSliderY + sliderHeight, 0xFF444444);
                
                if (duration > 0) {
                    int seekFillWidth = (int)(sliderWidth * (seekSeconds / (float)duration));
                    context.fill(seekSliderX, seekSliderY, seekSliderX + seekFillWidth, seekSliderY + sliderHeight, 0xFFFFAA00);
                    context.fill(seekSliderX + seekFillWidth - 3, seekSliderY - 4, seekSliderX + seekFillWidth + 3, seekSliderY + sliderHeight + 4, 0xFFFFFFFF);
                }
            } else {
                context.drawText(textRenderer, "Seek: No track", leftX, seekY, 0xFF888888, false);
            }
            
            // URL
            int urlY = seekY + 35;
            context.drawText(textRenderer, "URL:", leftX, urlY, 0xFFAAAAAA, false);
            
            int urlBoxX = leftX;
            int urlBoxY = urlY + 15;
            int urlBoxW = leftPanelWidth - 20;
            int urlBoxH = 20;
            
            int borderColor = editingUrl ? themeColor : 0xFF444444;
            context.fill(urlBoxX, urlBoxY, urlBoxX + urlBoxW, urlBoxY + 1, borderColor);
            context.fill(urlBoxX, urlBoxY + urlBoxH - 1, urlBoxX + urlBoxW, urlBoxY + urlBoxH, borderColor);
            context.fill(urlBoxX, urlBoxY, urlBoxX + 1, urlBoxY + urlBoxH, borderColor);
            context.fill(urlBoxX + urlBoxW - 1, urlBoxY, urlBoxX + urlBoxW, urlBoxY + urlBoxH, borderColor);
            context.fill(urlBoxX + 1, urlBoxY + 1, urlBoxX + urlBoxW - 1, urlBoxY + urlBoxH - 1, 0xFF000000);
            
            String displayUrl = tempUrl.isEmpty() && !editingUrl ? "Click to paste URL..." : tempUrl;
            int maxWidth = urlBoxW - 10;
            String visibleUrl = displayUrl;
            int scrollOffset = 0;
            
            if (editingUrl && textRenderer.getWidth(visibleUrl) > maxWidth) {
                String textBeforeCursor = tempUrl.substring(0, Math.min(cursorPosition, tempUrl.length()));
                int cursorX = textRenderer.getWidth(textBeforeCursor);
                if (cursorX > maxWidth) scrollOffset = cursorX - maxWidth + 20;
                
                int startIndex = 0;
                int currentWidth = 0;
                for (int i = 0; i < visibleUrl.length(); i++) {
                    int charWidth = textRenderer.getWidth(String.valueOf(visibleUrl.charAt(i)));
                    if (currentWidth + charWidth > scrollOffset) {
                        startIndex = i;
                        break;
                    }
                    currentWidth += charWidth;
                }
                visibleUrl = visibleUrl.substring(startIndex);
                while (textRenderer.getWidth(visibleUrl) > maxWidth && visibleUrl.length() > 0) {
                    visibleUrl = visibleUrl.substring(0, visibleUrl.length() - 1);
                }
            } else if (!editingUrl) {
                while (textRenderer.getWidth(visibleUrl) > maxWidth && visibleUrl.length() > 0) {
                    visibleUrl = visibleUrl.substring(0, visibleUrl.length() - 1);
                }
            }
            
            context.drawText(textRenderer, visibleUrl, urlBoxX + 5, urlBoxY + 6, 
                           editingUrl ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            
            if (editingUrl && System.currentTimeMillis() - cursorBlinkTime < 500) {
                String textBeforeCursor = tempUrl.substring(0, Math.min(cursorPosition, tempUrl.length()));
                int cursorX = urlBoxX + 5 + textRenderer.getWidth(textBeforeCursor) - scrollOffset;
                if (cursorX >= urlBoxX + 5 && cursorX <= urlBoxX + urlBoxW - 5) {
                    context.fill(cursorX, urlBoxY + 4, cursorX + 1, urlBoxY + 16, 0xFFFFFFFF);
                }
            }
            if (System.currentTimeMillis() - cursorBlinkTime > 1000) {
                cursorBlinkTime = System.currentTimeMillis();
            }

            
            // Control Buttons
            int buttonY = urlBoxY + 35;
            int buttonWidth = 90;
            int buttonHeight = 20;
            int buttonSpacing = 5;
            
            // Row 1: Pause, Play, Stop
            int btn1X = leftX;
            boolean pauseHovered = mouseX >= btn1X && mouseX <= btn1X + buttonWidth && 
                                  mouseY >= buttonY && mouseY <= buttonY + buttonHeight;
            context.fill(btn1X, buttonY, btn1X + buttonWidth, buttonY + buttonHeight, 
                        pauseHovered ? themeColorDark : 0xFF444444);
            String pauseText = "Pause";
            context.drawText(textRenderer, pauseText, 
                           btn1X + buttonWidth / 2 - textRenderer.getWidth(pauseText) / 2, 
                           buttonY + 6, 0xFFFFFFFF, false);
            
            int btn2X = btn1X + buttonWidth + buttonSpacing;
            boolean playHovered = mouseX >= btn2X && mouseX <= btn2X + buttonWidth && 
                                 mouseY >= buttonY && mouseY <= buttonY + buttonHeight;
            context.fill(btn2X, buttonY, btn2X + buttonWidth, buttonY + buttonHeight, 
                        playHovered ? themeColorDark : 0xFF444444);
            String playText = "Play";
            context.drawText(textRenderer, playText, 
                           btn2X + buttonWidth / 2 - textRenderer.getWidth(playText) / 2, 
                           buttonY + 6, 0xFFFFFFFF, false);
            
            int btn3X = btn2X + buttonWidth + buttonSpacing;
            boolean stopHovered = mouseX >= btn3X && mouseX <= btn3X + buttonWidth && 
                                 mouseY >= buttonY && mouseY <= buttonY + buttonHeight;
            context.fill(btn3X, buttonY, btn3X + buttonWidth, buttonY + buttonHeight, 
                        stopHovered ? 0xFFAA0000 : 0xFF444444);
            String stopText = "Stop";
            context.drawText(textRenderer, stopText, 
                           btn3X + buttonWidth / 2 - textRenderer.getWidth(stopText) / 2, 
                           buttonY + 6, 0xFFFFFFFF, false);
            
            // Row 2: Previous, Next, Auto-Play
            int button2Y = buttonY + buttonHeight + buttonSpacing;
            boolean prevHovered = mouseX >= btn1X && mouseX <= btn1X + buttonWidth && 
                                 mouseY >= button2Y && mouseY <= button2Y + buttonHeight;
            context.fill(btn1X, button2Y, btn1X + buttonWidth, button2Y + buttonHeight, 
                        prevHovered ? 0xFF0088FF : 0xFF444444);
            String prevText = "Previous";
            context.drawText(textRenderer, prevText, 
                           btn1X + buttonWidth / 2 - textRenderer.getWidth(prevText) / 2, 
                           button2Y + 6, 0xFFFFFFFF, false);
            
            boolean nextHovered = mouseX >= btn2X && mouseX <= btn2X + buttonWidth && 
                                 mouseY >= button2Y && mouseY <= button2Y + buttonHeight;
            context.fill(btn2X, button2Y, btn2X + buttonWidth, button2Y + buttonHeight, 
                        nextHovered ? 0xFF0088FF : 0xFF444444);
            String nextText = "Next";
            context.drawText(textRenderer, nextText, 
                           btn2X + buttonWidth / 2 - textRenderer.getWidth(nextText) / 2, 
                           button2Y + 6, 0xFFFFFFFF, false);
            
            boolean autoPlayEnabled = audioManager.isAutoPlay();
            boolean autoPlayHovered = mouseX >= btn3X && mouseX <= btn3X + buttonWidth && 
                                     mouseY >= button2Y && mouseY <= button2Y + buttonHeight;
            context.fill(btn3X, button2Y, btn3X + buttonWidth, button2Y + buttonHeight, 
                        autoPlayEnabled ? themeColorDark : (autoPlayHovered ? 0xFF666666 : 0xFF444444));
            String autoPlayText = "Auto-Play";
            context.drawText(textRenderer, autoPlayText, 
                           btn3X + buttonWidth / 2 - textRenderer.getWidth(autoPlayText) / 2, 
                           button2Y + 6, autoPlayEnabled ? 0xFFFFFFFF : 0xFFAAAAAA, false);

            
            // RIGHT PANEL: Playlist
            int rightX = centerX - panelWidth / 2 + leftPanelWidth + 20;
            int rightY = centerY - 160;
            
            // Playlist panel background
            context.fill(rightX, rightY, rightX + rightPanelWidth, rightY + 340, 0xFF0A0A0A);
            context.fill(rightX, rightY, rightX + rightPanelWidth, rightY + 1, themeColor);
            
            // Playlist title
            String playlistTitle = "Playlist (" + audioManager.getPlaylistSize() + ")";
            context.drawText(textRenderer, playlistTitle, rightX + 5, rightY + 5, 0xFFFFFFFF, false);
            
            // Playlist items
            java.util.List<String> playlist = audioManager.getPlaylist();
            int itemHeight = 30;
            int visibleItems = 9;
            int listY = rightY + 20;
            int listHeight = visibleItems * itemHeight;
            
            // Scrollbar
            if (playlist.size() > visibleItems) {
                int scrollbarX = rightX + rightPanelWidth - 8;
                int scrollbarHeight = listHeight;
                context.fill(scrollbarX, listY, scrollbarX + 6, listY + scrollbarHeight, 0xFF222222);
                
                int scrollbarThumbHeight = Math.max(20, scrollbarHeight * visibleItems / playlist.size());
                int maxScroll = Math.max(0, playlist.size() - visibleItems);
                int scrollbarY = listY + (scrollbarHeight - scrollbarThumbHeight) * playlistScroll / Math.max(1, maxScroll);
                context.fill(scrollbarX, scrollbarY, scrollbarX + 6, scrollbarY + scrollbarThumbHeight, themeColor);
            }
            
            // Render playlist items
            for (int i = playlistScroll; i < Math.min(playlist.size(), playlistScroll + visibleItems); i++) {
                int itemY = listY + (i - playlistScroll) * itemHeight;
                String url = playlist.get(i);
                
                boolean isCurrentTrack = (i == audioManager.getCurrentTrackIndex());
                boolean isHovered = mouseX >= rightX && mouseX <= rightX + rightPanelWidth - 10 && 
                                   mouseY >= itemY && mouseY <= itemY + itemHeight;
                
                // Item background
                int bgColor = isCurrentTrack ? 0xFF003300 : (isHovered ? 0xFF222222 : 0xFF111111);
                context.fill(rightX + 2, itemY, rightX + rightPanelWidth - 10, itemY + itemHeight - 2, bgColor);
                
                // Track number
                String trackNum = (i + 1) + ".";
                context.drawText(textRenderer, trackNum, rightX + 5, itemY + 3, 
                               isCurrentTrack ? themeColor : 0xFF888888, false);
                
                // URL (truncated)
                String displayTrackUrl = url;
                int maxTrackWidth = rightPanelWidth - 40;
                while (textRenderer.getWidth(displayTrackUrl) > maxTrackWidth && displayTrackUrl.length() > 0) {
                    displayTrackUrl = displayTrackUrl.substring(0, displayTrackUrl.length() - 1);
                }
                if (displayTrackUrl.length() < url.length()) {
                    displayTrackUrl += "...";
                }
                context.drawText(textRenderer, displayTrackUrl, rightX + 25, itemY + 3, 
                               isCurrentTrack ? 0xFFFFFFFF : 0xFFAAAAAA, false);
                
                // Remove button
                if (isHovered) {
                    int removeX = rightX + rightPanelWidth - 25;
                    int removeY = itemY + 5;
                    boolean removeHovered = mouseX >= removeX && mouseX <= removeX + 15 && 
                                           mouseY >= removeY && mouseY <= removeY + 15;
                    context.fill(removeX, removeY, removeX + 15, removeY + 15, 
                               removeHovered ? 0xFFAA0000 : 0xFF660000);
                    context.drawText(textRenderer, "X", removeX + 4, removeY + 3, 0xFFFFFFFF, false);
                }
            }
            
            // Playlist control buttons
            int plButtonY = rightY + 300;
            int plButtonWidth = (rightPanelWidth - 15) / 2;
            int plButtonHeight = 20;
            
            // Add to Playlist button
            int addBtnX = rightX + 5;
            boolean addHovered = mouseX >= addBtnX && mouseX <= addBtnX + plButtonWidth && 
                                mouseY >= plButtonY && mouseY <= plButtonY + plButtonHeight;
            context.fill(addBtnX, plButtonY, addBtnX + plButtonWidth, plButtonY + plButtonHeight, 
                        addHovered ? 0xFF00AA00 : 0xFF444444);
            String addText = "Add URL";
            context.drawText(textRenderer, addText, 
                           addBtnX + plButtonWidth / 2 - textRenderer.getWidth(addText) / 2, 
                           plButtonY + 6, 0xFFFFFFFF, false);
            
            // Clear Playlist button
            int clearBtnX = addBtnX + plButtonWidth + 5;
            boolean clearHovered = mouseX >= clearBtnX && mouseX <= clearBtnX + plButtonWidth && 
                                  mouseY >= plButtonY && mouseY <= plButtonY + plButtonHeight;
            context.fill(clearBtnX, plButtonY, clearBtnX + plButtonWidth, plButtonY + plButtonHeight, 
                        clearHovered ? 0xFFAA0000 : 0xFF444444);
            String clearText = "Clear";
            context.drawText(textRenderer, clearText, 
                           clearBtnX + plButtonWidth / 2 - textRenderer.getWidth(clearText) / 2, 
                           plButtonY + 6, 0xFFFFFFFF, false);
            
            // Play Playlist button
            int playPlBtnY = plButtonY + plButtonHeight + 5;
            boolean playPlHovered = mouseX >= addBtnX && mouseX <= addBtnX + rightPanelWidth - 10 && 
                                   mouseY >= playPlBtnY && mouseY <= playPlBtnY + plButtonHeight;
            context.fill(addBtnX, playPlBtnY, addBtnX + rightPanelWidth - 10, playPlBtnY + plButtonHeight, 
                        playPlHovered ? 0xFF0088FF : 0xFF444444);
            String playPlText = "Play Playlist";
            context.drawText(textRenderer, playPlText, 
                           addBtnX + (rightPanelWidth - 10) / 2 - textRenderer.getWidth(playPlText) / 2, 
                           playPlBtnY + 6, 0xFFFFFFFF, false);
            
            // Instructions
            String instructions = editingUrl ? "Enter: Save | ESC: Cancel | Ctrl+V: Paste" : "ESC: Close";
            int instrWidth = textRenderer.getWidth(instructions);
            context.drawText(textRenderer, instructions, centerX - instrWidth / 2, 
                           centerY + panelHeight / 2 - 15, 0xFF888888, false);
        }

        
        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button == 0) {
                int centerX = this.width / 2;
                int centerY = this.height / 2;
                int panelWidth = 700;
                int leftPanelWidth = 400;
                int rightPanelWidth = 280;
                
                int leftX = centerX - panelWidth / 2 + 10;
                int startY = centerY - 160;
                
                // Volume slider
                int volSliderX = leftX;
                int volSliderY = startY + 15;
                int sliderWidth = leftPanelWidth - 20;
                int sliderHeight = 4;
                
                if (mouseX >= volSliderX && mouseX <= volSliderX + sliderWidth && 
                    mouseY >= volSliderY - 4 && mouseY <= volSliderY + sliderHeight + 4) {
                    draggingSlider = true;
                    updateVolume(mouseX);
                    return true;
                }
                
                // Seek slider
                com.absolute.client.audio.AudioPlayerManager audioManager = 
                    com.absolute.client.audio.AudioPlayerManager.getInstance();
                com.sedmelluq.discord.lavaplayer.track.AudioTrack track = audioManager.getCurrentTrack();
                if (track != null) {
                    int seekY = startY + 35;
                    int seekSliderX = leftX;
                    int seekSliderY = seekY + 15;
                    
                    if (mouseX >= seekSliderX && mouseX <= seekSliderX + sliderWidth && 
                        mouseY >= seekSliderY - 4 && mouseY <= seekSliderY + sliderHeight + 4) {
                        draggingSeek = true;
                        updateSeek(mouseX, track);
                        return true;
                    }
                }
                
                // URL box
                int seekY = startY + 35;
                int urlY = seekY + 35;
                int urlBoxX = leftX;
                int urlBoxY = urlY + 15;
                int urlBoxW = leftPanelWidth - 20;
                int urlBoxH = 20;
                
                if (mouseX >= urlBoxX && mouseX <= urlBoxX + urlBoxW && 
                    mouseY >= urlBoxY && mouseY <= urlBoxY + urlBoxH) {
                    editingUrl = !editingUrl;
                    if (editingUrl) {
                        cursorPosition = tempUrl.length();
                        cursorBlinkTime = System.currentTimeMillis();
                    } else {
                        musicModule.setUrl(tempUrl);
                    }
                    return true;
                }
                
                // Control buttons
                int buttonY = urlBoxY + 35;
                int buttonWidth = 90;
                int buttonHeight = 20;
                int buttonSpacing = 5;
                
                int btn1X = leftX;
                int btn2X = btn1X + buttonWidth + buttonSpacing;
                int btn3X = btn2X + buttonWidth + buttonSpacing;
                
                // Row 1: Pause, Play, Stop
                if (mouseX >= btn1X && mouseX <= btn1X + buttonWidth && 
                    mouseY >= buttonY && mouseY <= buttonY + buttonHeight) {
                    musicModule.pauseToggle();
                    return true;
                }
                
                if (mouseX >= btn2X && mouseX <= btn2X + buttonWidth && 
                    mouseY >= buttonY && mouseY <= buttonY + buttonHeight) {
                    musicModule.setUrl(tempUrl);
                    if (!musicModule.isEnabled()) {
                        musicModule.toggle();
                    } else {
                        musicModule.replay();
                    }
                    return true;
                }
                
                if (mouseX >= btn3X && mouseX <= btn3X + buttonWidth && 
                    mouseY >= buttonY && mouseY <= buttonY + buttonHeight) {
                    if (musicModule.isEnabled()) {
                        musicModule.toggle();
                    }
                    return true;
                }
                
                // Row 2: Previous, Next, Auto-Play
                int button2Y = buttonY + buttonHeight + buttonSpacing;
                
                if (mouseX >= btn1X && mouseX <= btn1X + buttonWidth && 
                    mouseY >= button2Y && mouseY <= button2Y + buttonHeight) {
                    audioManager.playPrevious();
                    return true;
                }
                
                if (mouseX >= btn2X && mouseX <= btn2X + buttonWidth && 
                    mouseY >= button2Y && mouseY <= button2Y + buttonHeight) {
                    audioManager.playNext();
                    return true;
                }
                
                if (mouseX >= btn3X && mouseX <= btn3X + buttonWidth && 
                    mouseY >= button2Y && mouseY <= button2Y + buttonHeight) {
                    audioManager.setAutoPlay(!audioManager.isAutoPlay());
                    return true;
                }
                
                // Playlist panel
                int rightX = centerX - panelWidth / 2 + leftPanelWidth + 20;
                int rightY = centerY - 160;
                
                // Playlist items - click to play or remove
                java.util.List<String> playlist = audioManager.getPlaylist();
                int itemHeight = 30;
                int visibleItems = 9;
                int listY = rightY + 20;
                
                for (int i = playlistScroll; i < Math.min(playlist.size(), playlistScroll + visibleItems); i++) {
                    int itemY = listY + (i - playlistScroll) * itemHeight;
                    
                    // Remove button
                    int removeX = rightX + rightPanelWidth - 25;
                    int removeY = itemY + 5;
                    if (mouseX >= removeX && mouseX <= removeX + 15 && 
                        mouseY >= removeY && mouseY <= removeY + 15) {
                        audioManager.removeFromPlaylist(i);
                        return true;
                    }
                    
                    // Click item to play
                    if (mouseX >= rightX && mouseX <= rightX + rightPanelWidth - 10 && 
                        mouseY >= itemY && mouseY <= itemY + itemHeight) {
                        audioManager.loadAndPlay(playlist.get(i));
                        if (!musicModule.isEnabled()) {
                            musicModule.toggle();
                        }
                        return true;
                    }
                }
                
                // Playlist buttons
                int plButtonY = rightY + 300;
                int plButtonWidth = (rightPanelWidth - 15) / 2;
                int plButtonHeight = 20;
                int addBtnX = rightX + 5;
                int clearBtnX = addBtnX + plButtonWidth + 5;
                
                // Add URL button
                if (mouseX >= addBtnX && mouseX <= addBtnX + plButtonWidth && 
                    mouseY >= plButtonY && mouseY <= plButtonY + plButtonHeight) {
                    if (!tempUrl.isEmpty()) {
                        audioManager.addToPlaylist(tempUrl);
                    }
                    return true;
                }
                
                // Clear button
                if (mouseX >= clearBtnX && mouseX <= clearBtnX + plButtonWidth && 
                    mouseY >= plButtonY && mouseY <= plButtonY + plButtonHeight) {
                    audioManager.clearPlaylist();
                    audioManager.stop();
                    if (musicModule.isEnabled()) {
                        musicModule.toggle();
                    }
                    return true;
                }
                
                // Play Playlist button
                int playPlBtnY = plButtonY + plButtonHeight + 5;
                if (mouseX >= addBtnX && mouseX <= addBtnX + rightPanelWidth - 10 && 
                    mouseY >= playPlBtnY && mouseY <= playPlBtnY + plButtonHeight) {
                    audioManager.playPlaylist();
                    if (!musicModule.isEnabled()) {
                        musicModule.toggle();
                    }
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        
        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            if (button == 0) {
                draggingSlider = false;
                draggingSeek = false;
            }
            return super.mouseReleased(mouseX, mouseY, button);
        }
        
        @Override
        public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
            if (button == 0) {
                if (draggingSlider) {
                    updateVolume(mouseX);
                    return true;
                }
                if (draggingSeek) {
                    com.sedmelluq.discord.lavaplayer.track.AudioTrack track = 
                        com.absolute.client.audio.AudioPlayerManager.getInstance().getCurrentTrack();
                    if (track != null) {
                        updateSeek(mouseX, track);
                    }
                    return true;
                }
            }
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
        
        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
            int centerX = this.width / 2;
            int centerY = this.height / 2;
            int panelWidth = 700;
            int leftPanelWidth = 400;
            int rightPanelWidth = 280;
            int rightX = centerX - panelWidth / 2 + leftPanelWidth + 20;
            int rightY = centerY - 160;
            
            // Check if mouse is over playlist panel
            if (mouseX >= rightX && mouseX <= rightX + rightPanelWidth && 
                mouseY >= rightY && mouseY <= rightY + 340) {
                com.absolute.client.audio.AudioPlayerManager audioManager = 
                    com.absolute.client.audio.AudioPlayerManager.getInstance();
                int playlistSize = audioManager.getPlaylistSize();
                int visibleItems = 9;
                int maxScroll = Math.max(0, playlistSize - visibleItems);
                
                playlistScroll -= (int)verticalAmount;
                playlistScroll = Math.max(0, Math.min(maxScroll, playlistScroll));
                return true;
            }
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
        
        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (editingUrl) {
                if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_ESCAPE) {
                    if (keyCode == GLFW.GLFW_KEY_ENTER) {
                        musicModule.setUrl(tempUrl);
                    }
                    editingUrl = false;
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                    if (cursorPosition > 0 && !tempUrl.isEmpty()) {
                        tempUrl = tempUrl.substring(0, cursorPosition - 1) + 
                                 tempUrl.substring(cursorPosition);
                        cursorPosition--;
                    }
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_DELETE) {
                    if (cursorPosition < tempUrl.length()) {
                        tempUrl = tempUrl.substring(0, cursorPosition) + 
                                 tempUrl.substring(cursorPosition + 1);
                    }
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_LEFT) {
                    if (cursorPosition > 0) cursorPosition--;
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_RIGHT) {
                    if (cursorPosition < tempUrl.length()) cursorPosition++;
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_HOME) {
                    cursorPosition = 0;
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_END) {
                    cursorPosition = tempUrl.length();
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_A && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                    tempUrl = "";
                    cursorPosition = 0;
                    return true;
                } else if (keyCode == GLFW.GLFW_KEY_V && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                    String clipboard = GLFW.glfwGetClipboardString(net.minecraft.client.MinecraftClient.getInstance().getWindow().getHandle());
                    if (clipboard != null) {
                        tempUrl = tempUrl.substring(0, cursorPosition) + clipboard + 
                                 tempUrl.substring(cursorPosition);
                        cursorPosition += clipboard.length();
                    }
                    return true;
                }
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        
        @Override
        public boolean charTyped(char chr, int modifiers) {
            if (editingUrl) {
                if (chr >= 32 && chr < 127) {
                    tempUrl = tempUrl.substring(0, cursorPosition) + chr + 
                             tempUrl.substring(cursorPosition);
                    cursorPosition++;
                }
                return true;
            }
            return super.charTyped(chr, modifiers);
        }
        
        private void updateVolume(double mouseX) {
            int centerX = this.width / 2;
            int panelWidth = 700;
            int leftPanelWidth = 400;
            int leftX = centerX - panelWidth / 2 + 10;
            int sliderX = leftX;
            int sliderWidth = leftPanelWidth - 20;
            
            if (mouseX >= sliderX && mouseX <= sliderX + sliderWidth) {
                volume = (int)((mouseX - sliderX) / sliderWidth * 100);
                volume = Math.max(0, Math.min(100, volume));
                musicModule.setVolume(volume / 100.0f);
            }
        }
        
        private void updateSeek(double mouseX, com.sedmelluq.discord.lavaplayer.track.AudioTrack track) {
            int centerX = this.width / 2;
            int panelWidth = 700;
            int leftPanelWidth = 400;
            int leftX = centerX - panelWidth / 2 + 10;
            int sliderX = leftX;
            int sliderWidth = leftPanelWidth - 20;
            
            if (mouseX >= sliderX && mouseX <= sliderX + sliderWidth) {
                long duration = track.getDuration() / 1000;
                seekSeconds = (int)((mouseX - sliderX) / sliderWidth * duration);
                seekSeconds = Math.max(0, Math.min((int)duration, seekSeconds));
                musicModule.seek(seekSeconds);
            }
        }
        
        @Override
        public void close() {
            if (this.client != null) {
                this.client.setScreen(parent);
            }
        }
        
        @Override
        public boolean shouldPause() {
            return false;
        }
        
        private int darkenColor(int color, float factor) {
            int a = (color >> 24) & 0xFF;
            int r = (int)(((color >> 16) & 0xFF) * factor);
            int g = (int)(((color >> 8) & 0xFF) * factor);
            int b = (int)((color & 0xFF) * factor);
            return (a << 24) | (r << 16) | (g << 8) | b;
        }
    }

}
