# Implementation Plan: HUD Editor Feature

## Overview

This implementation plan breaks down the HUD Editor feature into discrete, incremental coding tasks. The approach follows a bottom-up strategy: first implementing core data structures and interfaces, then building individual HUD elements, followed by the configuration system, and finally integrating everything with the HUD Editor screen and ClickGUI.

Each task builds on previous work, ensuring that functionality can be validated incrementally. Property-based tests are placed close to their corresponding implementations to catch errors early.

## Tasks

- [x] 1. Create HUD element interface and base infrastructure
  - Create `HudElement` interface in `src/client/java/com/absolute/client/hud/HudElement.java`
  - Define all required methods: `getName()`, `render()`, `getWidth()`, `getHeight()`, `isEnabled()`, `setEnabled()`, `getX()`, `getY()`, `setPosition()`, `getDefaultX()`, `getDefaultY()`
  - Create `HudManager` singleton class in `src/client/java/com/absolute/client/hud/HudManager.java`
  - Implement element registration and storage in `HudManager`
  - _Requirements: 2.2, 8.1, 8.2_

- [ ] 2. Implement Position HUD element
  - [x] 2.1 Create `PositionHud` class implementing `HudElement`
    - Implement coordinate retrieval from player
    - Implement coordinate formatting with one decimal place
    - Implement render method using `DrawContext` and theme colors
    - Set default position to (10, 10)
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5_
  
  - [ ]* 2.2 Write property test for coordinate display accuracy
    - **Property 6: Coordinate Display Accuracy**
    - **Validates: Requirements 4.2, 4.3, 4.5**
  
  - [ ]* 2.3 Write unit tests for Position HUD
    - Test null player handling
    - Test coordinate formatting edge cases
    - Test theme color application
    - _Requirements: 4.1, 4.3, 4.4_

- [ ] 3. Implement FPS HUD element
  - [x] 3.1 Create `FpsHud` class implementing `HudElement`
    - Implement FPS retrieval from Minecraft client
    - Implement integer formatting for FPS value
    - Implement render method with "FPS: " prefix
    - Set default position to (10, 30)
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5_
  
  - [ ]* 3.2 Write property test for FPS display accuracy
    - **Property 7: FPS Display Accuracy**
    - **Validates: Requirements 5.2, 5.3**
  
  - [ ]* 3.3 Write unit tests for FPS HUD
    - Test FPS value display
    - Test text format with prefix
    - Test theme color application
    - _Requirements: 5.1, 5.3, 5.5_

- [ ] 4. Implement HUD configuration system
  - [x] 4.1 Create `HudConfig` class in `src/client/java/com/absolute/client/hud/HudConfig.java`
    - Implement JSON serialization for HUD elements
    - Implement JSON deserialization for HUD elements
    - Define config file path using FabricLoader
    - Add Gson dependency if not already present
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5_
  
  - [ ]* 4.2 Write property test for position persistence round trip
    - **Property 2: Position Persistence Round Trip**
    - **Validates: Requirements 7.1, 7.2, 7.5**
  
  - [ ]* 4.3 Write property test for configuration default handling
    - **Property 8: Configuration Default Handling**
    - **Validates: Requirements 7.3, 7.4**
  
  - [ ]* 4.4 Write unit tests for HudConfig
    - Test missing file handling
    - Test corrupted JSON handling
    - Test empty configuration
    - _Requirements: 7.2, 7.3_

- [ ] 5. Integrate HudManager with configuration and rendering
  - [x] 5.1 Add configuration loading to HudManager constructor
    - Call `config.load()` on initialization
    - Register Position and FPS HUD elements
    - _Requirements: 7.2, 7.3_
  
  - [x] 5.2 Implement `renderElements()` method in HudManager
    - Iterate through all elements
    - Render only enabled elements
    - Pass DrawContext and screen dimensions
    - _Requirements: 8.1, 8.2, 8.5_
  
  - [x] 5.3 Add `saveConfig()` method to HudManager
    - Call `config.save()` with current elements
    - _Requirements: 7.1, 7.5_
  
  - [ ]* 5.4 Write property test for HUD rendering during gameplay
    - **Property 10: HUD Rendering During Gameplay**
    - **Validates: Requirements 8.1, 8.3, 8.5**

- [x] 6. Register HudRenderCallback for gameplay rendering
  - Register `HudRenderCallback.EVENT` in mod initializer or HudManager
  - Call `HudManager.INSTANCE.renderElements()` in callback
  - Ensure callback only renders when HUD Editor is not open
  - Ensure callback only renders when player is not null
  - _Requirements: 8.1, 8.2, 8.4, 8.5_

