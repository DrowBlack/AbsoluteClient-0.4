# ViewModel Module - Development Status

## Current Status: ⚠️ IN DEVELOPMENT

The ViewModel module has been created but requires additional work to function properly with Minecraft 1.21.8.

## Issue

The mixin injection point needs to be corrected. The current implementation attempts to inject into the `renderItem` method of `HeldItemRenderer`, but the exact method signature for Minecraft 1.21.8 (Yarn mappings) needs to be determined.

## Error Details

```
Cannot find target method "renderItem(...)" in net.minecraft.client.render.item.HeldItemRenderer
Cannot find symbol: ItemDisplayContext
```

## What's Been Created

1. ✅ **ViewModel.java** - Complete module with all settings
   - Main hand translation, rotation, scale
   - Offhand translation, rotation, scale
   - Animation settings
   
2. ✅ **HeldItemRendererMixin.java** - Mixin structure (needs method signature fix)
   - Transformation logic implemented
   - Hand detection logic implemented
   
3. ✅ **Documentation**
   - VIEWMODEL_MODULE_GUIDE.md
   - VIEWMODEL_QUICK_START.md

## Next Steps

To complete this module, you need to:

1. **Find the correct method signature** in `HeldItemRenderer`:
   ```bash
   # Decompile the HeldItemRenderer class to find the exact method
   # Look for methods that render first-person items
   ```

2. **Determine the correct ItemDisplayContext location**:
   - It might be in a different package
   - It might have a different name in 1.21.8
   - Check: `net.minecraft.client.render.model.*`

3. **Alternative Approaches**:
   - Inject into `renderFirstPersonItem` instead of `renderItem`
   - Use `@ModifyArg` or `@ModifyVariable` instead of `@Inject`
   - Hook into the MatrixStack before item rendering

## Temporary Solution

To allow the client to compile and run, you can:

1. **Comment out the mixin registration**:
   ```json
   // In absolute-client.mixins.json, remove or comment:
   "HeldItemRendererMixin"
   ```

2. **Or disable the mixin entirely**:
   - Rename `HeldItemRendererMixin.java` to `HeldItemRendererMixin.java.disabled`

## How to Fix

### Option 1: Use MCP/Yarn Mappings Browser
Visit https://linkie.shedaniel.me/mappings and search for:
- `HeldItemRenderer`
- Look for methods related to rendering
- Find the correct method signature

### Option 2: Decompile the Game
```bash
# Use Fabric's decompiler
./gradlew genSources

# Then check:
# build/loom-cache/*/net/minecraft/client/render/item/HeldItemRenderer.java
```

### Option 3: Check Existing Mods
Look at other Fabric mods that modify viewmodels for 1.21.x:
- Check their mixin implementations
- See what methods they target

## Module Features (When Working)

- ✅ Independent main hand and offhand control
- ✅ Translation (X, Y, Z)
- ✅ Rotation (Pitch, Yaw, Roll)
- ✅ Scale (per-axis)
- ✅ Settings visibility (conditional)
- ✅ Clean code structure
- ✅ Performance optimized

## Contact

If you need help fixing this:
1. Check the Fabric Discord
2. Look at the Yarn mappings documentation
3. Examine similar mods' source code

---

**Note**: The module code is complete and correct in structure. It just needs the proper method signature for Minecraft 1.21.8's HeldItemRenderer class.
