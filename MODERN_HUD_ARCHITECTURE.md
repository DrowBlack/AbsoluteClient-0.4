# Modern HUD System Architecture

## System Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    Minecraft Client                          │
│  ┌───────────────────────────────────────────────────────┐  │
│  │              Fabric Mod Loader                        │  │
│  │  ┌─────────────────────────────────────────────────┐  │  │
│  │  │          Absolute Client                        │  │  │
│  │  │  ┌───────────────────────────────────────────┐  │  │  │
│  │  │  │      Modern HUD Overlay System            │  │  │  │
│  │  │  └───────────────────────────────────────────┘  │  │  │
│  │  └─────────────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

## Component Hierarchy

```
ModuleManager
    │
    ├── ModernHudOverlay (Global Settings)
    │   ├── Glass Effect Toggle
    │   ├── Blur Effect Toggle
    │   ├── Glow Effect Toggle
    │   ├── Smooth Font Toggle
    │   ├── Global Colors
    │   └── Animation Settings
    │
    ├── HotkeysHudModule
    │   ├── Keybind List
    │   ├── Title Bar
    │   └── Settings Panel
    │
    ├── FpsHudModule
    │   ├── FPS Counter
    │   ├── Performance Indicator
    │   └── Display Modes
    │
    ├── PotionEffectsHudModule (Enhanced)
    │   ├── Effect List
    │   ├── Duration Display
    │   └── Modern Mode
    │
    └── [Other HUD Modules...]
```

## Rendering Pipeline

```
Frame Start
    │
    ├─> HUD Editor Check
    │   ├─> If Editor: Show all enabled modules
    │   └─> If Game: Show only visible modules
    │
    ├─> For Each Module:
    │   │
    │   ├─> 1. Calculate Dimensions
    │   │   └─> Width, Height, Position
    │   │
    │   ├─> 2. Apply Animations
    │   │   ├─> Fade In/Out
    │   │   ├─> Smooth Values
    │   │   └─> Easing Functions
    │   │
    │   ├─> 3. Render Background
    │   │   ├─> Glow Layers (if enabled)
    │   │   ├─> Blur Simulation
    │   │   ├─> Glass Panel
    │   │   └─> Shine Overlay
    │   │
    │   ├─> 4. Render Border
    │   │   └─> Rounded Outline
    │   │
    │   ├─> 5. Render Content
    │   │   ├─> Icons/Indicators
    │   │   ├─> Text (Smooth Font)
    │   │   └─> Additional Elements
    │   │
    │   └─> 6. Apply Alpha/Fade
    │       └─> Final Color Adjustment
    │
    └─> Frame End
```

## Data Flow

```
User Input
    │
    ├─> Keyboard/Mouse Events
    │   │
    │   ├─> HUD Editor
    │   │   ├─> Drag Module
    │   │   ├─> Click Settings
    │   │   └─> Toggle Module
    │   │
    │   └─> Module Keybinds
    │       └─> Toggle Module
    │
    ├─> Game Events
    │   │
    │   ├─> Tick Event
    │   │   ├─> Update Values
    │   │   ├─> Animate Elements
    │   │   └─> Check Conditions
    │   │
    │   └─> Render Event
    │       ├─> Calculate Layout
    │       ├─> Render Graphics
    │       └─> Draw Text
    │
    └─> Settings Changes
        ├─> Update Colors
        ├─> Toggle Effects
        └─> Adjust Values
```

## Class Relationships

```
Module (Abstract)
    │
    ├─ implements: Tickable, Renderable
    │
    └─ extended by:
        │
        ├─ ModernHudOverlay
        │   └─ provides: Global Settings
        │
        ├─ HotkeysHudModule
        │   ├─ uses: RenderUtil
        │   ├─ uses: SmoothFontRenderer
        │   └─ uses: ModuleManager
        │
        ├─ FpsHudModule
        │   ├─ uses: RenderUtil
        │   ├─ uses: SmoothFontRenderer
        │   └─ uses: MinecraftClient
        │
        └─ PotionEffectsHudModule
            ├─ uses: RenderUtil
            └─ uses: StatusEffectInstance

RenderUtil (Static)
    │
    ├─ drawRoundedRect()
    ├─ drawGlassRect()
    ├─ drawBlurredRect()
    ├─ drawFrostedGlassPanel()
    ├─ drawGlow()
    └─ drawGradientRoundedRect()

SmoothFontRenderer (Singleton)
    │
    ├─ drawString()
    ├─ drawCenteredString()
    ├─ drawRightAlignedString()
    ├─ drawGradientString()
    ├─ drawStringWithOutline()
    └─ drawFadedString()
```

