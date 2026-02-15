package com.absolute.client.util.render.shaders;

import net.minecraft.client.MinecraftClient;
import java.awt.Color;

public class RectangleShader extends GlShader {
    
    public static RectangleShader INSTANCE;

    public RectangleShader() {
        super("rectangle.fsh");
        INSTANCE = this;
    }

    public void setParameters(float x, float y, float width, float height, float radius, float alpha) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float s = (float) mc.getWindow().getScaleFactor();
        
        setUniform1f("radius", radius * s);
        setUniform2f("uLocation", x * s, -y * s + mc.getWindow().getScaledHeight() * s - height * s);
        setUniform2f("uSize", width * s, height * s);

        Color c1 = new Color(255, 255, 255);
        Color c2 = new Color(255, 255, 255);
        Color c3 = new Color(255, 255, 255);
        Color c4 = new Color(255, 255, 255);

        setUniform4f("color1", c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, alpha);
        setUniform4f("color2", c2.getRed() / 255f, c2.getGreen() / 255f, c2.getBlue() / 255f, alpha);
        setUniform4f("color3", c3.getRed() / 255f, c3.getGreen() / 255f, c3.getBlue() / 255f, alpha);
        setUniform4f("color4", c4.getRed() / 255f, c4.getGreen() / 255f, c4.getBlue() / 255f, alpha);
    }
    
    public void setParameters(float x, float y, float width, float height, float radius, float alpha, Color c1, Color c2, Color c3, Color c4) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float s = (float) mc.getWindow().getScaleFactor();
        
        setUniform1f("radius", radius * s);
        setUniform2f("uLocation", x * s, -y * s + mc.getWindow().getScaledHeight() * s - height * s);
        setUniform2f("uSize", width * s, height * s);

        setUniform4f("color1", c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, alpha);
        setUniform4f("color2", c2.getRed() / 255f, c2.getGreen() / 255f, c2.getBlue() / 255f, alpha);
        setUniform4f("color3", c3.getRed() / 255f, c3.getGreen() / 255f, c3.getBlue() / 255f, alpha);
        setUniform4f("color4", c4.getRed() / 255f, c4.getGreen() / 255f, c4.getBlue() / 255f, alpha);
    }
}
