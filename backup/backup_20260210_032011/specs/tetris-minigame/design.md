# Design Document: Tetris Mini-Game

## Overview

This design document describes the implementation of a Tetris mini-game integrated into the ClickGUI of a Minecraft Fabric mod client. The game will be accessible through a new "Games" category and will provide a fully playable Tetris experience with standard mechanics, rendered using Minecraft's rendering system.

The implementation follows a modular architecture with clear separation between game logic, rendering, and input handling. The game will be implemented as a custom Minecraft Screen that can be opened from the ClickGUI.

## Architecture

The Tetris mini-game follows a layered architecture:

```
┌─────────────────────────────────────┐
│         ClickGUI Integration        │
│  (Category.GAMES + TetrisModule)    │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│        TetrisGameScreen             │
│   (Minecraft Screen Extension)      │
└──────────────┬──────────────────────┘
               │
    ┌──────────┼──────────┐
    │          │           │
┌───▼───┐  ┌──▼────┐  ┌──▼─────┐
│ Game  │  │ Input │  │ Render │
│ Logic │  │Handler│  │ Engine │
└───────┘  └───────┘  └────────┘
```

### Layer Responsibilities

1. **ClickGUI Integration Layer**: Adds GAMES category and TetrisModule to the existing ClickGUI
2. **Screen Layer**: TetrisGameScreen manages the game lifecycle and coordinates between components
3. **Game Logic Layer**: Handles tetromino generation, movement, collision detection, line clearing, and scoring
4. **Input Handler Layer**: Processes keyboard input and translates to game actions
5. **Render Engine Layer**: Draws the game board, pieces, and UI elements using Minecraft's DrawContext

## Components and Interfaces

### 1. Category Enum Extension

```java
public enum Category {
    COMBAT("Combat"),
    RENDER("Render"),
    MOVEMENT("Movement"),
    MISC("Misc"),
    CLIENT("Client"),
    HUD("HUD"),
    GAMES("Games");  // New category
    
    public final String name;
    Category(String name) { this.name = name; }
}
```

### 2. TetrisModule

A Module that opens the Tetris game screen when enabled.

```java
public class TetrisModule extends Module {
    public TetrisModule() {
        super("Tetris", "Play Tetris mini-game", Category.GAMES, GLFW.GLFW_KEY_UNKNOWN);
    }
    
    @Override
    public void onEnable() {
        if (mc.player != null) {
            mc.setScreen(new TetrisGameScreen());
        }
    }
    
    @Override
    public void onDisable() {
        if (mc.currentScreen instanceof TetrisGameScreen) {
            mc.setScreen(null);
        }
    }
}
```

### 3. TetrisGameScreen

The main screen class that extends Minecraft's Screen and coordinates all game components.

```java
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
        // Render background
        // Update game state
        // Render game
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return inputHandler.handleKeyPress(keyCode);
    }
    
    @Override
    public boolean shouldPause() {
        return false;  // Don't pause the game
    }
}
```

### 4. TetrisGame (Core Game Logic)

Manages the game state, board, and game logic.

```java
public class TetrisGame {
    private static final int BOARD_WIDTH = 10;
    private static final int BOARD_HEIGHT = 20;
    
    private int[][] board;  // 0 = empty, 1-7 = tetromino colors
    private Tetromino currentPiece;
    private GameState state;
    private int score;
    private int level;
    private int linesCleared;
    private long lastMoveTime;
    private long moveInterval;  // Milliseconds between automatic moves
    
    public enum GameState {
        PLAYING, PAUSED, GAME_OVER
    }
    
    public TetrisGame() {
        board = new int[BOARD_HEIGHT][BOARD_WIDTH];
        state = GameState.PLAYING;
        score = 0;
        level = 1;
        linesCleared = 0;
        moveInterval = 1000;  // 1 second initially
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
    
    public boolean moveLeft() { /* ... */ }
    public boolean moveRight() { /* ... */ }
    public boolean moveDown() { /* ... */ }
    public boolean rotate() { /* ... */ }
    
    private boolean canMove(Tetromino piece, int newX, int newY) { /* ... */ }
    private void lockPiece() { /* ... */ }
    private void checkLines() { /* ... */ }
    private void clearLine(int row) { /* ... */ }
    private void spawnNewPiece() { /* ... */ }
    private void updateScore(int linesCleared) { /* ... */ }
    private void updateLevel() { /* ... */ }
    
    // Getters
    public int[][] getBoard() { return board; }
    public Tetromino getCurrentPiece() { return currentPiece; }
    public GameState getState() { return state; }
    public int getScore() { return score; }
    public int getLevel() { return level; }
}
```

### 5. Tetromino

Represents a tetromino piece with its shape, position, and rotation.

