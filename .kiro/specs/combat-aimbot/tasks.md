# Implementation Plan: Combat Aimbot Module

## Overview

This implementation plan breaks down the Combat Aimbot module into discrete, incremental coding tasks. The approach follows a bottom-up strategy: first implementing core data structures and utilities, then building the detection and calculation components, and finally wiring everything together in the main module class. Testing tasks are integrated throughout to validate functionality early and catch errors quickly.

## Tasks

- [x] 1. Create core data structures and enums
  - Create RotationAngles class with interpolation and angle difference methods
  - Create AimMode, TargetMode, PriorityMode, MultipointMode, and EntityFilter enums
  - Add utility methods for angle clamping and normalization
  - _Requirements: 5.6, 9.3, 9.4_

- [ ]* 1.1 Write property tests for RotationAngles
  - **Property 19: Pitch clamping**
  - **Property 20: Yaw normalization**
  - **Validates: Requirements 9.3, 9.4**

- [x] 2. Implement TargetDetector component
  - [x] 2.1 Create TargetDetector class with entity scanning logic
    - Implement detectTargets method to query nearby entities
    - Implement range filtering (min/max distance)
    - Implement FOV filtering using angle calculations
    - _Requirements: 1.1, 1.7, 1.8, 1.9_

  - [x] 2.2 Add entity type filtering
    - Implement EntityFilter enum matching logic
    - Add isHoldingWeapon check for weapon requirement
    - Add isTeammate check for teammate filtering
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.6_

  - [x] 2.3 Add visibility raycasting
    - Implement isVisible method using Minecraft raycasting
    - Check for block obstructions between player and entity
    - _Requirements: 2.5_

  - [ ]* 2.4 Write property tests for TargetDetector
    - **Property 1: Entity range detection completeness**
    - **Property 2: FOV filtering correctness**
    - **Property 3: Minimum range exclusion**
    - **Property 4: Entity type filtering**
    - **Property 5: Weapon requirement enforcement**
    - **Property 6: Visibility filtering**
    - **Property 7: Teammate exclusion**
    - **Validates: Requirements 1.1, 1.7, 1.8, 1.9, 2.1-2.6**

- [x] 3. Implement TargetSelector component
  - [x] 3.1 Create TargetSelector class with priority algorithms
    - Implement selectByDistance (find closest entity)
    - Implement selectByHealth (find lowest health entity)
    - Implement selectByFOV (find entity closest to crosshair)
    - Implement selectByLastDamaged (track and select recently damaged entity)
    - _Requirements: 1.2, 1.3, 1.4, 1.5, 1.6_

  - [x] 3.2 Add target locking logic
    - Implement Single Target mode (maintain lock on same target)
    - Implement Switch Target mode (re-evaluate every tick)
    - Implement target validation (check if target is still valid)
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5_

  - [ ]* 3.3 Write property tests for TargetSelector
    - **Property 8: Distance priority correctness**
    - **Property 9: Health priority correctness**
    - **Property 10: FOV priority correctness**
    - **Property 11: Last damaged priority correctness**
    - **Property 12: Target selection determinism**
    - **Property 13: Single target lock persistence**
    - **Property 14: Switch target re-evaluation**
    - **Property 15: Target lock invalidation**
    - **Validates: Requirements 1.2-1.6, 4.1-4.5**

- [x] 4. Checkpoint - Ensure detection and selection tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [x] 5. Implement AimCalculator component
  - [x] 5.1 Create AimCalculator class with aim point calculation
    - Implement getAimPoint for Center, Closest, and Mixed multipoint modes
    - Calculate hitbox center and closest point on hitbox
    - Interpolate between center and closest for Mixed mode
    - _Requirements: 5.1, 5.2, 5.3_

  - [x] 5.2 Add velocity prediction
    - Implement predictPosition to calculate future target position
    - Use target velocity and estimated time to impact
    - Handle stationary targets (zero velocity)
    - _Requirements: 5.4, 5.5_

  - [x] 5.3 Add position to angle conversion
    - Implement positionToAngles to convert 3D position to yaw/pitch
    - Use trigonometry to calculate angles from player eye position
    - Apply angle clamping and normalization
    - _Requirements: 5.6, 9.3, 9.4_

  - [x] 5.4 Add smoothness and randomization
    - Implement applySmoothness to add random variations
    - Add random speed variations within configured limits
    - Add random aim point offsets
    - Ensure variations are independent for yaw and pitch
    - _Requirements: 6.1, 6.2, 6.3, 6.4_

  - [ ]* 5.5 Write property tests for AimCalculator
    - **Property 16: Multipoint aim calculation**
    - **Property 17: Velocity prediction accuracy**
    - **Property 18: Position to angle conversion correctness**
    - **Property 27: Speed randomization bounds**
    - **Property 28: Aim point randomization bounds**
    - **Property 29: Independent axis randomization**
    - **Validates: Requirements 5.1-5.6, 6.1-6.4**

