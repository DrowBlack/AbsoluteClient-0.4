// Panel.java dosyasının tamamı (draw metodu güncellendi)
package com.absolute.client.ui.clickgui;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.*;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;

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
                        if (!set.isVisible())
                            continue;

                        float setH = 16;
                        if (set instanceof NumberSetting)
                            setH = 20;
                        else if (set instanceof StringSetting)
                            setH = 16;
                        else if (set instanceof ColorSetting) {
                            if (((ColorSetting) set).isOpen())
                                setH = 66; // 16 + 50
                        } else if (set instanceof ModeSetting) {
                            ModeSetting modeSet = (ModeSetting) set;
                            if (modeSet.isOpen())
                                setH = 16 + (modeSet.getModes().size() * 16);
                        }

                        targetExpand += setH;
                    }
                }

                mod.expandAnim += (targetExpand - mod.expandAnim) * 0.2f;
                contentHeight += mod.expandAnim;
            }
        }

        float targetHeight = open ? contentHeight : height;
        currentHeight += (targetHeight - currentHeight) * 0.3f;

        // Scroll artık gerekli değil (tüm modüller görünür), ama yine de sıfıra dön
        scrollTarget += (0 - scrollTarget) * 0.3f;

        scrollAnim += (scrollTarget - scrollAnim) * 0.3f;
    }

    public void draw(DrawContext ctx, int mouseX, int mouseY, Color themeColor) {
        MinecraftClient mc = MinecraftClient.getInstance();

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 100.0f);

        float radius = 4f; // Köşe yuvarlaklığı

        // --- DÜZELTİLMİŞ ÇİZİM SIRASI VE HİZALAMA ---

        // 1. ANIMASYONLU GLOW (EN ARKADA)
        // Yükseklik olarak tüm panelin (başlık + gövde) yüksekliğini veriyoruz.
        // 7f glow yarıçapı ile belirgin bir efekt sağlıyoruz.
        RenderUtil2.drawGlowAnimation(ctx, x, y, width, currentHeight, 4f, themeColor.getRGB());

        // 2. GÖVDE ARKAPLANI (Koyu renk)
        // Başlığın hemen altından başlar. Genişlik tam olarak panel genişliğidir.
        RenderUtil2.drawRoundedRect(ctx, x, y + height - radius, width, currentHeight - height + radius, radius,
                new Color(20, 25, 22, 230).getRGB());

        // 3. BAŞLIK ARKAPLANI (Tema rengi)
        // Tam olarak panelin üst kısmına oturur.
        RenderUtil2.drawRoundedRect(ctx, x, y, width, height, radius, themeColor.getRGB());

        // 4. BİRLEŞTİRME DOLGUSU (HİZALAMA DÜZELTİLDİ)
        // Başlık ile gövde arasındaki yuvarlak köşelerden kaynaklanan boşluğu doldurur.
        // Koordinatlar, diğer parçalarla tam olarak örtüşecek şekilde ayarlandı.
        ctx.fill((int) x, (int) (y + height - radius), (int) (x + width), (int) (y + height), themeColor.getRGB());

        // -------------------------------------------

        // Başlık Yazısı ve İkon
        String categoryName = category.name().toLowerCase(java.util.Locale.ROOT);
        // İkon dosyası olmayan kategoriler için fallback
        if (!categoryName.equals("combat") && !categoryName.equals("render") && 
            !categoryName.equals("movement") && !categoryName.equals("misc") && 
            !categoryName.equals("player") && !categoryName.equals("client")) {
            categoryName = "misc";
        }
        Identifier iconPath = Identifier.of("absolute", "icons/category/" + categoryName + ".png");
        
        RenderSystem.enableBlend();
        // Additive blending: siyah arkaplanı kaldırır
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        
        ctx.drawTexture(RenderLayer::getGuiTextured, iconPath, (int)x + 6, (int)y + 4, 0, 0, 12, 12, 12, 12);
        
        // Normal blending'e geri dön
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
        
        RenderUtil2.drawText(ctx, category.name(), (int) x + 22, (int) y + 5, Color.WHITE.getRGB());

        if (currentHeight > height + 2) {
            RenderUtil2.scissor(ctx, x, y + height, width, currentHeight - height);

            float modY = y + height - scrollAnim;

            for (Module mod : modules) {
                if (mod.isEnabled()) {
                    // Açık modül arkaplanı, taşma yapmaması için kenar yuvarlaklığı 0 yapıldı
                    RenderUtil2.drawRoundedRect(ctx, x, modY, width, height, 0f,
                            new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), 100).getRGB());
                }

                // Mouse proximity glow efekti
                boolean isHovered = mouseX >= x && mouseX <= x + width && mouseY >= modY && mouseY <= modY + height;
                if (isHovered) {
                    RenderUtil2.drawMouseProximityGlow(ctx, x, modY, width, height,
                            mouseX, mouseY, themeColor.getRGB(), width * 0.8f);
                }

                int modTextColor = mod.isEnabled() ? Color.WHITE.getRGB() : new Color(170, 170, 170).getRGB();
                RenderUtil2.drawText(ctx, mod.getName(), (int) x + 8, (int) modY + 5, modTextColor);

                String bindText = mod.binding ? "[...]" : "[" + mod.bind + "]";
                int bindColor = mod.binding ? themeColor.getRGB() : new Color(100, 100, 100).getRGB();
                int textWidth = RenderUtil2.getTextWidth(bindText);
                RenderUtil2.drawText(ctx, bindText, (int) (x + width - textWidth - 6), (int) modY + 5,
                        bindColor);

                modY += height;

                if (mod.expandAnim > 0.5f) {
                    RenderUtil2.scissor(ctx, x, modY, width, mod.expandAnim);

                    float setY = modY;
                    for (Setting<?> set : mod.getSettings()) {
                        if (!set.isVisible())
                            continue;

                        // Ayar arkaplanı
                        RenderUtil2.drawRoundedRect(ctx, x, setY, width, 16, 0f, new Color(10, 12, 11, 200).getRGB());
                        int setTextColor = new Color(200, 200, 200).getRGB();

                        if (set instanceof ModeSetting) {
                            ModeSetting modeSet = (ModeSetting) set;
                            RenderUtil2.drawText(ctx,
                                    modeSet.getName() + ": \u00A77" + modeSet.getValue(), (int) x + 12, (int) setY + 4,
                                    setTextColor);
                            setY += 16;

                            if (modeSet.isOpen()) {
                                for (String mode : modeSet.getModes()) {
                                    float modeH = 16;
                                    boolean isSelected = mode.equals(modeSet.getValue());
                                    int modeColor = isSelected ? themeColor.getRGB()
                                            : new Color(170, 170, 170).getRGB();

                                    if (isSelected) {
                                        RenderUtil2.drawRoundedRect(ctx, x + 10, setY + 2, width - 20, modeH - 4, 3f,
                                                new Color(40, 45, 42, 150).getRGB());
                                    }

                                    RenderUtil2.drawText(ctx, mode, (int) x + 20, (int) setY + 4,
                                            modeColor);
                                    setY += modeH;
                                }
                            }
                        } else if (set instanceof BooleanSetting) {
                            BooleanSetting boolSet = (BooleanSetting) set;
                            RenderUtil2.drawText(ctx, boolSet.getName(), (int) x + 12, (int) setY + 4,
                                    setTextColor);

                            float boxSize = 10;
                            float boxX = x + width - boxSize - 8;
                            float boxY = setY + 3;

                            RenderUtil2.drawRoundedRect(ctx, boxX, boxY, boxSize, boxSize, 2f,
                                    new Color(30, 35, 32, 200).getRGB());
                            if (boolSet.getValue()) {
                                RenderUtil2.drawRoundedRect(ctx, boxX + 2, boxY + 2, boxSize - 4, boxSize - 4, 1.5f,
                                        themeColor.getRGB());
                            }
                            setY += 16;
                        } else if (set instanceof StringSetting) {
                            StringSetting strSet = (StringSetting) set;
                            boolean isEditing = false;
                            String displayValue = strSet.getValue();
                            
                            // Check if we're in ClickGUI or HudEditorScreen
                            if (mc.currentScreen instanceof ClickGUI) {
                                ClickGUI gui = (ClickGUI) mc.currentScreen;
                                isEditing = (gui.editingStringSetting == strSet);
                                displayValue = isEditing ? gui.stringEditBuffer + "_" : strSet.getValue();
                            } else if (mc.currentScreen instanceof com.absolute.client.ui.clickgui.HudEditorScreen) {
                                com.absolute.client.ui.clickgui.HudEditorScreen hudEditor = (com.absolute.client.ui.clickgui.HudEditorScreen) mc.currentScreen;
                                isEditing = (hudEditor.editingStringSetting == strSet);
                                displayValue = isEditing ? hudEditor.stringEditBuffer + "_" : strSet.getValue();
                            }

                            RenderUtil2.drawText(ctx, strSet.getName() + ": §7" + displayValue,
                                    (int) x + 12, (int) setY + 4, setTextColor);

                            setY += 16;
                        } else if (set instanceof ColorSetting) {
                            ColorSetting colorSet = (ColorSetting) set;
                            int rgb = colorSet.getRGB();

                            RenderUtil2.drawText(ctx, colorSet.getName() + " (R)", (int) x + 12,
                                    (int) setY + 4, setTextColor);
                            RenderUtil2.drawRoundedRect(ctx, x + width - 18, setY + 3, 10, 10, 2f, rgb);
                            setY += 16;

                            if (colorSet.isOpen()) {
                                RenderUtil2.drawRoundedRect(ctx, x, setY, width, 50, 0f,
                                        new Color(5, 7, 6, 230).getRGB());

                                float[] hsb = Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
                                float hue = hsb[0];
                                float sat = hsb[1];
                                float bri = hsb[2];

                                for (int i = 0; i < width - 20; i++) {
                                    int hColor = Color.HSBtoRGB(i / (float) (width - 20), 1f, 1f);
                                    ctx.fill((int) (x + 10 + i), (int) (setY + 5), (int) (x + 10 + i + 1),
                                            (int) (setY + 13), hColor);
                                }
                                ctx.fill((int) (x + 10 + (hue * (width - 20)) - 1), (int) setY + 3,
                                        (int) (x + 10 + (hue * (width - 20)) + 2), (int) setY + 14,
                                        Color.WHITE.getRGB());

                                for (int i = 0; i < width - 20; i++) {
                                    int sColor = Color.HSBtoRGB(hue, i / (float) (width - 20), 1f);
                                    ctx.fill((int) (x + 10 + i), (int) (setY + 20), (int) (x + 10 + i + 1),
                                            (int) (setY + 28), sColor);
                                }
                                ctx.fill((int) (x + 10 + (sat * (width - 20)) - 1), (int) setY + 18,
                                        (int) (x + 10 + (sat * (width - 20)) + 2), (int) setY + 29,
                                        Color.WHITE.getRGB());

                                for (int i = 0; i < width - 20; i++) {
                                    int bColor = Color.HSBtoRGB(hue, sat, i / (float) (width - 20));
                                    ctx.fill((int) (x + 10 + i), (int) (setY + 35), (int) (x + 10 + i + 1),
                                            (int) (setY + 43), bColor);
                                }
                                ctx.fill((int) (x + 10 + (bri * (width - 20)) - 1), (int) setY + 33,
                                        (int) (x + 10 + (bri * (width - 20)) + 2), (int) setY + 44,
                                        Color.WHITE.getRGB());

                                setY += 50;
                            }
                        } else if (set instanceof NumberSetting) {
                            NumberSetting numSet = (NumberSetting) set;

                            float sliderX = x + 10;
                            float sliderY = setY + 12;
                            float sliderW = width - 20;
                            float sliderH = 2;

                            RenderUtil2.drawRoundedRect(ctx, sliderX, sliderY, sliderW, sliderH, 2f,
                                    new Color(40, 45, 42, 200).getRGB());

                            float percent = (float) ((numSet.getValue() - numSet.getMin())
                                    / (numSet.getMax() - numSet.getMin()));
                            float fillW = sliderW * percent;
                            RenderUtil2.drawRoundedRect(ctx, sliderX, sliderY, fillW, sliderH, 2f, themeColor.getRGB());

                            RenderUtil2.drawText(ctx, numSet.getName() + ": " + numSet.getValue(),
                                    (int) x + 12, (int) setY + 2, setTextColor);

                            setY += 20;
                        }
                    }
                    RenderUtil2.endScissor(ctx);
                    modY += mod.expandAnim;
                }
            }
            RenderUtil2.endScissor(ctx);
        }

        ctx.getMatrices().pop();
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
    }

    public void updatePosition(int mouseX, int mouseY) {
        if (dragging) {
            x = mouseX - dragX;
            y = mouseY - dragY;
        }
    }
}