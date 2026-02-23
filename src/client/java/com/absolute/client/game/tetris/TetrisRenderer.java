package com.absolute.client.game.tetris;

import net.minecraft.client.gui.DrawContext;

public class TetrisRenderer {
    private static final int CELL_SIZE = 10; // Smaller for panel
    private static final int BOARD_OFFSET_X = 5;
    private static final int BOARD_OFFSET_Y = 5;

    private final TetrisGame game;
    private final int[] COLORS = {
            0xFF1A1A1A, // Empty
            0xFF00FFFF, // I
            0xFFFFFF00, // O
            0xFFFF00FF, // T
            0xFF00FF00, // S
            0xFFFF0000, // Z
            0xFF0000FF, // J
            0xFFFF8800 // L
    };

    public TetrisRenderer(TetrisGame game) {
        this.game = game;
    }

    public void render(DrawContext context, int x, int y, int width, int height) {
        // Don't push/pop here - GamePanel already handles it
        context.getMatrices().push();
        context.getMatrices().translate((float)x, (float)y, 0.0f);

        renderBoard(context);
        renderCurrentPiece(context);
        renderUI(context, width, height);

        context.getMatrices().pop();
        
        // Ensure clean state after rendering - CRITICAL for ClickGUI stability
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        com.mojang.blaze3d.systems.RenderSystem.disableScissor();
    }

    private void renderBoard(DrawContext context) {
        int[][] board = game.getBoard();
        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                int cellX = BOARD_OFFSET_X + col * CELL_SIZE;
                int cellY = BOARD_OFFSET_Y + row * CELL_SIZE;
                int colorId = board[row][col];

                context.fill(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, COLORS[colorId]);
                context.fill(cellX, cellY, cellX + CELL_SIZE, cellY + 1, 0x22FFFFFF);
                context.fill(cellX, cellY, cellX + 1, cellY + CELL_SIZE, 0x22FFFFFF);
            }
        }

        int boardWidth = 10 * CELL_SIZE;
        int boardHeight = 20 * CELL_SIZE;
        drawBorder(context, BOARD_OFFSET_X, BOARD_OFFSET_Y, boardWidth, boardHeight, 0xFF444444);
    }

    private void renderCurrentPiece(DrawContext context) {
        Tetromino piece = game.getCurrentPiece();
        if (piece == null)
            return;

        int[][] shape = piece.getShape();
        int colorId = piece.getColorId();

        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col] != 0) {
                    int cellX = BOARD_OFFSET_X + (piece.getX() + col) * CELL_SIZE;
                    int cellY = BOARD_OFFSET_Y + (piece.getY() + row) * CELL_SIZE;
                    if (cellY >= BOARD_OFFSET_Y) {
                        context.fill(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, COLORS[colorId]);
                    }
                }
            }
        }
    }

    private void renderUI(DrawContext context, int width, int height) {
        net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;

        int uiX = BOARD_OFFSET_X + 10 * CELL_SIZE + 10;
        context.drawText(tr, "Score", uiX, 10, 0xFFAAAAAA, false);
        context.drawText(tr, String.valueOf(game.getScore()), uiX, 20, 0xFFFFFFFF, false);

        context.drawText(tr, "Level", uiX, 40, 0xFFAAAAAA, false);
        context.drawText(tr, String.valueOf(game.getLevel()), uiX, 50, 0xFFFFFFFF, false);

        if (game.getState() == TetrisGame.GameState.GAME_OVER) {
            context.fill(0, 0, width, height, 0xAA000000);
            context.drawCenteredTextWithShadow(tr, "GAME OVER", width / 2, height / 2 - 5, 0xFFFF4444);
        } else if (game.getState() == TetrisGame.GameState.PAUSED) {
            context.fill(0, 0, width, height, 0xAA000000);
            context.drawCenteredTextWithShadow(tr, "PAUSED", width / 2, height / 2 - 5, 0xFFFFFFFF);
        }
    }

    private void drawBorder(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x - 1, y - 1, x + width + 1, y, color);
        context.fill(x - 1, y + height, x + width + 1, y + height + 1, color);
        context.fill(x - 1, y, x, y + height, color);
        context.fill(x + width, y, x + width + 1, y + height, color);
    }
}
