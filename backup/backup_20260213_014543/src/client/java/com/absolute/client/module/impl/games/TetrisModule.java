package com.absolute.client.module.impl.games;

import com.absolute.client.game.tetris.TetrisGame;
import com.absolute.client.game.tetris.TetrisRenderer;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import org.lwjgl.glfw.GLFW;

public class TetrisModule extends Module {
    private TetrisGame game;
    private TetrisRenderer renderer;
    private com.absolute.client.game.tetris.TetrisInputHandler inputHandler;

    public TetrisModule() {
        super("Tetris", "Play Tetris mini-game in ClickGUI", Category.GAMES, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override
    public void onEnable() {
        if (game == null) {
            game = new TetrisGame();
            renderer = new TetrisRenderer(game);
            inputHandler = new com.absolute.client.game.tetris.TetrisInputHandler(game);
        }
    }

    @Override
    public void onDisable() {
        game = null;
        renderer = null;
        inputHandler = null;
    }

    public TetrisGame getGame() {
        return game;
    }

    public TetrisRenderer getRenderer() {
        return renderer;
    }

    public com.absolute.client.game.tetris.TetrisInputHandler getInputHandler() {
        return inputHandler;
    }
}
