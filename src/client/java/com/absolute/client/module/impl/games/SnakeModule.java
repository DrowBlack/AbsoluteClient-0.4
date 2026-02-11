package com.absolute.client.module.impl.games;

import com.absolute.client.game.snake.SnakeGame;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import org.lwjgl.glfw.GLFW;

public class SnakeModule extends Module {
    private SnakeGame game;
    
    public SnakeModule() {
        super("Snake", "Play Snake mini-game in ClickGUI", Category.GAMES, GLFW.GLFW_KEY_UNKNOWN);
    }
    
    @Override
    public void onEnable() {
        if (game == null) {
            game = new SnakeGame();
        }
    }
    
    @Override
    public void onDisable() {
        game = null;
    }
    
    public SnakeGame getGame() {
        return game;
    }
}
