package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class WatermarkHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting textColor = new ColorSetting("Text Color", 0xFF8B7FFF);
    private final BooleanSetting useThemeColor = new BooleanSetting("Use Theme Color", false);
    private final BooleanSetting showUsername = new BooleanSetting("Show Username", true);
    private final BooleanSetting showPing = new BooleanSetting("Show Ping", true);
    private final BooleanSetting showFPS = new BooleanSetting("Show FPS", true);

    private int x = 5;
    private int y = 5;

    private float fpsAnim = 0;
    private float xAnim = 0;
    private float yAnim = 0;
    private float zAnim = 0;
    private float speedAnim = 0;
    private float pingAnim = 0;

    private int dynamicWidth = 200;
    private int dynamicHeight = 35;

    public WatermarkHudModule() {
        super("Watermark", "Shows client watermark and Session Info", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(textColor);
        addSetting(useThemeColor);
        addSetting(showUsername);
        addSetting(showPing);
        addSetting(showFPS);
    }

    private void updateAnim(float target, float[] current) {
        current[0] += (target - current[0]) * 0.05f;
    }

    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled())
            return;

        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        String textAc = "AC";
        String userName = mc.player != null ? mc.player.getName().getString() : "AbsoluteClient";
        int fps = mc.getCurrentFps();
        java.time.LocalTime now = java.time.LocalTime.now();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm");
        String timeText = now.format(formatter);

        String fpsVal = Math.round(fpsAnim) + " fps";
        String timeVal = timeText + " time";

        // Dynamically measure widths
        int textAcW = RenderUtil2.getTextWidth(textAc);
        int userNameW = RenderUtil2.getTextWidth(userName);
        int fpsW = RenderUtil2.getTextWidth("X " + fpsVal);
        int timeW = RenderUtil2.getTextWidth("V " + timeVal);

        int baseBgInt = bgColor.getRGB();
        int alphaValue = (int) bgAlpha.getValue().doubleValue();
        Color bgBase = new Color(baseBgInt);
        int bg = new Color(bgBase.getRed(), bgBase.getGreen(), bgBase.getBlue(), alphaValue).getRGB();

        int displayColor = useThemeColor.getValue() ? com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : textColor.getRGB();

        int currentX = x;
        int row1Y = y;
        float textY1 = row1Y + (15f - RenderUtil2.getFontHeight()) / 2f + 0.5f;

        // 1. AC panel
        RenderUtil2.drawRoundedRect(context, currentX, row1Y, textAcW + 8, 15, 4, bg);
        RenderUtil2.drawText(context, textAc, currentX + 4, textY1, displayColor, false);
        currentX += textAcW + 12;

        // 2. Username panel
        RenderUtil2.drawRoundedRect(context, currentX, row1Y, userNameW + 8, 15, 4, bg);
        RenderUtil2.drawText(context, userName, currentX + 4, textY1, -1, false);
        currentX += userNameW + 12;

        // 3. FPS panel
        RenderUtil2.drawRoundedRect(context, currentX, row1Y, fpsW + 8, 15, 4, bg);
        RenderUtil2.drawText(context, "X ", currentX + 4, textY1, displayColor, false);
        RenderUtil2.drawText(context, fpsVal, currentX + 4 + RenderUtil2.getTextWidth("X "), textY1, -1, false);
        currentX += fpsW + 12;

        // 4. Time panel
        RenderUtil2.drawRoundedRect(context, currentX, row1Y, timeW + 8, 15, 4, bg);
        RenderUtil2.drawText(context, "V ", currentX + 4, textY1, displayColor, false);
        RenderUtil2.drawText(context, timeVal, currentX + 4 + RenderUtil2.getTextWidth("V "), textY1, -1, false);
        currentX += timeW + 12;

        int row1Width = currentX - x;

        // Row 2: XYZ, Speed, Ping
        float[] fpsArr = {fpsAnim}; updateAnim(fps, fpsArr); fpsAnim = fpsArr[0];
        
        float currentPX = mc.player != null ? (float) mc.player.getX() : 0;
        float currentPY = mc.player != null ? (float) mc.player.getY() : 0;
        float currentPZ = mc.player != null ? (float) mc.player.getZ() : 0;
        
        float[] xArr = {xAnim}; updateAnim(currentPX, xArr); xAnim = xArr[0];
        float[] yArr = {yAnim}; updateAnim(currentPY, yArr); yAnim = yArr[0];
        float[] zArr = {zAnim}; updateAnim(currentPZ, zArr); zAnim = zArr[0];
        
        double speed = mc.player != null ? Math.hypot(mc.player.getVelocity().x, mc.player.getVelocity().z) * 20 : 0;
        float[] speedArr = {speedAnim}; updateAnim((float)speed, speedArr); speedAnim = speedArr[0];
        
        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.player != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        float[] pingArr = {pingAnim}; updateAnim(ping, pingArr); pingAnim = pingArr[0];

        String xyzVal = String.format("%.1f, %.1f, %.1f", xAnim, yAnim, zAnim);
        String speedVal = String.format("%.1f", speedAnim);
        String pingVal = Math.round(pingAnim) + "ms";

        int xyzW = RenderUtil2.getTextWidth("xyz: " + xyzVal);
        int speedW = RenderUtil2.getTextWidth("b/s: " + speedVal);
        int pingW = RenderUtil2.getTextWidth("ping: " + pingVal);

        currentX = x;
        int row2Y = y + 18;
        float textY2 = row2Y + (15f - RenderUtil2.getFontHeight()) / 2f + 0.5f;

        // 5. XYZ panel
        RenderUtil2.drawRoundedRect(context, currentX, row2Y, xyzW + 8, 15, 4, bg);
        RenderUtil2.drawText(context, "xyz: ", currentX + 4, textY2, displayColor, false);
        RenderUtil2.drawText(context, xyzVal, currentX + 4 + RenderUtil2.getTextWidth("xyz: "), textY2, -1, false);
        currentX += xyzW + 12;

        // 6. Speed panel
        RenderUtil2.drawRoundedRect(context, currentX, row2Y, speedW + 8, 15, 4, bg);
        RenderUtil2.drawText(context, "b/s: ", currentX + 4, textY2, displayColor, false);
        RenderUtil2.drawText(context, speedVal, currentX + 4 + RenderUtil2.getTextWidth("b/s: "), textY2, -1, false);
        currentX += speedW + 12;

        // 7. Ping panel
        RenderUtil2.drawRoundedRect(context, currentX, row2Y, pingW + 8, 15, 4, bg);
        RenderUtil2.drawText(context, "ping: ", currentX + 4, textY2, displayColor, false);
        RenderUtil2.drawText(context, pingVal, currentX + 4 + RenderUtil2.getTextWidth("ping: "), textY2, -1, false);
        currentX += pingW + 12;

        int row2Width = currentX - x;

        dynamicWidth = Math.max(row1Width, row2Width) - 4; // approximate dynamic width
        dynamicHeight = 33; // 15 + 3 + 15

        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }

    public int getWidth() {
        return dynamicWidth;
    }

    public int getHeight() {
        return dynamicHeight;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getDefaultX() {
        return 5;
    }

    public int getDefaultY() {
        return 5;
    }
}
