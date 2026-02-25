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

    // HUD Dragging
    private com.absolute.client.module.Module draggingHud = null;
    private float hudDragOffsetX = 0;
    private float hudDragOffsetY = 0;

    // Global scroll (tüm panelleri birlikte kaydırır)
    private float globalScrollY = 0;
    private float globalScrollTargetY = 0;

    // Açılış/Kapanış animasyonu
    private float animProgress = 0;
    private boolean closing = false;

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
        animProgress = 0; 
        closing = false;
        globalScrollY = 0;
        globalScrollTargetY = 0;
        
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
            
            Panel panel = new Panel(category, startX + (panelIndex * (panelWidth + spacing)), 10);
            
            List<Module> categoryModules = com.absolute.client.module.ModuleManager.INSTANCE.getModulesByCategory(category);
            for (Module mod : categoryModules) {
                panel.modules.add(mod);
            }
            
            panels.add(panel);
            panelIndex++;
        }

        // removed separate hudPanel code
    }

    private List<Panel> getActivePanels() {
        return panels;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Hud editor de olsa normal de olsa arka planı biz render metodunda kendimiz çiziyoruz
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Animasyon ilerlemesi (Açılış/Kapanış) - Hızlandırıldı
        float targetAnim = closing ? 0f : 1.0f;
        animProgress += (targetAnim - animProgress) * 0.22f;

        // Kapanış animasyonu bittiyse ekranı gerçekten kapat
        if (closing && animProgress < 0.02f) {
            super.close();
            return;
        }

        // Global scroll animasyonu
        globalScrollY += (globalScrollTargetY - globalScrollY) * 0.3f;

        for (Panel p : panels) p.updateAnimation();

        // Scroll sınırı: panellerin en üstü ve en altını bul
        float minPanelY = Float.MAX_VALUE;
        float maxPanelBottom = Float.MIN_VALUE;
        for (Panel p : getActivePanels()) {
            if (p.y < minPanelY) minPanelY = p.y;
            float bottom = p.y + p.currentHeight;
            if (bottom > maxPanelBottom) maxPanelBottom = bottom;
        }

        // Scroll sınırı: Ekrana sığmadığında veya çok dışarı çıktığında sınırla
        float margin = 100f;
        float maxScroll = margin - minPanelY;
        float minScroll = (this.height - margin) - maxPanelBottom;

        if (minScroll > maxScroll) {
            // İçerik ekrana rahatça sığıyorsa kaydırmaya izin verme
            minScroll = 0;
            maxScroll = 0;
        } else {
            if (maxScroll < 0) maxScroll = 0;
            if (minScroll > 0) minScroll = 0;
        }

        if (globalScrollTargetY < minScroll) {
            globalScrollTargetY = minScroll;
        } else if (globalScrollTargetY > maxScroll) {
            globalScrollTargetY = maxScroll;
        }
        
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

            // Koyu şeffaf siyah arkaplan (arkası belirgin şekilde kararsın)
            context.fill(0, 0, this.width, this.height, new Color(0, 0, 0, 180).getRGB());

            int r = themeColor.getRed();
            int g = themeColor.getGreen();
            int b = themeColor.getBlue();
            
            // Gradient efekti çok daha belirgin (alpha 200)
            int colorStrong = new Color(r, g, b, 200).getRGB();
            int colorMid = new Color(r, g, b, 80).getRGB();
            int colorFade = new Color(r, g, b, 0).getRGB();
            
            // Ana köşegen gradient (sağ alt güçlü, sol üst sönük)
            RenderUtil2.drawDiagonalGradient(context, 0, 0, this.width, this.height, 
                colorFade, colorMid, colorStrong, colorMid
            );
            // Ekstra üst-sol gradient katmanı (karşı köşe vurgusu)
            RenderUtil2.drawDiagonalGradient(context, 0, 0, this.width, this.height, 
                new Color(r, g, b, 60).getRGB(), colorFade, colorFade, colorFade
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

        // Animasyon için MatrixStack Kaydır ve Ölçeklendir (Merkezden büyüme)
        context.getMatrices().push();
        float scale = 0.95f + (animProgress * 0.05f);
        context.getMatrices().translate(this.width / 2f, this.height / 2f, 0);
        context.getMatrices().scale(scale, scale, 1);
        context.getMatrices().translate(-this.width / 2f, -this.height / 2f, 0);

        if (!hudEditorMode) {
            // ------------------------------------------
            // CLICKGUI MODU (Glow ve Full Grafikler)
            // ------------------------------------------

            // 1. Görünmez tuvali hazırla ve yazmaya başla
            FBOManager.checkSetup();
            FBOManager.glowFBO.beginWrite(true);
            FBOManager.glowFBO.setClearColor(0f, 0f, 0f, 0f);
            FBOManager.glowFBO.clear();

            // Global scroll offset ile çiz
            int scrolledMouseY = mouseY - (int) globalScrollY;

            // 2. Panellere Glow çizimi (FBO'ya)
            context.getMatrices().push();
            context.getMatrices().translate(0, globalScrollY, 0);
            for (Panel p : getActivePanels()) {
                p.draw(context, mouseX, scrolledMouseY, themeColor);
            }
            context.getMatrices().pop();

            // 3. Ana Framebuffer'a dön
            MinecraftClient.getInstance().getFramebuffer().beginWrite(false);

            // 4. Glow efektini uygula
            GlowProcessor.renderGlow(8, 0.7f, themeColor);

            // 5. Panelleri net bir şekilde çiz
            context.getMatrices().push();
            context.getMatrices().translate(0, globalScrollY, 0);
            for (Panel p : getActivePanels()) {
                p.draw(context, mouseX, scrolledMouseY, themeColor);
            }
            context.getMatrices().pop();
        } else {
            // ------------------------------------------
            // HUD EDITOR MODU (Basit çizim, Black Screen Fix)
            // ------------------------------------------
            context.fill(0, 0, this.width, this.height, new Color(0, 0, 0, 150).getRGB());
            
            // HUD'ları çiz ve seçili olanı vurgula
            for (com.absolute.client.module.Module module : com.absolute.client.module.ModuleManager.INSTANCE.getModulesByCategory(com.absolute.client.module.Category.HUD)) {
                if (module.isEnabled() && module instanceof com.absolute.client.module.impl.hud.PositionHudModule) {
                    com.absolute.client.module.impl.hud.PositionHudModule phm = (com.absolute.client.module.impl.hud.PositionHudModule) module;
                    phm.render(context, this.width, this.height);
                    
                    // Sürüklenen HUD'u vurgula
                    if (draggingHud == module) {
                        RenderUtil2.drawRoundedRectOutline(context, phm.getX() - 2, phm.getY() - 2, phm.getWidth() + 4, phm.getHeight() + 4, 4f, 1, themeColor.getRGB());
                    } else {
                        RenderUtil2.drawRoundedRectOutline(context, phm.getX() - 2, phm.getY() - 2, phm.getWidth() + 4, phm.getHeight() + 4, 4f, 1, 0x88FFFFFF);
                    }
                } else if (module.isEnabled() && module instanceof com.absolute.client.module.impl.hud.FpsHudModule) {
                    com.absolute.client.module.impl.hud.FpsHudModule fhm = (com.absolute.client.module.impl.hud.FpsHudModule) module;
                    fhm.render(context, this.width, this.height);
                    if (draggingHud == module) {
                        RenderUtil2.drawRoundedRectOutline(context, fhm.getX() - 2, fhm.getY() - 2, fhm.getWidth() + 4, fhm.getHeight() + 4, 4f, 1, themeColor.getRGB());
                    } else {
                        RenderUtil2.drawRoundedRectOutline(context, fhm.getX() - 2, fhm.getY() - 2, fhm.getWidth() + 4, fhm.getHeight() + 4, 4f, 1, 0x88FFFFFF);
                    }
                } else if (module.isEnabled() && module instanceof com.absolute.client.module.impl.hud.WatermarkHudModule) {
                    com.absolute.client.module.impl.hud.WatermarkHudModule whm = (com.absolute.client.module.impl.hud.WatermarkHudModule) module;
                    whm.render(context, this.width, this.height);
                    if (draggingHud == module) {
                        RenderUtil2.drawRoundedRectOutline(context, whm.getX() - 2, whm.getY() - 2, whm.getWidth() + 4, whm.getHeight() + 4, 4f, 1, themeColor.getRGB());
                    } else {
                        RenderUtil2.drawRoundedRectOutline(context, whm.getX() - 2, whm.getY() - 2, whm.getWidth() + 4, whm.getHeight() + 4, 4f, 1, 0x88FFFFFF);
                    }
                }
                // Diğer HUD tipleri için de benzer kontroller eklenebilir...
            }

            int scrolledMouseY = mouseY - (int) globalScrollY;
            
            context.getMatrices().push();
            context.getMatrices().translate(0, globalScrollY, 0);
            for (Panel p : getActivePanels()) {
                p.draw(context, mouseX, scrolledMouseY, themeColor);
            }
            context.getMatrices().pop();
        }

        // 6. Tooltip (En üstte)
        Module hoveredModule = null;
        for (Panel p : getActivePanels()) {
            if (!p.open || p.currentHeight <= p.height + 2) continue;
            float panelScreenY = p.y + globalScrollY;
            if (mouseX < p.x || mouseX > p.x + p.width) continue;
            if (mouseY < panelScreenY + p.height || mouseY > panelScreenY + p.currentHeight) continue;

            float modY = panelScreenY + p.height - p.scrollAnim;
            for (Module mod : p.modules) {
                if (mouseX >= p.x && mouseX <= p.x + p.width && mouseY >= modY && mouseY <= modY + p.height) {
                    hoveredModule = mod;
                    break;
                }
                modY += p.height;
                if (mod.expandAnim > 0.5f) {
                    modY += mod.expandAnim;
                }
            }
            if (hoveredModule != null) break;
        }

        if (hoveredModule != null && hoveredModule.getDescription() != null && !hoveredModule.getDescription().isEmpty()) {
            context.getMatrices().push();
            context.getMatrices().translate(0, 0, 200.0f);
            RenderUtil2.drawTooltip(context, hoveredModule.getDescription(),
                    mouseX + 8, mouseY + 12, themeColor.getRGB());
            context.getMatrices().pop();
        }

        context.getMatrices().pop(); // Açılış animasyonu (MatrixStack pop)

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (hudEditorMode) {
            for (com.absolute.client.module.Module module : com.absolute.client.module.ModuleManager.INSTANCE.getModulesByCategory(com.absolute.client.module.Category.HUD)) {
                if (module.isEnabled()) {
                    int hX = 0, hY = 0, hW = 0, hH = 0;
                    if (module instanceof com.absolute.client.module.impl.hud.PositionHudModule) {
                        com.absolute.client.module.impl.hud.PositionHudModule m = (com.absolute.client.module.impl.hud.PositionHudModule) module;
                        hX = m.getX(); hY = m.getY(); hW = m.getWidth(); hH = m.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.FpsHudModule) {
                        com.absolute.client.module.impl.hud.FpsHudModule m = (com.absolute.client.module.impl.hud.FpsHudModule) module;
                        hX = m.getX(); hY = m.getY(); hW = m.getWidth(); hH = m.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.WatermarkHudModule) {
                        com.absolute.client.module.impl.hud.WatermarkHudModule m = (com.absolute.client.module.impl.hud.WatermarkHudModule) module;
                        hX = m.getX(); hY = m.getY(); hW = m.getWidth(); hH = m.getHeight();
                    }
                    
                    if (mouseX >= hX - 2 && mouseX <= hX + hW + 2 && mouseY >= hY - 2 && mouseY <= hY + hH + 2) {
                        draggingHud = module;
                        hudDragOffsetX = (float)mouseX - hX;
                        hudDragOffsetY = (float)mouseY - hY;
                        return true;
                    }
                }
            }
        }

        // Global scroll offset uygula
        double scrolledMouseY = mouseY - globalScrollY;
        
        for (Panel p : getActivePanels()) {
            if (mouseX >= p.x && mouseX <= p.x + p.width && scrolledMouseY >= p.y && scrolledMouseY <= p.y + p.height) {
                if (button == 0) {
                    p.dragging = true;
                    p.dragX = (float)mouseX - p.x;
                    p.dragY = (float)scrolledMouseY - p.y;
                } else if (button == 1) {
                    p.open = !p.open;
                }
                return true;
            }
            
            if (p.open && p.currentHeight > p.height + 5 && scrolledMouseY >= p.y + p.height && scrolledMouseY <= p.y + p.currentHeight) {
                float modY = p.y + p.height - p.scrollAnim;
                for (Module mod : p.modules) {
                    if (mouseX >= p.x && mouseX <= p.x + p.width && scrolledMouseY >= modY && scrolledMouseY <= modY + p.height) {
                        if (button == 0) {
                            mod.toggle();
                        } else if (button == 1) {
                            // Special handling for MusicPlayer and HudEditor
                            if (mod instanceof com.absolute.client.module.impl.client.MusicPlayerModule) {
                                this.client.execute(() -> this.client.setScreen(new com.absolute.client.ui.MusicPlayerScreen()));
                            } else if (mod instanceof com.absolute.client.module.impl.client.HudEditorModule) {
                                this.client.execute(() -> this.client.setScreen(new com.absolute.client.ui.clickgui.HudEditorScreen()));
                            } else {
                                mod.expanded = !mod.expanded;
                            }
                        } else if (button == 2) {
                            // HUD modülleri keybind alamaz
                            if (mod.getCategory() != com.absolute.client.module.Category.HUD) {
                                mod.binding = true;
                                mod.bind = "...";
                            }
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

                            if (mouseX >= p.x && mouseX <= p.x + p.width && scrolledMouseY >= setY && scrolledMouseY <= setY + setHeight && scrolledMouseY <= modY + mod.expandAnim) {
                                if (button == 0) {
                                    if (set instanceof ModeSetting) {
                                        ModeSetting ms = (ModeSetting) set;
                                        if (scrolledMouseY <= setY + 16) {
                                            ms.cycle();
                                        } else if (ms.isOpen()) {
                                            int index = (int)((scrolledMouseY - (setY + 16)) / 16);
                                            if (index >= 0 && index < ms.getModes().size()) {
                                                ms.setValue(ms.getModes().get(index));
                                                ms.setOpen(false);
                                            }
                                        }
                                    } else if (set instanceof ColorSetting) {
                                        ColorSetting cs = (ColorSetting) set;
                                        if (scrolledMouseY > setY + 16) {
                                            dragColorSet = cs;
                                            dragColorX = p.x + 10;
                                            dragColorW = p.width - 20;
                                            if (scrolledMouseY >= setY + 20 && scrolledMouseY <= setY + 30) dragColorType = 1;
                                            else if (scrolledMouseY >= setY + 35 && scrolledMouseY <= setY + 45) dragColorType = 2;
                                            else if (scrolledMouseY >= setY + 50 && scrolledMouseY <= setY + 60) dragColorType = 3;
                                            updateColorDrag((float)mouseX);
                                        }
                                    } else if (set instanceof BooleanSetting) {
                                        BooleanSetting bs = (BooleanSetting) set;
                                        bs.setValue(!bs.getValue());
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
                                    if (set instanceof ColorSetting && scrolledMouseY <= setY + 16) {
                                        ColorSetting cs = (ColorSetting) set;
                                        cs.setOpen(!cs.isOpen());
                                    } else if (set instanceof ModeSetting && scrolledMouseY <= setY + 16) {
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
        draggingHud = null;
        dragColorSet = null;
        dragNumSet = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingHud != null) {
            int newX = (int)(mouseX - hudDragOffsetX);
            int newY = (int)(mouseY - hudDragOffsetY);
            if (draggingHud instanceof com.absolute.client.module.impl.hud.PositionHudModule) ((com.absolute.client.module.impl.hud.PositionHudModule)draggingHud).setPosition(newX, newY);
            else if (draggingHud instanceof com.absolute.client.module.impl.hud.FpsHudModule) ((com.absolute.client.module.impl.hud.FpsHudModule)draggingHud).setPosition(newX, newY);
            else if (draggingHud instanceof com.absolute.client.module.impl.hud.WatermarkHudModule) ((com.absolute.client.module.impl.hud.WatermarkHudModule)draggingHud).setPosition(newX, newY);
            return true;
        }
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
        // Global scroll: tüm paneller birlikte kayar
        globalScrollTargetY += (float)(verticalAmount * 30);
        return true;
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
            } else if (keyCode == GLFW.GLFW_KEY_V && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                // Ctrl+V - Paste from clipboard
                try {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    String clipboard = GLFW.glfwGetClipboardString(mc.getWindow().getHandle());
                    if (clipboard != null && !clipboard.isEmpty()) {
                        stringEditBuffer += clipboard;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return true;
            } else if (keyCode == GLFW.GLFW_KEY_C && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                // Ctrl+C - Copy to clipboard
                try {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    GLFW.glfwSetClipboardString(mc.getWindow().getHandle(), stringEditBuffer);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return true;
            } else if (keyCode == GLFW.GLFW_KEY_X && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                // Ctrl+X - Cut to clipboard
                try {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    GLFW.glfwSetClipboardString(mc.getWindow().getHandle(), stringEditBuffer);
                    stringEditBuffer = "";
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return true;
            } else if (keyCode == GLFW.GLFW_KEY_A && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                // Ctrl+A - Select all (clear buffer to allow fresh paste)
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

        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (editingStringSetting != null) {
            // URL için gerekli karakterler: a-z, A-Z, 0-9, :/.?=&-_
            if (Character.isLetterOrDigit(chr) || chr == ' ' || chr == '_' || chr == '-' || chr == '&' || 
                chr == ':' || chr == '/' || chr == '.' || chr == '?' || chr == '=' || chr == '%' || chr == '#') {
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
    public void close() {
        if (closing) return;
        
        closing = true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}