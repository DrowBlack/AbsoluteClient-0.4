package com.absolute.client.util.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL20;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class ShaderShell {
    private int programId;

    public ShaderShell(String fragmentShaderName) {
        try {
            int programId = GL20.glCreateProgram();
            int vertId = GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
            // Basit bir vertex shader (standart)
            GL20.glShaderSource(vertId, "#version 150\nin vec3 position; void main() { gl_Position = vec4(position, 1.0); }");
            GL20.glCompileShader(vertId);

            int fragId = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER);
            Identifier id = Identifier.of("absoluteclient", "shaders/" + fragmentShaderName + ".frag");
            var resource = MinecraftClient.getInstance().getResourceManager().getResource(id);
            
            if (resource.isEmpty()) {
                System.err.println("[ShaderShell] Shader bulunamadı: " + id);
                this.programId = 0;
                return;
            }

            try (var reader = new BufferedReader(new InputStreamReader(resource.get().getInputStream(), StandardCharsets.UTF_8))) {
                GL20.glShaderSource(fragId, reader.lines().collect(Collectors.joining("\n")));
            }
            GL20.glCompileShader(fragId);

            GL20.glAttachShader(programId, vertId);
            GL20.glAttachShader(programId, fragId);
            GL20.glLinkProgram(programId);
            
            this.programId = programId;
        } catch (Exception e) {
            e.printStackTrace();
            this.programId = 0;
        }
    }

    public void attach() {
        if (programId > 0) GL20.glUseProgram(programId);
    }

    public void detach() {
        GL20.glUseProgram(0);
    }

    public void setUniform2f(String name, float x, float y) {
        if (programId <= 0) return;
        int loc = GL20.glGetUniformLocation(programId, name);
        if (loc != -1) GL20.glUniform2f(loc, x, y);
    }

    public void setUniform1f(String name, float val) {
        if (programId <= 0) return;
        int loc = GL20.glGetUniformLocation(programId, name);
        if (loc != -1) GL20.glUniform1f(loc, val);
    }

    public void setUniform4f(String name, float x, float y, float z, float w) {
        if (programId <= 0) return;
        int loc = GL20.glGetUniformLocation(programId, name);
        if (loc != -1) GL20.glUniform4f(loc, x, y, z, w);
    }
}