## Settings System

```
Module
    │
    ├─ ColorSetting
    │   ├─ Background Color
    │   ├─ Text Color
    │   └─ Accent Color
    │
    ├─ BooleanSetting
    │   ├─ Enable Glow
    │   ├─ Show Title
    │   └─ Smooth Values
    │
    ├─ NumberSetting
    │   ├─ Opacity (0.0-1.0)
    │   ├─ Corner Radius (4-20)
    │   └─ Animation Speed (0.05-0.5)
    │
    └─ ModeSetting
        └─ Display Mode
            ├─ Modern
            ├─ Compact
            └─ Minimal
```

## File Structure

```
AbsoluteClient/
│
├── src/client/java/com/absolute/client/
│   │
│   ├── module/
│   │   ├── ModuleManager.java
│   │   ├── Module.java
│   │   ├── Category.java
│   │   │
│   │   └── impl/
│   │       └── hud/
│   │           ├── ModernHudOverlay.java       [NEW]
│   │           ├── HotkeysHudModule.java       [NEW]
│   │           ├── FpsHudModule.java           [NEW]
│   │           ├── PotionEffectsHudModule.java [ENHANCED]
│   │           ├── TargetHudModule.java
│   │           ├── CoordinatesHudModule.java
│   │           └── [Other HUD Modules...]
│   │
│   ├── util/
│   │   ├── RenderUtil.java                     [ENHANCED]
│   │   ├── SmoothFontRenderer.java             [NEW]
│   │   ├── AnimationUtil.java
│   │   └── FontRenderer.java
│   │
│   ├── hud/
│   │   └── core/
│   │       └── HudEditorScreen.java
│   │
│   └── settings/
│       ├── Setting.java
│       ├── ColorSetting.java
│       ├── BooleanSetting.java
│       ├── NumberSetting.java
│       └── ModeSetting.java
│
└── Documentation/
    ├── MODERN_HUD_GUIDE.md                     [NEW]
    ├── MODERN_HUD_QUICK_REFERENCE.md           [NEW]
    ├── MODERN_HUD_SUMMARY.md                   [NEW]
    ├── MODERN_HUD_ARCHITECTURE.md              [NEW]
    └── EXAMPLE_MODERN_HUD_MODULE.java          [NEW]
```

## Rendering Layers (Z-Order)

```
Layer 10: Glow Effects (Outermost)
    │
Layer 9: Blur Simulation Layers
    │
Layer 8: Main Background
    │
Layer 7: Gradient Overlays
    │
Layer 6: Shine Effects
    │
Layer 5: Border Outlines
    │
Layer 4: Icons and Indicators
    │
Layer 3: Text Content
    │
Layer 2: Tooltips (if any)
    │
Layer 1: Cursor (Topmost)
```

## Color Palette Structure

```
Primary Colors
├── Background: 0xE0000000 (Dark translucent)
├── Accent:     0xFF6C63FF (Vibrant purple)
└── Text:       0xFFFFFFFF (White)

Secondary Colors
├── Border:     0x606C63FF (Semi-transparent accent)
├── Glow:       0x406C63FF (Very transparent accent)
└── Shine:      0x30FFFFFF (Semi-transparent white)

Status Colors
├── Good:       0xFF00FF00 (Green)
├── Warning:    0xFFFFFF00 (Yellow)
├── Error:      0xFFFF0000 (Red)
└── Info:       0xFF00FFFF (Cyan)

Transparency Levels
├── Opaque:     0xFF (100%)
├── High:       0xE0 (88%)
├── Medium:     0x88 (53%)
├── Low:        0x40 (25%)
└── Very Low:   0x20 (13%)
```

## Animation State Machine