```java
public class Tetromino {
    private TetrominoType type;
    private int[][] shape;
    private int x, y;  // Position on board
    private int rotation;  // 0-3 for 90-degree rotations
    
    public enum TetrominoType {
        I(1, new int[][][] { /* 4 rotations */ }),
        O(2, new int[][][] { /* 4 rotations */ }),
        T(3, new int[][][] { /* 4 rotations */ }),
        S(4, new int[][][] { /* 4 rotations */ }),
        Z(5, new int[][][] { /* 4 rotations */ }),
        J(6, new int[][][] { /* 4 rotations */ }),
        L(7, new int[][][] { /* 4 rotations */ });
        
        public final int colorId;
        public final int[][][] rotations;
        
        TetrominoType(int colorId, int[][][] rotations) {
            this.colorId = colorId;
            this.rotations = rotations;
        }
    }
    
    public Tetromino(TetrominoType type) {
        this.type = type;
        this.rotation = 0;
        this.shape = type.rotations[0];
        this.x = 3;  // Center of board
        this.y = 0;  // Top of board
    }
    
    public void rotate() {
        rotation = (rotation + 1) % 4;
        shape = type.rotations[rotation];
    }
    
    public void move(int dx, int dy) {
        x += dx;
        y += dy;
    }
    
    public Tetromino copy() { /* ... */ }
    
    // Getters
    public int[][] getShape() { return shape; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getColorId() { return type.colorId; }
}
```

### 6. TetrisRenderer

Handles all rendering logic using Minecraft's DrawContext.

```java
public class TetrisRenderer {
    private static final int CELL_SIZE = 20;  // Pixels per cell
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
        // Dark gradient background
        context.fillGradient(0, 0, width, height, 0xCC000000, 0xCC111111);
    }
    
    private void renderBoard(DrawContext context) {
        int[][] board = game.getBoard();
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                int cellX = BOARD_OFFSET_X + x * CELL_SIZE;
                int cellY = BOARD_OFFSET_Y + y * CELL_SIZE;
                int colorId = board[y][x];
                
                // Draw cell
                context.fill(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, COLORS[colorId]);
                
                // Draw grid lines
                context.fill(cellX, cellY, cellX + CELL_SIZE, cellY + 1, 0xFF333333);
                context.fill(cellX, cellY, cellX + 1, cellY + CELL_SIZE, 0xFF333333);
            }
        }
        
        // Draw board border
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
        
        // Score
        String scoreText = "Score: " + game.getScore();
        context.drawText(textRenderer, scoreText, 20, 20, 0xFFFFFFFF, true);
        
        // Level
        String levelText = "Level: " + game.getLevel();
        context.drawText(textRenderer, levelText, 20, 40, 0xFFFFFFFF, true);
        
        // Controls hint
        context.drawText(textRenderer, "Arrow Keys: Move", 20, screenHeight - 60, 0xFFAAAAAA, false);
        context.drawText(textRenderer, "Up: Rotate", 20, screenHeight - 45, 0xFFAAAAAA, false);
        context.drawText(textRenderer, "ESC: Pause", 20, screenHeight - 30, 0xFFAAAAAA, false);
    }
    
    private void renderOverlay(DrawContext context, int screenWidth, int screenHeight) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer textRenderer = mc.textRenderer;
        
        if (game.getState() == TetrisGame.GameState.PAUSED) {
            // Semi-transparent overlay
            context.fill(0, 0, screenWidth, screenHeight, 0x88000000);
            
            String pausedText = "PAUSED";
            int textWidth = textRenderer.getWidth(pausedText);
            context.drawText(textRenderer, pausedText, 
                (screenWidth - textWidth) / 2, screenHeight / 2 - 10, 
                0xFFFFFFFF, true);
        } else if (game.getState() == TetrisGame.GameState.GAME_OVER) {
            // Semi-transparent overlay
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
```

### 7. TetrisInputHandler

Processes keyboard input and translates to game actions.

```java
public class TetrisInputHandler {
    private final TetrisGame game;
    
    public TetrisInputHandler(TetrisGame game) {
        this.game = game;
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
            default:
                return false;
        }
    }
}
```

## Data Models

### Game Board

The game board is represented as a 2D integer array:
- Dimensions: 10 columns × 20 rows
- Values: 0 = empty, 1-7 = tetromino color IDs
- Origin: Top-left corner (0, 0)

### Tetromino Shapes

Each tetromino type has 4 rotation states stored as 2D arrays:

