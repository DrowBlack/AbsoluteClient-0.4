package com.absolute.client.game.snake;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SnakeGame {
    private static final int GRID_WIDTH = 20;
    private static final int GRID_HEIGHT = 20;
    private static final long MOVE_INTERVAL = 150; // milliseconds between moves (slower for better control)
    
    private List<Position> snake;
    private Position food;
    private Direction direction;
    private Direction nextDirection;
    private GameState state;
    private int score;
    private long lastMoveTime;
    private Random random;
    private float interpolation; // For smooth rendering (0.0 to 1.0)
    
    public enum GameState {
        PLAYING, PAUSED, GAME_OVER
    }
    
    public enum Direction {
        UP(0, -1),
        DOWN(0, 1),
        LEFT(-1, 0),
        RIGHT(1, 0);
        
        public final int dx, dy;
        
        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
        
        public Direction opposite() {
            switch (this) {
                case UP: return DOWN;
                case DOWN: return UP;
                case LEFT: return RIGHT;
                case RIGHT: return LEFT;
                default: return this;
            }
        }
    }
    
    public static class Position {
        public final int x, y;
        
        public Position(int x, int y) {
            this.x = x;
            this.y = y;
        }
        
        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof Position)) return false;
            Position other = (Position) obj;
            return this.x == other.x && this.y == other.y;
        }
        
        @Override
        public int hashCode() {
            return x * 31 + y;
        }
    }
    
    public SnakeGame() {
        random = new Random();
        restart();
    }
    
    public void update() {
        if (state != GameState.PLAYING) {
            interpolation = 0.0f;
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        long timeSinceLastMove = currentTime - lastMoveTime;
        
        // Calculate interpolation for smooth rendering
        interpolation = Math.min(1.0f, (float) timeSinceLastMove / MOVE_INTERVAL);
        
        if (timeSinceLastMove >= MOVE_INTERVAL) {
            move();
            lastMoveTime = currentTime;
            interpolation = 0.0f;
        }
    }
    
    private void move() {
        // Update direction (prevent 180-degree turns)
        if (nextDirection != direction.opposite()) {
            direction = nextDirection;
        }
        
        // Calculate new head position
        Position head = snake.get(0);
        Position newHead = new Position(head.x + direction.dx, head.y + direction.dy);
        
        // Check wall collision
        if (newHead.x < 0 || newHead.x >= GRID_WIDTH || newHead.y < 0 || newHead.y >= GRID_HEIGHT) {
            state = GameState.GAME_OVER;
            return;
        }
        
        // Check self collision
        if (snake.contains(newHead)) {
            state = GameState.GAME_OVER;
            return;
        }
        
        // Add new head
        snake.add(0, newHead);
        
        // Check food collision
        if (newHead.equals(food)) {
            score += 10;
            spawnFood();
        } else {
            // Remove tail if no food eaten
            snake.remove(snake.size() - 1);
        }
    }
    
    private void spawnFood() {
        List<Position> availablePositions = new ArrayList<>();
        
        for (int x = 0; x < GRID_WIDTH; x++) {
            for (int y = 0; y < GRID_HEIGHT; y++) {
                Position pos = new Position(x, y);
                if (!snake.contains(pos)) {
                    availablePositions.add(pos);
                }
            }
        }
        
        if (!availablePositions.isEmpty()) {
            food = availablePositions.get(random.nextInt(availablePositions.size()));
        }
    }
    
    public void setDirection(Direction newDirection) {
        if (state == GameState.PLAYING) {
            nextDirection = newDirection;
        }
    }
    
    public void togglePause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
        } else if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
            lastMoveTime = System.currentTimeMillis();
        }
    }
    
    public void restart() {
        snake = new ArrayList<>();
        snake.add(new Position(GRID_WIDTH / 2, GRID_HEIGHT / 2));
        snake.add(new Position(GRID_WIDTH / 2 - 1, GRID_HEIGHT / 2));
        snake.add(new Position(GRID_WIDTH / 2 - 2, GRID_HEIGHT / 2));
        
        direction = Direction.RIGHT;
        nextDirection = Direction.RIGHT;
        state = GameState.PLAYING;
        score = 0;
        lastMoveTime = System.currentTimeMillis();
        
        spawnFood();
    }
    
    // Getters
    public List<Position> getSnake() {
        return snake;
    }
    
    public Position getFood() {
        return food;
    }
    
    public GameState getState() {
        return state;
    }
    
    public int getScore() {
        return score;
    }
    
    public int getGridWidth() {
        return GRID_WIDTH;
    }
    
    public int getGridHeight() {
        return GRID_HEIGHT;
    }
    
    public float getInterpolation() {
        return interpolation;
    }
    
    public Direction getDirection() {
        return direction;
    }
}
