package com.absolute.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.*;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.awt.Color;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ShaderRenderer {

    private static int roundedRectProgram = -1;
    private static int glowProgram = -1;
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static void init() {
        if (roundedRectProgram == -1) {
            roundedRectProgram = createShader("rounded_rect");
        }
        if (glowProgram == -1) {
            glowProgram = createShader("glow");
        }
    }

    private static int createShader(String name) {
        int programId = GL20.glCreateProgram();
        int vertId = GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
        int fragId = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER);

        // Updated Vertex Shader for 1.21.4 (Core Profile)
        // Uses explicit layout locations to match BufferBuilder default behavior
        // Position = 0, UV0 = 2 (usually)
        // If UV0 doesn't work at 2, we might need to query or bind. 
        // But Position at 0 is standard.
        String vertCode = "#version 150\n" +
                "in vec3 Position;\n" +
                "in vec2 UV0;\n" +
                "uniform mat4 modelViewMat;\n" +
                "uniform mat4 projMat;\n" +
                "out vec2 texCoord;\n" +
                "void main() {\n" +
                "    gl_Position = projMat * modelViewMat * vec4(Position, 1.0);\n" +
                "    texCoord = UV0;\n" +
                "}\n";

        // Load Fragment Shader from resources
        String fragCode = readShader(name + ".fsh");

        GL20.glShaderSource(vertId, vertCode);
        GL20.glCompileShader(vertId);
        if (GL20.glGetShaderi(vertId, GL20.GL_COMPILE_STATUS) == 0) {
            System.err.println(name + " Vert Failed: " + GL20.glGetShaderInfoLog(vertId));
        }

        GL20.glShaderSource(fragId, fragCode);
        GL20.glCompileShader(fragId);
        if (GL20.glGetShaderi(fragId, GL20.GL_COMPILE_STATUS) == 0) {
            System.err.println(name + " Frag Failed: " + GL20.glGetShaderInfoLog(fragId));
        }

        GL20.glAttachShader(programId, vertId);
        GL20.glAttachShader(programId, fragId);
        
        // Explicitly bind attributes to ensure they match BufferBuilder expectations if layout doesn't work
        GL20.glBindAttribLocation(programId, 0, "Position");
        GL20.glBindAttribLocation(programId, 2, "UV0");
        
        GL20.glLinkProgram(programId);
        
        return programId;
    }

    private static String readShader(String fileName) {
        try (InputStream in = mc.getResourceManager().getResource(Identifier.of("absolute", "shaders/core/" + fileName)).get().getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public static void drawRoundedRect(MatrixStack matrices, float x, float y, float w, float h, float radius, int color) {
        if (roundedRectProgram == -1) init();
        
        // ThunderHack-style strict rendering state
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest(); 
        RenderSystem.depthMask(false); // Ensure we don't write to depth buffer either
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        GL20.glUseProgram(roundedRectProgram);
        
        uploadMatrix(roundedRectProgram, matrices);
        uploadUniform(roundedRectProgram, "uSize", w, h);
        uploadUniform(roundedRectProgram, "uRadius", radius);
        // uEdgeSoftness removed from shader, so removed here
        Color c = new Color(color, true);
        uploadUniform(roundedRectProgram, "uColor", c.getRed() / 255f, c.getGreen() / 255f, c.getBlue() / 255f, c.getAlpha() / 255f);

        drawQuad(x, y, w, h);
        
        GL20.glUseProgram(0);
        
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }
    
    public static void drawGlow(MatrixStack matrices, float x, float y, float radius, int color) {
        if (glowProgram == -1) init();
        
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE); // Additive blending for glow
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        GL20.glUseProgram(glowProgram);
        
        uploadMatrix(glowProgram, matrices);
        uploadUniform(glowProgram, "uRadius", radius);
        uploadUniform(glowProgram, "uSoftness", 2.0f); // Falloff exponent
        Color c = new Color(color, true);
        // Using same color for inner and outer for now, but fading out
        uploadUniform(glowProgram, "uColor1", c.getRed() / 255f, c.getGreen() / 255f, c.getBlue() / 255f, 0.0f); // Outer
        uploadUniform(glowProgram, "uColor2", c.getRed() / 255f, c.getGreen() / 255f, c.getBlue() / 255f, c.getAlpha() / 255f); // Inner

        // Draw quad centered at x,y with size radius*2
        drawQuad(x - radius, y - radius, radius * 2, radius * 2);
        
        GL20.glUseProgram(0);
        
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
    }
    
    // Helper to draw a full quad at x, y, with w, h
    private static void drawQuad(float x, float y, float w, float h) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        
        buffer.vertex(x, y, 0).texture(0f, 0f);
        buffer.vertex(x, y + h, 0).texture(0f, 1f);
        buffer.vertex(x + w, y + h, 0).texture(1f, 1f);
        buffer.vertex(x + w, y, 0).texture(1f, 0f);
        
        // Using BufferRenderer.draw to avoid overriding our custom shader
        BufferRenderer.draw(buffer.end());
    }
    
    private static void uploadMatrix(int programId, MatrixStack matrices) {
        // Upload View/Proj matrices
        int modelViewLoc = GL20.glGetUniformLocation(programId, "modelViewMat");
        int projLoc = GL20.glGetUniformLocation(programId, "projMat");
        
        Matrix4f modelView = matrices.peek().getPositionMatrix();
        Matrix4f proj = RenderSystem.getProjectionMatrix();
        
        uploadMatrix4f(modelViewLoc, modelView);
        uploadMatrix4f(projLoc, proj);
    }
    
    private static void uploadMatrix4f(int loc, Matrix4f mat) {
        float[] buffer = new float[16];
        mat.get(buffer);
        GL20.glUniformMatrix4fv(loc, false, buffer);
    }
    
    private static void uploadUniform(int programId, String name, float v1) {
        int loc = GL20.glGetUniformLocation(programId, name);
        GL20.glUniform1f(loc, v1);
    }
    
    private static void uploadUniform(int programId, String name, float v1, float v2) {
        int loc = GL20.glGetUniformLocation(programId, name);
        GL20.glUniform2f(loc, v1, v2);
    }
    
    private static void uploadUniform(int programId, String name, float v1, float v2, float v3, float v4) {
        int loc = GL20.glGetUniformLocation(programId, name);
        GL20.glUniform4f(loc, v1, v2, v3, v4);
    }
    

}
