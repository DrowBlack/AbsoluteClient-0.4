package com.absolute.client.game.tetris;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class TetrisRenderer {
    private static final int CELL_SIZE = 20;
    private static final int BOARD_OFFSET_X = 100;
    private static final int BOARD_OFFSET_Y = 50;
    
    private final TetrisGame game;
    private final int[] COLORS = {
        0xFF000000,  // Empty (black)
        0xFF00FFFF,  // I - Cyan
        0xFFFFFF00,  // O - Yellow
        0xFFFF00FF,  // T - Magenta
        0xFF00FF00,  // S - Green
        0xFFFF0000,  // Z - Red
        0xFF0000FF,  // J - Blue
        0xFFFF8800   // L - Orange
    };
    
    public TetrisRenderer(TetrisGame game) {
        this.game = game;
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        renderBackground(context, screenWidth, screenHeight);
        renderBoard(context);
        renderCurrentPiece(context);
        renderUI(context, screenWidth, screenHeight);
        renderOverlay(context, screenWidth, screenHeight);
    }
    
    private void renderBackground(DrawContext context, int width, int height) {
        context.fillGradient(0, 0, width, height, 0xCC000000, 0xCC111111);
    }
    
    private void renderBoard(DrawContext context) {
        int[][] board = game.getBoard();
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                int cellX = BOARD_OFFSET_X + x * CELL_SIZE;
                int cellY = BOARD_OFFSET_Y + y * CELL_SIZE;
                int colorId = board[y][x];
                
                context.fill(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, COLORS[colorId]);
                
                context.fill(cellX, cellY, cellX + CELL_SIZE, cellY + 1, 0xFF333333);
                context.fill(cellX, cellY, cellX + 1, cellY + CELL_SIZE, 0xFF333333);
            }
        }
        
        int boardWidth = 10 * CELL_SIZE;
        int boardHeight = 20 * CELL_SIZE;
        drawBorder(context, BOARD_OFFSET_X, BOARD_OFFSET_Y, boardWidth, boardHeight, 0xFFFFFFFF);
    }
    
    private void renderCurrentPiece(DrawContext context) {
        Tetromino piece = game.getCurrentPiece();
        if (piece == null) return;
        
        int[][] shape = piece.getShape();
        int colorId = piece.getColorId();
        
        for (int y = 0; y < shape.length; y++) {
            for (int x = 0; x < shape[y].length; x++) {
                if (shape[y][x] != 0) {
                    int cellX = BOARD_OFFSET_X + (piece.getX() + x) * CELL_SIZE;
                    int cellY = BOARD_OFFSET_Y + (piece.getY() + y) * CELL_SIZE;
                    context.fill(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, COLORS[colorId]);
                }
            }
        }
    }
    
    private void renderUI(DrawContext context, int screenWidth, int screenHeight) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer textRenderer = mc.textRenderer;
        
        String scoreText = "Score: " + game.getScore();
        context.drawText(textRenderer, scoreText, 20, 20, 0xFFFFFFFF, true);
        
        String levelText = "Level: " + game.getLevel();
        context.drawText(textRenderer, levelText, 20, 40, 0xFFFFFFFF, true);
        
        context.drawText(textRenderer, "Arrow Keys: Move", 20, screenHeight - 60, 0xFFAAAAAA, false);
        context.drawText(textRenderer, "Up: Rotate", 20, screenHeight - 45, 0xFFAAAAAA, false);
        context.drawText(textRenderer, "ESC: Pause", 20, screenHeight - 30, 0xFFAAAAAA, false);
    }
    
    private void renderOverlay(DrawContext context, int screenWidth, int screenHeight) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer textRenderer = mc.textRenderer;
        
        if (game.getState() == TetrisGame.GameState.PAUSED) {
            context.fill(0, 0, screenWidth, screenHeight, 0x88000000);
            
            String pausedText = "PAUSED";
            int textWidth = textRenderer.getWidth(pausedText);
            context.drawText(textRenderer, pausedText, 
                (screenWidth - textWidth) / 2, screenHeight / 2 - 10, 
                0xFFFFFFFF, true);
        } else if (game.getState() == TetrisGame.GameState.GAME_OVER) {
            context.fill(0, 0, screenWidth, screenHeight, 0x88000000);
            
            String gameOverText = "GAME OVER";
            int textWidth = textRenderer.getWidth(gameOverText);
            context.drawText(textRenderer, gameOverText, 
                (screenWidth - textWidth) / 2, screenHeight / 2 - 20, 
                0xFFFF0000, true);
            
            String scoreText = "Final Score: " + game.getScore();
            int scoreWidth = textRenderer.getWidth(scoreText);
            context.drawText(textRenderer, scoreText, 
                (screenWidth - scoreWidth) / 2, screenHeight / 2 + 10, 
                0xFFFFFFFF, true);
            
            String restartText = "Press R to Restart";
            int restartWidth = textRenderer.getWidth(restartText);
            context.drawText(textRenderer, restartText, 
                (screenWidth - restartWidth) / 2, screenHeight / 2 + 30, 
                0xFFAAAAAA, false);
        }
    }
    
    private void drawBorder(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x - 2, y - 2, x + width + 2, y - 1, color);
        context.fill(x - 2, y + height + 1, x + width + 2, y + height + 2, color);
        context.fill(x - 2, y - 2, x - 1, y + height + 2, color);
        context.fill(x + width + 1, y - 2, x + width + 2, y + height + 2, color);
    }
}
