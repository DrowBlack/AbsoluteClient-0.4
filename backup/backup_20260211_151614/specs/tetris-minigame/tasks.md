# Implementation Plan: Tetris Mini-Game

## Overview

This implementation plan breaks down the Tetris mini-game feature into discrete, manageable coding tasks. The approach follows a bottom-up strategy: first implementing core data structures and game logic, then adding input handling and rendering, and finally integrating with the ClickGUI system.

## Tasks

- [x] 1. Add GAMES category to the Category enum
  - Modify `src/client/java/com/absolute/client/module/Category.java`
  - Add `GAMES("Games")` to the enum
  - _Requirements: 1.1_

- [ ] 2. Implement Tetromino data structure
  - [x] 2.1 Create Tetromino class with shape definitions
    - Create `src/client/java/com/absolute/client/game/tetris/Tetromino.java`
    - Define TetrominoType enum with all 7 shapes (I, O, T, S, Z, J, L)
    - Define rotation arrays for each shape (4 rotations per shape)
    - Implement position tracking (x, y coordinates)
    - Implement rotation method
    - Implement move method
    - Implement copy method for state preservation
    - _Requirements: 2.1, 2.2, 2.6_
  
  - [ ]* 2.2 Write property test for rotation round trip
    - **Property 4: Rotation Round Trip**
    - **Validates: Requirements 2.6**
  
  - [ ]* 2.3 Write unit tests for tetromino shapes
    - Test each tetromino type has correct initial shape
    - Test rotation produces expected shapes
    - _Requirements: 2.1, 2.6_

- [ ] 3. Implement core TetrisGame logic
  - [x] 3.1 Create TetrisGame class with board management
    - Create `src/client/java/com/absolute/client/game/tetris/TetrisGame.java`
    - Initialize 10x20 board array
    - Implement GameState enum (PLAYING, PAUSED, GAME_OVER)
    - Implement score and level tracking
    - Implement piece spawning logic
    - _Requirements: 2.2, 6.1, 8.1, 8.2, 8.3_
  
  - [x] 3.2 Implement collision detection
    - Implement `canMove()` method for boundary checking
    - Implement collision detection with locked pieces
    - Implement validation for all movement directions
    - _Requirements: 2.7, 3.3, 3.4, 3.5_
  
  - [ ]* 3.3 Write property test for collision prevention
    - **Property 5: Collision Prevention**
    - **Validates: Requirements 2.7, 3.3, 3.4, 3.5**
  
  - [x] 3.4 Implement movement methods
    - Implement `moveLeft()` with collision checking
    - Implement `moveRight()` with collision checking
    - Implement `moveDown()` with collision checking
    - Implement `rotate()` with collision checking
    - All methods should return boolean indicating success
    - _Requirements: 2.3, 2.4, 2.5, 2.6_
  
  - [ ]* 3.5 Write property test for directional movement
    - **Property 3: Directional Movement**
    - **Validates: Requirements 2.3, 2.4, 2.5**
  
  - [x] 3.6 Implement piece locking mechanism
    - Implement `lockPiece()` method to transfer piece to board
    - Trigger new piece spawn after locking
    - Check for game over condition on spawn
    - _Requirements: 3.1, 3.2, 6.6_
  
  - [ ]* 3.7 Write property test for piece locking and spawning
    - **Property 7: Piece Locking and Spawning**
    - **Validates: Requirements 3.1, 3.2**
  
  - [ ]* 3.8 Write property test for game over detection
    - **Property 13: Game Over Detection**
    - **Validates: Requirements 6.6**

- [ ] 4. Implement line clearing system
  - [x] 4.1 Create line detection and clearing logic
    - Implement `checkLines()` method to detect full lines
    - Implement `clearLine()` method to remove a line
    - Implement gravity logic to move blocks down
    - Handle multiple simultaneous line clears
    - _Requirements: 4.1, 4.2, 4.3, 4.4_
  
  - [ ]* 4.2 Write property test for line clearing
    - **Property 8: Line Clearing**
    - **Validates: Requirements 4.1, 4.2, 4.3, 4.4**
  
  - [ ]* 4.3 Write unit tests for line clearing scenarios
    - Test single line clear
    - Test double line clear
    - Test triple line clear
    - Test tetris (4 lines)
    - _Requirements: 4.1, 4.2_

- [ ] 5. Implement scoring and level progression
  - [x] 5.1 Create scoring system
    - Implement `updateScore()` method with line-based scoring
    - 1 line: 100 × level
    - 2 lines: 300 × level
    - 3 lines: 500 × level
    - 4 lines: 800 × level
    - _Requirements: 5.1, 5.2, 5.3, 5.4_
  
  - [x] 5.2 Implement level progression
    - Implement `updateLevel()` method
    - Increment level every 10 lines cleared
    - Update move interval based on level
    - Formula: `max(100, 1000 - (level - 1) * 100)`
    - _Requirements: 5.5, 5.6_
  
  - [ ]* 5.3 Write property test for scoring calculation
    - **Property 9: Scoring Calculation**
    - **Validates: Requirements 5.1, 5.2, 5.3, 5.4**
  
  - [ ]* 5.4 Write property test for level progression
    - **Property 10: Level Progression**
    - **Validates: Requirements 5.5, 5.6**

