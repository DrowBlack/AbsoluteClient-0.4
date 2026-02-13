package com.absolute.client.game.tetris;

public class TetrisGame {
    private static final int BOARD_WIDTH = 10;
    private static final int BOARD_HEIGHT = 20;
    
    private int[][] board;
    private Tetromino currentPiece;
    private GameState state;
    private int score;
    private int level;
    private int linesCleared;
    private long lastMoveTime;
    private long moveInterval;
    
    public enum GameState {
        PLAYING, PAUSED, GAME_OVER
    }
    
    public TetrisGame() {
        board = new int[BOARD_HEIGHT][BOARD_WIDTH];
        state = GameState.PLAYING;
        score = 0;
        level = 1;
        linesCleared = 0;
        moveInterval = 1000;
        lastMoveTime = System.currentTimeMillis();
        spawnNewPiece();
    }
    
    public void update() {
        if (state != GameState.PLAYING) return;
        
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastMoveTime >= moveInterval) {
            moveDown();
            lastMoveTime = currentTime;
        }
    }
    
    private void spawnNewPiece() {
        currentPiece = new Tetromino(Tetromino.TetrominoType.random());
        
        // Check for game over
        if (!canMove(currentPiece, currentPiece.getX(), currentPiece.getY())) {
            state = GameState.GAME_OVER;
        }
    }
    
    private boolean canMove(Tetromino piece, int newX, int newY) {
        int[][] shape = piece.getShape();
        
        for (int y = 0; y < shape.length; y++) {
            for (int x = 0; x < shape[y].length; x++) {
                if (shape[y][x] != 0) {
                    int boardX = newX + x;
                    int boardY = newY + y;
                    
                    // Check boundaries
                    if (boardX < 0 || boardX >= BOARD_WIDTH || boardY >= BOARD_HEIGHT) {
                        return false;
                    }
                    
                    // Check collision with locked pieces (only if within board)
                    if (boardY >= 0 && board[boardY][boardX] != 0) {
                        return false;
                    }
                }
            }
        }
        
        return true;
    }
    
    public boolean moveLeft() {
        if (state != GameState.PLAYING || currentPiece == null) return false;
        
        if (canMove(currentPiece, currentPiece.getX() - 1, currentPiece.getY())) {
            currentPiece.move(-1, 0);
            return true;
        }
        return false;
    }
    
    public boolean moveRight() {
        if (state != GameState.PLAYING || currentPiece == null) return false;
        
        if (canMove(currentPiece, currentPiece.getX() + 1, currentPiece.getY())) {
            currentPiece.move(1, 0);
            return true;
        }
        return false;
    }
    
    public boolean moveDown() {
        if (state != GameState.PLAYING || currentPiece == null) return false;
        
        if (canMove(currentPiece, currentPiece.getX(), currentPiece.getY() + 1)) {
            currentPiece.move(0, 1);
            return true;
        } else {
            lockPiece();
            return false;
        }
    }
    
    public void hardDrop() {
        if (state != GameState.PLAYING || currentPiece == null) return;
        
        // Move piece down until it can't move anymore
        while (canMove(currentPiece, currentPiece.getX(), currentPiece.getY() + 1)) {
            currentPiece.move(0, 1);
        }
        
        // Lock the piece immediately
        lockPiece();
    }
    
    public boolean rotate() {
        if (state != GameState.PLAYING || currentPiece == null) return false;
        
        Tetromino testPiece = currentPiece.copy();
        testPiece.rotate();
        
        if (canMove(testPiece, testPiece.getX(), testPiece.getY())) {
            currentPiece.rotate();
            return true;
        }
        return false;
    }
    
    private void lockPiece() {
        if (currentPiece == null) return;
        
        int[][] shape = currentPiece.getShape();
        int colorId = currentPiece.getColorId();
        
        for (int y = 0; y < shape.length; y++) {
            for (int x = 0; x < shape[y].length; x++) {
                if (shape[y][x] != 0) {
                    int boardX = currentPiece.getX() + x;
                    int boardY = currentPiece.getY() + y;
                    
                    if (boardY >= 0 && boardY < BOARD_HEIGHT && boardX >= 0 && boardX < BOARD_WIDTH) {
                        board[boardY][boardX] = colorId;
                    }
                }
            }
        }
        
        checkLines();
        spawnNewPiece();
    }
    
    private void checkLines() {
        int clearedCount = 0;
        
        for (int y = BOARD_HEIGHT - 1; y >= 0; y--) {
            boolean lineFull = true;
            for (int x = 0; x < BOARD_WIDTH; x++) {
                if (board[y][x] == 0) {
                    lineFull = false;
                    break;
                }
            }
            
            if (lineFull) {
                clearLine(y);
                clearedCount++;
                y++; // Check same line again after clearing
            }
        }
        
        if (clearedCount > 0) {
            updateScore(clearedCount);
            linesCleared += clearedCount;
            updateLevel();
        }
    }
    
    private void clearLine(int row) {
        // Move all lines above down by one
        for (int y = row; y > 0; y--) {
            for (int x = 0; x < BOARD_WIDTH; x++) {
                board[y][x] = board[y - 1][x];
            }
        }
        
        // Clear top line
        for (int x = 0; x < BOARD_WIDTH; x++) {
            board[0][x] = 0;
        }
    }
    
    private void updateScore(int lines) {
        int baseScore;
        switch (lines) {
            case 1: baseScore = 100; break;
            case 2: baseScore = 300; break;
            case 3: baseScore = 500; break;
            case 4: baseScore = 800; break;
            default: baseScore = 0;
        }
        score += baseScore * level;
    }
    
    private void updateLevel() {
        int newLevel = (linesCleared / 10) + 1;
        if (newLevel != level) {
            level = newLevel;
            moveInterval = Math.max(100, 1000 - (level - 1) * 100);
        }
    }
    
    public void togglePause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
        } else if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
            lastMoveTime = System.currentTimeMillis(); // Reset timer
        }
    }
    
    public void restart() {
        board = new int[BOARD_HEIGHT][BOARD_WIDTH];
        state = GameState.PLAYING;
        score = 0;
        level = 1;
        linesCleared = 0;
        moveInterval = 1000;
        lastMoveTime = System.currentTimeMillis();
        spawnNewPiece();
    }
    
    // Getters
    public int[][] getBoard() {
        return board;
    }
    
    public Tetromino getCurrentPiece() {
        return currentPiece;
    }
    
    public GameState getState() {
        return state;
    }
    
    public int getScore() {
        return score;
    }
    
    public int getLevel() {
        return level;
    }
    
    public int getLinesCleared() {
        return linesCleared;
    }
}
