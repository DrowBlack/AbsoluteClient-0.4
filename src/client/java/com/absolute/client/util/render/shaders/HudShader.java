package com.absolute.client.util.render.shaders;

import net.minecraft.client.MinecraftClient;
import java.awt.Color;

public class HudShader extends GlShader {

    public static HudShader INSTANCE;

    public HudShader() {
        super("hudshader.fsh");
        INSTANCE = this;
        System.out.println("HudShader initialized! Program ID: " + this.programId);
    }

    public void setParameters(float x, float y, float width, float height, float radius, Color color) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float s = (float) mc.getWindow().getScaleFactor();
        
        setUniform1f("radius", radius * s);
        setUniform2f("uLocation", x * s, -y * s + mc.getWindow().getScaledHeight() * s - height * s);
        setUniform2f("uSize", width * s, height * s);

        Color c1 = color;
        Color c2 = color;
        Color c3 = color;
        Color c4 = color;

        setUniform4f("color1", c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, color.getAlpha() / 255f);
        setUniform4f("color2", c2.getRed() / 255f, c2.getGreen() / 255f, c2.getBlue() / 255f, color.getAlpha() / 255f);
        setUniform4f("color3", c3.getRed() / 255f, c3.getGreen() / 255f, c3.getBlue() / 255f, color.getAlpha() / 255f);
        setUniform4f("color4", c4.getRed() / 255f, c4.getGreen() / 255f, c4.getBlue() / 255f, color.getAlpha() / 255f);
        
        setUniform1f("blend", 1.0f);
        setUniform1f("outline", 0.0f); // Default no outline
        setUniform1f("glow", 0.0f);    // Default no glow
        setUniform1f("alpha", 1.0f);
    }
    
    public void setParameters(float x, float y, float width, float height, float radius, Color c1, Color c2, Color c3, Color c4) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float s = (float) mc.getWindow().getScaleFactor();
        
        setUniform1f("radius", radius * s);
        setUniform2f("uLocation", x * s, -y * s + mc.getWindow().getScaledHeight() * s - height * s);
        setUniform2f("uSize", width * s, height * s);

        setUniform4f("color1", c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, c1.getAlpha() / 255f);
        setUniform4f("color2", c2.getRed() / 255f, c2.getGreen() / 255f, c2.getBlue() / 255f, c2.getAlpha() / 255f);
        setUniform4f("color3", c3.getRed() / 255f, c3.getGreen() / 255f, c3.getBlue() / 255f, c3.getAlpha() / 255f);
        setUniform4f("color4", c4.getRed() / 255f, c4.getGreen() / 255f, c4.getBlue() / 255f, c4.getAlpha() / 255f);
        
        // Use authentic ThunderHack settings
        setUniform1f("blend", com.absolute.client.module.impl.client.HudEditor.blend);
        setUniform1f("outline", com.absolute.client.module.impl.client.HudEditor.outline);
        setUniform1f("glow", com.absolute.client.module.impl.client.HudEditor.glow1);
        setUniform1f("alpha", com.absolute.client.module.impl.client.HudEditor.alpha);
    }
}
