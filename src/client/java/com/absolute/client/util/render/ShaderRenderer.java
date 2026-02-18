package com.absolute.client.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL20;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

import static org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA;
import static org.lwjgl.opengl.GL11.GL_SRC_ALPHA;
import static org.lwjgl.opengl.GL11.glBlendFunc;

public class ShaderRenderer {

    private static int roundedRectProgram;
    private static int bloomProgram;
    private static boolean initialized = false;

    private static final String VERTEX_SHADER = "core/rounded_rect"; // We use the same vsh for both
    private static final String ROUNDED_RECT_FRAG = "core/rounded_rect";
    private static final String BLOOM_FRAG = "core/bloom";

    public static void init() {
        if (initialized) return;
        
        try {
            roundedRectProgram = createProgram(VERTEX_SHADER, ROUNDED_RECT_FRAG);
            bloomProgram = createProgram(VERTEX_SHADER, BLOOM_FRAG);
            initialized = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void drawRoundedRect(MatrixStack matrices, float x, float y, float w, float h, float r, int c) {
        if (!initialized) init();

        float rH = ((c >> 16) & 0xFF) / 255f;
        float g = ((c >> 8) & 0xFF) / 255f;
        float b = (c & 0xFF) / 255f;
        float a = ((c >> 24) & 0xFF) / 255f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // Setup shader
        GL20.glUseProgram(roundedRectProgram);

        // Uniforms
        uploadUniform2f(roundedRectProgram, "uSize", w, h);
        uploadUniform1f(roundedRectProgram, "uRadius", r);
        uploadUniform4f(roundedRectProgram, "uColor", rH, g, b, a);
        uploadUniform1f(roundedRectProgram, "uSoftness", 1.0f); // 1px softness for AA

        // Matrices
        Matrix4f modelView = matrices.peek().getPositionMatrix();
        Matrix4f proj = RenderSystem.getProjectionMatrix();
        
        uploadMatrix4f(roundedRectProgram, "ModelViewMat", modelView);
        uploadMatrix4f(roundedRectProgram, "ProjMat", proj);

        // Draw Quad
        drawQuad(x, y, w, h);

        GL20.glUseProgram(0);
        RenderSystem.disableBlend();
    }

    public static void drawBloom(float x, float y, float radius, int color) {
        if (!initialized) init();

        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        float a = ((color >> 24) & 0xFF) / 255f;

        RenderSystem.enableBlend();
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        
        GL20.glUseProgram(bloomProgram);

        uploadUniform2f(bloomProgram, "uLocation", x, MinecraftClient.getInstance().getWindow().getHeight() - y); // Inverting Y for GL coords if needed, but wait. 
        // bloom.fsh uses gl_FragCoord which is window space (0,0 bottom-left).
        // MC GUI coordinates are (0,0 top-left).
        // So y in shader = windowHeight - y.
        // Let's pass UI coordinates and handle mapping in shader? 
        // Or if we use drawQuad at x, y, then fragment shader can just use simple distance from center of quad?
        
        // Wait, the Requirement says "Bloom originating from a specific coordinate (Bottom-Right)".
        // If we draw a fullscreen quad or a local quad, the logic changes.
        // If we assume we draw a quad centered at x,y with size radius*2?
        
        // Let's draw a quad centered at x,y with size 2*radius.
        // uLocation should be the center in window coordinates if we use gl_FragCoord, 
        // OR relative to quad UVs if we use UVs.
        // The prompt says "A radial gradient shader... originating from a specific coordinate".
        // Let's use UV based approach for simplicity and resolution independence.
        
        // Revised Bloom Approach:
        // Draw a quad of size (radius*2) centered at (x,y).
        // Center of quad is UV (0.5, 0.5).
        // Shader calculates distance from 0.5,0.5.
        // Wait, bloom.fsh implementation in step 33 used:
        // distance(gl_FragCoord.xy, uLocation)
        // This implies screen space. 
        // So I must provide uLocation in Window Space (bottom-left origin).
        
        float windowHeight = MinecraftClient.getInstance().getWindow().getHeight();
        float displayScale = (float) MinecraftClient.getInstance().getWindow().getScaleFactor();
        
        // Convert UI coord (x,y) to Window Coord (BL origin).
        // UI y=0 is Top. UI y=H is Bottom.
        // Window y=0 is Bottom. Window y=H is Top.
        // WindowY = (UI_Height - UI_Y) * Scale ? No.
        // WindowY = (WindowHeight - (UI_Y * Scale)). 
        
        float realX = x * displayScale;
        float realY = windowHeight - (y * displayScale);
        
        uploadUniform2f(bloomProgram, "uLocation", realX, realY);
        uploadUniform1f(bloomProgram, "uRadius", radius * displayScale);
        uploadUniform4f(bloomProgram, "uColor", r, g, b, a);
        
        // Simple Identity Matrices for fullscreen/independent draw?
        // Or use proper matrices to draw the quad at correct UI position?
        // If we use gl_FragCoord in shader, the geometry position doesn't matter for the Calculation,
        // ONLY for the pixel coverage.
        // So we should draw a quad that covers the area we want to light up.
        // If we want a global bloom from bottom-right, we might need a large quad or fullscreen quad.
        // User said: "call ShaderRenderer.drawBloom() specifically at (Screen.width, Screen.height) (Bottom-Right) with a large radius (e.g., 400px)."
        
        // So we draw a quad centered at that point, or just a large quad covering the corner?
        // Let's draw a quad centered at X,Y with size radius*2.
        
        // MatrixStack matrices = new MatrixStack(); // Unused

        // Actually rendering usually happens inside a context where Proj is set.
        // But drawBloom signature doesn't take MatrixStack. 
        // We should grab current matrices or use RenderSystem's current stuff?
        // In 1.21.4 we usually pass DrawContext or MatrixStack.
        // If missing, we might need to assume it's set up? 
        // Or just use ModelViewMat identity and draw in screen coords (requires ProjMat to be Ortho).
        
        // Let's reuse the matrices from RenderSystem if possible or just pass Identity if we draw in normalized device coords?
        // Easier: require MatrixStack in signature? No, user signature was `drawBloom(float x, float y, float radius, int color)`.
        // So we must fetch current matrices or setup our own.
        
        Matrix4f modelView = RenderSystem.getModelViewMatrix();
        Matrix4f proj = RenderSystem.getProjectionMatrix();
        
        uploadMatrix4f(bloomProgram, "ModelViewMat", modelView);
        uploadMatrix4f(bloomProgram, "ProjMat", proj);

        // Draw Quad centered at x,y with size radius*2
        drawQuad(x - radius, y - radius, radius * 2, radius * 2);

        GL20.glUseProgram(0);
        RenderSystem.disableBlend();
    }

    private static void drawQuad(float x, float y, float w, float h) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        
        // Z = 0
        buffer.vertex(x, y + h, 0).texture(0, 1);
        buffer.vertex(x + w, y + h, 0).texture(1, 1);
        buffer.vertex(x + w, y, 0).texture(1, 0);
        buffer.vertex(x, y, 0).texture(0, 0);
        
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static int createProgram(String vsh, String fsh) {
        int program = GL20.glCreateProgram();
        int vertexShader = createShader(vsh, GL20.GL_VERTEX_SHADER);
        int fragmentShader = createShader(fsh, GL20.GL_FRAGMENT_SHADER);
        
        GL20.glAttachShader(program, vertexShader);
        GL20.glAttachShader(program, fragmentShader);
        
        // Bind attributes before linking (standard logic)
        // MC uses "Position", "UV", "Color", "Normal" usually. 
        // My vsh uses "Position" and "UV".
        // In 1.21.4 BufferBuilder typically binds:
        // 0 -> Position
        // 1 -> UV ? 
        // Actually, let's verify BufferBuilder's format. POSITION_TEXTURE.
        // PositionElement, TextureElement. 
        // We can just query attribute locations or bind them.
        // Safe bet: Bind standard indices? 
        // 0 is usually position.
        // But names are important for explicit binding if GLSL < 330.
        // version 150 implies GL 3.2.
        // GL20.glBindAttribLocation(program, 0, "Position"); // If using Position in shader
        // GL20.glBindAttribLocation(program, 1, "UV");
        
        GL20.glLinkProgram(program);
        
        int status = GL20.glGetProgrami(program, GL20.GL_LINK_STATUS);
        if (status == 0) {
            String log = GL20.glGetProgramInfoLog(program);
            System.err.println("Failed to link shader program: " + log);
        }
        
        return program;
    }

    private static int createShader(String path, int type) {
        int shader = GL20.glCreateShader(type);
        String src = readShader(path + (type == GL20.GL_VERTEX_SHADER ? ".vsh" : ".fsh"));
        
        GL20.glShaderSource(shader, src);
        GL20.glCompileShader(shader);
        
        int status = GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS);
        if (status == 0) {
            String log = GL20.glGetShaderInfoLog(shader);
            System.err.println("Failed to compile shader (" + path + "): " + log);
        }
        
        return shader;
    }

    private static String readShader(String path) {
        Identifier id = Identifier.of("absolute", "shaders/" + path);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                MinecraftClient.getInstance().getResourceManager().getResource(id).get().getInputStream(), 
                StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private static void uploadUniform1f(int program, String name, float val) {
        int loc = GL20.glGetUniformLocation(program, name);
        if (loc != -1) GL20.glUniform1f(loc, val);
    }
    
    private static void uploadUniform2f(int program, String name, float x, float y) {
        int loc = GL20.glGetUniformLocation(program, name);
        if (loc != -1) GL20.glUniform2f(loc, x, y);
    }

    private static void uploadUniform4f(int program, String name, float x, float y, float z, float w) {
        int loc = GL20.glGetUniformLocation(program, name);
        if (loc != -1) GL20.glUniform4f(loc, x, y, z, w);
    }

    private static void uploadMatrix4f(int program, String name, Matrix4f mat) {
        int loc = GL20.glGetUniformLocation(program, name);
        if (loc != -1) {
            try (org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush()) {
                java.nio.FloatBuffer buffer = stack.mallocFloat(16);
                mat.get(buffer);
                GL20.glUniformMatrix4fv(loc, false, buffer);
            }
        }
    }
}
