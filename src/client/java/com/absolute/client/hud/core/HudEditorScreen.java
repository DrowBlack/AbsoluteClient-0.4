package com.absolute.client.hud.core;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.settings.*;
import com.absolute.client.ui.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class HudEditorScreen extends Screen {
    private final HudFrame hudFrame;
    private Module draggingModule = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;
    
    public HudEditorScreen() {
        super(Text.of("HUD Editor"));
        this.hudFrame = new HudFrame(20, 20);
    }
    
    @Override
    protected void init() {
        super.init();
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Render semi-transparent background
        context.fill(0, 0, this.width, this.height, 0x88000000);
        
        // Render all enabled HUD modules at their positions
        List<Module> hudModules = ModuleManager.INSTANCE.getModulesByCategory(Category.HUD);
        for (Module module : hudModules) {
            if (module.isEnabled()) {
                if (module instanceof com.absolute.client.module.impl.hud.PositionHudModule) {
                    ((com.absolute.client.module.impl.hud.PositionHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.FpsHudModule) {
                    ((com.absolute.client.module.impl.hud.FpsHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.WatermarkHudModule) {
                    ((com.absolute.client.module.impl.hud.WatermarkHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.ArrayListHudModule) {
                    ((com.absolute.client.module.impl.hud.ArrayListHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.InventoryViewerHudModule) {
                    ((com.absolute.client.module.impl.hud.InventoryViewerHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.KeyStrokesHudModule) {
                    ((com.absolute.client.module.impl.hud.KeyStrokesHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.CpsCounterHudModule) {
                    ((com.absolute.client.module.impl.hud.CpsCounterHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.LagNotifierHudModule) {
                    ((com.absolute.client.module.impl.hud.LagNotifierHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.ArmorHudModule) {
                    ((com.absolute.client.module.impl.hud.ArmorHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.PingHudModule) {
                    ((com.absolute.client.module.impl.hud.PingHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.EntityListHudModule) {
                    ((com.absolute.client.module.impl.hud.EntityListHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.ServerBrandHudModule) {
                    ((com.absolute.client.module.impl.hud.ServerBrandHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.TotemCounterHudModule) {
                    ((com.absolute.client.module.impl.hud.TotemCounterHudModule) module).render(context, this.width, this.height);
                } else if (module instanceof com.absolute.client.module.impl.hud.SessionInfoHudModule) {
                    ((com.absolute.client.module.impl.hud.SessionInfoHudModule) module).render(context, this.width, this.height);
                }
            }
        }
        
        // Render HUD frame
        hudFrame.render(context, mouseX, mouseY, delta);
        hudFrame.updatePosition(mouseX, mouseY);
        
        // Render dragging module highlight
        if (draggingModule != null) {
            int ex = 0, ey = 0, ew = 0, eh = 0;
            
            if (draggingModule instanceof com.absolute.client.module.impl.hud.PositionHudModule) {
                com.absolute.client.module.impl.hud.PositionHudModule mod = (com.absolute.client.module.impl.hud.PositionHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.FpsHudModule) {
                com.absolute.client.module.impl.hud.FpsHudModule mod = (com.absolute.client.module.impl.hud.FpsHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.WatermarkHudModule) {
                com.absolute.client.module.impl.hud.WatermarkHudModule mod = (com.absolute.client.module.impl.hud.WatermarkHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.ArrayListHudModule) {
                com.absolute.client.module.impl.hud.ArrayListHudModule mod = (com.absolute.client.module.impl.hud.ArrayListHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.InventoryViewerHudModule) {
                com.absolute.client.module.impl.hud.InventoryViewerHudModule mod = (com.absolute.client.module.impl.hud.InventoryViewerHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.KeyStrokesHudModule) {
                com.absolute.client.module.impl.hud.KeyStrokesHudModule mod = (com.absolute.client.module.impl.hud.KeyStrokesHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.CpsCounterHudModule) {
                com.absolute.client.module.impl.hud.CpsCounterHudModule mod = (com.absolute.client.module.impl.hud.CpsCounterHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.LagNotifierHudModule) {
                com.absolute.client.module.impl.hud.LagNotifierHudModule mod = (com.absolute.client.module.impl.hud.LagNotifierHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.ArmorHudModule) {
                com.absolute.client.module.impl.hud.ArmorHudModule mod = (com.absolute.client.module.impl.hud.ArmorHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.PingHudModule) {
                com.absolute.client.module.impl.hud.PingHudModule mod = (com.absolute.client.module.impl.hud.PingHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.EntityListHudModule) {
                com.absolute.client.module.impl.hud.EntityListHudModule mod = (com.absolute.client.module.impl.hud.EntityListHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.ServerBrandHudModule) {
                com.absolute.client.module.impl.hud.ServerBrandHudModule mod = (com.absolute.client.module.impl.hud.ServerBrandHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.TotemCounterHudModule) {
                com.absolute.client.module.impl.hud.TotemCounterHudModule mod = (com.absolute.client.module.impl.hud.TotemCounterHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.SessionInfoHudModule) {
                com.absolute.client.module.impl.hud.SessionInfoHudModule mod = (com.absolute.client.module.impl.hud.SessionInfoHudModule) draggingModule;
                ex = mod.getX();
                ey = mod.getY();
                ew = mod.getWidth();
                eh = mod.getHeight();
            }
            
            int borderColor = ThemeManager.getCurrentThemeColor();
            
            // Draw border around dragging element
            context.fill(ex - 1, ey - 1, ex + ew + 1, ey, borderColor);
            context.fill(ex - 1, ey + eh, ex + ew + 1, ey + eh + 1, borderColor);
            context.fill(ex - 1, ey - 1, ex, ey + eh + 1, borderColor);
            context.fill(ex + ew, ey - 1, ex + ew + 1, ey + eh + 1, borderColor);
        }
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    @Override
    public boolean shouldPause() {
        return false;
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.close();
            return true;
        }
        if (hudFrame.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (hudFrame.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        
        if (button == 0) {
            List<Module> hudModules = ModuleManager.INSTANCE.getModulesByCategory(Category.HUD);
            for (Module module : hudModules) {
                if (module.isEnabled()) {
                    int ex = 0, ey = 0, ew = 0, eh = 0;
                    
                    if (module instanceof com.absolute.client.module.impl.hud.PositionHudModule) {
                        com.absolute.client.module.impl.hud.PositionHudModule mod = (com.absolute.client.module.impl.hud.PositionHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.FpsHudModule) {
                        com.absolute.client.module.impl.hud.FpsHudModule mod = (com.absolute.client.module.impl.hud.FpsHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.WatermarkHudModule) {
                        com.absolute.client.module.impl.hud.WatermarkHudModule mod = (com.absolute.client.module.impl.hud.WatermarkHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.ArrayListHudModule) {
                        com.absolute.client.module.impl.hud.ArrayListHudModule mod = (com.absolute.client.module.impl.hud.ArrayListHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.InventoryViewerHudModule) {
                        com.absolute.client.module.impl.hud.InventoryViewerHudModule mod = (com.absolute.client.module.impl.hud.InventoryViewerHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.KeyStrokesHudModule) {
                        com.absolute.client.module.impl.hud.KeyStrokesHudModule mod = (com.absolute.client.module.impl.hud.KeyStrokesHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.CpsCounterHudModule) {
                        com.absolute.client.module.impl.hud.CpsCounterHudModule mod = (com.absolute.client.module.impl.hud.CpsCounterHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.LagNotifierHudModule) {
                        com.absolute.client.module.impl.hud.LagNotifierHudModule mod = (com.absolute.client.module.impl.hud.LagNotifierHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.ArmorHudModule) {
                        com.absolute.client.module.impl.hud.ArmorHudModule mod = (com.absolute.client.module.impl.hud.ArmorHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.PingHudModule) {
                        com.absolute.client.module.impl.hud.PingHudModule mod = (com.absolute.client.module.impl.hud.PingHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.EntityListHudModule) {
                        com.absolute.client.module.impl.hud.EntityListHudModule mod = (com.absolute.client.module.impl.hud.EntityListHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.ServerBrandHudModule) {
                        com.absolute.client.module.impl.hud.ServerBrandHudModule mod = (com.absolute.client.module.impl.hud.ServerBrandHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.TotemCounterHudModule) {
                        com.absolute.client.module.impl.hud.TotemCounterHudModule mod = (com.absolute.client.module.impl.hud.TotemCounterHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    } else if (module instanceof com.absolute.client.module.impl.hud.SessionInfoHudModule) {
                        com.absolute.client.module.impl.hud.SessionInfoHudModule mod = (com.absolute.client.module.impl.hud.SessionInfoHudModule) module;
                        ex = mod.getX();
                        ey = mod.getY();
                        ew = mod.getWidth();
                        eh = mod.getHeight();
                    }
                    
                    if (mouseX >= ex && mouseX <= ex + ew && 
                        mouseY >= ey && mouseY <= ey + eh) {
                        draggingModule = module;
                        dragOffsetX = (int)(mouseX - ex);
                        dragOffsetY = (int)(mouseY - ey);
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingModule != null && button == 0) {
            int newX = (int)(mouseX - dragOffsetX);
            int newY = (int)(mouseY - dragOffsetY);
            
            int ew = 0, eh = 0;
            
            if (draggingModule instanceof com.absolute.client.module.impl.hud.PositionHudModule) {
                com.absolute.client.module.impl.hud.PositionHudModule mod = (com.absolute.client.module.impl.hud.PositionHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.FpsHudModule) {
                com.absolute.client.module.impl.hud.FpsHudModule mod = (com.absolute.client.module.impl.hud.FpsHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.WatermarkHudModule) {
                com.absolute.client.module.impl.hud.WatermarkHudModule mod = (com.absolute.client.module.impl.hud.WatermarkHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.ArrayListHudModule) {
                com.absolute.client.module.impl.hud.ArrayListHudModule mod = (com.absolute.client.module.impl.hud.ArrayListHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.InventoryViewerHudModule) {
                com.absolute.client.module.impl.hud.InventoryViewerHudModule mod = (com.absolute.client.module.impl.hud.InventoryViewerHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.KeyStrokesHudModule) {
                com.absolute.client.module.impl.hud.KeyStrokesHudModule mod = (com.absolute.client.module.impl.hud.KeyStrokesHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.CpsCounterHudModule) {
                com.absolute.client.module.impl.hud.CpsCounterHudModule mod = (com.absolute.client.module.impl.hud.CpsCounterHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.LagNotifierHudModule) {
                com.absolute.client.module.impl.hud.LagNotifierHudModule mod = (com.absolute.client.module.impl.hud.LagNotifierHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.ArmorHudModule) {
                com.absolute.client.module.impl.hud.ArmorHudModule mod = (com.absolute.client.module.impl.hud.ArmorHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.PingHudModule) {
                com.absolute.client.module.impl.hud.PingHudModule mod = (com.absolute.client.module.impl.hud.PingHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.EntityListHudModule) {
                com.absolute.client.module.impl.hud.EntityListHudModule mod = (com.absolute.client.module.impl.hud.EntityListHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.ServerBrandHudModule) {
                com.absolute.client.module.impl.hud.ServerBrandHudModule mod = (com.absolute.client.module.impl.hud.ServerBrandHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.TotemCounterHudModule) {
                com.absolute.client.module.impl.hud.TotemCounterHudModule mod = (com.absolute.client.module.impl.hud.TotemCounterHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.SessionInfoHudModule) {
                com.absolute.client.module.impl.hud.SessionInfoHudModule mod = (com.absolute.client.module.impl.hud.SessionInfoHudModule) draggingModule;
                ew = mod.getWidth();
                eh = mod.getHeight();
            }
            
            newX = Math.max(0, Math.min(newX, this.width - ew));
            newY = Math.max(0, Math.min(newY, this.height - eh));
            
            if (draggingModule instanceof com.absolute.client.module.impl.hud.PositionHudModule) {
                ((com.absolute.client.module.impl.hud.PositionHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.FpsHudModule) {
                ((com.absolute.client.module.impl.hud.FpsHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.WatermarkHudModule) {
                ((com.absolute.client.module.impl.hud.WatermarkHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.ArrayListHudModule) {
                ((com.absolute.client.module.impl.hud.ArrayListHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.InventoryViewerHudModule) {
                ((com.absolute.client.module.impl.hud.InventoryViewerHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.KeyStrokesHudModule) {
                ((com.absolute.client.module.impl.hud.KeyStrokesHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.CpsCounterHudModule) {
                ((com.absolute.client.module.impl.hud.CpsCounterHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.LagNotifierHudModule) {
                ((com.absolute.client.module.impl.hud.LagNotifierHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.ArmorHudModule) {
                ((com.absolute.client.module.impl.hud.ArmorHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.PingHudModule) {
                ((com.absolute.client.module.impl.hud.PingHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.EntityListHudModule) {
                ((com.absolute.client.module.impl.hud.EntityListHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.ServerBrandHudModule) {
                ((com.absolute.client.module.impl.hud.ServerBrandHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.TotemCounterHudModule) {
                ((com.absolute.client.module.impl.hud.TotemCounterHudModule) draggingModule).setPosition(newX, newY);
            } else if (draggingModule instanceof com.absolute.client.module.impl.hud.SessionInfoHudModule) {
                ((com.absolute.client.module.impl.hud.SessionInfoHudModule) draggingModule).setPosition(newX, newY);
            }
            
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        hudFrame.mouseReleased(mouseX, mouseY, button);
        
        if (draggingModule != null && button == 0) {
            draggingModule = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    private class HudFrame {
        private int x, y, width, height;
        private int dragX, dragY;
        private boolean dragging, open;
        private final List<ModuleButton> buttons = new ArrayList<>();
        private int themeColor = 0xFF800080;

        public HudFrame(int x, int y) {
            this.x = x;
            this.y = y;
            this.width = 100;
            this.height = 16;
            this.open = true;
            this.dragging = false;

            int offset = height;
            for (Module module : ModuleManager.INSTANCE.getModulesByCategory(Category.HUD)) {
                buttons.add(new ModuleButton(module, this, offset));
                offset += 16;
            }
        }

        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int color = ThemeManager.getCurrentThemeColor();
            context.fill(x, y, x + width, y + height, 0xFF000000);
            drawBorder(context, x, y, width, height, color);
            context.drawText(textRenderer, "HUD", x + 4, y + 4, color, false);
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
        private final HudFrame parent;
        private int offset;
        private boolean open;
        private final List<Component> components = new ArrayList<>();
        private float animationProgress = 0f;
        private long lastTime = 0;

        public ModuleButton(Module module, HudFrame parent, int offset) {
            this.module = module;
            this.parent = parent;
            this.offset = offset;
            this.open = false;

            int settingOffset = 16;
            for (Setting<?> setting : module.getSettings()) {
                if (setting instanceof BooleanSetting) {
                    components.add(new BooleanComponent((BooleanSetting) setting, this, settingOffset));
                } else if (setting instanceof ModeSetting) {
                    components.add(new ModeComponent((ModeSetting) setting, this, settingOffset));
                } else if (setting instanceof ColorSetting) {
                    components.add(new ColorComponent((ColorSetting) setting, this, settingOffset));
                }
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
            context.drawText(textRenderer, colorSetting.getName(), x + 4, y + 4, 0xFFAAAAAA, false);
            
            int boxX = x + width - 14;
            int boxY = y + 2;
            int boxW = 12;
            int boxH = 12;
            context.fill(boxX, boxY, boxX + boxW, boxY + boxH, colorSetting.getRGB());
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
            context.drawText(textRenderer, label + ": " + value, x + 4, y + 4, 0xFFCCCCCC, false);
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
                if (button == 1) {
                    expanded = !expanded;
                    return true;
                }
            }
            
            if (expanded) {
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
            context.drawText(textRenderer, boolSetting.getName(), x + 4, y + 4, 0xFFAAAAAA, false);
            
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

        public ModeComponent(ModeSetting setting, ModuleButton parent, int offset) {
            super(setting, parent, offset);
            this.modeSetting = setting;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            int width = parent.parent.width;
            
            context.fill(x, y, x + width, y + 16, 0x99111111);
            context.drawText(textRenderer, modeSetting.getName() + ": " + modeSetting.getValue(), x + 4, y + 4, 0xFFAAAAAA, false);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = parent.parent.x;
            int y = parent.parent.y + parent.offset + offset;
            if (mouseX >= x && mouseX <= x + parent.parent.width && mouseY >= y && mouseY <= y + 16 && button == 0) {
                modeSetting.cycle();
                return true;
            }
            return false;
        }
    }
}

