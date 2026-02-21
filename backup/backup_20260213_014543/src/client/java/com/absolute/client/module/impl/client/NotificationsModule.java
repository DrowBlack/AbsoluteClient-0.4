package com.absolute.client.module.impl.client;

import com.absolute.client.AbsoluteClient;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.ui.Notification;
import com.absolute.client.util.FontRenderer;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class NotificationsModule extends Module {
    private static NotificationsModule INSTANCE;
    private final List<Notification> notifications = new ArrayList<>();
    
    private final BooleanSetting moduleToggle;
    private final BooleanSetting screenMode;
    private final BooleanSetting chatMode;
    private final ModeSetting position;
    private final ModeSetting messageFormat;
    private final ColorSetting color;
    
    public NotificationsModule() {
        super("Notifications", "Shows notifications for module toggles and settings", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
        
        INSTANCE = this;
        
        // Settings
        moduleToggle = new BooleanSetting("Module Toggle", true);
        screenMode = new BooleanSetting("Screen", true);
        chatMode = new BooleanSetting("Chat", false);
        position = new ModeSetting("Position", "Top Right", "Top Right", "Top Left", "Bottom Right", "Bottom Left");
        messageFormat = new ModeSetting("Message Format", "Enabled/Disabled", "Enabled/Disabled", "[+]/[-]");
        color = new ColorSetting("Color", 0xFF4A90E2); // Blue
        
        addSetting(moduleToggle);
        addSetting(screenMode);
        addSetting(position.setVisible(() -> screenMode.getValue()));
        addSetting(chatMode);
        addSetting(messageFormat);
        addSetting(color);
    }
    
    public static NotificationsModule getInstance() {
        return INSTANCE;
    }
    
    public void addNotification(String title, String message, Notification.Type type) {
        if (!isEnabled()) return;
        
        // Chat notification
        if (chatMode.getValue()) {
            sendChatNotification(title, message, type);
        }
        
        // Screen notification
        if (screenMode.getValue()) {
            notifications.add(new Notification(title, message, 5000, type)); // 5 seconds
            
            // Limit to 5 notifications
            while (notifications.size() > 5) {
                notifications.remove(0);
            }
        }
    }
    
    private void sendChatNotification(String title, String message, Notification.Type type) {
        if (mc.player == null) return;
        
        String prefix = "§7[§bAbsolute§7]§r ";
        String colorCode = getColorCode(type);
        String fullMessage = prefix + colorCode + title + " §7» §f" + message;
        
        mc.player.sendMessage(Text.literal(fullMessage), false);
    }
    
    private String getColorCode(Notification.Type type) {
        switch (type) {
            case SUCCESS: return "§a"; // Green
            case WARNING: return "§6"; // Orange
            case ERROR: return "§c"; // Red
            case INFO:
            default: return "§b"; // Cyan
        }
    }
    
    public void onModuleToggle(Module module, boolean enabled) {
        if (!moduleToggle.getValue()) return;
        
        String message;
        String colorCode;
        
        if (messageFormat.getValue().equals("[+]/[-]")) {
            // Symbol format - always green/red
            message = enabled ? "§a[+]" : "§c[-]";
            colorCode = "";
        } else {
            // Text format - always green/red
            message = enabled ? "Enabled" : "Disabled";
            colorCode = enabled ? "§a" : "§c";
        }
        
        Notification.Type type = enabled ? Notification.Type.SUCCESS : Notification.Type.INFO;
        addNotificationWithFormat(module.getName(), message, colorCode, type);
    }
    
    private void addNotificationWithFormat(String title, String message, String colorCode, Notification.Type type) {
        if (!isEnabled()) return;
        
        // Chat notification
        if (chatMode.getValue()) {
            sendChatNotificationWithFormat(title, message, colorCode);
        }
        
        // Screen notification
        if (screenMode.getValue()) {
            // For screen, remove color codes from message
            String cleanMessage = message.replaceAll("§[0-9a-fk-or]", "");
            notifications.add(new Notification(title, cleanMessage, 5000, type));
            
            // Limit to 5 notifications
            while (notifications.size() > 5) {
                notifications.remove(0);
            }
        }
    }
    
    private void sendChatNotificationWithFormat(String title, String message, String colorCode) {
        if (mc.player == null) return;
        
        // Convert RGB color to Minecraft color code for "Absolute"
        String customColor = rgbToMinecraftColor(color.getRGB());
        
        String prefix = "§7[" + customColor + "Absolute§7]§r ";
        
        // Apply colorCode to title (module name), message already has color codes
        String fullMessage = prefix + "§f" + title + " §7» " + colorCode + message;
        
        mc.player.sendMessage(Text.literal(fullMessage), false);
    }
    
    // Convert RGB to closest Minecraft color code
    private String rgbToMinecraftColor(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        
        // Minecraft color codes with their RGB values
        int[][] mcColors = {
            {0, 0, 0, 0},       // §0 Black
            {0, 0, 170, 1},     // §1 Dark Blue
            {0, 170, 0, 2},     // §2 Dark Green
            {0, 170, 170, 3},   // §3 Dark Aqua
            {170, 0, 0, 4},     // §4 Dark Red
            {170, 0, 170, 5},   // §5 Dark Purple
            {255, 170, 0, 6},   // §6 Gold/Orange
            {170, 170, 170, 7}, // §7 Gray
            {85, 85, 85, 8},    // §8 Dark Gray
            {85, 85, 255, 9},   // §9 Blue
            {85, 255, 85, 10},  // §a Green
            {85, 255, 255, 11}, // §b Cyan
            {255, 85, 85, 12},  // §c Red
            {255, 85, 255, 13}, // §d Light Purple
            {255, 255, 85, 14}, // §e Yellow
            {255, 255, 255, 15} // §f White
        };
        
        String[] codes = {"§0", "§1", "§2", "§3", "§4", "§5", "§6", "§7", "§8", "§9", "§a", "§b", "§c", "§d", "§e", "§f"};
        
        // Find closest color using distance formula
        int closestIndex = 0;
        double minDistance = Double.MAX_VALUE;
        
        for (int i = 0; i < mcColors.length; i++) {
            int mcR = mcColors[i][0];
            int mcG = mcColors[i][1];
            int mcB = mcColors[i][2];
            
            double distance = Math.sqrt(
                Math.pow(r - mcR, 2) + 
                Math.pow(g - mcG, 2) + 
                Math.pow(b - mcB, 2)
            );
            
            if (distance < minDistance) {
                minDistance = distance;
                closestIndex = i;
            }
        }
        
        return codes[closestIndex];
    }
    
    public void onSettingChange(Module module, String settingName, String value) {
        // Setting change notifications removed
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight, float delta) {
        if (!isEnabled() || !screenMode.getValue() || notifications.isEmpty()) return;
        
        // Update and remove expired notifications
        Iterator<Notification> iterator = notifications.iterator();
        while (iterator.hasNext()) {
            Notification notif = iterator.next();
            notif.updateSlideProgress(delta * 0.5f); // Slower animation
            
            if (notif.isExpired() && notif.getSlideProgress() <= 0) {
                iterator.remove();
            }
        }
        
        // Render notifications
        int yOffset = 10;
        int xPos = getXPosition(screenWidth);
        boolean isRight = position.getValue().contains("Right");
        boolean isBottom = position.getValue().contains("Bottom");
        
        if (isBottom) {
            yOffset = screenHeight - 10;
        }
        
        for (int i = 0; i < notifications.size(); i++) {
            Notification notif = notifications.get(i);
            int notifHeight = 40;
            int notifWidth = 200;
            
            float slideProgress = notif.getSlideProgress();
            int slideOffset = (int)((1.0f - slideProgress) * (notifWidth + 20));
            
            int x = isRight ? xPos - slideOffset : xPos + slideOffset;
            int y = isBottom ? yOffset - (i + 1) * (notifHeight + 5) : yOffset + i * (notifHeight + 5);
            
            renderNotification(context, notif, x, y, notifWidth, notifHeight);
        }
    }
    
    private int getXPosition(int screenWidth) {
        String pos = position.getValue();
        if (pos.contains("Right")) {
            return screenWidth - 210;
        } else {
            return 10;
        }
    }
    
    private void renderNotification(DrawContext context, Notification notif, int x, int y, int width, int height) {
        int notifColor = notif.getType().getColor();
        
        // Background with rounded corners
        RenderUtil.drawRoundedRect(context, x, y, width, height, 4, 0xEE16162A);
        
        // Icon or Accent Bar
        RenderUtil.drawRoundedRect(context, x + 2, y + 4, 2, height - 8, 1, notifColor);
        
        // Title
        FontRenderer fr = AbsoluteClient.fontRenderer;
        if (fr != null) {
            fr.drawStringWithShadow(context, notif.getTitle(), x + 10, y + 6, 0xFFFFFFFF);
        } else {
            context.drawText(mc.textRenderer, notif.getTitle(), x + 10, y + 6, 0xFFFFFFFF, true);
        }
        
        // Message
        if (fr != null) {
            fr.drawString(context, notif.getMessage(), x + 10, y + 18, 0xFFBBBBBB);
        } else {
            context.drawText(mc.textRenderer, notif.getMessage(), x + 10, y + 18, 0xFFBBBBBB, false);
        }
        
        // Progress bar
        float progress = notif.getProgress();
        int barWidth = (int)((width - 12) * (1.0f - progress));
        if (barWidth > 0) {
            RenderUtil.drawRoundedRect(context, x + 6, y + height - 4, barWidth, 2, 1, notifColor);
        }
    }
}
