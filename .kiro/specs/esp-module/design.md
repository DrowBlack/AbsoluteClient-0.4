# Design Document: ESP Module

## Overview

The ESP (Extra Sensory Perception) module is a rendering feature that draws bounding boxes around entities in Minecraft, making them visible through walls. This design replaces the non-functional existing ESP implementation with a robust solution that properly integrates with Fabric's rendering pipeline and provides configurable entity filtering and color customization.

The module extends the existing Module base class and uses the onRender3D callback to draw boxes around entities using the RenderUtil.drawBox method. It categorizes entities into three types (players, hostile mobs, passive mobs) and allows users to toggle each type independently with customizable colors.

## Architecture

### Component Overview

```
ESP Module
├── Entity Detection System
│   ├── Entity Iterator
│   ├── Entity Categorizer
│   └── Entity Filter
├── Rendering System
│   ├── OpenGL State Manager
│   ├── Box Renderer
│   └── Camera Position Calculator
└── Configuration System
    ├── Boolean Settings (entity type toggles)
    └── Color Settings (per-entity-type colors)
```

### Data Flow

1. **Module Enable**: ESP module registers with the module system
2. **Render Tick**: onRender3D is called with MatrixStack
3. **Entity Detection**: Iterate through world entities and categorize
4. **Filtering**: Check settings to determine which entities to render
5. **Rendering**: For each valid entity, disable depth test, draw box, restore state
6. **Cleanup**: Ensure OpenGL state is restored

## Components and Interfaces

### ESP Module Class

```java
public class ESP extends Module {
    // Settings
    private final BooleanSetting showPlayers;
    private final BooleanSetting showHostileMobs;
    private final BooleanSetting showPassiveMobs;
    private final ColorSetting playerColor;
    private final ColorSetting hostileMobColor;
    private final ColorSetting passiveMobColor;
    
    // Constructor
    public ESP();
    
    // Module lifecycle
    @Override
    public void onRender3D(MatrixStack matrices);
    
    // Helper methods
    private void renderEntityBox(MatrixStack matrices, Entity entity, int color);
    private EntityType categorizeEntity(Entity entity);
    private boolean shouldRenderEntity(Entity entity, EntityType type);
    private Vec3d getCameraPosition();
}
```

### Entity Type Enum

```java
public enum EntityType {
    PLAYER,
    HOSTILE_MOB,
    PASSIVE_MOB,
    UNKNOWN
}
```

### Entity Categorization Logic

The module categorizes entities using instanceof checks:
- **PLAYER**: `entity instanceof PlayerEntity`
- **HOSTILE_MOB**: `entity instanceof Monster` (zombies, skeletons, creepers, etc.)
- **PASSIVE_MOB**: `entity instanceof PassiveEntity` (cows, pigs, sheep, chickens, etc.)
- **UNKNOWN**: Any other entity type (ignored)

### Rendering Pipeline Integration

The module uses the existing Module.onRender3D callback which is invoked by ModuleManager through WorldRenderEvents.LAST. This ensures rendering happens after all world geometry is drawn but before HUD elements.

## Data Models

### Settings Data

```java
// Boolean settings for entity type toggles
BooleanSetting showPlayers = new BooleanSetting("Players", true);
BooleanSetting showHostileMobs = new BooleanSetting("Hostile Mobs", true);
BooleanSetting showPassiveMobs = new BooleanSetting("Passive Mobs", true);

// Color settings (ARGB format)
ColorSetting playerColor = new ColorSetting("Player Color", 0xFFFF0000);      // Red
ColorSetting hostileMobColor = new ColorSetting("Hostile Color", 0xFFFF8800); // Orange
ColorSetting passiveMobColor = new ColorSetting("Passive Color", 0xFF00FF00); // Green
```

### Entity Rendering Data

For each entity to be rendered, we need:
- Entity's bounding box (Box)
- Entity's world position (Vec3d)
- Camera position for offset calculation (Vec3d)
- Color to render (int ARGB)


## Correctness Properties

A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.

### Property 1: Entity Detection Completeness
*For any* world state containing entities of types Player, Hostile Mob, or Passive Mob, the ESP module should detect all entities of the enabled types within render distance.
**Validates: Requirements 1.1, 1.2, 1.3**

### Property 2: Entity Categorization Correctness
*For any* detected entity, the categorization function should return PLAYER for PlayerEntity instances, HOSTILE_MOB for Monster instances, PASSIVE_MOB for PassiveEntity instances, and UNKNOWN for all other types.
**Validates: Requirements 1.4**

### Property 3: Local Player Exclusion
*For any* render frame, the local player entity should never appear in the list of entities to be rendered.
**Validates: Requirements 1.5**

### Property 4: Bounding Box Dimension Accuracy
*For any* entity being rendered, the bounding box coordinates passed to the render function should exactly match the entity's hitbox dimensions.
**Validates: Requirements 2.2**

### Property 5: Depth Testing Round Trip
*For any* render operation, if depth testing is disabled before rendering, it should be re-enabled after rendering completes, restoring the original OpenGL state.
**Validates: Requirements 2.3, 2.4**

