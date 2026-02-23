# Design Document: Combat Aimbot Module

## Overview

The Combat Aimbot module is a sophisticated PvP assistance system that automatically adjusts player camera rotation toward nearby entities. The design follows a modular architecture with clear separation between target detection, aim calculation, and rotation application. The system operates on a tick-based update cycle, integrating seamlessly with Minecraft's existing module framework.

The core design philosophy emphasizes configurability and natural-looking behavior. Rather than creating a rigid, robotic aiming system, the design incorporates smoothness, randomization, and multiple aim modes to provide flexible assistance that can be tuned to individual preferences.

## Architecture

The Combat Aimbot follows a pipeline architecture with four main stages:

```
[Target Detection] → [Target Selection] → [Aim Calculation] → [Rotation Application]
```

### Component Diagram

```mermaid
graph TD
    A[CombatAimbotModule] --> B[TargetDetector]
    A --> C[AimCalculator]
    A --> D[RotationApplier]
    A --> E[VisualRenderer]
    
    B --> F[EntityFilter]
    B --> G[TargetSelector]
    
    C --> H[HitboxCalculator]
    C --> I[PredictionEngine]
    C --> J[SmoothnessProcessor]
    
    D --> K[CameraRotation]
    D --> L[SilentRotation]
    
    A --> M[Settings]
    M --> N[AimMode]
    M --> O[TargetMode]
    M --> P[PriorityMode]
```

### Data Flow

1. **Input Phase**: Module receives tick event from Event_System
2. **Detection Phase**: TargetDetector scans nearby entities and applies filters
3. **Selection Phase**: TargetSelector chooses best target based on priority mode
4. **Calculation Phase**: AimCalculator computes target angles with prediction and smoothness
5. **Application Phase**: RotationApplier updates camera or sends packets based on aim mode
6. **Render Phase**: VisualRenderer draws FOV circle and target indicators (if enabled)

## Components and Interfaces

### 1. CombatAimbotModule

The main module class that orchestrates all aimbot functionality.

**Responsibilities:**
- Extend Module base class and register with ModuleManager
- Initialize all sub-components
- Handle module enable/disable lifecycle
- Subscribe to tick and render events
- Manage settings and configuration
- Coordinate the aim pipeline

**Key Methods:**
```java
class CombatAimbotModule extends Module {
    // Lifecycle
    void onEnable()
    void onDisable()
    
    // Event handlers
    void onTick(TickEvent event)
    void onRender(RenderEvent event)
    
    // Pipeline coordination
    void updateAim()
    
    // State management
    Entity getCurrentTarget()
    void setCurrentTarget(Entity target)
    void clearTarget()
}
```

**Settings:**
- `aimMode`: ModeSetting ("Regular", "Linear", "Instant", "Silent")
- `targetMode`: ModeSetting ("Single Target", "Switch Target")
- `priorityMode`: ModeSetting ("Distance", "Health", "FOV", "Last Damaged")
- `entityFilter`: ModeSetting ("Players Only", "Mobs Only", "Both")
- `multipointMode`: ModeSetting ("Center", "Closest", "Mixed")
- `minRange`: NumberSetting (0.0 to 10.0, default 0.0)
- `maxRange`: NumberSetting (1.0 to 100.0, default 6.0)
- `fovAngle`: NumberSetting (1.0 to 180.0, default 90.0)
- `horizontalSpeed`: NumberSetting (0.1 to 50.0, default 10.0)
- `verticalSpeed`: NumberSetting (0.1 to 50.0, default 10.0)
- `prediction`: BooleanSetting (default false)
- `smoothness`: BooleanSetting (default true)
- `requireWeapon`: BooleanSetting (default false)
- `requireVisible`: BooleanSetting (default false)
- `ignoreTeammates`: BooleanSetting (default true)
- `visualFeedback`: BooleanSetting (default false)

### 2. TargetDetector

Scans the game world for valid entities within range and FOV.

**Responsibilities:**
- Query Minecraft world for nearby entities
- Apply range filtering (min/max distance)
- Apply FOV filtering
- Apply entity type filtering
- Apply visibility checks (raycasting)
- Apply weapon requirement checks
- Apply teammate filtering

