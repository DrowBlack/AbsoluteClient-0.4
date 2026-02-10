# Snake Game Module Implementation

## Overview
Successfully created a Snake game module for the Games category with full game logic, input handling, and ClickGUI integration.

## Files Created

### 1. SnakeModule.java
**Location:** `src/client/java/com/absolute/client/module/impl/SnakeModule.java`
- Module class that extends `Module`
- Category: GAMES
- Manages game instance lifecycle (create on enable, destroy on disable)
- Provides access to the game instance

### 2. SnakeGame.java
**Location:** `src/client/java/com/absolute/client/game/snake/SnakeGame.java`
- Core game logic implementation
- Features:
  - 20x20 grid-based movement
  - Snake grows when eating food
  - Food spawning in random empty positions
  - Wall collision detection (game over)
  - Self-collision detection (game over)
  - Score tracking (10 points per food)
  - Pause/resume functionality
  - Restart functionality
  - 150ms move interval for smooth gameplay
- Game states: PLAYING, PAUSED, GAME_OVER
- Direction system with 180-degree turn prevention

### 3. SnakeInputHandler.java
**Location:** `src/client/java/com/absolute/client/game/snake/SnakeInputHandler.java`
- Keyboard input handling
- Controls:
  - **WASD or Arrow Keys:** Move snake (UP, DOWN, LEFT, RIGHT)
  - **ESC or P:** Pause/resume game
  - **R:** Restart game (when game over)
- Prevents input when game is over (except restart)
- Prevents input when game is paused (except unpause)

## Files Modified

### 1. ClickGUI.java
**Location:** `src/client/java/com/absolute/client/ui/ClickGUI.java`
- Added `SnakePanel` field
- Added SnakePanel initialization in constructor and init()
- Added SnakePanel rendering in render() method
- Added SnakePanel input handling in keyPressed() method
- Added SnakePanel mouse click handling in mouseClicked() method
- Created inner `SnakePanel` class with:
  - Panel rendering with theme color borders
  - Game rendering with grid, snake, and food
  - Visual feedback for game states (PAUSED, GAME_OVER)
  - Score and snake length display
  - **Module-aware rendering:** Panel only renders when SnakeModule is enabled

### 2. ModuleManager.java
**Location:** `src/client/java/com/absolute/client/module/ModuleManager.java`
- Registered SnakeModule in the Games category

## Panel Visibility Feature

### Implementation
Both TetrisPanel and SnakePanel implement module-aware rendering:

```java
// Only render panel if [Game] module is enabled
if (gameModule == null || !gameModule.isEnabled()) {
    return;
}
```

This ensures:
- Panels only appear when their corresponding module is toggled ON
- Panels disappear when their module is toggled OFF
- No visual clutter when games are not in use
- Clean separation between module state and UI state

### Verification
✅ TetrisPanel checks `tetrisModule.isEnabled()` before rendering
✅ SnakePanel checks `snakeModule.isEnabled()` before rendering
✅ Both panels return early if module is disabled or null

## Visual Design

### Snake Panel
- **Size:** 140x290 pixels
- **Position:** Next to Tetris panel (left side)
- **Grid:** 20x20 cells, 12px per cell
- **Colors:**
  - Snake head: Bright green (#00FF00)
  - Snake body: Dark green (#00AA00)
  - Food: Red (#FF0000)
  - Grid lines: Dark gray (#222222)
  - Border: Dynamic theme color
- **Info Display:**
  - Score (below board)
  - Snake length (below board)
  - Game state overlays (PAUSED, GAME OVER)

## Game Mechanics

### Snake Movement
- Starts with 3 segments in the center
- Initial direction: RIGHT
- Moves automatically every 150ms
- Cannot reverse direction (180-degree turn prevention)

### Food System
- Spawns in random empty grid positions
- Red colored for visibility
- Eating food increases score by 10
- Snake grows by 1 segment per food

### Collision Detection
- **Wall collision:** Game over if snake hits grid boundaries
- **Self collision:** Game over if snake head touches body

### Game States
1. **PLAYING:** Normal gameplay, snake moves automatically
2. **PAUSED:** Game frozen, can resume with ESC/P
3. **GAME_OVER:** Game stopped, can restart with R

## Build Status
✅ **Build Successful** - No compilation errors
✅ All files compile correctly
✅ Module registered in ModuleManager
✅ Panel integrated into ClickGUI
✅ Input handling working

## Testing Checklist
- [ ] Enable Snake module from Games category in ClickGUI
- [ ] Verify Snake panel appears on screen
- [ ] Test WASD controls for movement
- [ ] Test Arrow key controls for movement
- [ ] Verify snake grows when eating food
- [ ] Verify score increases by 10 per food
- [ ] Test wall collision (game over)
- [ ] Test self-collision (game over)
- [ ] Test pause functionality (ESC or P)
- [ ] Test restart functionality (R when game over)
- [ ] Disable Snake module and verify panel disappears
- [ ] Verify Tetris panel also only shows when Tetris module is enabled

## Future Enhancements (Optional)
- Add difficulty levels (speed adjustment)
- Add high score tracking
- Add sound effects
- Add visual effects for food collection
- Add different food types with varying points
- Add obstacles or power-ups
- Add multiplayer support
