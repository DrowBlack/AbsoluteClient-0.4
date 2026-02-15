package com.absolute.client.util.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL20;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import java.io.IOException;
import org.joml.Matrix4f;

public class ShaderUtil {
    private final int programID;

    public ShaderUtil(String fragmentShaderName) {
        int programId = 0;
        try {
            int vertexShaderID = GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
            GL20.glShaderSource(vertexShaderID, "#version 150\n" +
                    "in vec3 position; in vec2 textureCoords; out vec2 texCoord;\n" +
                    "uniform mat4 ProjMat;\n" +
                    "uniform mat4 ModelViewMat;\n" +
                    "void main() { gl_Position = ProjMat * ModelViewMat * vec4(position, 1.0); texCoord = textureCoords; }");
            GL20.glCompileShader(vertexShaderID);
            if (GL20.glGetShaderi(vertexShaderID, GL20.GL_COMPILE_STATUS) == 0) {
                System.out.println("[ShaderUtil] Vertex shader failed to compile for " + fragmentShaderName);
                System.out.println(GL20.glGetShaderInfoLog(vertexShaderID));
            }

            int fragmentShaderID = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER);
            String fragmentSource = readShader(fragmentShaderName);
            GL20.glShaderSource(fragmentShaderID, fragmentSource);
            GL20.glCompileShader(fragmentShaderID);
            if (GL20.glGetShaderi(fragmentShaderID, GL20.GL_COMPILE_STATUS) == 0) {
                System.out.println("[ShaderUtil] Fragment shader failed to compile for " + fragmentShaderName);
                System.out.println(GL20.glGetShaderInfoLog(fragmentShaderID));
            }

            programId = GL20.glCreateProgram();
            GL20.glAttachShader(programId, vertexShaderID);
            GL20.glAttachShader(programId, fragmentShaderID);
            GL20.glLinkProgram(programId);
            if (GL20.glGetProgrami(programId, GL20.GL_LINK_STATUS) == 0) {
                System.out.println("[ShaderUtil] Shader program failed to link for " + fragmentShaderName);
                System.out.println(GL20.glGetProgramInfoLog(programId));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        this.programID = programId;
    }

    private String readShader(String fileName) {
        try {
            Identifier id = Identifier.of("absoluteclient", "shaders/" + fileName + ".frag");
            var resource = MinecraftClient.getInstance().getResourceManager().getResource(id);
            if (resource.isPresent()) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.get().getInputStream(), StandardCharsets.UTF_8))) {
                    return reader.lines().collect(Collectors.joining("\n"));
                }
            } else {
                System.out.println("[ShaderUtil] Shader file not found: " + fileName);
                return "";
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    public void init() {
        GL20.glUseProgram(programID);
    }

    public void unload() {
        GL20.glUseProgram(0);
    }

    public int getUniform(String name) {
        return GL20.glGetUniformLocation(programID, name);
    }

    public void setUniformMatrix4f(String name, Matrix4f matrix) {
        int loc = getUniform(name);
        if (loc != -1) {
            try (org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush()) {
                java.nio.FloatBuffer buffer = stack.mallocFloat(16);
                matrix.get(buffer);
                GL20.glUniformMatrix4fv(loc, false, buffer);
            }
        }
    }

    public void setUniformf(String name, float... args) {
        int loc = getUniform(name);
        if (loc != -1) {
            switch (args.length) {
                case 1 -> GL20.glUniform1f(loc, args[0]);
                case 2 -> GL20.glUniform2f(loc, args[0], args[1]);
                case 3 -> GL20.glUniform3f(loc, args[0], args[1], args[2]);
                case 4 -> GL20.glUniform4f(loc, args[0], args[1], args[2], args[3]);
            }
        }
    }

    public void setUniformi(String name, int... args) {
        int loc = getUniform(name);
        if (loc != -1) {
            if (args.length == 1) {
                GL20.glUniform1i(loc, args[0]);
            }
        }
    }
    
    public int getProgramID() {
        return programID;
    }
}
