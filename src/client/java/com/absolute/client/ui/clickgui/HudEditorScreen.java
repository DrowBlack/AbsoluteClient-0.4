package com.absolute.client.ui.clickgui;

import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.Category;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.List;

import com.absolute.client.settings.Setting;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.settings.StringSetting;

public class HudEditorScreen extends Screen {
    private Module draggingHud = null;
    private float dragOffsetX = 0;
    private float dragOffsetY = 0;

    private Panel hudPanel;

    private ColorSetting dragColorSet;
    private float dragColorX, dragColorW;
    private int dragColorType = 0;
    
    private NumberSetting dragNumSet;
    private float dragNumX, dragNumW;
    
    public StringSetting editingStringSetting;
    public String stringEditBuffer = "";

    public HudEditorScreen() {
        super(Text.literal("HUD Editor"));
    }

    @Override
    protected void init() {
        if (hudPanel == null) {
            hudPanel = new Panel(Category.HUD, 20, 20);
            List<Module> hudModules = ModuleManager.INSTANCE.getModulesByCategory(Category.HUD);
            for (Module mod : hudModules) {
                hudPanel.modules.add(mod);
            }
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Do nothing to show the game behind
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Option to add a very light tint if needed, but for now leave completely transparent.
        // context.fill(0, 0, this.width, this.height, new Color(0, 0, 0, 50).getRGB());
        
        int r = 50, g = 255, b = 150;
        com.absolute.client.module.impl.client.ClickGuiModule guiMod = ModuleManager.INSTANCE.getModule(com.absolute.client.module.impl.client.ClickGuiModule.class);
        if (guiMod != null) {
            String t = guiMod.theme.getValue();
            if (t.equals("Dark")) { r=150; g=150; b=150; }
            else if (t.equals("Blood")) { r=255; g=50; b=50; }
            else if (t.equals("Ocean")) { r=50; g=150; b=255; }
            else if (t.equals("Custom")) {
                int rgb = guiMod.customColor.getRGB();
                r = (rgb >> 16) & 0xFF;
                g = (rgb >> 8) & 0xFF;
                b = rgb & 0xFF;
            }
        }
        int themeColor = new Color(r, g, b).getRGB();
        
        int textWidth = this.textRenderer.getWidth("HUD EDITOR - Geri donmek icin [ESC]");
        context.drawTextWithShadow(this.textRenderer, "HUD EDITOR - Geri donmek icin [ESC]", (this.width - textWidth) / 2, 10, Color.WHITE.getRGB());

        List<Module> hudModules = ModuleManager.INSTANCE.getModulesByCategory(Category.HUD);
        for (Module module : hudModules) {
            if (module.isEnabled()) {
                int hX = 0, hY = 0, hW = 0, hH = 0;
                boolean isHud = false;
                try {
                    // Cizimi yap
                    java.lang.reflect.Method renderMethod = module.getClass().getMethod("render", DrawContext.class, int.class, int.class);
                    renderMethod.invoke(module, context, this.width, this.height);
                    
                    // Boyutlari al
                    hX = (int) module.getClass().getMethod("getX").invoke(module);
                    hY = (int) module.getClass().getMethod("getY").invoke(module);
                    hW = (int) module.getClass().getMethod("getWidth").invoke(module);
                    hH = (int) module.getClass().getMethod("getHeight").invoke(module);
                    isHud = true;
                } catch (Exception e) {}
                
                if (isHud) {
                    if (draggingHud == module) {
                        RenderUtil2.drawRoundedRectOutline(context, hX - 2, hY - 2, hW + 4, hH + 4, 4f, 1, themeColor);
                    } else {
                        RenderUtil2.drawRoundedRectOutline(context, hX - 2, hY - 2, hW + 4, hH + 4, 4f, 1, 0x88FFFFFF);
                    }
                }
            }
        }

        hudPanel.updateAnimation();
        hudPanel.draw(context, mouseX, mouseY, new Color(themeColor));

        // Tooltip logic
        Module hoveredModule = null;
        if (hudPanel.open && hudPanel.currentHeight > hudPanel.height + 2) {
            float panelScreenY = hudPanel.y;
            if (mouseX >= hudPanel.x && mouseX <= hudPanel.x + hudPanel.width && 
                mouseY >= panelScreenY + hudPanel.height && mouseY <= panelScreenY + hudPanel.currentHeight) {
                
                float modY = panelScreenY + hudPanel.height - hudPanel.scrollAnim;
                for (Module mod : hudPanel.modules) {
                    if (mouseX >= hudPanel.x && mouseX <= hudPanel.x + hudPanel.width && mouseY >= modY && mouseY <= modY + hudPanel.height) {
                        hoveredModule = mod;
                        break;
                    }
                    modY += hudPanel.height;
                    if (mod.expandAnim > 0.5f) {
                        modY += mod.expandAnim;
                    }
                }
            }
        }

        if (hoveredModule != null && hoveredModule.getDescription() != null && !hoveredModule.getDescription().isEmpty()) {
            context.getMatrices().push();
            context.getMatrices().translate(0, 0, 200.0f);
            RenderUtil2.drawTooltip(context, hoveredModule.getDescription(),
                    mouseX + 8, mouseY + 12, themeColor);
            context.getMatrices().pop();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            List<Module> hudModules = ModuleManager.INSTANCE.getModulesByCategory(Category.HUD);
            for (Module module : hudModules) {
                if (module.isEnabled()) {
                    try {
                        int hX = (int) module.getClass().getMethod("getX").invoke(module);
                        int hY = (int) module.getClass().getMethod("getY").invoke(module);
                        int hW = (int) module.getClass().getMethod("getWidth").invoke(module);
                        int hH = (int) module.getClass().getMethod("getHeight").invoke(module);
                        
                        if (mouseX >= hX - 2 && mouseX <= hX + hW + 2 && mouseY >= hY - 2 && mouseY <= hY + hH + 2) {
                            draggingHud = module;
                            dragOffsetX = (float)mouseX - hX;
                            dragOffsetY = (float)mouseY - hY;
                            return true;
                        }
                    } catch (Exception e) {}
                }
            }
        }

        // Panel interaction logic
        double scrolledMouseY = mouseY;
        Panel p = hudPanel;
        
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
                        mod.expanded = !mod.expanded;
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
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingHud = null;
        hudPanel.dragging = false;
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

        if (draggingHud != null) {
            int newX = (int)(mouseX - dragOffsetX);
            int newY = (int)(mouseY - dragOffsetY);
            try {
                java.lang.reflect.Method setPos = draggingHud.getClass().getMethod("setPosition", int.class, int.class);
                setPos.invoke(draggingHud, newX, newY);
            } catch (Exception e) {}
            return true;
        }
        hudPanel.updatePosition((int)mouseX, (int)mouseY);
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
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
                    String clipboard = GLFW.glfwGetClipboardString(client.getWindow().getHandle());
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
                    GLFW.glfwSetClipboardString(client.getWindow().getHandle(), stringEditBuffer);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return true;
            } else if (keyCode == GLFW.GLFW_KEY_X && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                // Ctrl+X - Cut to clipboard
                try {
                    GLFW.glfwSetClipboardString(client.getWindow().getHandle(), stringEditBuffer);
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

        for (Module mod : hudPanel.modules) {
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
    public boolean shouldPause() {
        return false;
    }
}