```
I-piece rotations:
[0,0,0,0]    [0,1,0,0]
[1,1,1,1]    [0,1,0,0]
[0,0,0,0]    [0,1,0,0]
[0,0,0,0]    [0,1,0,0]

O-piece (all rotations same):
[1,1]
[1,1]

T-piece rotations:
[0,1,0]    [0,1,0]    [0,0,0]    [0,1,0]
[1,1,1]    [0,1,1]    [1,1,1]    [1,1,0]
[0,0,0]    [0,1,0]    [0,1,0]    [0,1,0]

... (similar for S, Z, J, L pieces)
```

### Game State

```java
class GameState {
    int[][] board;           // Current board state
    Tetromino currentPiece;  // Active falling piece
    GameState state;         // PLAYING, PAUSED, GAME_OVER
    int score;               // Current score
    int level;               // Current level (1-based)
    int linesCleared;        // Total lines cleared
    long lastMoveTime;       // Timestamp of last automatic move
    long moveInterval;       // Milliseconds between moves
}
```

### Scoring System

- 1 line: 100 × level
- 2 lines: 300 × level
- 3 lines: 500 × level
- 4 lines (Tetris): 800 × level

### Level Progression

- Level increases every 10 lines cleared
- Move interval decreases: `moveInterval = max(100, 1000 - (level - 1) * 100)`
- Level 1: 1000ms, Level 2: 900ms, ..., Level 10+: 100ms


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Tetromino Generation Coverage

*For any* sequence of randomly generated tetrominoes, all seven standard tetromino types (I, O, T, S, Z, J, L) should appear within a reasonable number of generations.

**Validates: Requirements 2.1**

### Property 2: Spawn Position Consistency

*For any* tetromino type, when spawned, the tetromino should be positioned at the top center of the board (x=3, y=0).

**Validates: Requirements 2.2**

### Property 3: Directional Movement

*For any* valid game state with a movable piece, applying a directional input (left, right, or down) should move the piece exactly one cell in that direction when no collision occurs.

**Validates: Requirements 2.3, 2.4, 2.5**

### Property 4: Rotation Round Trip

*For any* tetromino, rotating it four times (4 × 90 degrees) should return it to its original rotation state.

**Validates: Requirements 2.6**

### Property 5: Collision Prevention

*For any* game state and any movement input, if the movement would cause the tetromino to overlap with board boundaries or locked pieces, the movement should be prevented and the tetromino position should remain unchanged.

**Validates: Requirements 2.7, 3.3, 3.4, 3.5**

### Property 6: Automatic Descent

*For any* game state in PLAYING mode, after waiting for the move interval duration, the active tetromino should have moved down by one cell (or locked if it cannot move down).

**Validates: Requirements 2.8**

### Property 7: Piece Locking and Spawning

*For any* game state where the active tetromino cannot move down, locking the piece should add it to the board and spawn a new tetromino at the top.

**Validates: Requirements 3.1, 3.2**

### Property 8: Line Clearing

*For any* board state where one or more horizontal lines are completely filled, the line clearing system should remove all completed lines and move blocks above them down by the number of lines cleared.

**Validates: Requirements 4.1, 4.2, 4.3, 4.4**

### Property 9: Scoring Calculation

*For any* line clear event, the score increase should equal the base score for that number of lines (100 for 1, 300 for 2, 500 for 3, 800 for 4) multiplied by the current level.

**Validates: Requirements 5.1, 5.2, 5.3, 5.4**

### Property 10: Level Progression

*For any* game state, when the total lines cleared reaches a multiple of 10, the level should increment by one and the move interval should decrease accordingly.

**Validates: Requirements 5.5, 5.6**

### Property 11: Pause State Round Trip

*For any* game in PLAYING state, pressing ESC should transition to PAUSED, and pressing ESC again should return to PLAYING with the game state preserved.

**Validates: Requirements 6.3, 6.5**

### Property 12: Paused Input Blocking

*For any* game in PAUSED state, movement inputs (left, right, down, rotate) should not affect the tetromino position or game state.

**Validates: Requirements 6.4**

### Property 13: Game Over Detection

*For any* game state where spawning a new tetromino would cause an immediate collision with locked pieces, the game should transition to GAME_OVER state.

**Validates: Requirements 6.6**

### Property 14: Restart State Reset

*For any* game in GAME_OVER state, pressing the restart key should reset the board to empty, score to 0, level to 1, and spawn a new tetromino.

**Validates: Requirements 8.4**

### Property 15: Tetromino Color Uniqueness

*For any* two different tetromino types, they should have distinct color IDs to ensure visual differentiation.

**Validates: Requirements 7.3**


## Error Handling

### Invalid Input Handling

- **Out-of-bounds movements**: Movement requests that would place the tetromino outside the board boundaries are silently rejected, returning false
- **Invalid rotations**: Rotation requests that would cause collisions are rejected, keeping the piece in its current rotation
- **Input during invalid states**: Movement inputs during PAUSED or GAME_OVER states are ignored

