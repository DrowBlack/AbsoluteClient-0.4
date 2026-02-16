import os
import re

# Glass panel code template
GLASS_PANEL_TEMPLATE = """        // Glass panel background
        int colorInt = backgroundColor.getRGB();
        int alphaValue = (colorInt >> 24) & 0xFF;
        java.awt.Color base = new java.awt.Color(colorInt);
        java.awt.Color finalColor = new java.awt.Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {{
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, {x}, {y}, {width}, {height}, {radius}, 
                finalColor, 8.0f, 1.0f
            );
        }} catch (Exception e) {{
            RenderUtil.drawRoundedRect(context, {x}, {y}, {width}, {height}, {radius}, backgroundColor.getRGB());
        }}"""

# List of HUD module files
files = [
    "src/client/java/com/absolute/client/module/impl/hud/ArmorHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/CoordinatesHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/CpsCounterHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/DirectionHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/FpsHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/HotkeysHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/InventoryViewerHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/KeyStrokesHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/LagNotifierHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/PingHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/PotionEffectsHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/ReachDisplayHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/ServerBrandHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/SessionInfoHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/SpeedHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/TpsHudModule.java",
    "src/client/java/com/absolute/client/module/impl/hud/ComboCounterHudModule.java",
]

for filepath in files:
    if not os.path.exists(filepath):
        print(f"Skipping {filepath} - file not found")
        continue
    
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Skip if already has GlassRenderUtil
    if 'GlassRenderUtil.drawGlassRect' in content:
        print(f"Skipping {filepath} - already has glass panel")
        continue
    
    # Find RenderUtil.drawRoundedRect calls with backgroundColor
    # Pattern: RenderUtil.drawRoundedRect(context, x, y, width, height, radius, backgroundColor.getRGB());
    pattern = r'RenderUtil\.drawRoundedRect\(context,\s*([^,]+),\s*([^,]+),\s*([^,]+),\s*([^,]+),\s*([^,]+),\s*backgroundColor\.getRGB\(\)\);'
    
    def replace_with_glass(match):
        x_var = match.group(1).strip()
        y_var = match.group(2).strip()
        width_var = match.group(3).strip()
        height_var = match.group(4).strip()
        radius_var = match.group(5).strip()
        
        glass_code = GLASS_PANEL_TEMPLATE.format(
            x=x_var,
            y=y_var,
            width=width_var,
            height=height_var,
            radius=radius_var
        )
        
        return glass_code
    
    new_content = re.sub(pattern, replace_with_glass, content)
    
    if new_content != content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"✓ Fixed {filepath}")
    else:
        print(f"✗ No changes for {filepath}")

print("\nDone!")