### Property 6: Entity Type Color Mapping
*For any* entity being rendered, the color used should match the color setting for that entity's type (player color for players, hostile color for hostile mobs, passive color for passive mobs).
**Validates: Requirements 3.1, 3.2, 3.3**

### Property 7: Color Setting Reactivity
*For any* color setting change, the next render frame should use the updated color value for entities of that type.
**Validates: Requirements 3.4**

### Property 8: Alpha Channel Preservation
*For any* color value with an alpha component, the alpha value should be preserved and passed correctly to the rendering function.
**Validates: Requirements 3.5**

### Property 9: Toggle Filtering Behavior
*For any* entity type toggle setting, entities of that type should be rendered if and only if the corresponding toggle is enabled.
**Validates: Requirements 4.1, 4.2, 4.3, 4.4, 4.5, 4.6**

### Property 10: Module Disabled State
*For any* render frame when the module is disabled, no entity bounding boxes should be rendered.
**Validates: Requirements 5.4**

### Property 11: Single Entity Iteration Per Frame
*For any* render frame, the entity collection should be iterated exactly once, not multiple times.
**Validates: Requirements 6.3**

### Property 12: Render Distance Filtering
*For any* entity beyond the client's render distance, that entity should not be included in the rendering list.
**Validates: Requirements 7.1**

### Property 13: Early Exit Optimization
*For any* render frame where all entity type toggles are disabled, the entity iteration and rendering logic should be skipped entirely.
**Validates: Requirements 7.3**

### Property 14: Exception Resilience
*For any* exception that occurs during the rendering of a single entity, the exception should be caught and logged, and rendering should continue for remaining entities.
**Validates: Requirements 8.4**

### Property 15: Color Value Validation
*For any* color value set through the color settings, the value should be validated to ensure it's a valid 32-bit ARGB integer.
**Validates: Requirements 8.5**

## Error Handling

### Null Safety

The module implements defensive null checks at critical points:

1. **MatrixStack Validation**: Check if matrices parameter is null before any rendering
2. **Entity Validation**: Check if entity is null or invalid before processing
3. **Bounding Box Validation**: Check if entity.getBoundingBox() returns null
4. **World Validation**: Check if mc.world is null before iterating entities

### Exception Handling Strategy

```java
@Override
public void onRender3D(MatrixStack matrices) {
    try {
        // Main rendering logic
    } catch (Exception e) {
        // Log error and continue
        System.err.println("ESP rendering error: " + e.getMessage());
        e.printStackTrace();
    }
}
```

### OpenGL State Management

The module ensures OpenGL state is properly restored even if errors occur:

```java
try {
    GL11.glDisable(GL11.GL_DEPTH_TEST);
    // Rendering operations
} finally {
    GL11.glEnable(GL11.GL_DEPTH_TEST);
}
```

### Invalid Entity Handling

When an entity has invalid data:
1. Skip the entity and log a warning
2. Continue processing remaining entities
3. Do not crash or throw exceptions

## Testing Strategy

### Dual Testing Approach

The ESP module requires both unit tests and property-based tests for comprehensive coverage:

- **Unit tests**: Verify specific examples, edge cases, and error conditions
- **Property tests**: Verify universal properties across all inputs

### Unit Testing Focus

Unit tests should cover:
- Specific entity categorization examples (zombie → HOSTILE_MOB, cow → PASSIVE_MOB)
- Edge cases: null entities, entities with invalid bounding boxes, null MatrixStack
- Integration: Module enable/disable lifecycle
- Settings: Color changes, toggle changes
- Error conditions: Exception handling, OpenGL state restoration failures

### Property-Based Testing Configuration

- **Library**: Use fast-check for JavaScript/TypeScript or QuickCheck-style library for Java
- **Iterations**: Minimum 100 iterations per property test
- **Tag format**: `// Feature: esp-module, Property {number}: {property_text}`

### Property Test Examples

Each correctness property should be implemented as a property-based test:

```java
// Feature: esp-module, Property 2: Entity Categorization Correctness
@Property
void testEntityCategorizationCorrectness(@ForAll Entity entity) {
    EntityType type = esp.categorizeEntity(entity);
    
    if (entity instanceof PlayerEntity) {
        assertEquals(EntityType.PLAYER, type);
    } else if (entity instanceof Monster) {
        assertEquals(EntityType.HOSTILE_MOB, type);
    } else if (entity instanceof PassiveEntity) {
        assertEquals(EntityType.PASSIVE_MOB, type);
    } else {
        assertEquals(EntityType.UNKNOWN, type);
    }
}
```

### Test Coverage Goals

- Entity detection: 100% coverage of entity types
- Categorization: All Minecraft entity classes
- Rendering: All code paths including error handling
- Settings: All combinations of toggle states
- Performance: Verify single iteration per frame
- Error handling: All exception paths

### Integration Testing

Integration tests should verify:
1. Module registration with ModuleManager
2. Rendering callback invocation
3. Settings UI integration
4. Interaction with other render modules
5. Performance under high entity counts (100+ entities)

### Manual Testing Checklist

Due to the visual nature of ESP, manual testing is required for:
- Visual appearance of bounding boxes
- Color accuracy and alpha blending
- Visibility through walls (depth testing disabled)
- Performance with many entities
- No visual artifacts (z-fighting, jittering)
- Smooth entity tracking during movement
