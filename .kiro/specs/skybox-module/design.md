# Design Document: SkyBox Module

## Overview

The SkyBox module is a render modification feature that allows users to customize Minecraft's sky appearance by overriding default sky and fog colors with custom RGB values and controlling celestial body visibility. The implementation uses Fabric's mixin system to intercept and modify Minecraft's rendering pipeline at strategic points.

The module follows the existing client architecture by extending the base Module class and integrating with the ModuleManager. It provides two user-configurable settings: a ColorSetting for custom sky colors and a BooleanSetting to toggle sun/moon visibility.

## Architecture

### Component Overview

The SkyBox module consists of three main components:

1. **SkyBoxModule** - The main module class that manages settings and module lifecycle
2. **WorldRendererMixin** - A mixin that intercepts sky color rendering
3. **CelestialRenderMixin** - A mixin that controls sun and moon rendering

### Integration Points

- **Module System**: Extends `com.absolute.client.module.Module` base class
- **Settings System**: Uses existing `ColorSetting` and `BooleanSetting` classes
- **Module Registry**: Registered in `ModuleManager.init()` under Category.RENDER
- **Rendering Pipeline**: Injects into `WorldRenderer` methods via Fabric mixins

### Data Flow

```
User enables module → SkyBoxModule.onEnable() called
                   ↓
User configures settings → ColorSetting/BooleanSetting updated
                   ↓
Game renders frame → WorldRenderer.renderSky() called
                   ↓
WorldRendererMixin intercepts → Checks if SkyBoxModule.isEnabled()
                   ↓
If enabled → Returns custom sky color from ColorSetting
           → Cancels celestial rendering if Hide Sun/Moon is true
                   ↓
If disabled → Allows original rendering to proceed
```

## Components and Interfaces

### 1. SkyBoxModule Class

**Location**: `src/client/java/com/absolute/client/module/impl/SkyBoxModule.java`

**Responsibilities**:
- Extend Module base class with name "SkyBox", description, and Category.RENDER
- Initialize and manage ColorSetting for sky color (default: RGB(135, 206, 235) - light blue)
- Initialize and manage BooleanSetting for sun/moon visibility (default: false)
- Provide static accessor methods for mixins to check module state
- Handle module enable/disable lifecycle

**Interface**:
```java
public class SkyBoxModule extends Module {
    private static SkyBoxModule instance;
    private ColorSetting skyColorSetting;
    private BooleanSetting hideCelestialsSetting;
    
    public SkyBoxModule();
    public static SkyBoxModule getInstance();
    public static boolean isEnabled();
    public static int getSkyColor();
    public static boolean shouldHideCelestials();
}
```

**Key Methods**:
- `getInstance()`: Returns singleton instance for mixin access
- `isEnabled()`: Static method to check if module is active
- `getSkyColor()`: Returns the configured RGB color as packed integer
- `shouldHideCelestials()`: Returns whether sun/moon should be hidden

### 2. WorldRendererMixin

**Location**: `src/client/java/com/absolute/client/mixin/WorldRendererMixin.java`

**Target**: `net.minecraft.client.render.WorldRenderer`

**Injection Points**:
- Method: `renderSky` or dimension-specific sky color methods
- Timing: `@At("HEAD")` with `cancellable = true` for full override

**Responsibilities**:
- Intercept sky color calculation during rendering
- Check if SkyBoxModule is enabled
- If enabled, override sky color with custom value
- If disabled, allow original rendering

**Mixin Structure**:
```java
@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void onRenderSky(MatrixStack matrices, Matrix4f projectionMatrix, 
                            float tickDelta, Camera camera, boolean thickFog, 
                            Runnable fogCallback, CallbackInfo ci) {
        if (SkyBoxModule.isEnabled()) {
            // Custom sky rendering logic
            // Set sky color from module settings
            // Cancel original rendering
            ci.cancel();
        }
    }
}
```

### 3. CelestialRenderMixin

