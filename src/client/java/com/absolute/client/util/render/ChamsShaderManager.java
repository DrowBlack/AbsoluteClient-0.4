package com.absolute.client.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

public class ChamsShaderManager {
    private static ShaderProgram chamsOutlineShader;
    private static ShaderProgram chamsFillShader;
    private static boolean initialized = false;

    public static void init() {
        if (initialized) return;
        
        try {
            // Load shaders
            MinecraftClient mc = MinecraftClient.getInstance();
            
            // Note: Shaders are loaded by the game's resource manager
            // We'll use the default shaders and modify them with uniforms
            initialized = true;
            
        } catch (Exception e) {
            System.err.println("[Chams] Failed to initialize shaders: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Nullable
    public static ShaderProgram getOutlineShader() {
        return chamsOutlineShader;
    }

    @Nullable
    public static ShaderProgram getFillShader() {
        return chamsFillShader;
    }

    public static void cleanup() {
        if (chamsOutlineShader != null) {
            chamsOutlineShader.close();
            chamsOutlineShader = null;
        }
        if (chamsFillShader != null) {
            chamsFillShader.close();
            chamsFillShader = null;
        }
        initialized = false;
    }

    public static boolean isInitialized() {
        return initialized;
    }
}
