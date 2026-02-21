package com.absolute.client.ui.clickgui;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.impl.client.ClickGuiModule;
import com.absolute.client.settings.*;
import com.absolute.client.util.RenderUtil2;
import com.absolute.client.util.render.shaders.FBOManager;
import com.absolute.client.util.render.shaders.GlowProcessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class ClickGUI extends Screen {
    public List<Panel> panels = new ArrayList<>();
    public Panel hudPanel;
    
    public boolean hudEditorMode = false;
    
    public ColorSetting dragColorSet = null;
    public int dragColorType = 0;
    public float dragColorX = 0;
    public float dragColorW = 0;
    
    public NumberSetting dragNumSet = null;
    public float dragNumX = 0;
    public float dragNumW = 0;
    
    public StringSetting editingStringSetting = null;
    public String stringEditBuffer = "";

    private List<Particle> particles = new ArrayList<>();
    private final int PARTICLE_COUNT = 80; 
    private final int CONNECTION_DIST = 90;
    private Random random = new Random();

    private class Particle {
        float x, y, dx, dy;
        Particle(int w, int h) {
            x = random.nextInt(Math.max(1, w)); 
            y = random.nextInt(Math.max(1, h));
            dx = (random.nextFloat() - 0.5f) * 0.7f;
            dy = (random.nextFloat() - 0.5f) * 0.7f;
        }
        void update(int w, int h) {
            x += dx; y += dy;
            if (x < 0 || x > w) dx = -dx;
            if (y < 0 || y > h) dy = -dy;
        }
    }

    public ClickGUI() {
        super(Text.literal("Absolute Client"));
    }

    @Override
    protected void init() {
        if (!panels.isEmpty()) return;

        particles.clear();
        for(int i = 0; i < PARTICLE_COUNT; i++) {
            particles.add(new Particle(this.width, this.height));
        }
        
        int validCategories = Category.values().length - 1; 
        float panelWidth = 115f;
        float spacing = 15f;
        float totalWidth = (panelWidth * validCategories) + (spacing * (validCategories - 1));
        
        float startX = (this.width - totalWidth) / 2f; 
        
        int panelIndex = 0;
        for (Category category : Category.values()) {
            if (category == Category.HUD) continue; 
            
            Panel panel = new Panel(category, startX + (panelIndex * (panelWidth + spacing)), 30);
            
            List<Module> categoryModules = com.absolute.client.module.ModuleManager.INSTANCE.getModulesByCategory(category);
            for (Module mod : categoryModules) {
                panel.modules.add(mod);
            }
            
            panels.add(panel);
            panelIndex++;
        }

        hudPanel = new Panel(Category.HUD, this.width / 2f - (panelWidth / 2f), 30);
        List<Module> hudModules = com.absolute.client.module.ModuleManager.INSTANCE.getModulesByCategory(Category.HUD);
        for (Module mod : hudModules) {
            hudPanel.modules.add(mod);
        }
    }

    private List<Panel> getActivePanels() {
        if (hudEditorMode) return Arrays.asList(hudPanel);
        return panels;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        if (hudEditorMode) {
            super.renderBackground(context, mouseX, mouseY, delta);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        for (Panel p : panels) p.updateAnimation();
        hudPanel.updateAnimation();
        
        ClickGuiModule guiMod = com.absolute.client.module.ModuleManager.INSTANCE.getModule(ClickGuiModule.class);
        Color themeColor = new Color(50, 255, 150); 
        
        if (guiMod != null) {
            String t = guiMod.theme.getValue();
            if (t.equals("Dark")) themeColor = new Color(150, 150, 150);
            else if (t.equals("Blood")) themeColor = new Color(255, 50, 50);
            else if (t.equals("Ocean")) themeColor = new Color(50, 150, 255);
            else if (t.equals("Custom")) themeColor = new Color(guiMod.customColor.getRGB());
        }

        if (!hudEditorMode) {
            for (Particle pt : particles) pt.update(this.width, this.height);

            context.fill(0, 0, this.width, this.height, new Color(0, 0, 0, 100).getRGB());

            int r = themeColor.getRed();
            int g = themeColor.getGreen();
            int b = themeColor.getBlue();
            
            int colorBR = new Color(r, g, b, 100).getRGB();
            int colorFade = new Color(r, g, b, 0).getRGB();
            
            RenderUtil2.drawDiagonalGradient(context, 0, 0, this.width, this.height, 
                colorFade, colorFade, colorBR, colorFade
            );

            for (int i = 0; i < particles.size(); i++) {
                Particle p1 = particles.get(i);
                RenderUtil2.drawRoundedRect(context, p1.x - 1f, p1.y - 1f, 2f, 2f, 1f, new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), 120).getRGB());

                for (int j = i + 1; j < particles.size(); j++) {
                    Particle p2 = particles.get(j);
                    float dist = (float)Math.sqrt(Math.pow(p1.x - p2.x, 2) + Math.pow(p1.y - p2.y, 2));
                    if (dist < CONNECTION_DIST) {
                        float alpha = (1.0f - dist / CONNECTION_DIST) * (90f / 255f);
                        RenderUtil2.drawLine(
                            context.getMatrices(), p1.x, p1.y, 0f, p2.x, p2.y, 0f, 
                            themeColor.getRed() / 255f, themeColor.getGreen() / 255f, themeColor.getBlue() / 255f, alpha
                        );
                    }
                }
            }
        } else {
            int textWidth = this.textRenderer.getWidth("HUD EDITOR - Geri donmek icin [ESC]");
            context.drawTextWithShadow(this.textRenderer, "HUD EDITOR - Geri donmek icin [ESC]", (this.width - textWidth) / 2, 10, Color.WHITE.getRGB());
        }
        
        // GUI Switch Buttons (Top Right Corner) - REMOVED
        // Modern GUI button removed

        // ==========================================
        // FBO POST-PROCESSING (GLOW EFEKTI)
        // ==========================================
        
        // 1. Görünmez tuvali hazırla ve yazmaya başla
        FBOManager.checkSetup();
        FBOManager.glowFBO.beginWrite(true);
        FBOManager.glowFBO.setClearColor(0f, 0f, 0f, 0f);
        FBOManager.glowFBO.clear();

        // 2. Panelleri görünmez tuvale (FBO'ya) çiziyoruz (Bunlar parlamanın kaynağı olacak)
        for (Panel p : getActivePanels()) {
            p.draw(context, mouseX, mouseY, themeColor);
        }

        // 3. Ana Minecraft ekranına (Framebuffer'a) geri dönüyoruz
        MinecraftClient.getInstance().getFramebuffer().beginWrite(false);

        // 4. Görünmez tuvaldeki resmi al, Gaussian Blur ile dağıtıp ana ekrana (glow olarak) bas
        // Radius: 15 (Ne kadar uzağa yayılacağı), Exposure: 1.2f (Parlaklık şiddeti)
        GlowProcessor.renderGlow(15, 1.2f, themeColor);

        // 5. Gerçek panelleri net bir şekilde parlamanın üzerine çiziyoruz
        for (Panel p : getActivePanels()) {
            p.draw(context, mouseX, mouseY, themeColor);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Modern GUI button removed
        
        for (Panel p : getActivePanels()) {
            if (mouseX >= p.x && mouseX <= p.x + p.width && mouseY >= p.y && mouseY <= p.y + p.height) {
                if (button == 0) {
                    p.dragging = true;
                    p.dragX = (float)mouseX - p.x;
                    p.dragY = (float)mouseY - p.y;
                } else if (button == 1) {
                    p.open = !p.open;
                }
                return true;
            }
            
            if (p.open && p.currentHeight > p.height + 5 && mouseY >= p.y + p.height && mouseY <= p.y + p.currentHeight) {
                float modY = p.y + p.height - p.scrollAnim;
                for (Module mod : p.modules) {
                    if (mouseX >= p.x && mouseX <= p.x + p.width && mouseY >= modY && mouseY <= modY + p.height) {
                        if (button == 0) {
                            mod.toggle();
                        } else if (button == 1) {
                            // Special handling for MusicPlayer
                            if (mod instanceof com.absolute.client.module.impl.client.MusicPlayerModule) {
                                this.client.execute(() -> this.client.setScreen(new com.absolute.client.ui.MusicPlayerScreen()));
                            } else {
                                mod.expanded = !mod.expanded;
                            }
                        } else if (button == 2) {
                            mod.binding = true;
                            mod.bind = "...";
                        }
                        return true;
                    }
                    modY += p.height;

                    if (mod.expandAnim > 0.5f) {
                        float setY = modY;
                        for (Setting<?> set : mod.getSettings()) {
                            if (!set.isVisible()) continue;

                            float setHeight = 16;
                            if (set instanceof ColorSetting && ((ColorSetting) set).isOpen()) setHeight = 66;
                            else if (set instanceof ModeSetting && ((ModeSetting) set).isOpen()) setHeight = 16 + (((ModeSetting) set).getModes().size() * 16);

                            if (mouseX >= p.x && mouseX <= p.x + p.width && mouseY >= setY && mouseY <= setY + setHeight && mouseY <= modY + mod.expandAnim) {
                                if (button == 0) {
                                    if (set instanceof ModeSetting) {
                                        ModeSetting ms = (ModeSetting) set;
                                        if (mouseY <= setY + 16) {
                                            ms.cycle();
                                        } else if (ms.isOpen()) {
                                            int index = (int)((mouseY - (setY + 16)) / 16);
                                            if (index >= 0 && index < ms.getModes().size()) {
                                                ms.setValue(ms.getModes().get(index));
                                                ms.setOpen(false);
                                            }
                                        }
                                    } else if (set instanceof ColorSetting) {
                                        ColorSetting cs = (ColorSetting) set;
                                        if (mouseY > setY + 16) {
                                            dragColorSet = cs;
                                            dragColorX = p.x + 10;
                                            dragColorW = p.width - 20;
                                            if (mouseY >= setY + 20 && mouseY <= setY + 30) dragColorType = 1;
                                            else if (mouseY >= setY + 35 && mouseY <= setY + 45) dragColorType = 2;
                                            else if (mouseY >= setY + 50 && mouseY <= setY + 60) dragColorType = 3;
                                            updateColorDrag((float)mouseX);
                                        }
                                    } else if (set instanceof BooleanSetting) {
                                        BooleanSetting bs = (BooleanSetting) set;
                                        bs.setValue(!bs.getValue());
                                        
                                        if (bs.getName().equals("HUD Editor")) {
                                            this.hudEditorMode = bs.getValue();
                                        }
                                    } else if (set instanceof StringSetting) {
                                        StringSetting strSet = (StringSetting) set;
                                        if (editingStringSetting == strSet) {
                                            strSet.setValue(stringEditBuffer);
                                            editingStringSetting = null;
                                            stringEditBuffer = "";
                                        } else {
                                            editingStringSetting = strSet;
                                            stringEditBuffer = strSet.getValue();
                                        }
                                    } else if (set instanceof NumberSetting) {
                                        NumberSetting numSet = (NumberSetting) set;
                                        dragNumSet = numSet;
                                        dragNumX = p.x + 10;
                                        dragNumW = p.width - 20;
                                        updateNumberDrag((float)mouseX);
                                    }
                                } else if (button == 1) {
                                    if (set instanceof ColorSetting && mouseY <= setY + 16) {
                                        ColorSetting cs = (ColorSetting) set;
                                        cs.setOpen(!cs.isOpen());
                                    } else if (set instanceof ModeSetting && mouseY <= setY + 16) {
                                        ModeSetting ms = (ModeSetting) set;
                                        ms.setOpen(!ms.isOpen());
                                    }
                                }
                                return true;
                            }
                            setY += setHeight;
                        }
                        modY += mod.expandAnim;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (Panel p : getActivePanels()) p.dragging = false;
        dragColorSet = null;
        dragNumSet = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragColorSet != null) {
            updateColorDrag((float)mouseX);
            return true;
        }
        if (dragNumSet != null) {
            updateNumberDrag((float)mouseX);
            return true;
        }
        for (Panel p : getActivePanels()) {
            p.updatePosition((int)mouseX, (int)mouseY);
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        for (Panel p : getActivePanels()) {
            if (p.open && mouseX >= p.x && mouseX <= p.x + p.width && mouseY >= p.y && mouseY <= p.y + p.currentHeight) {
                p.scrollTarget -= verticalAmount * 30;
                float max = Math.max(0, p.contentHeight - 280);
                if (p.scrollTarget < -30) p.scrollTarget = -30;
                if (p.scrollTarget > max + 30) p.scrollTarget = max + 30;
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Handle StringSetting editing first
        if (editingStringSetting != null) {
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
            return true;
        }
        
        for (Panel p : getActivePanels()) {
            for (Module mod : p.modules) {
                if (mod.binding) {
                    if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                        mod.bind = "-";
                        mod.setKey(0); 
                    } else {
                        mod.bind = GLFW.glfwGetKeyName(keyCode, scanCode) != null ? GLFW.glfwGetKeyName(keyCode, scanCode).toUpperCase() : "KEY";
                        mod.setKey(keyCode);
                    }
                    mod.binding = false;
                    return true;
                }
            }
        }
        
        if (hudEditorMode && keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.hudEditorMode = false;
            ClickGuiModule guiMod = com.absolute.client.module.ModuleManager.INSTANCE.getModule(ClickGuiModule.class);
            if (guiMod != null) {
                guiMod.hudEditor.setValue(false);
            }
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

    private void updateColorDrag(float mouseX) {
        float val = (mouseX - dragColorX) / dragColorW;
        val = Math.max(0, Math.min(1, val));
        
        int rgb = dragColorSet.getRGB();
        float[] hsb = Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
        
        if (dragColorType == 1) hsb[0] = val;
        if (dragColorType == 2) hsb[1] = val;
        if (dragColorType == 3) hsb[2] = val;
        
        dragColorSet.setColor(Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]));
    }

    private void updateNumberDrag(float mouseX) {
        float percent = (mouseX - dragNumX) / dragNumW;
        percent = Math.max(0, Math.min(1, percent));
        
        double val = dragNumSet.getMin() + (dragNumSet.getMax() - dragNumSet.getMin()) * percent;
        double inc = dragNumSet.getIncrement();
        val = Math.round(val / inc) * inc;
        dragNumSet.setValue(val);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
    
    // GUI Switch Buttons
    private int modernGuiButtonX, modernGuiButtonY, modernGuiButtonWidth, modernGuiButtonHeight;
    
    private void renderModernGuiButton(DrawContext context, int mouseX, int mouseY, Color themeColor) {
        String buttonText = "Modern GUI";
        modernGuiButtonWidth = this.textRenderer.getWidth(buttonText) + 20;
        modernGuiButtonHeight = 24;
        modernGuiButtonX = this.width - modernGuiButtonWidth - 10;
        modernGuiButtonY = 10;
        
        boolean isHovered = mouseX >= modernGuiButtonX && mouseX <= modernGuiButtonX + modernGuiButtonWidth &&
                           mouseY >= modernGuiButtonY && mouseY <= modernGuiButtonY + modernGuiButtonHeight;
        
        // Button background
        int buttonColor = isHovered ? themeColor.brighter().getRGB() : themeColor.getRGB();
        RenderUtil2.drawRoundedRect(context, modernGuiButtonX, modernGuiButtonY, modernGuiButtonWidth, modernGuiButtonHeight, 6, buttonColor);
        
        // Button text
        int textX = modernGuiButtonX + (modernGuiButtonWidth - this.textRenderer.getWidth(buttonText)) / 2;
        int textY = modernGuiButtonY + (modernGuiButtonHeight - 8) / 2;
        context.drawText(this.textRenderer, buttonText, textX, textY, 0xFFFFFFFF, true);
    }
}