**Location**: `src/client/java/com/absolute/client/mixin/CelestialRenderMixin.java`

**Target**: `net.minecraft.client.render.WorldRenderer`

**Injection Points**:
- Method: `renderSky` (same method, different injection point)
- Timing: Before celestial body rendering code
- Alternative: Separate injections for sun/moon if needed

**Responsibilities**:
- Intercept sun and moon rendering
- Check if SkyBoxModule is enabled AND hideCelestials setting is true
- If both conditions met, skip celestial rendering
- If not, allow normal sun/moon rendering

**Mixin Structure**:
```java
@Mixin(WorldRenderer.class)
public class CelestialRenderMixin {
    @Inject(method = "renderSky", at = @At(value = "INVOKE", 
            target = "Lnet/minecraft/client/render/BufferBuilder;begin(...)V"),
            cancellable = true)
    private void onRenderCelestials(CallbackInfo ci) {
        if (SkyBoxModule.isEnabled() && SkyBoxModule.shouldHideCelestials()) {
            // Skip celestial rendering
            ci.cancel();
        }
    }
}
```

## Data Models

### ColorSetting Configuration

The ColorSetting stores RGB values as three separate integer components (0-255 range):

```java
ColorSetting skyColorSetting = new ColorSetting(
    "Sky Color",           // Setting name
    135, 206, 235,        // Default RGB (light blue)
    255                   // Alpha (if supported)
);
```

**Color Conversion**:
- Storage: Individual R, G, B integer values
- Usage: Packed integer format for OpenGL (0xRRGGBB)
- Conversion: `(r << 16) | (g << 8) | b`

### BooleanSetting Configuration

```java
BooleanSetting hideCelestialsSetting = new BooleanSetting(
    "Hide Sun/Moon",      // Setting name
    false                 // Default value
);
```

### Module State

The module maintains the following state:
- `enabled`: Boolean flag from base Module class
- `skyColorSetting`: Current RGB color configuration
- `hideCelestialsSetting`: Current celestial visibility toggle
- `instance`: Static singleton reference for mixin access

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Module Enable/Disable State Consistency

*For any* sequence of enable/disable operations, the module's enabled state should always match the last operation performed, and the mixin should respect this state.

**Validates: Requirements 1.5, 2.3**

### Property 2: Sky Color Override Consistency

*For any* valid RGB color value (0-255 per channel), when the module is enabled, the rendered sky color should match the configured color setting.

**Validates: Requirements 2.2, 2.4**

### Property 3: Celestial Visibility Toggle Consistency

*For any* state of the Hide Sun/Moon setting, when the module is enabled, celestial bodies should be visible if and only if the setting is false.

**Validates: Requirements 3.2, 3.3, 3.4**

### Property 4: Setting Persistence

*For any* configuration changes to sky color or celestial visibility, the settings should persist across module enable/disable cycles without reverting to defaults.

**Validates: Requirements 2.5, 3.5**

### Property 5: Original Rendering Restoration

*For any* game state, when the module is disabled, the sky rendering should be identical to vanilla Minecraft behavior.

**Validates: Requirements 2.3, 4.4**

### Property 6: Color Value Clamping

*For any* integer input to the color setting, values outside the valid RGB range (0-255) should be clamped to the nearest valid value.

**Validates: Requirements 8.2**

### Property 7: Null Safety

*For any* rendering frame, if the player or world is null, the mixin should safely return without throwing exceptions.

**Validates: Requirements 8.4**

### Property 8: Real-time Setting Updates

*For any* setting modification while the module is enabled, the visual changes should apply immediately on the next frame without requiring module restart.

**Validates: Requirements 3.5, 6.4**

## Error Handling

### Mixin Injection Failures

**Scenario**: Mixin fails to apply due to mapping changes or conflicts

**Handling**:
- Fabric's mixin system will log errors during mod initialization
- Module should check for null instance before accessing mixin-injected code
- Graceful degradation: Module can be enabled but won't affect rendering
- Log clear error message indicating mixin failure

