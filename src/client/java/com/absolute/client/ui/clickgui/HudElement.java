package com.absolute.client.ui.clickgui;

import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;

public class HudElement {
    public String name;
    public float x, y;
    public boolean dragging;
    public float dragX, dragY;
    public boolean toggled = true;

    public HudElement(String name, float x, float y) {
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public void draw(DrawContext ctx) {
        if (!toggled) return;
        
        RenderUtil2.drawRoundedRect(ctx, x, y, 160, 30, 4f, new Color(15, 20, 18, 200).getRGB());
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, name, (int)x + 10, (int)y + 11, Color.WHITE.getRGB());
    }
}