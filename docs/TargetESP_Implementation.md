# TargetESP Module - Glowing Rotating Target Box

## Overview
A Minecraft 1.21.8 Fabric module that renders glowing, rotating L-shaped corner brackets around player entities, creating a futuristic targeting reticle effect.

## Features

### Visual Style
- **L-Shaped Corner Brackets**: Four corner brackets form a hollow square targeting box
- **2D Billboard Rendering**: Always faces the camera for consistent visibility
- **Bloom/Glow Effect**: Multiple rendering layers create an intense glow effect
- **Smooth Rotation**: Continuously rotates around the Y-axis

### Configuration Settings

| Setting | Description | Default | Range |
|---------|-------------|---------|-------|
| Color Mode | Color selection method | Static | Static, RGB Chroma, Health Based |
| Base Color | Primary color (RGBA) | White (255,255,255,255) | - |
| Rotation Speed | Rotation speed multiplier | 1.5 | 0.0 - 5.0 |
| Scale | Size relative to player | 1.2 | 0.5 - 3.0 |
| Bloom Intensity | Number of glow layers | 2.0 | 1.0 - 5.0 |
| Thickness | Line weight (visual only) | 3.0 | 1.0 - 10.0 |
| Through Walls | Render through obstacles | true | true/false |

### Color Modes

1. **Static**: Uses the configured base color
2. **RGB Chroma**: Animated rainbow effect based on time
3. **Health Based**: Green (full health) to red (low health)

## Technical Implementation

### Rendering Compliance (Minecraft 1.21.8 Fabric)

This module strictly follows modern Minecraft rendering standards:

✅ **USES (Correct)**:
- `DrawContext` for 2D rendering (not used here, 3D only)
- `VertexConsumer` for 3D line rendering
- `MatrixStack` for transformations
- `RenderLayer.getLines()` for line rendering
- `.vertex().color().normal()` pattern for every vertex

❌ **AVOIDS (Forbidden)**:
- `GL11` direct OpenGL calls
- `GlStateManager` legacy state management
- `DrawableHelper` (removed in 1.21+)
- Direct `Tessellator` usage without proper vertex consumer

### Key Technical Details

#### Vertex Consumer Pattern
```java
buffer.vertex(matrix, x, y, z)
      .color(r, g, b, a)
      .normal(0, 1, 0);  // CRITICAL: Must include normal for lines
```

#### Rotation Implementation
- Uses `Quaternionf` for Y-axis rotation
- Smooth animation based on delta time
- Rotation angle wraps at 360 degrees

#### Bloom Effect
- Renders multiple layers with increasing scale
- Each layer has reduced alpha for fade-out effect
- Creates soft glow appearance

#### L-Bracket Structure
Each corner consists of two lines forming an "L" shape:
- Horizontal arm: extends inward from corner
- Vertical arm: extends inward from corner
- Bracket length: 30% of total box size

## Usage

1. **Enable Module**: Toggle TargetESP in the client menu
2. **Configure Settings**: Adjust color, speed, scale, and bloom
3. **View Effect**: Look at other players to see the targeting box

## Performance Considerations

- Efficient vertex batching using `VertexConsumerProvider.Immediate`
- Single draw call per frame via `immediate.draw()`
- Minimal CPU overhead with pre-calculated transformations
- GPU-friendly line rendering

## Code Structure

```
TargetESP.java
├── Settings Configuration
├── onRender3D() - Main render loop
├── renderTargetBox() - Bloom layer management
├── drawBracketBox() - Rotation and bracket positioning
├── drawLBracket() - Individual L-bracket rendering
├── drawLine() - Low-level vertex submission
├── getInterpolatedPos() - Smooth entity position
└── getColor() - Color mode handling
```

## Future Enhancements

Possible additions:
- Distance-based scaling
- Target lock indicator
- Multiple target tracking
- Custom bracket shapes
- Particle effects
- Sound effects on target acquisition

## Compatibility

- **Minecraft Version**: 1.21.8
- **Mod Loader**: Fabric
- **Mappings**: Yarn
- **Dependencies**: Fabric API

## Credits

Designed for the Absolute Client project following modern Minecraft rendering best practices.