- [ ] 6. Implement game state management
  - [x] 6.1 Add pause/resume functionality
    - Implement `togglePause()` method
    - Implement state transition logic
    - Ensure game logic only runs in PLAYING state
    - _Requirements: 6.2, 6.3, 6.4, 6.5_
  
  - [x] 6.2 Add restart functionality
    - Implement `restart()` method
    - Reset board, score, level, and lines cleared
    - Spawn initial piece
    - Transition to PLAYING state
    - _Requirements: 8.1, 8.2, 8.3, 8.4_
  
  - [ ]* 6.3 Write property test for pause state round trip
    - **Property 11: Pause State Round Trip**
    - **Validates: Requirements 6.3, 6.5**
  
  - [ ]* 6.4 Write property test for paused input blocking
    - **Property 12: Paused Input Blocking**
    - **Validates: Requirements 6.4**
  
  - [ ]* 6.5 Write property test for restart state reset
    - **Property 14: Restart State Reset**
    - **Validates: Requirements 8.4**

- [ ] 7. Implement automatic piece descent
  - [x] 7.1 Add time-based automatic movement
    - Implement `update()` method with time tracking
    - Track `lastMoveTime` and `moveInterval`
    - Automatically call `moveDown()` when interval elapsed
    - _Requirements: 2.8_
  
  - [ ]* 7.2 Write property test for automatic descent
    - **Property 6: Automatic Descent**
    - **Validates: Requirements 2.8**

- [ ] 8. Checkpoint - Core game logic complete
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 9. Implement TetrisInputHandler
  - [x] 9.1 Create input handler class
    - Create `src/client/java/com/absolute/client/game/tetris/TetrisInputHandler.java`
    - Implement `handleKeyPress()` method
    - Map arrow keys to movement methods
    - Map ESC to pause toggle
    - Map R to restart (when game over)
    - Handle input based on game state
    - _Requirements: 2.3, 2.4, 2.5, 2.6, 6.3, 6.5, 8.4_
  
  - [ ]* 9.2 Write unit tests for input handling
    - Test each key mapping
    - Test input blocking when paused
    - Test restart key when game over
    - _Requirements: 2.3, 2.4, 2.5, 2.6, 6.4_

- [ ] 10. Implement TetrisRenderer
  - [x] 10.1 Create renderer class with board rendering
    - Create `src/client/java/com/absolute/client/game/tetris/TetrisRenderer.java`
    - Define color array for 7 tetromino types plus empty
    - Implement `renderBoard()` method
    - Draw 10x20 grid with cell colors
    - Draw grid lines and border
    - _Requirements: 7.1, 7.2, 7.3, 7.5_
  
  - [x] 10.2 Implement piece rendering
    - Implement `renderCurrentPiece()` method
    - Draw active tetromino at current position
    - Use tetromino's color ID
    - _Requirements: 7.4_
  
  - [x] 10.3 Implement UI rendering
    - Implement `renderUI()` method
    - Display score in top-left
    - Display level below score
    - Display control hints at bottom
    - _Requirements: 7.6, 7.7_
  
  - [x] 10.4 Implement overlay rendering
    - Implement `renderOverlay()` method
    - Show "PAUSED" overlay when paused
    - Show "GAME OVER" overlay with score when game over
    - Show restart hint on game over
    - _Requirements: 7.8, 7.9_
  
  - [ ]* 10.5 Write property test for color uniqueness
    - **Property 15: Tetromino Color Uniqueness**
    - **Validates: Requirements 7.3**

- [ ] 11. Implement TetrisGameScreen
  - [x] 11.1 Create game screen class
    - Create `src/client/java/com/absolute/client/game/tetris/TetrisGameScreen.java`
    - Extend Minecraft's Screen class
    - Initialize TetrisGame, TetrisRenderer, and TetrisInputHandler
    - Implement constructor
    - _Requirements: 1.3, 8.1, 8.2, 8.3_
  
  - [x] 11.2 Implement screen rendering
    - Override `render()` method
    - Call game.update() to handle automatic movement
    - Call renderer.render() to draw everything
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 7.7, 7.8, 7.9_
  
  - [x] 11.3 Implement input handling
    - Override `keyPressed()` method
    - Delegate to inputHandler
    - _Requirements: 2.3, 2.4, 2.5, 2.6, 6.3, 6.5_
  
  - [x] 11.4 Configure screen behavior
    - Override `shouldPause()` to return false
    - Ensure game doesn't pause Minecraft
    - _Requirements: 8.5_

- [ ] 12. Implement TetrisModule
  - [x] 12.1 Create Tetris module class
    - Create `src/client/java/com/absolute/client/module/impl/TetrisModule.java`
    - Extend Module class
    - Set category to GAMES
    - Set name to "Tetris"
    - Set description
    - _Requirements: 1.2, 1.3_
  
  - [x] 12.2 Implement module enable/disable
    - Override `onEnable()` to open TetrisGameScreen
    - Override `onDisable()` to close screen if open
    - _Requirements: 1.3_

- [x] 13. Register TetrisModule in ModuleManager
  - Modify `src/client/java/com/absolute/client/module/ModuleManager.java`
  - Add TetrisModule to the modules list in constructor
  - _Requirements: 1.2, 1.4_

- [ ] 14. Checkpoint - Integration complete
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 15. Final testing and polish
  - [ ]* 15.1 Write integration tests
    - Test ClickGUI shows GAMES category
    - Test TetrisModule opens game screen
    - Test game screen closes properly
    - _Requirements: 1.1, 1.2, 1.3, 1.4_
  
  - [ ] 15.2 Manual testing
    - Test all game mechanics work correctly
    - Verify visual appearance
    - Test performance (60 FPS)
    - Test multiple game sessions
    - _Requirements: All_

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties with minimum 100 iterations
- Unit tests validate specific examples and edge cases
- The implementation follows a bottom-up approach: data structures → game logic → input/rendering → integration