**Key Methods:**
```java
class TargetDetector {
    List<Entity> detectTargets(
        double minRange,
        double maxRange,
        double fovAngle,
        EntityFilter filter,
        boolean requireVisible,
        boolean requireWeapon,
        boolean ignoreTeammates
    )
    
    boolean isInFOV(Entity entity, double fovAngle)
    boolean isVisible(Entity entity)
    boolean isHoldingWeapon()
    boolean isTeammate(Entity entity)
    double getDistanceToEntity(Entity entity)
}
```

### 3. TargetSelector

Selects the best target from a list of valid candidates based on priority mode.

**Responsibilities:**
- Implement distance-based priority
- Implement health-based priority
- Implement FOV-based priority
- Implement last-damaged priority
- Handle target locking logic
- Validate locked targets

**Key Methods:**
```java
class TargetSelector {
    Entity selectTarget(
        List<Entity> candidates,
        PriorityMode priority,
        TargetMode mode,
        Entity currentTarget
    )
    
    Entity selectByDistance(List<Entity> candidates)
    Entity selectByHealth(List<Entity> candidates)
    Entity selectByFOV(List<Entity> candidates)
    Entity selectByLastDamaged(List<Entity> candidates)
    
    boolean isTargetValid(Entity target, double maxRange, double fovAngle)
}
```

### 4. AimCalculator

Computes the target yaw and pitch angles needed to aim at the selected target.

**Responsibilities:**
- Calculate aim point on target hitbox (multipoint)
- Apply velocity prediction
- Convert 3D position to rotation angles
- Apply smoothness and randomization
- Clamp angles to valid ranges

**Key Methods:**
```java
class AimCalculator {
    RotationAngles calculateAim(
        Entity target,
        MultipointMode multipoint,
        boolean prediction,
        boolean smoothness,
        RotationAngles currentRotation
    )
    
    Vec3d getAimPoint(Entity target, MultipointMode mode)
    Vec3d predictPosition(Entity target)
    RotationAngles positionToAngles(Vec3d position)
    RotationAngles applySmoothness(RotationAngles target, RotationAngles current)
    RotationAngles clampAngles(RotationAngles angles)
}
```

**Helper Class:**
```java
class RotationAngles {
    float yaw
    float pitch
    
    RotationAngles(float yaw, float pitch)
    RotationAngles interpolate(RotationAngles target, float speed)
    float angleDifference(float angle1, float angle2)
}
```

### 5. RotationApplier

Applies calculated rotations to the player camera or network packets.

**Responsibilities:**
- Apply rotations based on aim mode
- Handle Regular mode (distance-based speed)
- Handle Linear mode (constant speed)
- Handle Instant mode (immediate snap)
- Handle Silent mode (server-side only)
- Apply speed multipliers

**Key Methods:**
```java
class RotationApplier {
    void applyRotation(
        RotationAngles targetAngles,
        AimMode mode,
        float horizontalSpeed,
        float verticalSpeed
    )
    
    void applyRegularMode(RotationAngles target, float hSpeed, float vSpeed)
    void applyLinearMode(RotationAngles target, float hSpeed, float vSpeed)
    void applyInstantMode(RotationAngles target)
    void applySilentMode(RotationAngles target)
    
    RotationAngles getCurrentRotation()
    void setPlayerRotation(float yaw, float pitch)
    void sendRotationPacket(float yaw, float pitch)
}
```

### 6. VisualRenderer

Renders visual feedback for the aimbot (FOV circle and target indicators).

**Responsibilities:**
- Render FOV detection cone as a circle
- Render target highlight/marker
- Handle rendering only when enabled
- Use Minecraft rendering APIs

**Key Methods:**
```java
class VisualRenderer {
    void renderFOVCircle(double fovAngle)
    void renderTargetIndicator(Entity target)
    void drawCircle(Vec3d center, double radius, int color)
    void drawBox(Entity entity, int color)
}
```

### 7. EntityFilter

Encapsulates entity filtering logic.

**Responsibilities:**
- Filter by entity type (players, mobs, both)
- Provide clean interface for filter checks

**Implementation:**
```java
enum EntityFilter {
    PLAYERS_ONLY,
    MOBS_ONLY,
    BOTH;
    
    boolean matches(Entity entity)
}
```

## Data Models

### RotationAngles

Represents a camera rotation with yaw and pitch components.

