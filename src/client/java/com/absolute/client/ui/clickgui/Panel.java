package com.absolute.client.ui.clickgui;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.*;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class Panel {
    public Category category;
    public float x, y, width, height;
    public boolean open = true;
    public boolean dragging = false;
    public float dragX, dragY;
    
    public float currentHeight;
    public float contentHeight;
    public float scrollTarget;
    public float scrollAnim;

    public List<Module> modules = new ArrayList<>();

    public Panel(Category category, float x, float y) {
        this.category = category;
        this.x = x;
        this.y = y;
        this.width = 115; 
        this.height = 18; 
        this.currentHeight = this.height;
    }

    public void updateAnimation() {
        contentHeight = height;
        if (open) {
            for (Module mod : modules) {
                contentHeight += height;
                float targetExpand = 0;
                
                if (mod.expanded) {
                    for (Setting<?> set : mod.getSettings()) {
                        if (!set.isVisible()) continue;
                        
                        float setH = 16;
                        if (set instanceof NumberSetting) setH = 20;
                        else if (set instanceof ColorSetting) {
                            if (((ColorSetting) set).isOpen()) setH = 66; // 16 + 50
                        } 
                        else if (set instanceof ModeSetting) {
                            ModeSetting modeSet = (ModeSetting) set;
                            if (modeSet.isOpen()) setH = 16 + (modeSet.getModes().size() * 16);
                        }
                        
                        targetExpand += setH;
                    }
                }
                
                mod.expandAnim += (targetExpand - mod.expandAnim) * 0.2f;
                contentHeight += mod.expandAnim;
            }
        }

        float targetHeight = open ? Math.min(contentHeight, 280) : height;
        currentHeight += (targetHeight - currentHeight) * 0.3f;

        float maxScroll = Math.max(0, contentHeight - 280);
        
        if (scrollTarget < 0) scrollTarget += (0 - scrollTarget) * 0.2f;
        else if (scrollTarget > maxScroll) scrollTarget += (maxScroll - scrollTarget) * 0.2f;
        
        scrollAnim += (scrollTarget - scrollAnim) * 0.3f;
    }

    public void draw(DrawContext ctx, int mouseX, int mouseY, Color themeColor) {
        MinecraftClient mc = MinecraftClient.getInstance();

        // Fix Z-Ordering: Disable depth test to draw OVER world content
        com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 100.0f); // Bring forward

        // 1. GPU TABANLI GLOW EFEKTI (Java alternatifi)
        Color glowColor = new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), 120);
        
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        // com.absolute.client.util.render.shaders.ShaderBridge.drawShaderGlow(ctx, x, y, width, currentHeight, 15f, glowColor);
        com.absolute.client.util.RenderUtil2.drawGlow(ctx, x, y, width, currentHeight, 2f, glowColor.getRGB());
        
        // Standard Java rendering
        float radius = 9f;
        com.absolute.client.util.RenderUtil2.drawRoundedRect(ctx, x, y, width, currentHeight, radius, new Color(20, 25, 22, 230).getRGB());
        com.absolute.client.util.RenderUtil2.drawRoundedRect(ctx, x, y, width, height, radius, themeColor.getRGB());
        
        // moved pop to end
        // Keep depth disabled for children elements if they need it
        // RenderSystem.enableDepthTest();
        
        // Baslik ile govde arasindaki cizgiyi kapatmak icin duzeltme - Bottom corners of header must be square to join body
        ctx.fill((int)x, (int)(y + height - radius), (int)(x + width), (int)(y + height), themeColor.getRGB());

        ctx.drawTextWithShadow(mc.textRenderer, category.name(), (int)x + 10, (int)y + 5, Color.WHITE.getRGB());

        if (currentHeight > height + 2) {
            RenderUtil2.scissor(ctx, x, y + height, width, currentHeight - height);

            float modY = y + height - scrollAnim;
            
            for (Module mod : modules) {
                if (mod.isEnabled()) {
                    // Acik moduller icin yari saydam tema rengi (Java)
                    com.absolute.client.util.RenderUtil2.drawRoundedRect(ctx, x, modY, width, height, 0f, new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), 100).getRGB());
                }
                
                int modTextColor = mod.isEnabled() ? Color.WHITE.getRGB() : new Color(170, 170, 170).getRGB();
                ctx.drawTextWithShadow(mc.textRenderer, mod.getName(), (int)x + 8, (int)modY + 5, modTextColor);
                
                String bindText = mod.binding ? "[...]" : "[" + mod.bind + "]";
                int bindColor = mod.binding ? themeColor.getRGB() : new Color(100, 100, 100).getRGB();
                int textWidth = mc.textRenderer.getWidth(bindText);
                ctx.drawTextWithShadow(mc.textRenderer, bindText, (int)(x + width - textWidth - 6), (int)modY + 5, bindColor);

                modY += height;

                if (mod.expandAnim > 0.5f) {
                    RenderUtil2.scissor(ctx, x, modY, width, mod.expandAnim);
                    
                    float setY = modY;
                    for (Setting<?> set : mod.getSettings()) {
                        if (!set.isVisible()) continue;

                        // Ayar arkaplanlari (Java)
                        com.absolute.client.util.RenderUtil2.drawRoundedRect(ctx, x, setY, width, 16, 0f, new Color(10, 12, 11, 200).getRGB());
                        int setTextColor = new Color(200, 200, 200).getRGB();

                        if (set instanceof ModeSetting) {
                            ModeSetting modeSet = (ModeSetting) set;
                            ctx.drawTextWithShadow(mc.textRenderer, modeSet.getName() + ": \u00A77" + modeSet.getValue(), (int)x + 12, (int)setY + 4, setTextColor);
                            setY += 16;
                            
                            if (modeSet.isOpen()) {
                                for (String mode : modeSet.getModes()) {
                                    float modeH = 16;
                                    boolean isSelected = mode.equals(modeSet.getValue());
                                    int modeColor = isSelected ? themeColor.getRGB() : new Color(170, 170, 170).getRGB();
                                    
                                    // Highlight selected mode
                                    if(isSelected) {
                                        RenderUtil2.drawRoundedRect(ctx, x + 10, setY + 2, width - 20, modeH - 4, 3f, new Color(40, 45, 42, 150).getRGB());
                                    }
                                    
                                    ctx.drawTextWithShadow(mc.textRenderer, mode, (int)x + 20, (int)setY + 4, modeColor);
                                    setY += modeH;
                                }
                            }
                        } else if (set instanceof BooleanSetting) {
                            BooleanSetting boolSet = (BooleanSetting) set;
                            ctx.drawTextWithShadow(mc.textRenderer, boolSet.getName(), (int)x + 12, (int)setY + 4, setTextColor);
                            
                            float boxSize = 10;
                            float boxX = x + width - boxSize - 8;
                            float boxY = setY + 3;
                            
                            // Checkbox cizimi (Java)
                            com.absolute.client.util.RenderUtil2.drawRoundedRect(ctx, boxX, boxY, boxSize, boxSize, 2f, new Color(30, 35, 32, 200).getRGB());
                            if(boolSet.getValue()) {
                                com.absolute.client.util.RenderUtil2.drawRoundedRect(ctx, boxX + 2, boxY + 2, boxSize - 4, boxSize - 4, 1.5f, themeColor.getRGB());
                            }
                            setY += 16;
                            
                        } else if (set instanceof ColorSetting) {
                            ColorSetting colorSet = (ColorSetting) set;
                            int rgb = colorSet.getRGB();
                            
                            ctx.drawTextWithShadow(mc.textRenderer, colorSet.getName() + " (R)", (int)x + 12, (int)setY + 4, setTextColor);
                            RenderUtil2.drawRoundedRect(ctx, x + width - 18, setY + 3, 10, 10, 2f, rgb);
                            setY += 16;
                            
                            if (colorSet.isOpen()) {
                                RenderUtil2.drawRoundedRect(ctx, x, setY, width, 50, 0f, new Color(5, 7, 6, 230).getRGB());
                                
                                float[] hsb = Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
                                float hue = hsb[0]; float sat = hsb[1]; float bri = hsb[2];
                                
                                for (int i = 0; i < width - 20; i++) {
                                    int hColor = Color.HSBtoRGB(i / (float)(width - 20), 1f, 1f);
                                    RenderUtil2.drawRoundedRect(ctx, x + 10 + i, setY + 5, 1, 8, 0f, hColor);
                                }
                                ctx.fill((int)(x + 10 + (hue * (width - 20)) - 1), (int)setY + 3, (int)(x + 10 + (hue * (width - 20)) + 2), (int)setY + 14, Color.WHITE.getRGB());
                                
                                for (int i = 0; i < width - 20; i++) {
                                    int sColor = Color.HSBtoRGB(hue, i / (float)(width - 20), 1f);
                                    RenderUtil2.drawRoundedRect(ctx, x + 10 + i, setY + 20, 1, 8, 0f, sColor);
                                }
                                ctx.fill((int)(x + 10 + (sat * (width - 20)) - 1), (int)setY + 18, (int)(x + 10 + (sat * (width - 20)) + 2), (int)setY + 29, Color.WHITE.getRGB());
                                
                                for (int i = 0; i < width - 20; i++) {
                                    int bColor = Color.HSBtoRGB(hue, sat, i / (float)(width - 20));
                                    RenderUtil2.drawRoundedRect(ctx, x + 10 + i, setY + 35, 1, 8, 0f, bColor);
                                }
                                ctx.fill((int)(x + 10 + (bri * (width - 20)) - 1), (int)setY + 33, (int)(x + 10 + (bri * (width - 20)) + 2), (int)setY + 44, Color.WHITE.getRGB());
                                
                                setY += 50;
                            }

                            
                        } else if (set instanceof BooleanSetting) {
                            BooleanSetting boolSet = (BooleanSetting) set;
                            ctx.drawTextWithShadow(mc.textRenderer, boolSet.getName(), (int)x + 12, (int)setY + 4, setTextColor);
                            
                            float boxSize = 10;
                            float boxX = x + width - boxSize - 8;
                            float boxY = setY + 3;
                            
                            RenderUtil2.drawRoundedRect(ctx, boxX, boxY, boxSize, boxSize, 2f, new Color(30, 35, 32, 200).getRGB());
                            if(boolSet.getValue()) {
                                RenderUtil2.drawRoundedRect(ctx, boxX + 2, boxY + 2, boxSize - 4, boxSize - 4, 1f, themeColor.getRGB());
                            }
                            setY += 16;
                            
                        } else if (set instanceof NumberSetting) {
                            NumberSetting numSet = (NumberSetting) set;
                            
                            // Render slider background
                            float sliderX = x + 10;
                            float sliderY = setY + 12;
                            float sliderW = width - 20;
                            float sliderH = 2;
                            
                            RenderUtil2.drawRoundedRect(ctx, sliderX, sliderY, sliderW, sliderH, 2f, new Color(40, 45, 42, 200).getRGB());
                            
                            // Render slider fill
                            float percent = (float)((numSet.getValue() - numSet.getMin()) / (numSet.getMax() - numSet.getMin()));
                            float fillW = sliderW * percent;
                            RenderUtil2.drawRoundedRect(ctx, sliderX, sliderY, fillW, sliderH, 2f, themeColor.getRGB());
                            
                            // Render text (Value)
                            ctx.drawTextWithShadow(mc.textRenderer, numSet.getName() + ": " + numSet.getValue(), (int)x + 12, (int)setY + 2, setTextColor);
                            
                            setY += 20; // Increased height for slider
                        }
                    }
                    RenderUtil2.endScissor(ctx);
                    modY += mod.expandAnim;
                }
            }
            RenderUtil2.endScissor(ctx);
        }
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        ctx.getMatrices().pop();
    }

    public void updatePosition(int mouseX, int mouseY) {
        if (dragging) {
            x = mouseX - dragX;
            y = mouseY - dragY;
        }
    }
}