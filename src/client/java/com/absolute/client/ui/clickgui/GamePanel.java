package com.absolute.client.ui.clickgui;

import com.absolute.client.module.Module;
import com.absolute.client.module.impl.games.TetrisModule;
import com.absolute.client.module.impl.games.SnakeModule;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;

/**
 * A specialized panel for mini-games (Tetris, Snake).
 * Draggable and matches ClickGUI aesthetics.
 */
public class GamePanel {

    private static final int HEADER_HEIGHT = 18;
    private static final int COLOR_BODY = 0xEE0E0E1E;
    private static final int COLOR_HEADER = 0xFF2A2A3A;

    private final Module module;
    private int x, y;
    private int width, height;
    private boolean dragging = false;
    private int dragOffsetX, dragOffsetY;

    public GamePanel(Module module, int x, int y, int width, int height) {
        this.module = module;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void render(DrawContext ctx, int mouseX, int mouseY) {
        if (dragging) {
            x = mouseX - dragOffsetX;
            y = mouseY - dragOffsetY;
        }

        // Save current state
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        ctx.getMatrices().push();

        // Body
        RenderUtil.drawRoundedRect(ctx, x, y, width, height + HEADER_HEIGHT, 6, COLOR_BODY);

        // Header
        RenderUtil.drawRoundedRect(ctx, x, y, width, HEADER_HEIGHT, 6, COLOR_HEADER);

        // Title
        String title = module.getName();
        ctx.drawText(net.minecraft.client.MinecraftClient.getInstance().textRenderer, title, x + 5, y + 5, 0xFFFFFFFF, false);

        // Close button
        int closeX = x + width - 15;
        ctx.drawText(net.minecraft.client.MinecraftClient.getInstance().textRenderer, "x", closeX, y + 5, 0xFFFF4444, false);

        // Game content - with full state isolation
        int contentY = y + HEADER_HEIGHT;
        
        // Save all render states before game rendering
        ctx.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        com.mojang.blaze3d.systems.RenderSystem.enableCull();
        
        if (module instanceof TetrisModule) {
            TetrisModule tm = (TetrisModule) module;
            if (tm.getRenderer() != null) {
                tm.getGame().update();
                tm.getRenderer().render(ctx, x, contentY, width, height);
            }
        } else if (module instanceof SnakeModule) {
            SnakeModule sm = (SnakeModule) module;
            if (sm.getGame() != null) {
                sm.getGame().update();
                renderSnake(ctx, sm.getGame(), x, contentY, width, height);
            }
        }
        
        // Restore all render states after game rendering
        ctx.getMatrices().pop();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        com.mojang.blaze3d.systems.RenderSystem.enableCull();
        com.mojang.blaze3d.systems.RenderSystem.disableScissor();

        ctx.getMatrices().pop();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    private void renderSnake(DrawContext ctx, com.absolute.client.game.snake.SnakeGame game, int x, int y, int w,
            int h) {
        int cellSize = Math.min(w / game.getGridWidth(), h / game.getGridHeight());
        int offsetX = (w - (game.getGridWidth() * cellSize)) / 2;
        int offsetY = (h - (game.getGridHeight() * cellSize)) / 2;

        ctx.fill(x + offsetX, y + offsetY, x + offsetX + game.getGridWidth() * cellSize,
                y + offsetY + game.getGridHeight() * cellSize, 0xFF1A1A1A);

        com.absolute.client.game.snake.SnakeGame.Position food = game.getFood();
        if (food != null) {
            ctx.fill(x + offsetX + food.x * cellSize + 1, y + offsetY + food.y * cellSize + 1,
                    x + offsetX + (food.x + 1) * cellSize - 1, y + offsetY + (food.y + 1) * cellSize - 1, 0xFFFF4444);
        }

        for (com.absolute.client.game.snake.SnakeGame.Position pos : game.getSnake()) {
            ctx.fill(x + offsetX + pos.x * cellSize, y + offsetY + pos.y * cellSize,
                    x + offsetX + (pos.x + 1) * cellSize, y + offsetY + (pos.y + 1) * cellSize, 0xFF6C63FF);
        }

        if (game.getState() == com.absolute.client.game.snake.SnakeGame.GameState.GAME_OVER) {
            ctx.fill(x + offsetX, y + offsetY, x + offsetX + game.getGridWidth() * cellSize,
                    y + offsetY + game.getGridHeight() * cellSize, 0xAA000000);
            net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
            ctx.drawCenteredTextWithShadow(tr, "GAME OVER", x + w / 2, y + h / 2, 0xFFFF4444);
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + HEADER_HEIGHT) {
            if (button == 0) {
                if (mouseX >= x + width - 20) {
                    module.disable();
                    return true;
                }
                dragging = true;
                dragOffsetX = (int) mouseX - x;
                dragOffsetY = (int) mouseY - y;
                return true;
            }
        }
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height + HEADER_HEIGHT;
    }

    public void mouseReleased() {
        dragging = false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (module instanceof TetrisModule) {
            TetrisModule tm = (TetrisModule) module;
            if (tm.getInputHandler() != null) {
                return tm.getInputHandler().handleKeyPress(keyCode);
            }
        } else if (module instanceof SnakeModule) {
            SnakeModule sm = (SnakeModule) module;
            if (sm.getInputHandler() != null) {
                return sm.getInputHandler().handleKeyPress(keyCode);
            }
        }
        return false;
    }

    public boolean charTyped(char chr, int modifiers) {
        // No charTyped for current games
        return false;
    }

    public Module getModule() {
        return module;
    }
}
