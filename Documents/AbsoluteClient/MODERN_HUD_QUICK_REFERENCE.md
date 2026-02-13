# Modern HUD Quick Reference

## Quick Start

### Enable Modern HUD
```
1. Press Right Shift (HUD Editor)
2. Enable "Modern HUD" module
3. Enable "Hotkeys", "FPS Counter", "Potion Effects"
4. Drag modules to position
5. Click modules in panel for settings
```

## New Modules

| Module | Description | Default Position |
|--------|-------------|------------------|
| Modern HUD | Global settings | N/A |
| Hotkeys | Keybind list | (10, 50) |
| FPS Counter | Frame rate | (5, 5) |
| Potion Effects | Active effects | (5, 300) |

## Rendering Utilities

### Glass Effects
```java
// Simple glass panel
RenderUtil.drawGlassRect(ctx, x, y, width, height, radius, baseColor, borderColor);

// Frosted glass with gradient
RenderUtil.drawFrostedGlassPanel(ctx, x, y, width, height, radius, baseColor, accentColor);

// Blurred background
RenderUtil.drawBlurredRect(ctx, x, y, width, height, radius, color);
```

### Smooth Font Rendering
```java
SmoothFontRenderer font = SmoothFontRenderer.getInstance();

// Basic text
font.drawString(ctx, "Text", x, y, color, shadow);

// Centered text
font.drawCenteredString(ctx, "Text", x, y, color, shadow);

// With outline
font.drawStringWithOutline(ctx, "Text", x, y, color, outlineColor);

// Gradient text
font.drawGradientString(ctx, "Text", x, y, color1, color2, shadow);
```

### Standard Effects
```java
// Glow effect
RenderUtil.drawGlow(ctx, x, y, width, height, glowRadius, color);

// Rounded rectangle
RenderUtil.drawRoundedRect(ctx, x, y, width, height, radius, color);

// Gradient rectangle
RenderUtil.drawGradientRoundedRect(ctx, x, y, width, height, radius, topColor, bottomColor);

// Border outline
RenderUtil.drawRoundedRectOutline(ctx, x, y, width, height, radius, thickness, color);
```

## Color Reference

### Standard Colors
```java
// Backgrounds
0xE0000000  // Dark translucent (88% opacity)
0xDD000000  // Dark translucent (87% opacity)
0x88000000  // Medium translucent (53% opacity)

// Accents
0xFF6C63FF  // Purple (default)
0xFF00FFFF  // Cyan
0xFFFF4444  // Red
0xFF00FF00  // Green
0xFFFFFF00  // Yellow

// Text
0xFFFFFFFF  // White
0xAAFFFFFF  // Light gray (67% opacity)
0x88FFFFFF  // Medium gray (53% opacity)

// Borders
0x60XXXXXX  // Semi-transparent (38% opacity)
0x40XXXXXX  // Very transparent (25% opacity)

// Glow
0x40XXXXXX  // Glow effect (25% opacity)
0x33XXXXXX  // Subtle glow (20% opacity)
```

### Color Format
```
0xAARRGGBB
  ││││││└└─ Blue (00-FF)
  ││││└└─── Green (00-FF)
  ││└└───── Red (00-FF)
  └└─────── Alpha/Opacity (00-FF)
```

## Common Patterns

### Modern Panel Template
```java
int width = 180;
int height = 100;
int radius = 12;

// Glow
if (enableGlow) {
    RenderUtil.drawGlow(ctx, x-3, y-3, width+6, height+6, 20, 0x406C63FF);
}

// Background
RenderUtil.drawRoundedRect(ctx, x, y, width, height, radius, 0xE0000000);

// Border
RenderUtil.drawRoundedRectOutline(ctx, x, y, width, height, radius, 2, 0x606C63FF);

// Content
SmoothFontRenderer font = SmoothFontRenderer.getInstance();
font.drawString(ctx, "Title", x+8, y+8, 0xFFFFFFFF, true);
```

