# Design Document: HUD Editor Feature

## Overview

The HUD Editor feature provides a visual interface for managing customizable HUD (Heads-Up Display) elements in the Minecraft client mod. The system consists of three main components: a HUD Editor screen for configuration, individual HUD element implementations, and a persistent storage system for saving user preferences.

The design integrates seamlessly with the existing ClickGUI system by adding a button in the bottom-left corner. When clicked, users enter an editor mode where they can toggle HUD elements on/off and drag them to custom positions. Once configured, HUD elements remain visible during gameplay at their saved positions.

The implementation leverages Fabric API's HudRenderCallback event for rendering HUD elements during gameplay, and follows the existing Theme system for consistent visual styling across all UI components.

## Architecture

### High-Level Component Diagram

```mermaid
graph TB
    ClickGUI[ClickGUI Screen] -->|Opens| HudEditor[HUD Editor Screen]
    HudEditor -->|Manages| HudManager[HUD Manager]
    HudManager -->|Contains| Elements[HUD Elements]
    Elements -->|Position HUD| PosHud[Position HUD]
    Elements -->|FPS HUD| FpsHud[FPS HUD]
    HudManager -->|Saves/Loads| Config[HUD Config]
    HudManager -->|Renders via| Callback[HudRenderCallback]
    ThemeManager[Theme Manager] -->|Provides Colors| HudEditor
    ThemeManager -->|Provides Colors| Elements
```

### Component Responsibilities

1. **HUD Manager**: Central coordinator that manages all HUD elements, handles rendering, and coordinates with the configuration system
2. **HUD Editor Screen**: Full-screen GUI for toggling and positioning HUD elements
3. **HUD Element Interface**: Abstract base for all HUD implementations (Position, FPS, etc.)
4. **HUD Configuration**: Persistent storage for element positions and enabled states
5. **ClickGUI Integration**: Button component added to existing ClickGUI

## Components and Interfaces

### HudElement Interface

```java
public interface HudElement {
    String getName();
    void render(DrawContext context, int screenWidth, int screenHeight);
    int getWidth();
    int getHeight();
    boolean isEnabled();
    void setEnabled(boolean enabled);
    int getX();
    int getY();
    void setPosition(int x, int y);
    int getDefaultX();
    int getDefaultY();
}
```

### HudManager Class

The HudManager is a singleton that coordinates all HUD-related functionality:

```java
public class HudManager {
    private static final HudManager INSTANCE = new HudManager();
    private final List<HudElement> elements = new ArrayList<>();
    private final HudConfig config;
    
    // Core methods
    public void registerElement(HudElement element);
    public void renderElements(DrawContext context, int screenWidth, int screenHeight);
    public List<HudElement> getElements();
    public void saveConfig();
    public void loadConfig();
}
```

**Key Responsibilities:**
- Maintains registry of all HUD elements
- Renders enabled elements during gameplay via HudRenderCallback
- Coordinates with HudConfig for persistence
- Provides access to elements for the HUD Editor

### PositionHud Class

Displays player coordinates (X, Y, Z):

```java
public class PositionHud implements HudElement {
    private boolean enabled;
    private int x, y;
    
    @Override
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        
        double px = mc.player.getX();
        double py = mc.player.getY();
        double pz = mc.player.getZ();
        
        String text = String.format("X: %.1f Y: %.1f Z: %.1f", px, py, pz);
        int color = ThemeManager.getCurrentThemeColor();
        
        context.drawText(mc.textRenderer, text, x, y, color, true);
    }
}
```

### FpsHud Class

Displays current frames per second:

```java
public class FpsHud implements HudElement {
    private boolean enabled;
    private int x, y;
    
    @Override
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int fps = mc.getCurrentFps();
        
        String text = "FPS: " + fps;
        int color = ThemeManager.getCurrentThemeColor();
        
        context.drawText(mc.textRenderer, text, x, y, color, true);
    }
}
```

### HudEditorScreen Class

Full-screen GUI for managing HUD elements:

```java
public class HudEditorScreen extends Screen {
    private final List<CategoryToggle> toggles = new ArrayList<>();
    private HudElement draggingElement = null;
    private int dragOffsetX, dragOffsetY;
    
    public HudEditorScreen() {
        super(Text.of("HUD Editor"));
        // Initialize category toggles for each HUD element
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Render semi-transparent background
        // Render all enabled HUD elements in their positions
        // Render category toggles panel
        // Render dragging element with highlight
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Check if clicked on a toggle
        // Check if clicked on a HUD element (start dragging)
    }
    
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        // Update dragging element position
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        // Stop dragging and save position
    }
}
```

**Layout Design:**
- Semi-transparent dark background (0x88000000)
- Category toggles panel on the left side (x: 10, y: 10, width: 150)
- Each toggle is 140x30 with 5px spacing
- HUD elements rendered in their configured positions
- Dragging element highlighted with theme color border

### CategoryToggle Component

Represents a toggleable category in the HUD Editor:

```java
private class CategoryToggle {
    private final HudElement element;
    private int x, y, width, height;
    
    public void render(DrawContext context, int mouseX, int mouseY) {
        boolean hovered = isHovered(mouseX, mouseY);
        int bgColor = element.isEnabled() ? 
            (ThemeManager.getCurrentThemeColor() & 0x00FFFFFF) | 0x99000000 : 
            0x99111111;
        
        if (hovered) {
            bgColor = (bgColor & 0x00FFFFFF) | 0xBB000000;
        }
        
        // Draw rounded rectangle background
        context.fill(x, y, x + width, y + height, bgColor);
        drawBorder(context, x, y, width, height, ThemeManager.getCurrentThemeColor());
        
        // Draw element name
        context.drawText(textRenderer, element.getName(), x + 5, y + 10, 0xFFFFFFFF, true);
    }
    
    public boolean mouseClicked(double mouseX, double mouseY) {
        if (isHovered(mouseX, mouseY)) {
            element.setEnabled(!element.isEnabled());
            return true;
        }
        return false;
    }
}
```

### HudConfig Class

Handles persistence of HUD element configurations:

```java
public class HudConfig {
    private static final Path CONFIG_FILE = FabricLoader.getInstance()
        .getConfigDir()
        .resolve("absolute-client-hud.json");
    
    public void save(List<HudElement> elements) {
        JsonObject root = new JsonObject();
        JsonArray elementsArray = new JsonArray();
        
        for (HudElement element : elements) {
            JsonObject elementObj = new JsonObject();
            elementObj.addProperty("name", element.getName());
            elementObj.addProperty("enabled", element.isEnabled());
            elementObj.addProperty("x", element.getX());
            elementObj.addProperty("y", element.getY());
            elementsArray.add(elementObj);
        }
        
        root.add("elements", elementsArray);
        
        // Write to file using Gson
    }
    
    public void load(List<HudElement> elements) {
        if (!Files.exists(CONFIG_FILE)) return;
        
        // Read from file using Gson
        // Apply saved positions and enabled states to elements
    }
}
```

**File Format (JSON):**
```json
{
  "elements": [
    {
      "name": "Position",
      "enabled": true,
      "x": 10,
      "y": 10
    },
    {
      "name": "FPS",
      "enabled": true,
      "x": 10,
      "y": 30
    }
  ]
}
```

### ClickGUI Integration

Add a button to the existing ClickGUI class:

```java
// In ClickGUI class
private HudEditorButton hudEditorButton;

public ClickGUI() {
    // ... existing code ...
    
    // Initialize HUD Editor button
    hudEditorButton = new HudEditorButton(10, this.height - 30, 100, 20);
}

@Override
public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    // ... existing rendering code ...
    
    // Render HUD Editor button
    hudEditorButton.render(context, mouseX, mouseY, delta);
}

@Override
public boolean mouseClicked(double mouseX, double mouseY, int button) {
    // Check HUD Editor button first
    if (hudEditorButton.mouseClicked(mouseX, mouseY, button)) {
        mc.setScreen(new HudEditorScreen());
        return true;
    }
    
    // ... existing click handling ...
}

private class HudEditorButton {
    private int x, y, width, height;
    
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        boolean hovered = isHovered(mouseX, mouseY);
        int bgColor = hovered ? 0xBB111111 : 0x99111111;
        int themeColor = ThemeManager.getCurrentThemeColor();
        
        context.fill(x, y, x + width, y + height, bgColor);
        drawBorder(context, x, y, width, height, themeColor);
        context.drawText(textRenderer, "HUD Editor", x + 5, y + 6, themeColor, true);
    }
    
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return button == 0 && isHovered(mouseX, mouseY);
    }
    
    private boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + width && 
               mouseY >= y && mouseY <= y + height;
    }
}
```

### HudRenderCallback Registration

Register the HUD rendering callback in the mod initializer:

```java
// In mod initializer or HudManager constructor
HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
    MinecraftClient mc = MinecraftClient.getInstance();
    if (mc.player != null && !(mc.currentScreen instanceof HudEditorScreen)) {
        HudManager.INSTANCE.renderElements(
            drawContext, 
            mc.getWindow().getScaledWidth(), 
            mc.getWindow().getScaledHeight()
        );
    }
});
```

## Data Models

### HudElement Data Structure

Each HUD element maintains:
- **name**: String identifier (e.g., "Position", "FPS")
- **enabled**: Boolean flag for visibility
- **x, y**: Current screen position in pixels
- **defaultX, defaultY**: Default position for reset functionality

### Configuration Data Model

The configuration file stores:
- **elements**: Array of element configurations
  - **name**: Element identifier
  - **enabled**: Visibility state
  - **x, y**: Saved position

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: HUD Element Visibility Consistency

*For any* HUD element, when it is enabled in the HUD Editor, it should be visible during gameplay, and when it is disabled, it should not be rendered.

**Validates: Requirements 3.3, 3.4, 8.2**

### Property 2: Position Persistence Round Trip

*For any* HUD element with a saved position, loading the configuration then saving it again should produce an equivalent configuration file.

**Validates: Requirements 7.1, 7.2, 7.5**

### Property 3: Position Boundary Constraints

*For any* HUD element position, the element's top-left corner should always be within screen boundaries (x >= 0, y >= 0, x + width <= screenWidth, y + height <= screenHeight).

**Validates: Requirements 6.4**

### Property 4: Drag Position Updates

*For any* HUD element being dragged, the element's position should update to follow the mouse cursor offset by the initial drag offset.

**Validates: Requirements 6.2**

### Property 5: Theme Color Propagation

*For any* theme change, all HUD elements and HUD Editor UI components should reflect the new theme color within one render frame.

**Validates: Requirements 10.1, 10.4**

### Property 6: Coordinate Display Accuracy

*For any* player position, the Position HUD should display coordinates that match the player's actual position within 0.1 unit precision.

**Validates: Requirements 4.2, 4.3, 4.5**

### Property 7: FPS Display Accuracy

*For any* frame, the FPS HUD should display the current FPS value that matches Minecraft's internal FPS counter.

**Validates: Requirements 5.2, 5.3**

### Property 8: Configuration Default Handling

*For any* HUD element without a saved configuration, the element should use its default position and enabled state.

**Validates: Requirements 7.3, 7.4**

### Property 9: Editor Button Visibility

*For any* ClickGUI render frame, the HUD Editor button should be visible in the bottom-left corner.

**Validates: Requirements 1.1, 1.2**

### Property 10: HUD Rendering During Gameplay

*For any* game frame where the HUD Editor is not open, all enabled HUD elements should be rendered at their configured positions.

**Validates: Requirements 8.1, 8.3, 8.5**

## Error Handling

### Invalid Configuration File

**Scenario**: Configuration file is corrupted or contains invalid JSON

