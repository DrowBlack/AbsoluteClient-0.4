# TargetESP Usage Guide

## Quick Start

### Enabling the Module
1. Open your client menu (default: Right Shift)
2. Navigate to **RENDER** category
3. Find **TargetESP** in the module list
4. Click to toggle ON

### Basic Configuration

#### Recommended Settings for Different Scenarios

**PvP Combat (High Visibility)**
```
Color Mode: Health Based
Rotation Speed: 2.0
Scale: 1.5
Bloom Intensity: 3.0
Through Walls: true
```

**Stealth Mode (Subtle)**
```
Color Mode: Static
Base Color: Dark Gray (50% alpha)
Rotation Speed: 0.5
Scale: 1.0
Bloom Intensity: 1.0
Through Walls: false
```

**Cinematic/Recording (Maximum Effect)**
```
Color Mode: RGB Chroma
Rotation Speed: 1.5
Scale: 1.8
Bloom Intensity: 5.0
Through Walls: true
```

## Detailed Settings

### Color Mode
Choose how the target box is colored:

- **Static**: Single color defined by "Base Color" setting
  - Best for: Consistent team identification
  - Use case: Mark enemies with red, allies with green

- **RGB Chroma**: Animated rainbow effect
  - Best for: Visual appeal, recording content
  - Use case: Showcasing the client, aesthetic preference

- **Health Based**: Dynamic color based on target's health
  - Best for: Combat situations
  - Use case: Quickly identify low-health targets
  - Color scale: Green (full) → Yellow (half) → Red (critical)

### Base Color
RGBA color picker for static mode or alpha channel for other modes.

**Tips:**
- Use high alpha (200-255) for solid appearance
- Use low alpha (50-100) for subtle overlay
- White (255,255,255) creates the brightest glow effect

### Rotation Speed
Controls how fast the brackets spin around the target.

| Value | Effect | Best For |
|-------|--------|----------|
| 0.0 | No rotation | Static targeting |
| 0.5-1.0 | Slow spin | Subtle animation |
| 1.5-2.5 | Medium spin | Balanced visibility |
| 3.0-5.0 | Fast spin | High energy effect |

### Scale
Size of the target box relative to the player's hitbox.

| Value | Size | Visibility |
|-------|------|------------|
| 0.5 | Tiny | Minimal |
| 1.0 | Normal | Standard |
| 1.2 | Slightly larger | Recommended |
| 2.0+ | Large | Maximum |

**Note**: Larger scales may overlap with nearby players.

### Bloom Intensity
Number of glow layers rendered for the bloom effect.

| Value | Layers | Performance | Visual Effect |
|-------|--------|-------------|---------------|
| 1.0 | 1 | Best | Sharp lines |
| 2.0 | 2 | Good | Soft glow |
| 3.0 | 3 | Medium | Strong glow |
| 5.0 | 5 | Lower | Maximum bloom |

**Performance Impact**: Each layer adds ~20% render time per entity.

### Thickness
Visual reference only - affects perceived line weight.

**Note**: Actual line thickness is hardware-dependent. This setting is for configuration UI reference.

### Through Walls
Determines if the target box renders through obstacles.

- **Enabled**: Always visible (useful for tracking)
- **Disabled**: Only visible with line of sight (more realistic)

## Advanced Usage

### Combining with Other Modules

**TargetESP + EntityESP**
- Use EntityESP for bounding boxes
- Use TargetESP for focused targeting
- Different colors for easy distinction

**TargetESP + Tracers**
- TargetESP shows target location
- Tracers show direction
- Complementary information

**TargetESP + NameTags**
- Visual target indicator
- Text identification
- Complete target information

### Keybinding
Set a hotkey for quick toggle:
1. Click the key field next to TargetESP
2. Press desired key
3. Use that key to toggle in-game

### Performance Optimization

If experiencing FPS drops:
1. Reduce **Bloom Intensity** to 1.0-2.0
2. Lower **Scale** to reduce overdraw
3. Disable **Through Walls** if not needed
4. Use **Static** color mode (slightly faster than Chroma)

### Troubleshooting

**Problem**: Target box not visible
- **Solution**: Check if module is enabled, increase scale/bloom

**Problem**: Target box appears blocky
- **Solution**: This is normal for line rendering, increase bloom for smoother appearance

**Problem**: Colors look wrong
- **Solution**: Check color mode, verify base color alpha channel

**Problem**: Rotation too fast/slow
- **Solution**: Adjust rotation speed setting

**Problem**: FPS drops
- **Solution**: Follow performance optimization steps above

## Color Customization Examples

### Team Colors
```
Red Team:   RGB(255, 50, 50, 255)
Blue Team:  RGB(50, 50, 255, 255)
Green Team: RGB(50, 255, 50, 255)
```

### Neon Effects
```
Cyan Neon:    RGB(0, 255, 255, 255)
Pink Neon:    RGB(255, 0, 255, 255)
Yellow Neon:  RGB(255, 255, 0, 255)
```

### Subtle Overlays
```
Ghost White:  RGB(255, 255, 255, 80)
Shadow Gray:  RGB(128, 128, 128, 100)
Faint Blue:   RGB(100, 150, 255, 60)
```

## Best Practices

1. **Start with defaults**: Test the default settings before customizing
2. **Match your playstyle**: Combat-focused? Use health-based colors
3. **Consider your monitor**: Brighter monitors may need lower bloom
4. **Test in different environments**: Day/night, different biomes
5. **Balance aesthetics and performance**: More bloom = better look but lower FPS

## FAQ

**Q: Does this work on all servers?**
A: Yes, it's client-side rendering only.

**Q: Can other players see my target boxes?**
A: No, only you can see them.

**Q: Why do brackets sometimes flicker?**
A: This can happen with very high rotation speeds or low FPS.

**Q: Can I target non-player entities?**
A: Currently only players. Future updates may add more entity types.

**Q: Does this give an unfair advantage?**
A: It's a visual aid. Check your server's rules regarding client modifications.

## Support

For issues or feature requests:
1. Check this guide first
2. Verify you're using Minecraft 1.21.8 Fabric
3. Report bugs with screenshots and settings used
4. Suggest improvements in the project repository

---

**Version**: 1.0.0  
**Last Updated**: 2026-02-14  
**Compatible with**: Minecraft 1.21.8 (Fabric/Yarn)
