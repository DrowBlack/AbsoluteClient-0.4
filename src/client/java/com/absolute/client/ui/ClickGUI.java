package com.absolute.client.ui;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.settings.*;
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
        int bgAlpha = (int) (0x88 * openAnimation);
        context.fillGradient(0, 0, this.width, this.height, (bgAlpha << 24) | 0x000000, (bgAlpha << 24) | 0x000000);

        // Update and render snow particles
        if (snowEnabled) {
            // Ölü parçacıkları kaldır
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
                int alpha = (int) (particle.getAlpha() * 255);
                int color = (alpha << 24) | (baseColor & 0xFFFFFF);

                float size = particle.getSize();
                context.fill((int) particle.getX(), (int) particle.getY(),
                        (int) (particle.getX() + size),
                        (int) (particle.getY() + size), color);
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
                int alpha = (int) (particle.getAlpha() * openAnimation * 255);
                int color = (alpha << 24) | (baseColor & 0xFFFFFF);

                float size = particle.getSize();
                context.fill((int) particle.getX(), (int) particle.getY(),
                        (int) (particle.getX() + size),
                        (int) (particle.getY() + size), color);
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

        // Render Tetris panel
        if (tetrisPanel != null) {
            tetrisPanel.render(context, mouseX, mouseY, delta);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // HUD Editor button click
        if (hudEditorButton != null && hudEditorButton.mouseClicked(mouseX, mouseY, button)) {
            client.setScreen(new com.absolute.client.hud.core.HudEditorScreen());
            return true;
        }

        // Tetris panel click
        if (tetrisPanel != null && tetrisPanel.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        // Theme menu click
        if (themeMenu.isVisible()) {
            return themeMenu.mouseClicked(mouseX, mouseY, button);
        }

        for (Frame frame : frames) {
            if (frame.mouseClicked(mouseX, mouseY, button))
                return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (Frame frame : frames) {
            frame.mouseReleased(mouseX, mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Tetris panel key input
        if (tetrisPanel != null && tetrisPanel.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }

        for (Frame frame : frames) {
            if (frame.keyPressed(keyCode, scanCode, modifiers))
                return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        super.close();
        com.absolute.client.module.impl.client.ClickGuiModule clickGui = (com.absolute.client.module.impl.client.ClickGuiModule) ModuleManager.INSTANCE
                .getModules().stream().filter(m -> m instanceof com.absolute.client.module.impl.client.ClickGuiModule)
                .findFirst().orElse(null);
        if (clickGui != null)
            clickGui.disable();
    }

    private class Frame {
        // ... (Frame logic is fine, but we need to verify ModuleButton uses dynamic
        // height in render loop if we change it)
        // Actually, ModuleButton.render iterates components. We need to check
        // ModuleButton.getHeight and render loop.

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
                    if (moduleButton.mouseClicked(mouseX, mouseY, button))
                        return true;
                }
            }
            return false;
        }

        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (open) {
                for (ModuleButton moduleButton : buttons) {
                    if (moduleButton.keyPressed(keyCode, scanCode, modifiers))
                        return true;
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
                } else if (setting instanceof ColorSetting) {
                    components.add(new ColorComponent((ColorSetting) setting, this, settingOffset));
                }
                // We won't increment settingOffset here because we calculate it dynamically now
                // Wait, logic check: in render() we recalculate offset based on heights.
                // In constructor we pass an initial offset.
                // The BindComponent has 16.
                // The next has 32.
                // If we rely on render() to layout, the 'offset' passed to constructor is less
                // critical,
                // BUT ModuleButton.render loop logic:
                /*
                 * for (Component comp : components) {
                 * comp.offset = compOffset;
                 * ...
                 * compOffset += comp.getHeight();
                 * }
                 */
                // So constructor offsets are overridden.
                // But we must ensure 'settingOffset' increment logic is correct if used
                // elsewhere?
                // It seems unused inside the loop except for passing to constructor.
                // So adding it is fine.
            }
        }

        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = parent.x;
            int y = parent.y + offset;
            int width = parent.width;

            long time = System.currentTimeMillis();
            if (lastTime == 0)
                lastTime = time;
            long diff = time - lastTime;
            lastTime = time;

            float speed = 0.01f * diff;
            if (open)
                animationProgress = Math.min(1.0f, animationProgress + speed);
            else
                animationProgress = Math.max(0.0f, animationProgress - speed);

            int activeColor = parent.themeColor;
            context.fill(x, y, x + width, y + 16,
                    module.isEnabled() ? (activeColor & 0x00FFFFFF) | 0x99000000 : 0x99000000);
            context.drawText(textRenderer, module.getName(), x + 4, y + 4, module.isEnabled() ? 0xFFFFFFFF : 0xFFAAAAAA,
                    false);

            if (animationProgress > 0) {
                int compOffset = 16;
                double totalCompHeight = 0;
                for (Component comp : components)
                    totalCompHeight += comp.getHeight();

                double expandedHeight = totalCompHeight * animationProgress;

                for (Component comp : components) {
                    if (comp.getHeight() == 0)
                        continue;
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
            for (Component comp : components)
                totalCompHeight += comp.getHeight();
            return 16 + (int) (totalCompHeight * animationProgress);
        }

        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = parent.x;
            int y = parent.y + offset;
            if (mouseX >= x && mouseX <= x + parent.width && mouseY >= y && mouseY <= y + 16) {
                if (button == 0) {
                    module.toggle();
                    return true;
                } else if (button == 1) {
                    if (module instanceof com.absolute.client.module.impl.render.Xray
                            || module instanceof com.absolute.client.module.impl.render.BlockESP) {
                        net.minecraft.client.MinecraftClient.getInstance()
                                .setScreen(new BlockSelectionScreen(module, ClickGUI.this));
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
                    if (comp.mouseClicked(mouseX, mouseY, button))
                        return true;
                }
            }
            return false;
        }

        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (open) {
                for (Component comp : components) {
                    if (comp.keyPressed(keyCode, scanCode, modifiers))
                        return true;
                }
            }
            return false;
        }

        public void mouseReleased(double mouseX, double mouseY, int button) {
            if (open) {
                for (Component comp : components) {
                    if (comp.getHeight() == 0)
                        continue;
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

        public void mouseReleased(double mouseX, double mouseY, int button) {
        }

        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            return false;
        }

        public int getHeight() {
            return setting != null && !setting.isVisible() ? 0 : 16;
        }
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
            context.drawText(textRenderer, colorSetting.getName(), x + 4, y + 4, 0xFFAAAAAA, false);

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

                if (draggingR)
                    r = getValue(mouseX, x, width);
                if (draggingG)
                    g = getValue(mouseX, x, width);
                if (draggingB)
                    b = getValue(mouseX, x, width);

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
            if (percent < 0)
                percent = 0;
            if (percent > 1)
                percent = 1;
            return (int) (255 * percent);
        }

        private void drawSlider(DrawContext context, int x, int y, int width, int value, int color, String label) {
            int themeColor = parent.parent.themeColor;
            context.fill(x, y, x + width, y + 16, 0x99000000);
            context.drawText(textRenderer, label + ": " + value, x + 4, y + 4, 0xFFCCCCCC, false);
            double percent = value / 255.0;
            int barWidth = width - 40;
            context.fill(x + 36, y + 6, x + 36 + barWidth, y + 10, 0x55555555);
            context.fill(x + 36, y + 6, x + 36 + (int) (barWidth * percent), y + 10, themeColor);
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
                if (isHoveredSlider(mouseX, mouseY, x, y + 16, width)) {
                    draggingR = true;
                    return true;
                }
                if (isHoveredSlider(mouseX, mouseY, x, y + 32, width)) {
                    draggingG = true;
                    return true;
                }
                if (isHoveredSlider(mouseX, mouseY, x, y + 48, width)) {
                    draggingB = true;
                    return true;
                }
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
            context.drawText(textRenderer, boolSetting.getName(), x + 4, y + 4, 0xFFAAAAAA, false);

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
            if (lastTime == 0)
                lastTime = time;
            long diff = time - lastTime;
            lastTime = time;

            float speed = 0.01f * diff;
            if (open)
                animationProgress = Math.min(1.0f, animationProgress + speed);
            else
                animationProgress = Math.max(0.0f, animationProgress - speed);

            context.fill(x, y, x + width, y + 16, 0x99111111);
            context.drawText(textRenderer, modeSetting.getName() + ": " + modeSetting.getValue(), x + 4, y + 4,
                    0xFFAAAAAA, false);

            // Render expanded options if Theme setting
            if (modeSetting.getName().equals("Theme") && animationProgress > 0) {
                List<String> modes = modeSetting.getModes();

                for (int i = 0; i < modes.size(); i++) {
                    String mode = modes.get(i);
                    int itemY = y + 16 + (i * 16);

                    // Calculate animation offset - items slide down
                    float itemProgress = Math.max(0, animationProgress - (i * 0.08f));
                    if (itemProgress <= 0)
                        continue;

                    int displayY = (int) (itemY - (16 * (1 - itemProgress)));

                    // Hover effect
                    boolean hovered = mouseX >= x && mouseX <= x + width &&
                            mouseY >= displayY && mouseY <= displayY + 16;

                    if (hovered) {
                        context.fill(x + 1, displayY, x + width - 1, displayY + 16, 0x44FFFFFF);
                    }

                    // Theme color indicator
                    Theme theme = ThemeManager.getTheme(mode);
                    int themeColor = theme != null
                            ? (theme.isAnimated() ? theme.getAnimatedColor() : theme.getPrimaryColor())
                            : 0xFFFFFFFF;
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

                            if (draggingR)
                                r = getColorValue(mouseX, x, width);
                            if (draggingG)
                                g = getColorValue(mouseX, x, width);
                            if (draggingB)
                                b = getColorValue(mouseX, x, width);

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
            if (percent < 0)
                percent = 0;
            if (percent > 1)
                percent = 1;
            return (int) (255 * percent);
        }

        private void drawColorSlider(DrawContext context, int x, int y, int width, int value, int color, String label) {
            int themeColor = parent.parent.themeColor;
            context.fill(x, y, x + width, y + 16, 0x99000000);
            context.drawText(textRenderer, label + ": " + value, x + 4, y + 4, 0xFFCCCCCC, false);
            double percent = value / 255.0;
            int barWidth = width - 40;
            context.fill(x + 36, y + 6, x + 36 + barWidth, y + 10, 0x55555555);
            context.fill(x + 36, y + 6, x + 36 + (int) (barWidth * percent), y + 10, themeColor);
        }

        @Override
        public int getHeight() {
            if (modeSetting.getName().equals("Theme")) {
                List<String> modes = modeSetting.getModes();
                int totalHeight = modes.size() * 16;
                int baseHeight = 16 + (int) (totalHeight * animationProgress);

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
                    if (itemProgress <= 0)
                        continue;

                    int displayY = (int) (itemY - (16 * (1 - itemProgress)));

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
                        if (isHoveredColorSlider(mouseX, mouseY, x, sliderY, width)) {
                            draggingR = true;
                            return true;
                        }
                        if (isHoveredColorSlider(mouseX, mouseY, x, sliderY + 16, width)) {
                            draggingG = true;
                            return true;
                        }
                        if (isHoveredColorSlider(mouseX, mouseY, x, sliderY + 32, width)) {
                            draggingB = true;
                            return true;
                        }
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
        private boolean collapsed = true;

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
            context.drawText(textRenderer, numSetting.getName() + ": " + String.format("%.2f", numSetting.getValue()),
                    x + 4, y + 4, 0xFFAAAAAA, false);

            // Show slider if not collapsed
            if (!collapsed) {
                double sliderWidth = width - 8;
                double percent = (numSetting.getValue() - numSetting.getMin())
                        / (numSetting.getMax() - numSetting.getMin());
                int activeColor = parent.parent.themeColor;
                context.fill(x + 4, y + 14, x + width - 4, y + 15, (activeColor & 0x00FFFFFF) | 0x55000000);
                context.fill(x + 4, y + 14, x + 4 + (int) (sliderWidth * percent), y + 15, activeColor);
            }
        }

        private void setValue(double mouseX, int x, int width) {
            double percent = (mouseX - (x + 4)) / (width - 8);
            if (percent < 0)
                percent = 0;
            if (percent > 1)
                percent = 1;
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

            String keyName = binding ? "..."
                    : (module.getKey() == GLFW.GLFW_KEY_UNKNOWN ? "None" : GLFW.glfwGetKeyName(module.getKey(), 0));
            if (keyName == null)
                keyName = "Key " + module.getKey();
            if (binding)
                keyName = "Listening...";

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

    private class TetrisPanel {
        private final int x, y, width, height;
        private com.absolute.client.module.impl.games.TetrisModule tetrisModule;
        private com.absolute.client.game.tetris.TetrisInputHandler inputHandler;

        public TetrisPanel(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            // Get Tetris module
            if (tetrisModule == null) {
                tetrisModule = (com.absolute.client.module.impl.games.TetrisModule) ModuleManager.INSTANCE
                        .getModule(com.absolute.client.module.impl.games.TetrisModule.class);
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
                // Initialize input handler if needed
                if (inputHandler == null) {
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

        private void renderGameInPanel(DrawContext context, com.absolute.client.game.tetris.TetrisGame game,
                int offsetX, int offsetY) {
            final int CELL_SIZE = 12; // Even smaller cells for compact panel
            final int[] COLORS = {
                    0xFF000000, // Empty (black)
                    0xFF00FFFF, // I - Cyan
                    0xFFFFFF00, // O - Yellow
                    0xFFFF00FF, // T - Magenta
                    0xFF00FF00, // S - Green
                    0xFFFF0000, // Z - Red
                    0xFF0000FF, // J - Blue
                    0xFFFF8800 // L - Orange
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

            // Draw score and level below board
            int infoY = offsetY + boardHeight + 5;
            context.drawText(textRenderer, "Score: " + game.getScore(), offsetX, infoY, 0xFFFFFFFF, false);
            context.drawText(textRenderer, "Level: " + game.getLevel(), offsetX, infoY + 12, 0xFFFFFFFF, false);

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
            // Panel doesn't handle clicks - use module toggle in Games category
            return false;
        }

        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            // Only handle input if Tetris is enabled and panel is active
            if (tetrisModule != null && tetrisModule.isEnabled() && inputHandler != null) {
                return inputHandler.handleKeyPress(keyCode);
            }
            return false;
        }
    }
}