```java
class RotationAngles {
    float yaw;    // Horizontal rotation (-180 to 180)
    float pitch;  // Vertical rotation (-90 to 90)
    
    // Interpolate toward target at given speed
    RotationAngles interpolate(RotationAngles target, float speed) {
        float yawDiff = angleDifference(this.yaw, target.yaw);
        float pitchDiff = angleDifference(this.pitch, target.pitch);
        
        float newYaw = this.yaw + clamp(yawDiff, -speed, speed);
        float newPitch = this.pitch + clamp(pitchDiff, -speed, speed);
        
        return new RotationAngles(newYaw, newPitch);
    }
    
    // Calculate shortest angular difference
    float angleDifference(float current, float target) {
        float diff = target - current;
        while (diff > 180) diff -= 360;
        while (diff < -180) diff += 360;
        return diff;
    }
}
```

### AimMode Enum

```java
enum AimMode {
    REGULAR,   // Speed inversely proportional to distance
    LINEAR,    // Constant speed
    INSTANT,   // Immediate snap
    SILENT     // Server-side only
}
```

### TargetMode Enum

```java
enum TargetMode {
    SINGLE_TARGET,  // Lock onto one target
    SWITCH_TARGET   // Always select nearest/best
}
```

### PriorityMode Enum

```java
enum PriorityMode {
    DISTANCE,      // Closest entity
    HEALTH,        // Lowest health
    FOV,           // Closest to crosshair
    LAST_DAMAGED   // Most recently damaged
}
```

### MultipointMode Enum

```java
enum MultipointMode {
    CENTER,   // Aim at hitbox center
    CLOSEST,  // Aim at closest hitbox point
    MIXED     // Aim between center and closest
}
```

## Correctness Properties


A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.

### Target Detection Properties

Property 1: Entity range detection completeness
*For any* set of entities in the game world, when the aimbot scans for targets with a given max range, all entities within that range should be included in the detection results and all entities outside that range should be excluded.
**Validates: Requirements 1.1, 1.9**

Property 2: FOV filtering correctness
*For any* entity position and player rotation, when the entity's angular offset from the player's look direction exceeds the configured FOV angle, that entity should be excluded from target selection.
**Validates: Requirements 1.7**

Property 3: Minimum range exclusion
*For any* entity closer than the configured minimum range, that entity should be excluded from target selection.
**Validates: Requirements 1.8**

Property 4: Entity type filtering
*For any* entity filter mode (Players Only, Mobs Only, Both) and any set of mixed entities, the detection results should contain only entities matching the filter criteria.
**Validates: Requirements 2.1, 2.2, 2.3**

Property 5: Weapon requirement enforcement
*For any* held item, when "Require Weapon" is enabled and the player is not holding a weapon item, no aiming should occur.
**Validates: Requirements 2.4**

Property 6: Visibility filtering
*For any* entity with an obstructed line of sight, when "Require Visible" is enabled, that entity should be excluded from target selection.
**Validates: Requirements 2.5**

Property 7: Teammate exclusion
*For any* entity marked as a teammate, when "Ignore Teammates" is enabled, that entity should be excluded from target selection.
**Validates: Requirements 2.6**

### Target Selection Properties

Property 8: Distance priority correctness
*For any* set of valid target candidates, when priority mode is "Distance", the selected target should be the entity with the minimum distance to the player.
**Validates: Requirements 1.3**

Property 9: Health priority correctness
*For any* set of valid target candidates with varying health values, when priority mode is "Health", the selected target should be the entity with the lowest health value.
**Validates: Requirements 1.4**

Property 10: FOV priority correctness
*For any* set of valid target candidates at different angular positions, when priority mode is "FOV", the selected target should be the entity with the smallest angular offset from the player's current look direction.
**Validates: Requirements 1.5**

Property 11: Last damaged priority correctness
*For any* set of valid target candidates and a damage event history, when priority mode is "Last Damaged", the selected target should be the entity most recently damaged by the player.
**Validates: Requirements 1.6**

Property 12: Target selection determinism
*For any* set of valid target candidates and priority mode, the target selection algorithm should always return the same target when called multiple times with the same inputs.
**Validates: Requirements 1.2**

### Target Locking Properties

Property 13: Single target lock persistence
*For any* valid target, when target mode is "Single Target" and the target remains valid (alive, in range, in FOV), the same target should be maintained across multiple ticks.
**Validates: Requirements 4.1**

Property 14: Switch target re-evaluation
*For any* target configuration, when target mode is "Switch Target", the target selection should be re-evaluated every tick and may change if a better target becomes available.
**Validates: Requirements 4.2**

