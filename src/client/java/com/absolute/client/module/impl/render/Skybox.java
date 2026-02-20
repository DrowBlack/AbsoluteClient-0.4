package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.util.math.Vec3d;

/**
 * Skybox Module - Minecraft 1.21.8 Fabric
 * 
 * Advanced sky customization with color picker and shader effects.
 * Features animated gradients, pulsing, rainbow effects, and more.
 */
public class Skybox extends Module {
    
    // Singleton instance for mixin access
    private static Skybox instance;
    
    // Shader effect modes
    private final ModeSetting shaderMode = new ModeSetting("Shader Mode", "Static", 
        "Static", "Rainbow", "Pulse", "Gradient", "Wave", "Aurora", "Sunset Cycle", "Vaporwave",
        "Spiral", "Matrix Rain", "Starfield", "Plasma", "Fire", "Galaxy Spin", "Kaleidoscope", "Nebula");
    
    // Color picker for static/base color
    private final ColorSetting skyColor = new ColorSetting("Sky Color", 0xFF8AB4FF); // Light blue default
    private final ColorSetting gradientColor = new ColorSetting("Gradient Color", 0xFFFF6B9D); // Pink for gradient
    
    // Shader effect settings
    private final NumberSetting effectSpeed = new NumberSetting("Effect Speed", 1.0, 0.1, 5.0, 0.1);
    private final NumberSetting effectIntensity = new NumberSetting("Effect Intensity", 1.0, 0.1, 2.0, 0.1);
    private final BooleanSetting smoothTransition = new BooleanSetting("Smooth Transition", true);
    
    // Feature toggles
    private final BooleanSetting customSkyColor = new BooleanSetting("Custom Sky Color", true);
    private final BooleanSetting customFogColor = new BooleanSetting("Custom Fog Color", false);
    private final BooleanSetting matchFogToSky = new BooleanSetting("Match Fog to Sky", true);
    
    // Fog-specific color
    private final ColorSetting fogColor = new ColorSetting("Fog Color", 0xFF8AB4FF);
    
    // Animation state
    private long startTime = System.currentTimeMillis();
    private float animationProgress = 0.0f;
    
    public Skybox() {
        super("Skybox", "Advanced sky customization with shader effects", Category.RENDER, 0);
        
        // Register settings
        addSetting(customSkyColor);
        addSetting(shaderMode);
        addSetting(skyColor);
        addSetting(gradientColor);
        addSetting(effectSpeed);
        addSetting(effectIntensity);
        addSetting(smoothTransition);
        addSetting(customFogColor);
        addSetting(matchFogToSky);
        addSetting(fogColor);
        
        // Set visibility conditions
        skyColor.setVisible(() -> customSkyColor.getValue() && 
            (shaderMode.getValue().equals("Static") || 
             shaderMode.getValue().equals("Pulse") ||
             shaderMode.getValue().equals("Wave")));
        
        gradientColor.setVisible(() -> customSkyColor.getValue() && 
            shaderMode.getValue().equals("Gradient"));
        
        effectSpeed.setVisible(() -> customSkyColor.getValue() && 
            !shaderMode.getValue().equals("Static"));
        
        effectIntensity.setVisible(() -> customSkyColor.getValue() && 
            (shaderMode.getValue().equals("Pulse") || 
             shaderMode.getValue().equals("Wave") ||
             shaderMode.getValue().equals("Aurora")));
        
        smoothTransition.setVisible(() -> customSkyColor.getValue() && 
            !shaderMode.getValue().equals("Static"));
        
        matchFogToSky.setVisible(() -> customFogColor.getValue());
        fogColor.setVisible(() -> customFogColor.getValue() && !matchFogToSky.getValue());
        
        // Set singleton instance
        instance = this;
    }
    
    /**
     * Get singleton instance for mixin access
     */
    public static Skybox getInstance() {
        return instance;
    }
    
    /**
     * Check if custom sky color is enabled
     */
    public boolean isCustomSkyEnabled() {
        return isEnabled() && customSkyColor.getValue();
    }
    
    /**
     * Check if custom fog color is enabled
     */
    public boolean isCustomFogEnabled() {
        return isEnabled() && customFogColor.getValue();
    }
    