- [x] 6. Implement RotationApplier component
  - [x] 6.1 Create RotationApplier class with mode implementations
    - Implement applyRegularMode (distance-based speed scaling)
    - Implement applyLinearMode (constant speed)
    - Implement applyInstantMode (immediate snap)
    - Implement applySilentMode (server-side packets only)
    - _Requirements: 3.1, 3.2, 3.3, 3.4_

  - [x] 6.2 Add speed multiplier and convergence logic
    - Apply separate horizontal and vertical speed multipliers
    - Implement rotation convergence detection (stop when target reached)
    - Ensure smooth interpolation between current and target angles
    - _Requirements: 3.5, 3.6, 9.5_

  - [x] 6.3 Add camera and packet manipulation
    - Implement setPlayerRotation to update camera yaw/pitch
    - Implement sendRotationPacket for Silent mode
    - Integrate with Minecraft's player controller
    - _Requirements: 9.1, 9.2_

  - [ ]* 6.4 Write property tests for RotationApplier
    - **Property 21: Regular mode speed scaling**
    - **Property 22: Linear mode constant speed**
    - **Property 23: Instant mode immediate snap**
    - **Property 24: Silent mode packet behavior**
    - **Property 25: Speed multiplier independence**
    - **Property 26: Rotation convergence**
    - **Property 30: Camera rotation update**
    - **Property 31: Smooth interpolation**
    - **Validates: Requirements 3.1-3.6, 9.1, 9.2, 9.5**

- [x] 7. Checkpoint - Ensure calculation and application tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [x] 8. Implement VisualRenderer component
  - [x] 8.1 Create VisualRenderer class with rendering methods
    - Implement renderFOVCircle to draw FOV detection cone
    - Implement renderTargetIndicator to highlight current target
    - Use Minecraft rendering APIs (DrawContext, tessellator)
    - _Requirements: 8.1, 8.2_

  - [ ]* 8.2 Write unit tests for VisualRenderer
    - Test FOV circle rendering with various angles
    - Test target indicator rendering when target exists
    - Test no rendering when module disabled
    - _Requirements: 8.1, 8.2, 8.3_

- [x] 9. Implement CombatAimbotModule main class
  - [x] 9.1 Create CombatAimbotModule extending Module
    - Set up module metadata (name, description, category)
    - Register with ModuleManager
    - Initialize all sub-components (detector, selector, calculator, applier, renderer)
    - _Requirements: 7.1_

  - [x] 9.2 Add all configuration settings
    - Add ModeSetting for: aimMode, targetMode, priorityMode, entityFilter, multipointMode
    - Add NumberSetting for: minRange, maxRange, fovAngle, horizontalSpeed, verticalSpeed
    - Add BooleanSetting for: prediction, smoothness, requireWeapon, requireVisible, ignoreTeammates, visualFeedback
    - Register all settings with Setting_System
    - _Requirements: 7.2, 7.6, 7.7, 7.8_

  - [x] 9.3 Implement module lifecycle methods
    - Implement onEnable to start aiming and clear state
    - Implement onDisable to stop aiming and clear locked target
    - Subscribe to tick events for aim updates
    - Subscribe to render events for visual feedback
    - _Requirements: 7.3, 7.4, 7.5, 8.4_

  - [x] 9.4 Implement aim pipeline coordination
    - Implement updateAim method to orchestrate the pipeline
    - Call TargetDetector to find valid entities
    - Call TargetSelector to choose best target
    - Call AimCalculator to compute target angles
    - Call RotationApplier to apply rotations
    - Handle null targets and skip calculations when no target exists
    - _Requirements: 1.1, 1.2, 10.2_

  - [x] 9.5 Add error handling and validation
    - Wrap target detection in try-catch with error logging
    - Wrap aim calculation in try-catch with error logging
    - Validate configuration values on setting changes
    - Implement performance safeguards (limit entity scan radius)
    - _Requirements: 10.1, 10.3, 10.4, 10.5_

  - [ ]* 9.6 Write unit tests for CombatAimbotModule
    - Test module enable/disable lifecycle
    - Test settings registration and exposure
    - Test aim pipeline coordination with mock components
    - Test error handling and recovery
    - Test configuration validation
    - _Requirements: 7.1-7.8, 10.2-10.5_

- [x] 10. Integration and final testing
  - [x] 10.1 Wire all components together
    - Ensure all components are properly instantiated in module
    - Verify event subscriptions are working
    - Test end-to-end aim flow from detection to rotation
    - _Requirements: All_

  - [x] 10.2 Add performance optimizations
    - Cache frequently accessed values (player position, rotation)
    - Reuse RotationAngles instances to avoid allocations
    - Profile target detection performance (should be <1ms)
    - _Requirements: 10.1_

  - [ ]* 10.3 Write integration tests
    - Test complete aim pipeline with real Minecraft entities
    - Test all aim modes in realistic scenarios
    - Test all priority modes with multiple targets
    - Test visual feedback rendering
    - _Requirements: All_

- [x] 11. Final checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Property tests validate universal correctness across randomized inputs
- Unit tests validate specific examples and edge cases
- Checkpoints ensure incremental validation throughout implementation
- The implementation follows a bottom-up approach: data structures → components → integration
- Error handling is integrated throughout to ensure robustness
- Performance considerations are addressed in the final integration phase