```
Module State
    │
    ├─> Disabled
    │   └─> fadeOut() → Hidden
    │
    ├─> Enabling
    │   ├─> fadeIn()
    │   └─> → Enabled
    │
    ├─> Enabled
    │   ├─> updateValues()
    │   ├─> animate()
    │   └─> render()
    │
    └─> Disabling
        ├─> fadeOut()
        └─> → Disabled

Animation Types
    │
    ├─> Fade
    │   ├─> Linear
    │   ├─> EaseIn
    │   └─> EaseOut
    │
    ├─> Slide
    │   ├─> FromLeft
    │   ├─> FromRight
    │   └─> FromTop
    │
    ├─> Scale
    │   ├─> Grow
    │   └─> Shrink
    │
    └─> Bounce
        └─> Elastic
```

## Event Flow

```
Game Tick (20 TPS)
    │
    ├─> ClientTickEvents.END_CLIENT_TICK
    │   │
    │   └─> For Each Module:
    │       ├─> onTick()
    │       │   ├─> Update Values
    │       │   ├─> Check Conditions
    │       │   └─> Animate Properties
    │       │
    │       └─> If Enabled:
    │           └─> Execute Module Logic

Render Frame (Variable FPS)
    │
    ├─> HudRenderCallback.EVENT
    │   │
    │   └─> For Each HUD Module:
    │       ├─> Calculate Position
    │       ├─> Apply Animations
    │       ├─> Render Background
    │       ├─> Render Content
    │       └─> Apply Effects

User Input
    │
    ├─> KeyPressed
    │   ├─> Check Module Keybinds
    │   └─> Toggle Module
    │
    ├─> MouseClicked (HUD Editor)
    │   ├─> Check Module Bounds
    │   ├─> Start Drag
    │   └─> Open Settings
    │
    └─> MouseDragged (HUD Editor)
        ├─> Update Position
        └─> Render Preview
```

## Memory Layout

```
ModuleManager (Singleton)
    │
    ├─> List<Module> modules
    │   │
    │   └─> Each Module:
    │       ├─> Settings (4-12 objects)
    │       ├─> Position (2 ints)
    │       ├─> Animation State (3-5 floats)
    │       └─> Cached Values (varies)
    │
    └─> Event Listeners
        ├─> Tick Listener
        ├─> Render Listener
        └─> Input Listener

Estimated Memory per Module: ~2-5 KB
Total for 25 HUD Modules: ~50-125 KB
```

## Performance Characteristics

```
Rendering Performance
    │
    ├─> Background Layers: O(n) where n = glow layers (8)
    ├─> Rounded Rectangles: O(r) where r = corner radius
    ├─> Text Rendering: O(c) where c = character count
    └─> Total per Module: ~0.1-0.5ms @ 60 FPS

Animation Performance
    │
    ├─> Value Interpolation: O(1) per value
    ├─> Easing Functions: O(1) per call
    └─> Total per Module: ~0.01-0.05ms @ 20 TPS

Memory Performance
    │
    ├─> No allocations in render loop
    ├─> Cached calculations
    └─> Minimal GC pressure
```

## Integration Points

```
Minecraft Client
    │
    ├─> DrawContext
    │   └─> Used by: All render methods
    │
    ├─> TextRenderer
    │   └─> Used by: SmoothFontRenderer
    │
    ├─> MinecraftClient
    │   ├─> player
    │   ├─> world
    │   └─> currentScreen
    │
    └─> Fabric API
        ├─> ClientTickEvents
        ├─> HudRenderCallback
        └─> KeyBindingHelper

Absolute Client
    │
    ├─> ModuleManager
    │   ├─> Module Registration
    │   └─> Event Distribution
    │
    ├─> Settings System
    │   ├─> Save/Load
    │   └─> UI Integration
    │
    └─> HUD Editor
        ├─> Drag & Drop
        └─> Settings Panel
```

## Extension Points

```
Creating New Modules
    │
    ├─> 1. Extend Module class
    ├─> 2. Add to Category.HUD
    ├─> 3. Implement render()
    ├─> 4. Add settings
    ├─> 5. Register in ModuleManager
    └─> 6. Test in HUD Editor

Adding New Effects
    │
    ├─> 1. Add method to RenderUtil
    ├─> 2. Document parameters
    ├─> 3. Optimize rendering
    └─> 4. Add to examples

Custom Animations
    │
    ├─> 1. Add easing function
    ├─> 2. Implement in onTick()
    ├─> 3. Apply in render()
    └─> 4. Add settings toggle
```

---

This architecture provides a solid foundation for modern HUD development with clear separation of concerns, efficient rendering, and easy extensibility.
