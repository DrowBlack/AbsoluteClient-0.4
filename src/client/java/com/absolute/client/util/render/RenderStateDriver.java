package com.absolute.client.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;

public class RenderStateDriver {

    private static class State {
        int program;
        boolean blend;
        int activeTexture;
        int texture;
        boolean depthTest;
        boolean cull;
    }

    private static final java.util.Stack<State> stateStack = new java.util.Stack<>();

    /**
     * Captures the current critical OpenGL state and pushes it onto the stack.
     * Supports nested calls.
     */
    public static void backup() {
        State state = new State();
        
        // 1. Program
        state.program = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        
        // 2. Blend
        state.blend = GL11.glIsEnabled(GL11.GL_BLEND);
        
        // 3. Depth
        state.depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        
        // 4. Cull
        state.cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        
        // 5. Texture
        state.activeTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        // We assume we want to save the texture bound to the *current* active unit
        state.texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        
        stateStack.push(state);
    }

    /**
     * Pops the last saved state and restores it.
     * If stack is empty, enforces a "Safe 2D" default state.
     */
    public static void restore() {
        if (stateStack.isEmpty()) {
            // Fallback to safe defaults if no backup exists
            GL20.glUseProgram(0);
            RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_TEX);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.disableCull();
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            return;
        }

        State state = stateStack.pop();

        // 1. Restore Program
        GL20.glUseProgram(state.program);
        // If the saved program was 0, we imply we want simple rendering. 
        // We don't forcefully set RenderSystem.setShader here because we might be inside a complex setup.
        // But for safety against our own shaders:
        if (state.program == 0) {
            // Ensure RenderSystem knows we are back to basic
             RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_TEX);
        }

        // 2. Restore Blend
        if (state.blend) {
            RenderSystem.enableBlend();
            // Try to restore factors if possible, but RenderSystem only supports standard or separate.
            // For now, defaultBlendFunc is the safest "Reset". 
            // If we want to be exact, we'd use GL14.glBlendFunc(state.srcFactor, state.dstFactor);
            // But RenderSystem tracks this, so bypassing it is risky.
            RenderSystem.defaultBlendFunc(); 
        } else {
            RenderSystem.disableBlend();
        }
        
        // 3. Restore Depth
        if (state.depthTest) {
            RenderSystem.enableDepthTest();
        } else {
            RenderSystem.disableDepthTest();
        }
        
        // 4. Restore Cull
        if (state.cull) {
            RenderSystem.enableCull();
        } else {
            RenderSystem.disableCull();
        }
        
        // 5. Restore Texture
        RenderSystem.activeTexture(state.activeTexture);
        RenderSystem.bindTexture(state.texture);
        
        // 6. Reset Color
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }
}