Property 15: Target lock invalidation
*For any* locked target, when that target becomes invalid (dies, moves out of range, or moves out of FOV), the target lock should be cleared and a new target should be selected if available.
**Validates: Requirements 4.3, 4.4, 4.5**

### Aim Calculation Properties

Property 16: Multipoint aim calculation
*For any* target entity and multipoint mode (Center, Closest, Mixed), the calculated aim point should correspond to the correct location on the target's hitbox according to the mode.
**Validates: Requirements 5.1, 5.2, 5.3**

Property 17: Velocity prediction accuracy
*For any* moving target with non-zero velocity, when prediction is enabled, the calculated aim point should be ahead of the target's current position in the direction of movement.
**Validates: Requirements 5.4**

Property 18: Position to angle conversion correctness
*For any* 3D target position, the calculated yaw and pitch angles should geometrically point from the player's eye position toward the target position.
**Validates: Requirements 5.6**

Property 19: Pitch clamping
*For any* calculated pitch angle, the final pitch value should be clamped to the valid Minecraft range of -90 to 90 degrees.
**Validates: Requirements 9.3**

Property 20: Yaw normalization
*For any* calculated yaw angle, the final yaw value should be normalized to the range of -180 to 180 degrees.
**Validates: Requirements 9.4**

### Aim Mode Properties

Property 21: Regular mode speed scaling
*For any* target angle and current rotation, when aim mode is "Regular", the rotation speed should be inversely proportional to the angular distance to the target (larger distance = faster rotation).
**Validates: Requirements 3.1**

Property 22: Linear mode constant speed
*For any* target angle and current rotation, when aim mode is "Linear", the rotation speed should remain constant at the configured speed value regardless of angular distance.
**Validates: Requirements 3.2**

Property 23: Instant mode immediate snap
*For any* target angle, when aim mode is "Instant", the camera rotation should equal the target rotation after one tick.
**Validates: Requirements 3.3**

Property 24: Silent mode packet behavior
*For any* target angle, when aim mode is "Silent", rotation packets should be sent to the server but the client camera rotation should remain unchanged.
**Validates: Requirements 3.4, 9.2**

Property 25: Speed multiplier independence
*For any* target rotation, when using Regular or Linear modes, the horizontal and vertical rotation speeds should be scaled independently by their respective speed multipliers.
**Validates: Requirements 3.5**

Property 26: Rotation convergence
*For any* target angle, when the current rotation reaches the target angle (within a small epsilon), rotation in that direction should stop.
**Validates: Requirements 3.6**

### Smoothness Properties

Property 27: Speed randomization bounds
*For any* tick with smoothness enabled, the random variation added to aim speed should keep the total rotation change within the configured speed limits.
**Validates: Requirements 6.1, 6.3**

Property 28: Aim point randomization bounds
*For any* tick with smoothness enabled, the random offset added to the target aim point should be small enough to maintain reasonable aiming accuracy.
**Validates: Requirements 6.2**

Property 29: Independent axis randomization
*For any* tick with smoothness enabled, the random variations applied to yaw and pitch should be calculated independently.
**Validates: Requirements 6.4**

### Rotation Application Properties

Property 30: Camera rotation update
*For any* calculated rotation in Regular, Linear, or Instant modes, the player's camera yaw and pitch values should be updated to reflect the new rotation.
**Validates: Requirements 9.1**

Property 31: Smooth interpolation
*For any* current rotation and target rotation, when applying rotations over multiple ticks, the rotation should change gradually rather than jumping discontinuously.
**Validates: Requirements 9.5**

### Performance and Safety Properties

Property 32: Entity iteration bounds
*For any* target detection scan, only entities that are loaded and within render distance should be iterated over.
**Validates: Requirements 10.1**

Property 33: Configuration validation
*For any* configuration value (range, FOV, speed), the value should be validated and clamped to acceptable ranges before use.
**Validates: Requirements 10.5**

## Error Handling

The Combat Aimbot must handle various error conditions gracefully to prevent crashes and maintain stability:

### Null Target Handling
- Before any aim calculation or rotation application, verify the target entity is not null
- If target becomes null mid-calculation, abort the aim update for that tick
- Clear target lock when target entity is null

### Invalid Entity State
- Check if target entity is alive before aiming
- Verify target entity is still loaded in the world
- Handle cases where entity hitbox data is unavailable

