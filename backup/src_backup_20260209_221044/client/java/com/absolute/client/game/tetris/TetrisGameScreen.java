package com.absolute.client.game.tetris;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class TetrisGameScreen extends Screen {
    private TetrisGame game;
    private TetrisRenderer renderer;
    private TetrisInputHandler inputHandler;
    
    public TetrisGameScreen() {
        super(Text.of("Tetris"));
        this.game = new TetrisGame();
        this.renderer = new TetrisRenderer(game);
        this.inputHandler = new TetrisInputHandler(game);
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        game.update();
        renderer.render(context, this.width, this.height);
        super.render(context, mouseX, mouseY, delta);
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return inputHandler.handleKeyPress(keyCode) || super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean shouldPause() {
        return false;
    }
}
