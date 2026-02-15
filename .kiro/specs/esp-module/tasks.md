# Implementation Plan: ESP Module

## Overview

This implementation plan replaces the non-functional ESP module with a complete, working implementation. The approach focuses on building the core entity detection and categorization logic first, then implementing the rendering system with proper OpenGL state management, and finally adding configuration options and error handling. Each task builds incrementally to ensure the module works at each step.

## Tasks

- [x] 1. Create EntityType enum and entity categorization logic
  - Create EntityType enum with PLAYER, HOSTILE_MOB, PASSIVE_MOB, UNKNOWN values
  - Implement categorizeEntity method using instanceof checks
  - Add helper method to check if entity should be excluded (local player)
  - _Requirements: 1.4, 1.5_

- [ ]* 1.1 Write property test for entity categorization
  - **Property 2: Entity Categorization Correctness**
  - **Validates: Requirements 1.4**

- [ ]* 1.2 Write property test for local player exclusion
  - **Property 3: Local Player Exclusion**
  - **Validates: Requirements 1.5**

- [ ] 2. Implement core ESP module class structure
  - [x] 2.1 Create ESP class extending Module with proper constructor
    - Set name to "ESP", description, category to RENDER
    - Initialize with GLFW.GLFW_KEY_UNKNOWN for keybind
    - _Requirements: 5.1, 5.2_
  
  - [x] 2.2 Add boolean settings for entity type toggles
    - Create showPlayers setting (default: true)
    - Create showHostileMobs setting (default: true)
    - Create showPassiveMobs setting (default: true)
    - Add all settings to module
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 4.6_
  
  - [x] 2.3 Add color settings for each entity type
    - Create playerColor setting (default: 0xFFFF0000 - red)
    - Create hostileMobColor setting (default: 0xFFFF8800 - orange)
    - Create passiveMobColor setting (default: 0xFF00FF00 - green)
    - Add all color settings to module
    - _Requirements: 3.1, 3.2, 3.3, 3.5_

- [ ]* 2.4 Write unit test for module initialization
  - Verify module category is RENDER
  - Verify all settings are registered
  - _Requirements: 5.2, 5.5_

- [ ] 3. Implement entity detection and filtering
  - [x] 3.1 Create shouldRenderEntity method
    - Check if entity is null or invalid (return false)
    - Check if entity is local player (return false)
    - Categorize entity and check corresponding toggle setting
    - Return true only if entity type toggle is enabled
    - _Requirements: 1.1, 1.2, 1.3, 1.5, 4.1, 4.2, 4.3, 4.4, 4.5, 4.6_
  
  - [x] 3.2 Create getColorForEntity method
    - Categorize entity
    - Return appropriate color setting value based on entity type
    - Handle UNKNOWN type by returning white color
    - _Requirements: 3.1, 3.2, 3.3_

- [ ]* 3.3 Write property test for toggle filtering behavior
  - **Property 9: Toggle Filtering Behavior**
  - **Validates: Requirements 4.1, 4.2, 4.3, 4.4, 4.5, 4.6**

- [ ]* 3.4 Write property test for entity type color mapping
  - **Property 6: Entity Type Color Mapping**
  - **Validates: Requirements 3.1, 3.2, 3.3**

- [x] 4. Checkpoint - Ensure entity detection logic works
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 5. Implement rendering system with OpenGL state management
  - [x] 5.1 Create renderEntityBox helper method
    - Accept MatrixStack, Entity, and color as parameters
    - Get entity's bounding box
    - Validate bounding box is not null
    - Calculate camera position offset
    - Convert ARGB color to RGBA float components
    - Call RenderUtil.drawBox with proper parameters
    - _Requirements: 2.1, 2.2_
  
  - [x] 5.2 Implement onRender3D method with proper state management
    - Add null check for MatrixStack parameter
    - Add early exit if module is disabled
    - Add early exit if all entity toggles are disabled
    - Wrap rendering in try-finally block
    - Disable GL_DEPTH_TEST before rendering
    - Iterate through mc.world.getEntities() once
    - For each entity, check shouldRenderEntity and call renderEntityBox
    - Re-enable GL_DEPTH_TEST in finally block
    - _Requirements: 2.3, 2.4, 5.3, 5.4, 6.1, 6.2, 6.3, 6.5, 7.3_