- [ ] 7. Checkpoint - Ensure HUD elements render in game
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 8. Create HUD Editor screen structure
  - [x] 8.1 Create `HudEditorScreen` class extending `Screen`
    - Set up constructor with title
    - Initialize empty lists for toggles and dragging state
    - _Requirements: 2.1, 2.5_
  
  - [x] 8.2 Implement basic render method
    - Render semi-transparent background (0x88000000)
    - Render all enabled HUD elements at their positions
    - _Requirements: 2.1, 2.2_
  
  - [x] 8.3 Implement keyboard handling
    - Override `keyPressed()` to close on Escape key
    - Call `HudManager.saveConfig()` before closing
    - _Requirements: 2.5, 7.5_

- [ ] 9. Implement category toggle system
  - [x] 9.1 Create `CategoryToggle` inner class in HudEditorScreen
    - Store reference to HudElement
    - Store position and dimensions (x, y, width, height)
    - Implement `render()` method with theme colors
    - Implement `mouseClicked()` to toggle element enabled state
    - _Requirements: 2.3, 3.1, 3.2, 3.5_
  
  - [x] 9.2 Initialize category toggles in HudEditorScreen constructor
    - Create toggle for each HUD element from HudManager
    - Position toggles vertically on left side (x: 10, y: 10 + index * 35)
    - Set dimensions to 140x30
    - _Requirements: 2.3, 3.1_
  
  - [x] 9.3 Render category toggles in HudEditorScreen
    - Call `render()` on each toggle
    - Apply hover effects
    - _Requirements: 2.3, 3.5, 9.4_
  
  - [ ]* 9.4 Write property test for HUD element visibility consistency
    - **Property 1: HUD Element Visibility Consistency**
    - **Validates: Requirements 3.3, 3.4, 8.2**
  
  - [ ]* 9.5 Write property test for theme color propagation
    - **Property 5: Theme Color Propagation**
    - **Validates: Requirements 10.1, 10.4**

- [ ] 10. Implement HUD element dragging
  - [x] 10.1 Add mouse click handling to HudEditorScreen
    - Check if click is on a category toggle first
    - Check if click is on a HUD element
    - If on element, enter drag mode and store drag offset
    - _Requirements: 6.1_
  
  - [x] 10.2 Implement mouse drag handling
    - Override `mouseDragged()` method
    - Update dragging element position based on mouse position and offset
    - Apply boundary constraints to keep element on screen
    - _Requirements: 6.2, 6.4_
  
  - [x] 10.3 Implement mouse release handling
    - Override `mouseReleased()` method
    - Exit drag mode
    - Save configuration with new position
    - _Requirements: 6.3, 7.1_
  
  - [x] 10.4 Add visual feedback for dragging
    - Render border around dragging element using theme color
    - _Requirements: 6.5_
  
  - [ ]* 10.5 Write property test for position boundary constraints
    - **Property 3: Position Boundary Constraints**
    - **Validates: Requirements 6.4**
  
  - [ ]* 10.6 Write property test for drag position updates
    - **Property 4: Drag Position Updates**
    - **Validates: Requirements 6.2**

- [ ] 11. Integrate HUD Editor button into ClickGUI
  - [x] 11.1 Create `HudEditorButton` inner class in ClickGUI
    - Store position and dimensions
    - Implement `render()` method with theme colors and hover effect
    - Implement `mouseClicked()` to detect clicks
    - _Requirements: 1.1, 1.2, 1.4_
  
  - [x] 11.2 Add HudEditorButton to ClickGUI
    - Initialize button in ClickGUI constructor
    - Position at bottom-left (x: 10, y: height - 30)
    - Set dimensions to 100x20
    - _Requirements: 1.1_
  
  - [x] 11.3 Render HudEditorButton in ClickGUI
    - Call button's `render()` method in ClickGUI render
    - _Requirements: 1.1, 1.2_
  
  - [x] 11.4 Handle HudEditorButton clicks
    - Check button click in ClickGUI `mouseClicked()` method
    - Open HudEditorScreen when clicked
    - _Requirements: 1.3_
  
  - [ ]* 11.5 Write unit tests for ClickGUI integration
    - Test button appears in bottom-left
    - Test button click opens editor
    - Test button hover effect
    - _Requirements: 1.1, 1.3, 1.4_

- [ ] 12. Add theme integration and polish
  - [x] 12.1 Ensure all HUD elements query ThemeManager each frame
    - Verify Position HUD uses `ThemeManager.getCurrentThemeColor()`
    - Verify FPS HUD uses `ThemeManager.getCurrentThemeColor()`
    - _Requirements: 10.4_
  
  - [x] 12.2 Add animated theme support
    - Check if current theme is animated in render methods
    - Use `getAnimatedColor()` if animated, `getPrimaryColor()` otherwise
    - _Requirements: 10.2_
  
  - [x] 12.3 Apply theme colors to all HUD Editor UI components
    - Category toggle backgrounds
    - Category toggle borders
    - Drag highlight borders
    - _Requirements: 9.1, 10.3, 10.5_

- [ ] 13. Final checkpoint - Comprehensive testing
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties
- Unit tests validate specific examples and edge cases
- The implementation follows a bottom-up approach: interfaces → elements → config → editor → integration
