package com.absolute.client.util.render.shaders;

import net.minecraft.client.MinecraftClient;
import java.awt.Color;
import com.mojang.blaze3d.systems.RenderSystem;

import org.joml.Matrix4f;

public class HudShader extends GlShader {

    public static HudShader INSTANCE;

    public HudShader() {
        super("position_tex_color2.vsh", "hudshader.fsh");
        INSTANCE = this;
        System.out.println("HudShader initialized! Program ID: " + this.programId);
    }

    public void setParameters(float x, float y, float width, float height, float radius, Color color) {
        setUniformMatrix4f("ModelViewMat", new Matrix4f());
        setUniformMatrix4f("ProjMat", RenderSystem.getProjectionMatrix());
        MinecraftClient mc = MinecraftClient.getInstance();
        float s = (float) mc.getWindow().getScaleFactor();
        
        setUniform1f("radius", radius * s);
        setUniform2f("uLocation", x * s, mc.getWindow().getFramebufferHeight() - (y * s + height * s));
        setUniform2f("uSize", width * s, height * s);

        setUniform4f("color1", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
        setUniform4f("color2", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
        setUniform4f("color3", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
        setUniform4f("color4", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
        
        setUniform1f("blend", 1.0f);
        setUniform1f("outline", 0.0f);
        setUniform1f("glow", 0.0f);
        setUniform1f("alpha", 1.0f);
    }
    
    public void setParameters(float x, float y, float width, float height, float radius, Color c1, Color c2, Color c3, Color c4) {
         setUniformMatrix4f("ModelViewMat", new Matrix4f());
         setUniformMatrix4f("ProjMat", RenderSystem.getProjectionMatrix());
         MinecraftClient mc = MinecraftClient.getInstance();
         float s = (float) mc.getWindow().getScaleFactor();
         
         setUniform1f("radius", radius * s);
         setUniform2f("uLocation", x * s, mc.getWindow().getFramebufferHeight() - (y * s + height * s));
         setUniform2f("uSize", width * s, height * s);
         
         setUniform4f("color1", c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, c1.getAlpha() / 255f);
         setUniform4f("color2", c2.getRed() / 255f, c2.getGreen() / 255f, c2.getBlue() / 255f, c2.getAlpha() / 255f);
         setUniform4f("color3", c3.getRed() / 255f, c3.getGreen() / 255f, c3.getBlue() / 255f, c3.getAlpha() / 255f);
         setUniform4f("color4", c4.getRed() / 255f, c4.getGreen() / 255f, c4.getBlue() / 255f, c4.getAlpha() / 255f);
         
         setUniform1f("blend", 1.0f);
         setUniform1f("outline", 0.0f);
         setUniform1f("glow", 0.0f);
         setUniform1f("alpha", 1.0f);
    }
}