    /**
     * Get animated sky color based on shader mode
     */
    public int getSkyColorInt() {
        if (!isCustomSkyEnabled()) {
            return 0xFF8AB4FF; // Default light blue
        }
        
        String mode = shaderMode.getValue();
        long currentTime = System.currentTimeMillis();
        float time = (currentTime - startTime) / 1000.0f;
        float speed = effectSpeed.getValue().floatValue();
        float intensity = effectIntensity.getValue().floatValue();
        
        // Get camera position for position-based effects
        float posX = 0.0f;
        float posZ = 0.0f;
        if (mc.player != null) {
            posX = (float) mc.player.getX();
            posZ = (float) mc.player.getZ();
        }
        
        switch (mode) {
            case "Rainbow":
                return getRainbowColor(time * speed);
                
            case "Pulse":
                return getPulseColor(time * speed, intensity);
                
            case "Gradient":
                return getGradientColor(time * speed);
                
            case "Wave":
                return getWaveColor(time * speed, intensity);
                
            case "Aurora":
                return getAuroraColor(time * speed, intensity);
                
            case "Sunset Cycle":
                return getSunsetCycleColor(time * speed);
                
            case "Vaporwave":
                return getVaporwaveColor(time * speed);
                
            case "Spiral":
                return getSpiralColor(time * speed, posX, posZ, intensity);
                
            case "Matrix Rain":
                return getMatrixRainColor(time * speed, posX, posZ, intensity);
                
            case "Starfield":
                return getStarfieldColor(time * speed, posX, posZ, intensity);
                
            case "Plasma":
                return getPlasmaColor(time * speed, posX, posZ, intensity);
                
            case "Fire":
                return getFireColor(time * speed, posX, posZ, intensity);
                
            case "Galaxy Spin":
                return getGalaxySpinColor(time * speed, posX, posZ, intensity);
                
            case "Kaleidoscope":
                return getKaleidoscopeColor(time * speed, posX, posZ, intensity);
                
            case "Nebula":
                return getNebulaColor(time * speed, posX, posZ, intensity);
                
            case "Static":
            default:
                return (255 << 24) | (skyColor.getValue() & 0x00FFFFFF);
        }
    }
    
    /**
     * Rainbow effect - cycles through all colors
     */
    private int getRainbowColor(float time) {
        float hue = (time % 6.0f) / 6.0f;
        int rgb = java.awt.Color.HSBtoRGB(hue, 1.0f, 1.0f);
        return (255 << 24) | (rgb & 0x00FFFFFF);
    }
    
