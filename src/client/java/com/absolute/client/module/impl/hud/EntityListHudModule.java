package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.Team;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class EntityListHudModule extends Module {
    public static final List<Staff> staffPlayers = new ArrayList<>();
    public static final Pattern namePattern = Pattern.compile("^\\w{3,16}$");
    public static final Pattern prefixMatches = Pattern.compile(".*(mod|der|adm|help|wne|хелп|адм|поддержка|кура|own|staf|curat|dev|supp|yt|гл.мод|мл.мод|мл.сотруд|ст.сотруд|стажёр|стажер|сотруд).*");

    private int x = 50;
    private int y = 250;
    private int width = 70;
    private int height = 20;

    private float alphaAnim = 0;
    private boolean isVisible = false;

    public EntityListHudModule() {
        super("StaffList", "Shows staff members", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
    }

    private void updateStaffList() {
        staffPlayers.clear();
        if (mc.player == null || mc.world == null) return;

        for (Team team : mc.world.getScoreboard().getTeams()) {
            for (String member : team.getPlayerList()) {
                String name = member;
                String prefix = team.getPrefix().getString();

                boolean vanish = true;
                if (mc.getNetworkHandler() != null) {
                    for (PlayerListEntry playerInfo : mc.getNetworkHandler().getPlayerList()) {
                        if (playerInfo.getProfile().getName().equals(name)) {
                            vanish = false;
                            break;
                        }
                    }
                }

                if (namePattern.matcher(name).matches() && !name.equals(mc.player.getName().getString())) {
                    if (!vanish) {
                        if (prefixMatches.matcher(prefix.toLowerCase(Locale.ROOT)).matches()) {
                            staffPlayers.add(new Staff(prefix, name, false, Status.NONE));
                        }
                    } else if (!prefix.isEmpty()) {
                        staffPlayers.add(new Staff(prefix, name, true, Status.VANISHED));
                    }
                }
            }
        }

        staffPlayers.sort(Comparator.comparing(staff -> staff.name.toLowerCase(Locale.ROOT)));
    }

    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        updateStaffList();

        boolean shouldBeVisible = !staffPlayers.isEmpty() || (mc.currentScreen instanceof ChatScreen);

        if (shouldBeVisible != isVisible) {
            isVisible = shouldBeVisible;
        }

        if (isVisible) {
            alphaAnim += (255 - alphaAnim) * 0.1f;
        } else {
            alphaAnim += (0 - alphaAnim) * 0.1f;
        }

        if (alphaAnim < 1.0f && !isVisible) return;
        int alpha = (int) Math.min(255, Math.max(0, alphaAnim));
        if (alpha == 0 && !isVisible) return;

        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        float padding = 3f;
        float circleRadius = 2f;
        int fontHeight = RenderUtil2.getFontHeight();
        float headerHeight = fontHeight + padding * 2;
        int headerBgColor = new Color(0, 0, 0, (int) (170 * (alpha / 255f))).hashCode();
        int bodyBgColor = new Color(0, 0, 0, (int) (170 * (alpha / 255f))).hashCode();
        int textColor = new Color(255, 255, 255, alpha).hashCode();

        RenderUtil2.drawRoundedRect(context, x, y, width, headerHeight, 5, headerBgColor);

        String headerText = "StaffList";
        float headerTextWidth = RenderUtil2.getTextWidth(headerText);
        
        RenderUtil2.drawText(context, "S", x + 4, y + padding - 1f, textColor, false);
        RenderUtil2.drawText(context, headerText, x + width / 2 - headerTextWidth / 2f - 1, y + padding - 0.1f, textColor, false);

        float currentY = y + headerHeight + padding;
        float maxWidth = headerTextWidth + padding * 2;

        if (staffPlayers.isEmpty() && mc.currentScreen instanceof ChatScreen) {
            String prefixText = "\u00A7cADMIN";
            String nameText = "DrowBlackTw";
            float rowHeight = fontHeight + padding * 2 - 2;

            RenderUtil2.drawRoundedRect(context, x, currentY - padding, width, rowHeight, 5, bodyBgColor);

            long timeInSeconds = System.currentTimeMillis() / 800;
            int baseCircleColor = (timeInSeconds % 2 == 0) ? Color.GREEN.getRGB() : Color.RED.getRGB();
            int circleColor = new Color((baseCircleColor >> 16) & 0xFF, (baseCircleColor >> 8) & 0xFF, baseCircleColor & 0xFF, alpha).hashCode();
            RenderUtil2.drawRoundedRect(context, x + padding + 1, currentY + fontHeight / 2f - circleRadius - 1.7f, 6, 6, circleRadius, circleColor);

            float textOffsetX = x + padding + circleRadius * 2 + 4;
            RenderUtil2.drawText(context, prefixText, textOffsetX, currentY - 0.2f, -1, false);
            textOffsetX += RenderUtil2.getTextWidth(prefixText) + 2;
            RenderUtil2.drawText(context, nameText, textOffsetX, currentY - 0.2f, textColor, false);

            currentY += fontHeight + 3.8f;
            float nameWidth = RenderUtil2.getTextWidth(prefixText) + 2 + RenderUtil2.getTextWidth(nameText) + padding * 2 + circleRadius * 2 + 2;
            maxWidth = Math.max(maxWidth, nameWidth);
        } else {
            for (Staff staff : staffPlayers) {
                String nameText = staff.name;
                String prefixText = staff.prefix;
                float rowHeight = fontHeight + padding * 2 - 2;

                RenderUtil2.drawRoundedRect(context, x, currentY - padding, width, rowHeight, 5, bodyBgColor);

                int baseCircleColor = staff.isSpec ? Color.RED.getRGB() : Color.GREEN.getRGB();
                int circleColor = new Color((baseCircleColor >> 16) & 0xFF, (baseCircleColor >> 8) & 0xFF, baseCircleColor & 0xFF, alpha).hashCode();
                RenderUtil2.drawRoundedRect(context, x + padding + 1, currentY + fontHeight / 2f - circleRadius - 1.7f, 6, 6, circleRadius, circleColor);

                float textOffsetX = x + padding + circleRadius * 2 + 4;

                if (!prefixText.isEmpty()) {
                    char colorChar = prefixText.charAt(0);
                    String coloredPrefix = "\u00A7" + colorChar + prefixText.substring(1);
                    RenderUtil2.drawText(context, coloredPrefix, textOffsetX, currentY - 0.2f, -1, false);
                    textOffsetX += RenderUtil2.getTextWidth(coloredPrefix) + 2;
                }

                RenderUtil2.drawText(context, nameText, textOffsetX, currentY - 0.2f, textColor, false);

                currentY += fontHeight + 3.8f;
                float nameWidth = (prefixText.isEmpty() ? 0 : RenderUtil2.getTextWidth(prefixText) + 2) +
                        RenderUtil2.getTextWidth(nameText) + padding * 2 + circleRadius * 2 + 2;
                maxWidth = Math.max(maxWidth, nameWidth);
            }
        }

        if (isVisible || alpha > 0) {
            width = (int) maxWidth + 20; 
            height = (int) (currentY - y);
        }

        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }

    private static class Staff {
        String prefix;
        String name;
        boolean isSpec;
        Status status;
        public Staff(String prefix, String name, boolean isSpec, Status status) {
            this.prefix = prefix;
            this.name = name;
            this.isSpec = isSpec;
            this.status = status;
        }
    }

    public enum Status {
        NONE, VANISHED
    }
}
