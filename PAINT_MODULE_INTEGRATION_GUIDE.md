# Paint Module - Integration Guide

## Quick Start

This guide shows the exact code needed to integrate the Paint module into your ModuleManager.

## Step 1: Module Registration in ModuleManager

Add this line to your `ModuleManager.java` in the `init()` method:

```java
// File: src/client/java/com/absolute/client/module/ModuleManager.java

private void init() {
    // ... other module registrations ...
    
    // Misc section
    modules.add(new com.absolute.client.module.impl.misc.FakePlayer());
    modules.add(new com.absolute.client.module.impl.misc.AutoEZ());
    modules.add(new com.absolute.client.module.impl.misc.NameProtect());
    modules.add(new com.absolute.client.module.impl.misc.PaintModule()); // <-- ADD THIS LINE
    
    // ... rest of modules ...
}
```

## Step 2: HUD Rendering Integration

Add this code to your `AbsoluteClient.java` in the HUD rendering callback:

```java
// File: src/client/java/com/absolute/client/AbsoluteClient.java

HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
    MinecraftClient mc = MinecraftClient.getInstance();
    
    // ... existing HUD rendering code ...
    
    // Render notifications
    com.absolute.client.module.impl.client.NotificationsModule notifModule = 
        (com.absolute.client.module.impl.client.NotificationsModule) ModuleManager.INSTANCE.getModule(com.absolute.client.module.impl.client.NotificationsModule.class);
    if (notifModule != null) {
        notifModule.render(drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight(), 0.016f);
    }
    
    // Render Paint module overlay - ADD THIS BLOCK
    com.absolute.client.module.impl.misc.PaintModule paintModule = 
        com.absolute.client.module.impl.misc.PaintModule.getInstance();
    if (paintModule != null && paintModule.isEnabled() && !(mc.currentScreen instanceof com.absolute.client.ui.paint.PaintScreen)) {
        paintModule.renderOnHud(drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());
    }
});
```

## Complete File Structure

```
src/client/java/com/absolute/client/
├── module/
│   ├── impl/
│   │   └── misc/
│   │       └── PaintModule.java          (NEW FILE)
│   └── ModuleManager.java                (MODIFIED)
├── ui/
│   └── paint/
│       └── PaintScreen.java              (NEW FILE)
└── AbsoluteClient.java                   (MODIFIED)
```

## Verification Checklist

After integration, verify:

- [ ] PaintModule.java is in `src/client/java/com/absolute/client/module/impl/misc/`
- [ ] PaintScreen.java is in `src/client/java/com/absolute/client/ui/paint/`
- [ ] ModuleManager.java has the Paint module registration
- [ ] AbsoluteClient.java has the HUD rendering code
- [ ] NativeImageInvoker mixin exists (should already be in your project)
- [ ] Project compiles without errors
- [ ] Module appears in ClickGUI under MISC category
- [ ] Enabling module opens the paint screen
- [ ] Drawing persists on HUD after closing the screen

## Testing the Module

1. **Compile the mod:**
   ```bash
   ./gradlew build
   ```

2. **Launch Minecraft with the mod**

3. **Open ClickGUI** (default: Right Shift)

4. **Navigate to MISC category**

5. **Enable "Paint" module**

6. **Paint screen should open automatically**

7. **Test drawing:**
   - Left-click and drag to draw
   - Click colors to change
   - Scroll to adjust brush size
   - Press C to clear
   - Press ESC to close

8. **Verify HUD overlay:**
   - Drawing should appear on HUD
   - Should be centered on screen
   - Should persist while module is enabled

## Common Issues and Solutions

### Issue: Module doesn't appear in ClickGUI
**Solution:** Verify ModuleManager registration and rebuild the project

### Issue: Paint screen doesn't open
**Solution:** Check that `onEnable()` is being called and player is not null

### Issue: Drawing doesn't show on HUD
**Solution:** Verify HUD rendering callback is registered in AbsoluteClient

### Issue: Compilation errors with NativeImage
**Solution:** Ensure NativeImageInvoker mixin is properly configured

### Issue: Texture not rendering
**Solution:** Check that texture registration uses `Identifier.of("absolute", "paint_canvas")`

## Advanced Customization

### Change Canvas Size

In `PaintModule.java`:
```java
private static final int CANVAS_WIDTH = 1000;  // Change from 800
private static final int CANVAS_HEIGHT = 800;  // Change from 600
```

### Add More Colors

In `PaintScreen.java`:
```java
private static final int[] COLOR_PALETTE = {
    0xFFFFFFFF, // White
    0xFF000000, // Black
    // Add more colors here in ARGB format
    0xFFFF6600, // Custom Orange
};
```

### Change Default Brush Size

In `PaintScreen.java`:
```java
private int brushThickness = 5; // Change from 3
```

### Adjust Canvas Position

In `PaintModule.java`, modify `renderOnHud()`:
```java
// Top-left corner instead of center
int x = 10;
int y = 10;
```

## Code Snippets for Common Tasks

### Programmatically Enable Paint Module
```java
PaintModule paintModule = PaintModule.getInstance();
if (paintModule != null) {
    paintModule.enable();
}
```

### Clear Drawing from Code
```java
PaintModule paintModule = PaintModule.getInstance();
if (paintModule != null) {
    paintModule.clearDrawing();
}
```

### Check if Paint is Active
```java
PaintModule paintModule = PaintModule.getInstance();
if (paintModule != null && paintModule.isEnabled()) {
    // Paint is active
}
```

### Add Custom Stroke Programmatically
```java
PaintModule paintModule = PaintModule.getInstance();
if (paintModule != null) {
    PaintModule.DrawStroke stroke = new PaintModule.DrawStroke(0xFFFF0000, 5); // Red, 5px thick
    stroke.addPoint(100, 100);
    stroke.addPoint(200, 200);
    paintModule.addStroke(stroke);
}
```

## Performance Tips

1. **Canvas Size:** Larger canvases use more memory and GPU resources
2. **Brush Thickness:** Very thick brushes (>10px) may impact performance
3. **Stroke Count:** Thousands of strokes may slow down rendering
4. **Texture Updates:** Only occur when drawing changes, already optimized

## Support

For issues or questions:
1. Check the diagnostics output
2. Verify all files are in correct locations
3. Ensure Minecraft version is 1.21.4
4. Check that Fabric API is installed
5. Review the full documentation in PAINT_MODULE_DOCUMENTATION.md
