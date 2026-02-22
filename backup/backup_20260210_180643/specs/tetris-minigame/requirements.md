# Requirements Document

## Introduction

This document specifies the requirements for a Tetris mini-game feature integrated into the ClickGUI of a Minecraft Fabric mod client. The feature adds a new "Games" category to the existing ClickGUI and provides a fully playable Tetris game with standard mechanics, rendered using pixel-based graphics within Minecraft's rendering system.

## Glossary

- **ClickGUI**: The graphical user interface system that displays mod categories and modules
- **Tetris_Game**: The mini-game implementation that handles game logic and state
- **Tetromino**: A geometric shape composed of four squares connected orthogonally (the falling pieces in Tetris)
- **Game_Board**: The 10x20 grid where Tetris pieces fall and accumulate
- **Game_Renderer**: The component responsible for drawing the game using pixel-based graphics
- **Input_Handler**: The component that processes arrow key inputs for game control
- **Line_Clear_System**: The component that detects and removes completed horizontal lines
- **Score_Manager**: The component that tracks and calculates player score and level

## Requirements

### Requirement 1: Games Category Integration

**User Story:** As a player, I want to access games through a dedicated category in the ClickGUI, so that I can easily find and launch mini-games.

#### Acceptance Criteria

1. THE ClickGUI SHALL display a "Games" category alongside existing categories (Combat, Movement, Render, etc.)
2. WHEN the Games category is opened, THE ClickGUI SHALL display available mini-games including Tetris
3. WHEN a player clicks on the Tetris option, THE Tetris_Game SHALL open in a new GUI screen
4. THE Games category SHALL integrate seamlessly with the existing ClickGUI UI system

### Requirement 2: Tetromino Generation and Movement

**User Story:** As a player, I want to control falling Tetris pieces with arrow keys, so that I can position them strategically on the game board.

#### Acceptance Criteria

1. THE Tetris_Game SHALL generate tetrominoes in all seven standard shapes (I, O, T, S, Z, J, L)
2. WHEN a tetromino is generated, THE Tetris_Game SHALL spawn it at the top center of the Game_Board
3. WHEN the left arrow key is pressed, THE Input_Handler SHALL move the active tetromino one cell left
4. WHEN the right arrow key is pressed, THE Input_Handler SHALL move the active tetromino one cell right
5. WHEN the down arrow key is pressed, THE Input_Handler SHALL move the active tetromino one cell down immediately
6. WHEN the up arrow key is pressed, THE Input_Handler SHALL rotate the active tetromino 90 degrees clockwise
7. THE Tetris_Game SHALL prevent tetromino movement that would result in collision with board boundaries or placed pieces
8. THE Tetris_Game SHALL automatically move the active tetromino down one cell at regular time intervals

### Requirement 3: Piece Placement and Collision Detection

**User Story:** As a player, I want pieces to lock in place when they land, so that I can build up the game board and clear lines.

#### Acceptance Criteria

1. WHEN a tetromino cannot move down further, THE Tetris_Game SHALL lock the tetromino in place on the Game_Board
2. WHEN a tetromino is locked, THE Tetris_Game SHALL spawn a new tetromino at the top of the board
3. THE Tetris_Game SHALL detect collisions between the active tetromino and board boundaries
4. THE Tetris_Game SHALL detect collisions between the active tetromino and previously placed pieces
5. WHEN a collision would occur from a player input, THE Tetris_Game SHALL prevent the movement and maintain the current position

### Requirement 4: Line Clearing Mechanics

**User Story:** As a player, I want completed horizontal lines to be cleared and scored, so that I can prevent the board from filling up and increase my score.

#### Acceptance Criteria

1. WHEN a horizontal line is completely filled with blocks, THE Line_Clear_System SHALL remove that line from the Game_Board
2. WHEN multiple lines are completed simultaneously, THE Line_Clear_System SHALL clear all completed lines
3. WHEN a line is cleared, THE Line_Clear_System SHALL move all blocks above the cleared line down by one row
4. THE Line_Clear_System SHALL check for completed lines after each tetromino is locked in place

### Requirement 5: Scoring and Level Progression

**User Story:** As a player, I want to earn points for clearing lines and advance through levels, so that the game becomes progressively more challenging and rewarding.

#### Acceptance Criteria

1. WHEN one line is cleared, THE Score_Manager SHALL award 100 points multiplied by the current level
2. WHEN two lines are cleared simultaneously, THE Score_Manager SHALL award 300 points multiplied by the current level
3. WHEN three lines are cleared simultaneously, THE Score_Manager SHALL award 500 points multiplied by the current level
4. WHEN four lines are cleared simultaneously, THE Score_Manager SHALL award 800 points multiplied by the current level
5. WHEN 10 lines have been cleared in total, THE Score_Manager SHALL increment the level by one
6. WHEN the level increases, THE Tetris_Game SHALL decrease the time interval between automatic downward movements

### Requirement 6: Game State Management

**User Story:** As a player, I want to pause the game and see when the game is over, so that I can take breaks and know when to restart.

#### Acceptance Criteria

1. THE Tetris_Game SHALL support three game states: Playing, Paused, and Game Over
2. WHEN the game is in Playing state, THE Tetris_Game SHALL process input and update game logic
3. WHEN the Escape key is pressed during Playing state, THE Tetris_Game SHALL transition to Paused state
4. WHEN the game is in Paused state, THE Tetris_Game SHALL not process game input or update game logic
5. WHEN the Escape key is pressed during Paused state, THE Tetris_Game SHALL transition back to Playing state
6. WHEN a newly spawned tetromino collides with existing pieces, THE Tetris_Game SHALL transition to Game Over state
7. WHEN the game is in Game Over state, THE Tetris_Game SHALL display the final score and provide an option to restart

### Requirement 7: Visual Rendering

**User Story:** As a player, I want to see the game board, falling pieces, and game information clearly rendered, so that I can play the game effectively.

#### Acceptance Criteria

1. THE Game_Renderer SHALL render the Game_Board as a 10x20 grid using pixel-based graphics
2. THE Game_Renderer SHALL render each tetromino block as a colored square pixel
3. THE Game_Renderer SHALL use distinct colors for each of the seven tetromino types
4. THE Game_Renderer SHALL render the active falling tetromino
5. THE Game_Renderer SHALL render all locked pieces on the Game_Board
6. THE Game_Renderer SHALL display the current score in a visible location
7. THE Game_Renderer SHALL display the current level in a visible location
8. WHEN the game is in Paused state, THE Game_Renderer SHALL display a "PAUSED" message overlay
9. WHEN the game is in Game Over state, THE Game_Renderer SHALL display a "GAME OVER" message with the final score
10. THE Game_Renderer SHALL use Minecraft's rendering system for all drawing operations

### Requirement 8: Game Initialization and Reset

**User Story:** As a player, I want to start a new game easily, so that I can play multiple rounds without restarting the client.

#### Acceptance Criteria

1. WHEN the Tetris game screen is opened, THE Tetris_Game SHALL initialize with an empty Game_Board
2. WHEN a new game starts, THE Score_Manager SHALL reset the score to zero and level to one
3. WHEN a new game starts, THE Tetris_Game SHALL spawn the first tetromino
4. WHEN the game is in Game Over state and the player presses a restart key, THE Tetris_Game SHALL reset all game state and start a new game
5. THE Tetris_Game SHALL maintain game state only while the game screen is open