**Handling**:
- Log warning message to console
- Use default positions and states for all elements
- Overwrite corrupted file with valid defaults on next save

### Missing HUD Element in Configuration

**Scenario**: New HUD element added but not present in saved configuration

**Handling**:
- Use default position and enabled state for missing element
- Add element to configuration on next save

### Screen Boundary Violations

**Scenario**: Saved position would place element outside current screen bounds

**Handling**:
- Clamp position to nearest valid position within bounds
- Update configuration with clamped position

### Null Player Reference

**Scenario**: Attempting to render Position HUD when player is null

**Handling**:
- Skip rendering for that frame
- No error thrown, silent failure

### Theme Manager Not Initialized

**Scenario**: Attempting to get theme color before themes are registered

**Handling**:
- Return default purple color (0xFF800080)
- Log warning on first occurrence

## Testing Strategy

### Dual Testing Approach

The testing strategy combines unit tests for specific scenarios and property-based tests for comprehensive coverage:

**Unit Tests**: Focus on specific examples, edge cases, and integration points
- Specific configuration file formats
- Boundary conditions for screen positions
- Theme color application
- Button click handling

**Property-Based Tests**: Verify universal properties across all inputs
- Position persistence round trips
- Boundary constraint enforcement
- Theme color propagation
- Coordinate accuracy

### Property-Based Testing Configuration

**Library**: Use [jqwik](https://jqwik.net/) for Java property-based testing

**Configuration**:
- Minimum 100 iterations per property test
- Each test tagged with: **Feature: hud-editor-feature, Property N: [property text]**
- Custom generators for HUD elements, positions, and configurations

**Example Property Test Structure**:
```java
@Property
@Tag("Feature: hud-editor-feature, Property 2: Position Persistence Round Trip")
void positionPersistenceRoundTrip(@ForAll HudElement element, @ForAll int x, @ForAll int y) {
    element.setPosition(x, y);
    HudConfig config = new HudConfig();
    config.save(List.of(element));
    
    HudElement loaded = createNewElement(element.getName());
    config.load(List.of(loaded));
    
    assertEquals(element.getX(), loaded.getX());
    assertEquals(element.getY(), loaded.getY());
}
```

### Unit Test Coverage

**HudManager Tests**:
- Element registration
- Rendering enabled vs disabled elements
- Configuration save/load

**HudEditorScreen Tests**:
- Toggle click handling
- Drag start/update/end
- Screen close behavior

**PositionHud Tests**:
- Coordinate formatting
- Null player handling
- Theme color application

**FpsHud Tests**:
- FPS value display
- Theme color application

**HudConfig Tests**:
- JSON serialization/deserialization
- Missing file handling
- Corrupted file handling

**ClickGUI Integration Tests**:
- Button rendering
- Button click opens editor
- Button position in bottom-left

### Integration Testing

**End-to-End Scenarios**:
1. Open ClickGUI → Click HUD Editor button → Verify editor opens
2. Toggle Position HUD → Close editor → Verify HUD visible in game
3. Drag FPS HUD → Close editor → Reopen editor → Verify position saved
4. Change theme → Verify all HUD elements update colors
5. Delete config file → Restart → Verify defaults applied

**Manual Testing Checklist**:
- [ ] HUD Editor button appears in ClickGUI bottom-left
- [ ] Clicking button opens HUD Editor screen
- [ ] Category toggles respond to clicks
- [ ] HUD elements can be dragged smoothly
- [ ] Positions persist after closing and reopening
- [ ] HUD elements visible during gameplay
- [ ] Theme changes update HUD colors
- [ ] Elements stay within screen bounds
- [ ] Configuration file created correctly

## References

- [Fabric API HudRenderCallback Documentation](https://docs.fabricmc.net/develop/events)
- [Minecraft DrawContext Rendering Tutorial](https://spys.dev/tutorials/draw-text-fabricmc/) (Content was rephrased for compliance with licensing restrictions)
- Existing codebase: ClickGUI.java, ThemeManager.java, Module.java