### Edge Cases

- **Spawn collision**: When a new piece spawns and immediately collides with locked pieces, transition to GAME_OVER state
- **Multiple line clears**: Handle clearing 1-4 lines simultaneously with correct scoring
- **Board full**: Detect when the board is full and prevent further piece spawning
- **Rapid input**: Handle multiple rapid key presses without breaking game state

### State Validation

- **Board integrity**: Ensure board cells only contain valid values (0-7)
- **Piece bounds**: Validate that the current piece is always within or above the board
- **Score overflow**: Use appropriate integer types to prevent score overflow (int is sufficient for reasonable play sessions)

### Graceful Degradation

- **Rendering failures**: If rendering fails, the game logic should continue to function
- **Timing issues**: If system time jumps (e.g., system sleep), clamp the time delta to prevent large jumps in game state

## Testing Strategy

### Dual Testing Approach

The Tetris mini-game will be tested using both unit tests and property-based tests to ensure comprehensive coverage:

- **Unit tests**: Verify specific examples, edge cases, and error conditions
- **Property tests**: Verify universal properties across all inputs using randomized testing

Together, these approaches provide comprehensive coverage where unit tests catch concrete bugs and property tests verify general correctness.

### Property-Based Testing

**Library**: We will use **jqwik** (Java property-based testing library) for implementing property tests.

**Configuration**:
- Each property test will run a minimum of 100 iterations
- Each test will be tagged with a comment referencing its design property
- Tag format: `// Feature: tetris-minigame, Property N: [property description]`

**Property Test Examples**:

```java
@Property
// Feature: tetris-minigame, Property 4: Rotation Round Trip
void rotationRoundTrip(@ForAll TetrominoType type) {
    Tetromino piece = new Tetromino(type);
    int originalRotation = piece.getRotation();
    
    piece.rotate();
    piece.rotate();
    piece.rotate();
    piece.rotate();
    
    assertThat(piece.getRotation()).isEqualTo(originalRotation);
}

@Property
// Feature: tetris-minigame, Property 5: Collision Prevention
void collisionPrevention(@ForAll("validGameStates") TetrisGame game) {
    Tetromino originalPiece = game.getCurrentPiece().copy();
    
    // Try to move into an invalid position
    boolean moved = game.moveLeft(); // or any direction
    
    if (!moved) {
        // Position should be unchanged
        assertThat(game.getCurrentPiece().getX()).isEqualTo(originalPiece.getX());
        assertThat(game.getCurrentPiece().getY()).isEqualTo(originalPiece.getY());
    }
}
```

### Unit Testing

**Focus Areas**:
- Specific tetromino shapes and rotations
- Boundary conditions (edges of board)
- Line clearing with specific patterns
- Score calculation for specific scenarios
- State transitions with specific sequences
- Edge cases like spawning when board is full

**Example Unit Tests**:

```java
@Test
void testIPieceShape() {
    Tetromino iPiece = new Tetromino(TetrominoType.I);
    int[][] shape = iPiece.getShape();
    
    // Verify I-piece is 4 blocks in a row
    assertThat(shape[1]).containsExactly(1, 1, 1, 1);
}

@Test
void testSingleLineClear() {
    TetrisGame game = new TetrisGame();
    // Fill bottom row except one cell
    // ... setup code ...
    
    int scoreBefore = game.getScore();
    game.lockPiece(); // This should clear the line
    
    assertThat(game.getScore()).isEqualTo(scoreBefore + 100);
}

@Test
void testGameOverOnSpawnCollision() {
    TetrisGame game = new TetrisGame();
    // Fill top rows to block spawn
    // ... setup code ...
    
    game.spawnNewPiece();
    
    assertThat(game.getState()).isEqualTo(GameState.GAME_OVER);
}
```

### Integration Testing

- Test the full flow from ClickGUI to TetrisGameScreen
- Verify that the TetrisModule correctly opens and closes the game screen
- Test that the game integrates properly with Minecraft's screen system
- Verify that closing the game screen properly cleans up resources

### Manual Testing Checklist

- [ ] Game appears in GAMES category in ClickGUI
- [ ] All seven tetromino types appear during gameplay
- [ ] All controls (arrow keys, ESC) work as expected
- [ ] Line clearing animation is smooth
- [ ] Score and level display correctly
- [ ] Pause overlay appears correctly
- [ ] Game over screen displays with correct score
- [ ] Restart functionality works
- [ ] Game runs smoothly without lag
- [ ] Visual appearance matches design (colors, borders, text)

### Performance Considerations

- Rendering should maintain 60 FPS even with full board
- Input should be responsive with no noticeable lag
- Memory usage should be minimal (game state is small)
- No memory leaks when opening/closing game multiple times
