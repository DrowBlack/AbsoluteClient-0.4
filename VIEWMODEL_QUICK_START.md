# ViewModel Module - Quick Start Guide

## Installation
The ViewModel module is already integrated into your Absolute Client. No additional installation required.

## Quick Setup

### 1. Enable the Module
```
Press your module menu key → Navigate to RENDER → Enable "ViewModel"
```

### 2. Basic Configuration

#### Lower Your Main Hand
```
MainHand: ON
MH Y: -0.2
```

#### Center Your Weapon
```
MainHand: ON
MH X: 0.15
MH Z: -0.05
```

#### Smaller Offhand
```
OffHand: ON
OH Scale X: 0.6
OH Scale Y: 0.6
OH Scale Z: 0.6
```

## Common Presets

### Preset 1: "Quake Pro"
```
MH X: 0.0
MH Y: -0.4
MH Z: -0.2
MH Scale X: 0.8
MH Scale Y: 0.8
MH Scale Z: 0.8
```

### Preset 2: "Centered"
```
MH X: 0.2
MH Y: -0.1
MH Z: -0.15
MH Pitch: 5
```

### Preset 3: "Minimal"
```
MH Y: -0.5
MH Scale X: 0.5
MH Scale Y: 0.5
MH Scale Z: 0.5
```

### Preset 4: "Tilted Sword"
```
MH Pitch: 30
MH Yaw: -10
MH Roll: -20
```

## Settings Explained

### Translation (Position)
- **X**: Left (-) / Right (+)
- **Y**: Down (-) / Up (+)
- **Z**: Forward (-) / Backward (+)

### Rotation (Angle)
- **Pitch**: Up (-) / Down (+)
- **Yaw**: Left (-) / Right (+)
- **Roll**: Counter-clockwise (-) / Clockwise (+)

### Scale (Size)
- **< 1.0**: Smaller
- **= 1.0**: Normal
- **> 1.0**: Larger

## Tips & Tricks

1. **Start Small**: Make small adjustments (0.05-0.1) and test
2. **Use Symmetry**: For offhand, often mirror main hand values
3. **Test in Combat**: Some positions look good but affect gameplay
4. **Save Presets**: Write down your favorite configurations
5. **Reset if Needed**: Set all values to 0 (translation/rotation) or 1 (scale)

## Keyboard Shortcuts (if configured)
```
Toggle ViewModel: [Your keybind]
Reset Main Hand: [Set all MH values to default]
Reset Offhand: [Set all OH values to default]
```

## Troubleshooting

| Problem | Solution |
|---------|----------|
| Can't see hand | Reduce Y translation or increase scale |
| Hand too big | Reduce scale values below 1.0 |
| Weird rotation | Reset pitch/yaw/roll to 0 |
| Laggy | Disable "Modify Swing" |

## Advanced Usage

### Per-Weapon Configurations
While not built-in, you can manually switch between presets for different weapons:
1. Create a text file with your presets
2. Copy values when switching weapons
3. Consider using a macro tool for quick switching

### Animation Tweaking
```
Modify Swing: ON
Swing Speed: 1.5  (faster)
Swing Amount: 0.7 (less movement)
```

## Performance Notes
- **CPU Impact**: Negligible
- **FPS Impact**: < 1%
- **Recommended**: Keep enabled, disable only if issues occur

## Next Steps
1. Experiment with different values
2. Find your perfect viewmodel
3. Share your presets with the community
4. Check VIEWMODEL_MODULE_GUIDE.md for detailed documentation

## Support
If you encounter issues:
1. Check that the module is enabled
2. Verify MainHand/OffHand toggles are ON
3. Reset all values to default
4. Check console for errors
5. Report bugs with your configuration

---
**Note**: All transformations are client-side only and do not affect server-side gameplay.