### Animated Value
```java
private float displayValue = 0;
private float targetValue = 0;

// In onTick()
targetValue = getCurrentValue();
displayValue += (targetValue - displayValue) * 0.15f; // Smooth interpolation

// In render()
String text = String.format("%.1f", displayValue);
```

### Color-Coded Indicator
```java
int indicatorColor;
if (value >= 60) {
    indicatorColor = 0xFF00FF00; // Green - Good
} else if (value >= 30) {
    indicatorColor = 0xFFFFFF00; // Yellow - OK
} else {
    indicatorColor = 0xFFFF0000; // Red - Bad
}
RenderUtil.drawCircle(ctx, x, y, 4, indicatorColor);
```

### Title Bar with Count
```java
// Title background
RenderUtil.drawRoundedRect(ctx, x+4, y+4, width-8, 20, 8, 0x406C63FF);

// Title text
font.drawString(ctx, "Title", x+12, y+10, 0xFF6C63FF, true);

// Count badge
String count = String.valueOf(items.size());
int countX = x + width - 12 - font.getStringWidth(count);
font.drawString(ctx, count, countX, y+10, 0x88FFFFFF, false);
```

## Settings Template

```java
public class MyHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final BooleanSetting enableGlow;
    private final BooleanSetting showTitle;
    private final NumberSetting opacity;
    
    private int x = 10;
    private int y = 10;
    
    public MyHudModule() {
        super("My HUD", "Description", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0xE0000000);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.accentColor = new ColorSetting("Accent Color", 0xFF6C63FF);
        this.enableGlow = new BooleanSetting("Enable Glow", true);
        this.showTitle = new BooleanSetting("Show Title", true);
        this.opacity = new NumberSetting("Opacity", 0.9, 0.3, 1.0, 0.05);
        
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(enableGlow);
        addSetting(showTitle);
        addSetting(opacity);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        // Render code here
    }
    
    // Required HUD methods
    public int getWidth() { return 180; }
    public int getHeight() { return 100; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 10; }
    public int getDefaultY() { return 10; }
}
```

## Performance Tips

1. **Cache calculations**: Don't recalculate widths every frame
2. **Limit glow layers**: Use 8 layers max for glow effects
3. **Batch similar operations**: Group fill operations together
4. **Use appropriate precision**: Round to integers for pixel-perfect rendering
5. **Minimize overdraw**: Draw back-to-front, opaque first
6. **Smooth values**: Interpolate changing values to reduce jitter
7. **Conditional rendering**: Skip invisible or disabled elements

## Common Issues

| Issue | Solution |
|-------|----------|
| Text pixelated | Use SmoothFontRenderer, check GUI scale |
| No transparency | Check alpha channel (0xAA000000 not 0x00000000) |
| Glow too bright | Reduce alpha to 0x30-0x40 range |
| Borders invisible | Increase alpha or use contrasting color |
| Animation jerky | Increase interpolation factor (0.1-0.2) |
| Module not draggable | Implement all HUD interface methods |

## Keyboard Shortcuts

| Key | Action |
|-----|--------|
| Right Shift | Open HUD Editor |
| ESC | Close HUD Editor |
| Left Click + Drag | Move HUD module |
| Click Panel Entry | Toggle module or open settings |
| Reset Pos Button | Restore default positions |

## File Locations

```
src/client/java/com/absolute/client/
├── module/
│   ├── ModuleManager.java (register modules here)
│   └── impl/
│       └── hud/
│           ├── ModernHudOverlay.java
│           ├── HotkeysHudModule.java
│           ├── FpsHudModule.java
│           └── PotionEffectsHudModule.java
├── util/
│   ├── RenderUtil.java (glass effects added)
│   └── SmoothFontRenderer.java (new)
└── hud/
    └── core/
        └── HudEditorScreen.java
```

## Next Steps

1. Test in-game with HUD Editor
2. Customize colors and positions
3. Create additional modern HUD modules
4. Experiment with animations
5. Share your designs!