- [ ]* 5.3 Write property test for bounding box dimension accuracy
  - **Property 4: Bounding Box Dimension Accuracy**
  - **Validates: Requirements 2.2**

- [ ]* 5.4 Write property test for depth testing round trip
  - **Property 5: Depth Testing Round Trip**
  - **Validates: Requirements 2.3, 2.4**

- [ ]* 5.5 Write property test for single entity iteration per frame
  - **Property 11: Single Entity Iteration Per Frame**
  - **Validates: Requirements 6.3**

- [ ] 6. Add performance optimizations
  - [x] 6.1 Implement render distance filtering
    - Add distance check in shouldRenderEntity method
    - Use mc.options.getViewDistance() to get render distance
    - Calculate entity distance from player
    - Skip entities beyond render distance
    - _Requirements: 7.1_
  
  - [x] 6.2 Optimize early exit conditions
    - Check if all toggles are disabled at start of onRender3D
    - Return early if no entity types are enabled
    - Avoid unnecessary entity iteration
    - _Requirements: 7.3_

- [ ]* 6.3 Write property test for render distance filtering
  - **Property 12: Render Distance Filtering**
  - **Validates: Requirements 7.1**

- [ ]* 6.4 Write property test for early exit optimization
  - **Property 13: Early Exit Optimization**
  - **Validates: Requirements 7.3**

- [ ] 7. Implement comprehensive error handling
  - [x] 7.1 Add null safety checks
    - Check MatrixStack is not null in onRender3D
    - Check entity is not null before processing
    - Check bounding box is not null before rendering
    - Check mc.world is not null before iterating
    - Log warnings for null values and skip processing
    - _Requirements: 8.1, 8.2_
  
  - [x] 7.2 Add exception handling in render loop
    - Wrap entity rendering in try-catch block
    - Log exceptions with entity information
    - Continue rendering remaining entities after exception
    - _Requirements: 8.4_
  
  - [x] 7.3 Add color value validation
    - Validate color values are within 32-bit integer range
    - Clamp or reject invalid color values
    - Log warnings for invalid colors
    - _Requirements: 8.5_

- [ ]* 7.4 Write property test for exception resilience
  - **Property 14: Exception Resilience**
  - **Validates: Requirements 8.4**

- [ ]* 7.5 Write property test for color value validation
  - **Property 15: Color Value Validation**
  - **Validates: Requirements 8.5**

- [ ]* 7.6 Write unit tests for edge cases
  - Test null MatrixStack handling
  - Test null entity handling
  - Test invalid bounding box handling
  - _Requirements: 8.1, 8.2_

- [ ] 8. Register module and verify integration
  - [x] 8.1 Register ESP module in ModuleManager
    - Add ESP module to the modules list in ModuleManager.init()
    - Verify module appears in module list
    - _Requirements: 5.3_
  
  - [x] 8.2 Test module lifecycle
    - Verify module can be toggled on/off
    - Verify rendering starts when enabled
    - Verify rendering stops when disabled
    - _Requirements: 5.3, 5.4_

- [ ]* 8.3 Write property test for module disabled state
  - **Property 10: Module Disabled State**
  - **Validates: Requirements 5.4**

- [x] 9. Final checkpoint - Comprehensive testing
  - Ensure all tests pass, ask the user if questions arise.
  - Verify ESP boxes render correctly in-game
  - Test with different entity types (players, zombies, cows, etc.)
  - Test toggle settings work correctly
  - Test color settings work correctly
  - Verify boxes are visible through walls
  - Check performance with many entities

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties
- Unit tests validate specific examples and edge cases
- The existing ESP.java file should be completely replaced with the new implementation
- RenderUtil.drawBox is already available and handles the low-level OpenGL rendering
- The module system integration is already in place via ModuleManager
