package com.absolute.client.util.glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL20;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class GlassShaderUtil {
    public static int getShaderProgram(String name) {
        try {
            int programId = GL20.glCreateProgram();
            int vertId = GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
            GL20.glShaderSource(vertId, "#version 150\nin vec3 position; in vec2 textureCoords; out vec2 texCoord;\nvoid main() { gl_Position = vec4(position, 1.0); texCoord = textureCoords; }");
            GL20.glCompileShader(vertId);

            int fragId = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER);
            Identifier id = Identifier.of("absoluteclient", "shaders/" + name + ".frag");
            var resource = MinecraftClient.getInstance().getResourceManager().getResource(id);
            
            if (resource.isEmpty()) {
                System.out.println("[ERROR] Shader dosyasi bulunamadi: " + id); // Konsolu kontrol et!
                return 0;
            }

            try (var reader = new BufferedReader(new InputStreamReader(resource.get().getInputStream(), StandardCharsets.UTF_8))) {
                GL20.glShaderSource(fragId, reader.lines().collect(Collectors.joining("\n")));
            }
            GL20.glCompileShader(fragId);

            GL20.glAttachShader(programId, vertId);
            GL20.glAttachShader(programId, fragId);
            GL20.glLinkProgram(programId);
            
            // Cleanup shaders after linking
            GL20.glDetachShader(programId, vertId);
            GL20.glDetachShader(programId, fragId);
            GL20.glDeleteShader(vertId);
            GL20.glDeleteShader(fragId);

            System.out.println("[OK] Shader basariyla yuklendi: " + name);
            return programId;
        } catch (Exception e) { e.printStackTrace(); return 0; }
    }

    public static void useProgram(int id) { if (id > 0) GL20.glUseProgram(id); }
    public static void stopProgram() { GL20.glUseProgram(0); }
    public static void setUniform1i(int program, String name, int val) { int loc = GL20.glGetUniformLocation(program, name); if (loc != -1) GL20.glUniform1i(loc, val); }
    public static void setUniform1f(int program, String name, float val) { int loc = GL20.glGetUniformLocation(program, name); if (loc != -1) GL20.glUniform1f(loc, val); }
    public static void setUniform2f(int program, String name, float x, float y) { int loc = GL20.glGetUniformLocation(program, name); if (loc != -1) GL20.glUniform2f(loc, x, y); }
    public static void setUniform4f(int program, String name, float x, float y, float z, float w) { int loc = GL20.glGetUniformLocation(program, name); if (loc != -1) GL20.glUniform4f(loc, x, y, z, w); }
}