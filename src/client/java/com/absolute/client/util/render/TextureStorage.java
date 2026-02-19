package com.absolute.client.util.render;

import net.minecraft.util.Identifier;

public final class TextureStorage {
    // Particle textures from thunderhack namespace
    public static final Identifier star = Identifier.of("thunderhack", "textures/particles/star.png");
    public static final Identifier heart = Identifier.of("thunderhack", "textures/particles/heart.png");
    public static final Identifier firefly = Identifier.of("thunderhack", "textures/particles/firefly.png");
    public static final Identifier bubble = Identifier.of("thunderhack", "textures/particles/hitbubble.png");
    public static final Identifier default_circle = Identifier.of("thunderhack", "textures/particles/circle.png");
    public static final Identifier snowflake = Identifier.of("thunderhack", "textures/particles/snowflake.png");
    public static final Identifier dollar = Identifier.of("thunderhack", "textures/particles/dollar.png");
    
    // HUD textures
    public static final Identifier capture = Identifier.of("absolute", "textures/hud/elements/capture.png");
    
    // TargetESP textures
    public static final Identifier quadstapple = Identifier.of("absoluteclient", "modules/targetesp/quadstapple.png");
    public static final Identifier trianglestapple = Identifier.of("absoluteclient", "modules/targetesp/trianglestapple.png");
}

