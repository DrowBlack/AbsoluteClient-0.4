package com.absolute.client.util.render.shaders;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL20;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class GlShader {
    protected int programId;

    public GlShader(String fragmentShaderName) {
        this.programId = createProgram("standard.vsh", fragmentShaderName);
    }

    public GlShader(String vertexShaderName, String fragmentShaderName) {
        this.programId = createProgram(vertexShaderName, fragmentShaderName);
    }

    public void use() {
        if (programId > 0) {
            GL20.glUseProgram(programId);
        }
    }

    public static void stop() {
        GL20.glUseProgram(0);
    }

    protected int getUniform(String name) {
        return GL20.glGetUniformLocation(programId, name);
    }

    protected void setUniform1f(String name, float val) {
        int loc = getUniform(name);
        if (loc != -1) GL20.glUniform1f(loc, val);
    }

    protected void setUniform2f(String name, float x, float y) {
        int loc = getUniform(name);
        if (loc != -1) GL20.glUniform2f(loc, x, y);
    }

    public void setUniform3f(String name, float x, float y, float z) {
        int loc = getUniform(name);
        if (loc != -1) GL20.glUniform3f(loc, x, y, z);
    }

    protected void setUniform4f(String name, float x, float y, float z, float w) {
        int loc = getUniform(name);
        if (loc != -1) GL20.glUniform4f(loc, x, y, z, w);
    }
    
    protected void setUniform1i(String name, int val) {
        int loc = getUniform(name);
        if (loc != -1) GL20.glUniform1i(loc, val);
    }

    public void setUniformMatrix4f(String name, org.joml.Matrix4f mat) {
        int loc = getUniform(name);
        if (loc != -1) {
            try (org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush()) {
                java.nio.FloatBuffer buffer = stack.mallocFloat(16);
                mat.get(buffer);
                GL20.glUniformMatrix4fv(loc, false, buffer);
            }
        }
    }


    private int createProgram(String vsh, String fsh) {
        try {
            int program = GL20.glCreateProgram();
            int vertexShader = createShader(vsh, GL20.GL_VERTEX_SHADER);
            int fragmentShader = createShader(fsh, GL20.GL_FRAGMENT_SHADER);

            if (vertexShader == 0 || fragmentShader == 0) return 0;

            GL20.glAttachShader(program, vertexShader);
            GL20.glAttachShader(program, fragmentShader);

            GL20.glBindAttribLocation(program, 0, "Position");
            GL20.glBindAttribLocation(program, 1, "UV0");
            GL20.glBindAttribLocation(program, 2, "Color");

            GL20.glLinkProgram(program);
            if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == GL20.GL_FALSE) {
                System.err.println("Shader Link Error (" + fsh + "): " + GL20.glGetProgramInfoLog(program));
                return 0;
            }
            return program;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private int createShader(String filename, int shaderType) throws IOException {
        int shader = GL20.glCreateShader(shaderType);
        
        // Try thunderhack first
        Identifier id = Identifier.of("thunderhack", "shaders/core/" + filename);
        if (MinecraftClient.getInstance().getResourceManager().getResource(id).isEmpty()) {
            // Fallback to absolute
            id = Identifier.of("absolute", "shaders/core/" + filename);
            if (MinecraftClient.getInstance().getResourceManager().getResource(id).isEmpty()) {
                 // Fallback to absoluteclient
                 id = Identifier.of("absoluteclient", "shaders/core/" + filename);
            }
        }
        
        var resource = MinecraftClient.getInstance().getResourceManager().getResource(id);

        if (resource.isEmpty()) {
             System.err.println("Shader not found: " + filename);
             return 0;
        }

        try (var reader = new BufferedReader(new InputStreamReader(resource.get().getInputStream(), StandardCharsets.UTF_8))) {
            String source = reader.lines().collect(Collectors.joining("\n"));
            GL20.glShaderSource(shader, source);
        }

        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL20.GL_FALSE) {
            System.err.println("Shader Compile Error (" + filename + "): " + GL20.glGetShaderInfoLog(shader));
            return 0;
        }
        return shader;
    }
}
