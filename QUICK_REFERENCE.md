# TargetESP - Quick Reference Card

## 🎯 What It Does
Renders glowing, rotating L-shaped corner brackets around players, creating a futuristic targeting reticle effect.

## 🚀 Quick Start
1. Enable: Client Menu → RENDER → TargetESP
2. Default settings work great out of the box
3. Customize colors and speed as desired

## ⚙️ Settings at a Glance

| Setting | Default | Range | Purpose |
|---------|---------|-------|---------|
| Color Mode | Static | 3 modes | How brackets are colored |
| Base Color | White | RGBA | Primary color |
| Rotation Speed | 1.5 | 0.0-5.0 | Spin speed |
| Scale | 1.2 | 0.5-3.0 | Size multiplier |
| Bloom Intensity | 2.0 | 1.0-5.0 | Glow layers |
| Thickness | 3.0 | 1.0-10.0 | Visual reference |
| Through Walls | true | bool | Render through blocks |

## 🎨 Color Modes

**Static** → Single solid color  
**RGB Chroma** → Rainbow animation  
**Health Based** → Green (full) to Red (low)

## 📊 Performance

**Excellent**: Bloom 1-2, Scale 1.0-1.5  
**Good**: Bloom 3, Scale 1.5-2.0  
**Lower**: Bloom 4-5, Scale 2.0+

## 🔧 Presets

### Combat
```
Mode: Health Based
Speed: 2.0
Scale: 1.5
Bloom: 3.0
```

### Stealth
```
Mode: Static (Gray, 50% alpha)
Speed: 0.5
Scale: 1.0
Bloom: 1.0
```

### Cinematic
```
Mode: RGB Chroma
Speed: 1.5
Scale: 1.8
Bloom: 5.0
```

## ✅ Rendering Compliance

✅ Uses VertexConsumer (modern)  
✅ Uses MatrixStack (correct)  
✅ Uses RenderLayer.getLines()  
✅ Includes normals (required)  
❌ NO GL11 (forbidden)  
❌ NO GlStateManager (forbidden)  
❌ NO DrawableHelper (removed)

## 📁 Files

**Module**: `src/client/java/com/absolute/client/module/impl/render/TargetESP.java`  
**Docs**: `docs/TargetESP_*.md`  
**Summary**: `TARGETESP_SUMMARY.md`

## 🐛 Troubleshooting

**Not visible?** → Increase scale/bloom  
**Too fast?** → Lower rotation speed  
**FPS drops?** → Reduce bloom intensity  
**Wrong color?** → Check color mode & alpha

## 💡 Pro Tips

- White color creates brightest glow
- Health-based mode great for PvP
- Lower bloom = better performance
- Scale 1.2 is sweet spot for visibility
- Through walls helps track targets

## 🔗 Related Modules

Works well with:
- EntityESP (bounding boxes)
- Tracers (direction lines)
- NameTags (identification)

---

**Version**: 1.0.0 | **MC**: 1.21.8 Fabric | **Status**: ✅ Ready