    /**
     * Pulse effect - base color pulsing brightness
     */
    private int getPulseColor(float time, float intensity) {
        int baseColor = skyColor.getValue();
        float pulse = (float) (Math.sin(time) * 0.3 * intensity + 0.7);
        
        int r = (int) (((baseColor >> 16) & 0xFF) * pulse);
        int g = (int) (((baseColor >> 8) & 0xFF) * pulse);
        int b = (int) ((baseColor & 0xFF) * pulse);
        
        r = Math.min(255, Math.max(0, r));
        g = Math.min(255, Math.max(0, g));
        b = Math.min(255, Math.max(0, b));
        
        return (255 << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Gradient effect - smooth transition between two colors
     */
    private int getGradientColor(float time) {
        int color1 = skyColor.getValue();
        int color2 = gradientColor.getValue();
        
        float t = (float) (Math.sin(time) * 0.5 + 0.5); // 0.0 to 1.0
        
        if (smoothTransition.getValue()) {
            // Smooth interpolation
            t = t * t * (3.0f - 2.0f * t); // Smoothstep
        }
        
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;
        
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;
        
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        
        return (255 << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Wave effect - color waves across the sky
     */
    private int getWaveColor(float time, float intensity) {
        int baseColor = skyColor.getValue();
        
        float wave = (float) (Math.sin(time * 2.0) * 0.2 * intensity);
        
        int r = (int) (((baseColor >> 16) & 0xFF) * (1.0 + wave));
        int g = (int) (((baseColor >> 8) & 0xFF) * (1.0 - wave * 0.5));
        int b = (int) ((baseColor & 0xFF) * (1.0 + wave * 0.5));
        
        r = Math.min(255, Math.max(0, r));
        g = Math.min(255, Math.max(0, g));
        b = Math.min(255, Math.max(0, b));
        
        return (255 << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Aurora effect - northern lights style
     */
    private int getAuroraColor(float time, float intensity) {
        float wave1 = (float) Math.sin(time * 0.5) * 0.5f + 0.5f;
        float wave2 = (float) Math.sin(time * 0.7 + 1.0) * 0.5f + 0.5f;
        float wave3 = (float) Math.sin(time * 0.3 + 2.0) * 0.5f + 0.5f;
        
        int r = (int) (50 + wave1 * 100 * intensity);
        int g = (int) (150 + wave2 * 105 * intensity);
        int b = (int) (100 + wave3 * 155 * intensity);
        
        r = Math.min(255, Math.max(0, r));
        g = Math.min(255, Math.max(0, g));
        b = Math.min(255, Math.max(0, b));
        
        return (255 << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Sunset Cycle effect - simulates day/night cycle
     */
    private int getSunsetCycleColor(float time) {
        float cycle = (time % 10.0f) / 10.0f; // 10 second cycle
        
        int r, g, b;
        
        if (cycle < 0.25f) { // Dawn
            float t = cycle / 0.25f;
            r = (int) (50 + t * 205);
            g = (int) (50 + t * 150);
            b = (int) (100 + t * 155);
        } else if (cycle < 0.5f) { // Day
            float t = (cycle - 0.25f) / 0.25f;
            r = (int) (255 - t * 117);
            g = (int) (200 - t * 20);
            b = 255;
        } else if (cycle < 0.75f) { // Sunset
            float t = (cycle - 0.5f) / 0.25f;
            r = (int) (138 + t * 117);
            g = (int) (180 - t * 100);
            b = (int) (255 - t * 175);
        } else { // Night
            float t = (cycle - 0.75f) / 0.25f;
            r = (int) (255 - t * 205);
            g = (int) (80 - t * 30);
            b = (int) (80 - t * 30);
        }
        
        r = Math.min(255, Math.max(0, r));
        g = Math.min(255, Math.max(0, g));
        b = Math.min(255, Math.max(0, b));
        
        return (255 << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Vaporwave effect - aesthetic pink/purple/cyan
     */
    private int getVaporwaveColor(float time) {
        float cycle = (time % 8.0f) / 8.0f;
        
        int r, g, b;
        
        if (cycle < 0.33f) { // Pink
            float t = cycle / 0.33f;
            r = 255;
            g = (int) (102 + t * 100);
            b = (int) (204 - t * 70);
        } else if (cycle < 0.66f) { // Purple
            float t = (cycle - 0.33f) / 0.33f;
            r = (int) (255 - t * 102);
            g = (int) (202 - t * 102);
            b = (int) (134 + t * 70);
        } else { // Cyan
            float t = (cycle - 0.66f) / 0.34f;
            r = (int) (153 - t * 102);
            g = (int) (100 + t * 102);
            b = 204;
        }
        
        r = Math.min(255, Math.max(0, r));
        g = Math.min(255, Math.max(0, g));
        b = Math.min(255, Math.max(0, b));
        
        return (255 << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Spiral effect - rotating spiral pattern
     */
    private int getSpiralColor(float time, float posX, float posZ, float intensity) {
        // Create spiral based on position and time
        float angle = (float) Math.atan2(posZ, posX);
        float distance = (float) Math.sqrt(posX * posX + posZ * posZ);
        
        float spiral = (angle + distance * 0.1f - time * 2.0f) % (float) (Math.PI * 2);
        float brightness = (float) (Math.sin(spiral * 3.0) * 0.5 + 0.5) * intensity;
        
        int baseColor = skyColor.getValue();
        int r = (int) (((baseColor >> 16) & 0xFF) * (0.5f + brightness * 0.5f));
        int g = (int) (((baseColor >> 8) & 0xFF) * (0.5f + brightness * 0.5f));
        int b = (int) ((baseColor & 0xFF) * (0.5f + brightness * 0.5f));
        
        r = Math.min(255, Math.max(0, r));
        g = Math.min(255, Math.max(0, g));
        b = Math.min(255, Math.max(0, b));
        
        return (255 << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Matrix Rain effect - digital rain like The Matrix
     */
    private int getMatrixRainColor(float time, float posX, float posZ, float intensity) {
        // Create falling digital rain effect
        float rain = (float) Math.sin(posX * 0.5f + time * 3.0f) * 
                     (float) Math.cos(posZ * 0.5f - time * 2.0f);
        rain = rain * 0.5f + 0.5f; // Normalize to 0-1
        
        // Green matrix color with varying brightness
        int green = (int) (100 + rain * 155 * intensity);
        int red = (int) (rain * 50);
        int blue = (int) (rain * 50);
        
        green = Math.min(255, Math.max(0, green));
        red = Math.min(255, Math.max(0, red));
        blue = Math.min(255, Math.max(0, blue));
        
        return (255 << 24) | (red << 16) | (green << 8) | blue;
    }
    
    /**
     * Starfield effect - moving stars in space
     */
    private int getStarfieldColor(float time, float posX, float posZ, float intensity) {
        // Create star-like points that move
        float star1 = (float) Math.sin(posX * 0.3f + time) * (float) Math.cos(posZ * 0.3f + time);
        float star2 = (float) Math.sin(posX * 0.5f - time * 0.7f) * (float) Math.cos(posZ * 0.5f - time * 0.7f);
        float star3 = (float) Math.sin(posX * 0.7f + time * 1.3f) * (float) Math.cos(posZ * 0.7f + time * 1.3f);
        
        float stars = (star1 + star2 + star3) / 3.0f;
        stars = stars * 0.5f + 0.5f; // Normalize
        
        // Dark blue background with white stars
        int r = (int) (10 + stars * 245 * intensity);
        int g = (int) (10 + stars * 245 * intensity);
        int b = (int) (30 + stars * 225 * intensity);
        
        r = Math.min(255, Math.max(0, r));
        g = Math.min(255, Math.max(0, g));
        b = Math.min(255, Math.max(0, b));
        
        return (255 << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Plasma effect - organic flowing plasma
     */
    private int getPlasmaColor(float time, float posX, float posZ, float intensity) {
        // Multi-layered sine waves create plasma effect
        float plasma = (float) (
            Math.sin(posX * 0.1f + time) +
            Math.sin(posZ * 0.1f + time * 1.3f) +
            Math.sin((posX + posZ) * 0.1f + time * 0.7f) +
            Math.sin(Math.sqrt(posX * posX + posZ * posZ) * 0.1f + time * 1.5f)
        ) / 4.0f;
        
        plasma = plasma * 0.5f + 0.5f; // Normalize to 0-1
        
        // Convert to RGB with hue shift
        float hue = plasma + time * 0.1f;
        hue = hue - (float) Math.floor(hue); // Keep in 0-1 range
        
        int rgb = java.awt.Color.HSBtoRGB(hue, 1.0f, 0.5f + plasma * 0.5f * intensity);
        return (255 << 24) | (rgb & 0x00FFFFFF);
    }
    
    /**
     * Fire effect - burning flames
     */
    private int getFireColor(float time, float posX, float posZ, float intensity) {
        // Create flickering fire effect
        float fire = (float) (
            Math.sin(posX * 0.2f + time * 3.0f) * 0.5f +
            Math.sin(posZ * 0.3f + time * 2.5f) * 0.3f +
            Math.sin(time * 4.0f) * 0.2f
        );
        fire = fire * 0.5f + 0.5f; // Normalize
        
        // Fire colors: red to orange to yellow
        int r = 255;
        int g = (int) (fire * 200 * intensity);
        int b = (int) (fire * fire * 100 * intensity);
        
        r = Math.min(255, Math.max(0, r));
        g = Math.min(255, Math.max(0, g));
        b = Math.min(255, Math.max(0, b));
        
        return (255 << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Galaxy Spin effect - rotating galaxy with arms
     */
    private int getGalaxySpinColor(float time, float posX, float posZ, float intensity) {
        // Create spiral galaxy effect
        float angle = (float) Math.atan2(posZ, posX);
        float distance = (float) Math.sqrt(posX * posX + posZ * posZ);
        
        // Spiral arms
        float spiral = (float) Math.sin(angle * 3.0f - distance * 0.05f + time * 0.5f);
        spiral = spiral * 0.5f + 0.5f;
        
        // Galaxy core brightness
        float core = 1.0f / (1.0f + distance * 0.01f);
        
        float brightness = (spiral * 0.7f + core * 0.3f) * intensity;
        
        // Purple/blue galaxy colors
        int r = (int) (100 + brightness * 155);
        int g = (int) (50 + brightness * 100);
        int b = (int) (150 + brightness * 105);
        
        r = Math.min(255, Math.max(0, r));
        g = Math.min(255, Math.max(0, g));
        b = Math.min(255, Math.max(0, b));
        
        return (255 << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Kaleidoscope effect - symmetric rotating patterns
     */
    private int getKaleidoscopeColor(float time, float posX, float posZ, float intensity) {
        // Create kaleidoscope symmetry
        float angle = (float) Math.atan2(posZ, posX);
        float distance = (float) Math.sqrt(posX * posX + posZ * posZ);
        
        // 6-fold symmetry
        float symmetry = (float) Math.abs(Math.sin(angle * 6.0f + time));
        
        // Radial pattern
        float radial = (float) Math.sin(distance * 0.1f - time);
        
        float pattern = (symmetry + radial) * 0.5f * intensity;
        
        // Rainbow colors based on angle
        float hue = (angle / (float) (Math.PI * 2) + time * 0.1f) % 1.0f;
        int rgb = java.awt.Color.HSBtoRGB(hue, 1.0f, 0.5f + pattern * 0.5f);
        
        return (255 << 24) | (rgb & 0x00FFFFFF);
    }
    
    /**
     * Nebula effect - cosmic gas clouds
     */
    private int getNebulaColor(float time, float posX, float posZ, float intensity) {
        // Multi-layered noise for nebula clouds
        float cloud1 = (float) Math.sin(posX * 0.05f + time * 0.3f) * 
                       (float) Math.cos(posZ * 0.05f + time * 0.2f);
        float cloud2 = (float) Math.sin(posX * 0.08f - time * 0.4f) * 
                       (float) Math.cos(posZ * 0.08f - time * 0.3f);
        float cloud3 = (float) Math.sin(posX * 0.03f + time * 0.5f) * 
                       (float) Math.cos(posZ * 0.03f + time * 0.4f);
        
        float nebula = (cloud1 + cloud2 + cloud3) / 3.0f;
        nebula = nebula * 0.5f + 0.5f; // Normalize
        
        // Nebula colors: purple, pink, blue
        int r = (int) (100 + nebula * 155 * intensity);
        int g = (int) (50 + nebula * 100 * intensity);
        int b = (int) (150 + nebula * 105 * intensity);
        
        // Add some pink tint
        r = (int) (r + Math.sin(time + nebula * 3.0f) * 50);
        
        r = Math.min(255, Math.max(0, r));
        g = Math.min(255, Math.max(0, g));
        b = Math.min(255, Math.max(0, b));
        
        return (255 << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Get fog color as int (ARGB format)
     */
    public int getFogColorInt() {
        if (matchFogToSky.getValue()) {
            return getSkyColorInt();
        }
        int color = fogColor.getValue();
        return (255 << 24) | (color & 0x00FFFFFF);
    }
    
    /**
     * Legacy methods for compatibility
     */
    public float getRed() {
        int color = getSkyColorInt();
        return ((color >> 16) & 0xFF) / 255.0f;
    }
    
    public float getGreen() {
        int color = getSkyColorInt();
        return ((color >> 8) & 0xFF) / 255.0f;
    }
    
    public float getBlue() {
        int color = getSkyColorInt();
        return (color & 0xFF) / 255.0f;
    }
    
    public float getFogRed() {
        int color = getFogColorInt();
        return ((color >> 16) & 0xFF) / 255.0f;
    }
    
    public float getFogGreen() {
        int color = getFogColorInt();
        return ((color >> 8) & 0xFF) / 255.0f;
    }
    
    public float getFogBlue() {
        int color = getFogColorInt();
        return (color & 0xFF) / 255.0f;
    }
    
    public Vec3d getSkyColor() {
        return new Vec3d(getRed(), getGreen(), getBlue());
    }
    
    public Vec3d getFogColor() {
        return new Vec3d(getFogRed(), getFogGreen(), getFogBlue());
    }
    
    @Override
    public void onEnable() {
        super.onEnable();
        startTime = System.currentTimeMillis();
    }
    
    @Override
    public void onDisable() {
        super.onDisable();
    }
}
