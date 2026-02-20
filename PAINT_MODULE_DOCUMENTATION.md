# Paint Module Documentation

## Overview
The Paint Module is a custom Minecraft 1.21.4 Fabric mod feature that allows players to draw freely on their HUD. The drawing persists as an overlay while the module is active.

## Files Created

### 1. PaintModule.java
**Location:** `src/client/java/com/absolute/client/module/impl/misc/PaintModule.java`

**Key Features:**
- Extends the base `Module` class
- Category: MISC
- Opens `PaintScreen` when enabled
- Stores drawing data as strokes (list of points)
- Uses `NativeImage` and `NativeImageBackedTexture` for rendering
- Canvas size: 800x600 pixels with transparent background
- Singleton pattern for easy access

**Main Methods:**
- `onEnable()` - Initializes drawing resources and opens the paint screen
- `onDisable()` - Closes the screen but keeps the drawing
- `addStroke(DrawStroke)` - Adds a new drawing stroke
- `clearDrawing()` - Clears all drawings
- `renderOnHud(DrawContext, int, int)` - Renders the drawing on the HUD

### 2. PaintScreen.java
**Location:** `src/client/java/com/absolute/client/ui/paint/PaintScreen.java`

**Key Features:**
- Custom Screen implementation for drawing interface
- Mouse-based drawing (left-click and drag)
- Color palette with 10 colors
- Adjustable brush thickness (1-20 pixels, scroll to change)
- Real-time drawing feedback
- Transparent canvas background

**Controls:**
- **Left Click & Drag:** Draw on the canvas
- **Click Color Palette:** Change drawing color
- **Mouse Scroll:** Adjust brush thickness
- **C Key:** Clear the entire drawing
- **ESC Key:** Close the screen (drawing persists on HUD)

**Color Palette:**
- White, Black, Red, Green, Blue, Yellow, Magenta, Cyan, Orange, Purple

### 3. ModuleManager Integration
**Location:** `src/client/java/com/absolute/client/module/ModuleManager.java`

**Registration Code:**
```java
// In the init() method, under Misc section:
modules.add(new com.absolute.client.module.impl.misc.PaintModule());
```

### 4. HUD Rendering Integration
**Location:** `src/client/java/com/absolute/client/AbsoluteClient.java`

**Rendering Code:**
```java
// In the HudRenderCallback.EVENT.register() callback:
// Render Paint module overlay
com.absolute.client.module.impl.misc.PaintModule paintModule = 
    com.absolute.client.module.impl.misc.PaintModule.getInstance();
if (paintModule != null && paintModule.isEnabled() && !(mc.currentScreen instanceof com.absolute.client.ui.paint.PaintScreen)) {
    paintModule.renderOnHud(drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());
}
```

## Technical Implementation Details

### Drawing System
The module uses a stroke-based drawing system:
1. **DrawStroke Class:** Represents a continuous line with color and thickness
2. **Point Class:** Represents a 2D coordinate
3. **Bresenham's Line Algorithm:** Used for smooth line drawing between points
4. **Circular Brush:** Implements thick lines using circular pixels

### Texture Management
- Uses `NativeImage` for pixel manipulation
- `NativeImageBackedTexture` for GPU texture
- `NativeImageInvoker` mixin for accessing protected setColor method
- Texture is uploaded to GPU only when changes occur (optimization)

### Rendering Pipeline
1. User draws in `PaintScreen`
2. Strokes are added to `PaintModule`
3. Strokes are rendered to `NativeImage`
4. Texture is marked for update
5. On next HUD render, texture is uploaded and drawn

## Usage Example

### For Players:
1. Enable the Paint module (via ClickGUI or keybind)
2. The paint screen opens automatically
3. Draw using left-click and drag
4. Change colors by clicking the palette
5. Adjust brush size with mouse scroll
6. Press C to clear
7. Press ESC to close (drawing stays on HUD)
8. Disable the module to hide the drawing

### For Developers:
```java
// Get the Paint module instance
PaintModule paintModule = PaintModule.getInstance();

// Enable the module programmatically
paintModule.enable();

// Clear the drawing
paintModule.clearDrawing();

// Check if module is enabled
if (paintModule.isEnabled()) {
    // Drawing is visible on HUD
}
```

## API Reference

### PaintModule Methods

```java
// Singleton access
public static PaintModule getInstance()

// Module lifecycle
public void onEnable()
public void onDisable()

// Drawing operations
public void addStroke(DrawStroke stroke)
public void clearDrawing()

// Rendering
public void renderOnHud(DrawContext context, int screenWidth, int screenHeight)

// Canvas dimensions
public int getCanvasWidth()  // Returns 800
public int getCanvasHeight() // Returns 600
```

### DrawStroke Class

```java
public DrawStroke(int color, int thickness)
public void addPoint(int x, int y)
```

### Point Class

```java
public Point(int x, int y)
```

## Performance Considerations

1. **Texture Updates:** Only uploaded when drawing changes occur
2. **Stroke Storage:** Strokes are stored in memory for potential future features
3. **Canvas Size:** Fixed at 800x600 to balance quality and performance
4. **Rendering:** Uses efficient GPU texture rendering via DrawContext

## Future Enhancement Ideas

1. Save/Load drawings to file
2. Multiple drawing layers
3. Eraser tool
4. Undo/Redo functionality
5. More brush types (spray, pattern, etc.)
6. Adjustable canvas size
7. Export drawing as image
8. Drawing sharing between players

## Troubleshooting

### Drawing doesn't appear on HUD
- Ensure the module is enabled
- Check that you're not in the PaintScreen (close it with ESC)
- Verify the HUD rendering callback is registered

### Can't draw on canvas
- Make sure you're clicking within the canvas bounds
- Check that left mouse button is working
- Verify the PaintScreen is properly initialized

### Texture issues
- Ensure NativeImageInvoker mixin is properly registered
- Check that texture registration is successful
- Verify OpenGL context is available

## Dependencies

- Minecraft 1.21.4
- Fabric Loader
- Fabric API
- LWJGL (for GLFW input constants)
- Mixin (for NativeImageInvoker)

## License
Part of the Absolute Client mod - follow the project's license terms.