### Mathematical Edge Cases
- Handle division by zero in distance calculations (use epsilon comparisons)
- Handle zero-length vectors in angle calculations
- Clamp all angle calculations to prevent NaN or infinite values
- Handle cases where player and target occupy the same position

### Configuration Validation
- Validate min range < max range, swap if necessary
- Clamp FOV angle to 1-180 degrees
- Clamp speed values to positive numbers
- Provide sensible defaults for all settings

### Exception Handling
- Wrap target detection in try-catch to prevent crashes from world query errors
- Wrap aim calculation in try-catch to prevent crashes from math errors
- Log all exceptions with context (current target, settings, player state)
- Continue operation after exceptions (skip that tick's update)

### Performance Safeguards
- Limit entity scan to reasonable radius (don't scan entire world)
- Cache frequently accessed values (player position, rotation)
- Skip expensive calculations when module is disabled
- Avoid allocating objects in hot paths (reuse RotationAngles instances)

## Testing Strategy

The Combat Aimbot will be tested using a dual approach combining unit tests and property-based tests to ensure comprehensive coverage.

### Unit Testing Approach

Unit tests will focus on specific examples, edge cases, and integration points:

**Target Detection Tests:**
- Test entity detection with known entity positions
- Test FOV filtering with entities at specific angles
- Test range filtering with entities at boundary distances
- Test visibility raycasting with known block configurations
- Test weapon requirement with specific item types

**Target Selection Tests:**
- Test each priority mode with hand-crafted entity sets
- Test target locking with simulated entity movement
- Test target invalidation scenarios (death, out of range, out of FOV)

**Aim Calculation Tests:**
- Test multipoint calculation with known hitbox dimensions
- Test prediction with entities moving at known velocities
- Test angle conversion with known 3D positions
- Test angle clamping and normalization with boundary values

**Rotation Application Tests:**
- Test each aim mode with specific rotation scenarios
- Test speed multiplier application
- Test rotation convergence

**Error Handling Tests:**
- Test null target handling
- Test invalid entity states
- Test mathematical edge cases (zero distance, same position)
- Test exception recovery

### Property-Based Testing Approach

Property-based tests will verify universal properties across randomized inputs using a Java property testing library (e.g., jqwik or QuickTheories):

**Configuration:**
- Minimum 100 iterations per property test
- Each test tagged with: `@Tag("Feature: combat-aimbot, Property N: [property text]")`
- Use custom generators for entities, positions, rotations, and configurations

**Test Generators:**
- Random entity positions within world bounds
- Random entity health values (0-20)
- Random player rotations (yaw: -180 to 180, pitch: -90 to 90)
- Random configuration values within valid ranges
- Random entity types (players, mobs)
- Random velocity vectors

**Property Test Coverage:**
- All 33 correctness properties will be implemented as property-based tests
- Each property test will generate diverse inputs to verify the property holds universally
- Properties will be tested in isolation and in combination

**Example Property Test Structure:**
```java
@Property
@Tag("Feature: combat-aimbot, Property 8: Distance priority correctness")
void distancePrioritySelectsClosestEntity(
    @ForAll List<@From("entityGenerator") Entity> entities,
    @ForAll @From("positionGenerator") Vec3d playerPos
) {
    // Setup: Configure aimbot with Distance priority
    // Execute: Select target from entities
    // Verify: Selected entity is the closest to playerPos
}
```

### Integration Testing

Integration tests will verify the aimbot works correctly with the existing module system:

- Test module enable/disable lifecycle
- Test settings registration and updates
- Test event subscription (tick, render)
- Test interaction with Minecraft's camera system
- Test packet sending for Silent mode

### Test Coverage Goals

- 100% coverage of all correctness properties
- 90%+ code coverage of core logic (detection, selection, calculation, application)
- All error handling paths tested
- All configuration combinations tested
- All aim modes tested
- All priority modes tested
- All filter modes tested

### Testing Tools

- **JUnit 5**: Unit test framework
- **jqwik or QuickTheories**: Property-based testing library
- **Mockito**: Mocking framework for Minecraft APIs
- **AssertJ**: Fluent assertions for readable tests

### Continuous Validation

- Run all tests on every code change
- Property tests run with 100 iterations in CI
- Performance benchmarks for target detection (should complete in <1ms)
- Memory profiling to ensure no leaks from entity references
