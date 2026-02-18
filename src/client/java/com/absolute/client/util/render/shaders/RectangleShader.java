package com.absolute.client.util.render.shaders;

import net.minecraft.client.MinecraftClient;
import java.awt.Color;
import com.mojang.blaze3d.systems.RenderSystem;

import org.joml.Matrix4f;

public class RectangleShader extends GlShader {
    
    public static RectangleShader INSTANCE;

    public RectangleShader() {
        super("position_tex_color2.vsh", "rectangle.fsh");
        INSTANCE = this;
        System.out.println("RectangleShader (ThunderHack) initialized. Program ID: " + this.programId);
    }

    public void setParameters(float x, float y, float width, float height, float radius, float alpha) {
        setUniformMatrix4f("ModelViewMat", new Matrix4f());
        setUniformMatrix4f("ProjMat", RenderSystem.getProjectionMatrix());
        
        MinecraftClient mc = MinecraftClient.getInstance();
        float s = (float) mc.getWindow().getScaleFactor();
        
        setUniform1f("radius", radius * s);
        setUniform2f("uLocation", x * s, mc.getWindow().getFramebufferHeight() - (y * s + height * s));
        setUniform2f("uSize", width * s, height * s);

        Color c1 = new Color(255, 255, 255);
        
        // Match rectangle.fsh uniforms: color1..color4
        setUniform4f("color1", c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, alpha);
        setUniform4f("color2", c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, alpha);
        setUniform4f("color3", c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, alpha);
        setUniform4f("color4", c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, alpha);
    }
    
    public void setParameters(float x, float y, float width, float height, float radius, float alpha, Color c1, Color c2, Color c3, Color c4) {
        setUniformMatrix4f("ModelViewMat", new Matrix4f());
        setUniformMatrix4f("ProjMat", RenderSystem.getProjectionMatrix());
        
        MinecraftClient mc = MinecraftClient.getInstance();
        float s = (float) mc.getWindow().getScaleFactor();
        
        setUniform1f("radius", radius * s);
        // Calculate correct bottom-left Y coordinate in physical pixels
        // Window Height (pixels) - (Y (scaled) + Height (scaled)) gives the bottom Y of the rect in Y-up system
        setUniform2f("uLocation", x * s, mc.getWindow().getFramebufferHeight() - (y * s + height * s));
        setUniform2f("uSize", width * s, height * s);

        setUniform4f("color1", c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, alpha);
        setUniform4f("color2", c2.getRed() / 255f, c2.getGreen() / 255f, c2.getBlue() / 255f, alpha);
        setUniform4f("color3", c3.getRed() / 255f, c3.getGreen() / 255f, c3.getBlue() / 255f, alpha);
        setUniform4f("color4", c4.getRed() / 255f, c4.getGreen() / 255f, c4.getBlue() / 255f, alpha);
    }
}
