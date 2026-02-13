package com.absolute.client.game.snake;

import org.lwjgl.glfw.GLFW;

public class SnakeInputHandler {
    private final SnakeGame game;
    
    public SnakeInputHandler(SnakeGame game) {
        this.game = game;
    }
    
    public SnakeGame getGame() {
        return game;
    }
    
    public boolean handleKeyPress(int keyCode) {
        if (game.getState() == SnakeGame.GameState.GAME_OVER) {
            if (keyCode == GLFW.GLFW_KEY_R) {
                game.restart();
                return true;
            }
            return false;
        }
        
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_P) {
            game.togglePause();
            return true;
        }
        
        if (game.getState() != SnakeGame.GameState.PLAYING) {
            return false;
        }
        
        // WASD controls
        switch (keyCode) {
            case GLFW.GLFW_KEY_W:
            case GLFW.GLFW_KEY_UP:
                game.setDirection(SnakeGame.Direction.UP);
                return true;
            case GLFW.GLFW_KEY_S:
            case GLFW.GLFW_KEY_DOWN:
                game.setDirection(SnakeGame.Direction.DOWN);
                return true;
            case GLFW.GLFW_KEY_A:
            case GLFW.GLFW_KEY_LEFT:
                game.setDirection(SnakeGame.Direction.LEFT);
                return true;
            case GLFW.GLFW_KEY_D:
            case GLFW.GLFW_KEY_RIGHT:
                game.setDirection(SnakeGame.Direction.RIGHT);
                return true;
            default:
                return false;
        }
    }
}