### Invalid Color Values

**Scenario**: User provides RGB values outside 0-255 range

**Handling**:
- ColorSetting should validate and clamp values automatically
- If ColorSetting doesn't provide validation, add clamping in getSkyColor():
  ```java
  public static int getSkyColor() {
      int r = Math.max(0, Math.min(255, skyColorSetting.getRed()));
      int g = Math.max(0, Math.min(255, skyColorSetting.getGreen()));
      int b = Math.max(0, Math.min(255, skyColorSetting.getBlue()));
      return (r << 16) | (g << 8) | b;
  }
  ```

### Null Player/World

**Scenario**: Rendering occurs before player/world is initialized

**Handling**:
- Add null checks at the start of mixin methods:
  ```java
  if (MinecraftClient.getInstance().player == null || 
      MinecraftClient.getInstance().world == null) {
      return; // Allow original rendering
  }
  ```

### Rapid Toggle

**Scenario**: User rapidly enables/disables module

**Handling**:
- Base Module class handles state synchronization
- Mixin checks current state each frame (no caching)
- No additional synchronization needed due to single-threaded rendering

### Dimension Changes

**Scenario**: Player changes dimensions (Overworld ↔ Nether ↔ End)

**Handling**:
- Module remains enabled across dimension changes
- Mixin applies to all dimensions uniformly
- No special handling required (design decision: consistent sky across all dimensions)

## Testing Strategy

The SkyBox module will be tested using a dual approach combining unit tests for specific scenarios and property-based tests for comprehensive coverage.

### Unit Testing

Unit tests will focus on:
- Module initialization and registration
- Setting default values
- Enable/disable lifecycle
- Color conversion and packing
- Null safety checks
- Edge cases (min/max RGB values, rapid toggling)

**Test Framework**: JUnit 5

**Example Unit Tests**:
- `testModuleInitialization()`: Verify module is created with correct name, category, and settings
- `testColorPacking()`: Verify RGB values are correctly packed into integer format
- `testNullSafety()`: Verify mixin handles null player/world gracefully
- `testEnableDisable()`: Verify module state changes correctly

### Property-Based Testing

Property tests will verify universal correctness properties across randomized inputs.

**Test Framework**: jqwik (Java property-based testing library)

**Configuration**: Minimum 100 iterations per property test

**Property Test Examples**:

Each property test will be tagged with a comment referencing the design property:
```java
// Feature: skybox-module, Property 2: Sky Color Override Consistency
@Property
void skyColorMatchesConfiguration(@ForAll @IntRange(min = 0, max = 255) int r,
                                  @ForAll @IntRange(min = 0, max = 255) int g,
                                  @ForAll @IntRange(min = 0, max = 255) int b) {
    // Test implementation
}
```

**Property Tests to Implement**:
1. Module state consistency (Property 1)
2. Sky color override consistency (Property 2)
3. Celestial visibility toggle consistency (Property 3)
4. Setting persistence (Property 4)
5. Original rendering restoration (Property 5)
6. Color value clamping (Property 6)
7. Null safety (Property 7)
8. Real-time setting updates (Property 8)

### Integration Testing

Integration tests will verify:
- Module registration in ModuleManager
- Settings appear in ClickGUI
- Mixin application during mod loading
- Interaction with other render modules (Fullbright, Xray)

### Manual Testing

Manual testing checklist:
- Visual verification of sky color changes
- Visual verification of sun/moon hiding
- Performance testing (FPS impact)
- Compatibility testing with other mods
- Testing across all three dimensions

### Test Coverage Goals

- Unit test coverage: >80% of SkyBoxModule class
- Property test coverage: All 8 correctness properties
- Integration test coverage: Module registration and settings integration
- Manual test coverage: Visual and performance verification

### Continuous Testing

- Run unit tests on every build
- Run property tests (100 iterations) on every build
- Manual testing before releases
- Performance benchmarking to ensure <1% FPS impact
