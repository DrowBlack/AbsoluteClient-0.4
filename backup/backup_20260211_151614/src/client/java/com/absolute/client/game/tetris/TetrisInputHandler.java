package com.absolute.client.game.tetris;

import org.lwjgl.glfw.GLFW;

public class TetrisInputHandler {
    private final TetrisGame game;
    
    public TetrisInputHandler(TetrisGame game) {
        this.game = game;
    }
    
    public TetrisGame getGame() {
        return game;
    }
    
    public boolean handleKeyPress(int keyCode) {
        if (game.getState() == TetrisGame.GameState.GAME_OVER) {
            if (keyCode == GLFW.GLFW_KEY_R) {
                game.restart();
                return true;
            }
            return false;
        }
        
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            game.togglePause();
            return true;
        }
        
        if (game.getState() != TetrisGame.GameState.PLAYING) {
            return false;
        }
        
        switch (keyCode) {
            case GLFW.GLFW_KEY_LEFT:
                return game.moveLeft();
            case GLFW.GLFW_KEY_RIGHT:
                return game.moveRight();
            case GLFW.GLFW_KEY_DOWN:
                return game.moveDown();
            case GLFW.GLFW_KEY_UP:
                return game.rotate();
            case GLFW.GLFW_KEY_SPACE:
                game.hardDrop();
                return true;
            default:
                return false;
        }
    }
}
