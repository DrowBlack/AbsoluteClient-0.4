package com.absolute.client.util.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL20;
import org.joml.Matrix4f;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ShaderUtil {

    private final int programId;

    public ShaderUtil(String vertName, String fragName) {
        int vertId = createShader(vertName, GL20.GL_VERTEX_SHADER);
        int fragId = createShader(fragName, GL20.GL_FRAGMENT_SHADER);
        
        programId = GL20.glCreateProgram();
        GL20.glAttachShader(programId, vertId);
        GL20.glAttachShader(programId, fragId);
        
        // Bind attributes for standard VertexFormats
        GL20.glBindAttribLocation(programId, 0, "Position");
        GL20.glBindAttribLocation(programId, 1, "UV0");
        GL20.glBindAttribLocation(programId, 2, "Color");
        
        GL20.glLinkProgram(programId);
        
        int status = GL20.glGetProgrami(programId, GL20.GL_LINK_STATUS);
        if (status == 0) {
            String log = GL20.glGetProgramInfoLog(programId);
            System.err.println("Shader Link Error: " + log);
            throw new RuntimeException("Shader Link Error: " + log);
        }
    }

    public void init() {
        GL20.glUseProgram(programId);
    }

    public void detach() {
        GL20.glUseProgram(0);
    }

    public int getProgramId() {
        return programId;
    }
    
    private final java.util.Map<String, Integer> uniformCache = new java.util.HashMap<>();

    public int getUniformLocation(String name) {
        return uniformCache.computeIfAbsent(name, n -> GL20.glGetUniformLocation(programId, n));
    }

    public void setUniformf(String name, float... args) {
        int loc = getUniformLocation(name);
        if (loc == -1) return;
        if (args.length == 1) GL20.glUniform1f(loc, args[0]);
        else if (args.length == 2) GL20.glUniform2f(loc, args[0], args[1]);
        else if (args.length == 3) GL20.glUniform3f(loc, args[0], args[1], args[2]);
        else if (args.length == 4) GL20.glUniform4f(loc, args[0], args[1], args[2], args[3]);
    }
    
    public void setUniformi(String name, int... args) {
        int loc = getUniformLocation(name);
        if (loc == -1) return;
        if (args.length == 1) GL20.glUniform1i(loc, args[0]);
    }
    
    public void setUniformMatrix4f(String name, Matrix4f mat) {
        int loc = getUniformLocation(name);
        if (loc == -1) return;
        float[] buffer = new float[16];
        mat.get(buffer);
        GL20.glUniformMatrix4fv(loc, false, buffer);
    }
    
    public void unload() {
        detach();
    }

    private int createShader(String name, int type) {
        String source = readShader(name);
        if (source == null || source.isEmpty()) {
            throw new RuntimeException("Shader source is empty or not found: " + name);
        }
        int shaderId = GL20.glCreateShader(type);
        GL20.glShaderSource(shaderId, source);
        GL20.glCompileShader(shaderId);
        
        int status = GL20.glGetShaderi(shaderId, GL20.GL_COMPILE_STATUS);
        if (status == 0) {
            String log = GL20.glGetShaderInfoLog(shaderId);
            System.err.println("Shader Compile Error (" + name + "): " + log);
            throw new RuntimeException("Shader Compile Error (" + name + "): " + log);
        }
        return shaderId;
    }

    private String readShader(String fileName) {
        try (InputStream in = MinecraftClient.getInstance().getResourceManager()
                .getResource(Identifier.of("absolute", "shaders/core/" + fileName)).get().getInputStream()) {
            String s = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("Loaded Shader: " + fileName + " (" + s.length() + " bytes)");
            return s;
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to load shader: " + fileName);
            return "";
        }
    }
}
