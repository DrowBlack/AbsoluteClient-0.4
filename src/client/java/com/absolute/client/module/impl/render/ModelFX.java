package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.render.model.CustomEntityModel;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

/**
 * ModelFX - Custom player model rendering with Blockbench JSON models
 * Replaces the player model with custom 3D models from Blockbench
 */
public class ModelFX extends Module {
    
    private static ModelFX INSTANCE;
    
    private final ModeSetting modelType = new ModeSetting("Model", "Amogus", "Amogus", "Demon", "Rabbit", "Sonic");
    private final BooleanSetting others = new BooleanSetting("Others", false);
    private final NumberSetting scale = new NumberSetting("Scale", 1.0, 0.3, 3.0, 0.1);
    private final NumberSetting yOffset = new NumberSetting("Y Offset", 0.0, -2.0, 2.0, 0.1);
    private final BooleanSetting rotate = new BooleanSetting("Rotate with Player", true);
    private final NumberSetting opacity = new NumberSetting("Opacity", 255, 50, 255, 5);
    
    private final Map<String, CustomEntityModel> modelCache = new HashMap<>();
    
    public ModelFX() {
        super("ModelFX", "Replace player model with custom 3D Blockbench models", Category.RENDER, 0);
        
        addSetting(modelType);
        addSetting(others);
        addSetting(scale);
        addSetting(yOffset);
        addSetting(rotate);
        addSetting(opacity);
        
        INSTANCE = this;
    }
    
    public static ModelFX getInstance() {
        return INSTANCE;
    }
    
    public boolean shouldRenderOthers() {
        return others.getValue();
    }
    
    @Override
    public void onEnable() {
        // Pre-load models
        loadModel("amogus");
        loadModel("demon");
        loadModel("rabbit");
        loadModel("sonic");
    }
    
    @Override
    public void onDisable() {
        modelCache.clear();
    }
    
    @Override
    public void onRender3D(WorldRenderContext context) {
        if (mc.player == null || mc.world == null) return;
        
        // Render for local player
        if (!mc.options.getPerspective().isFirstPerson()) {
            renderCustomModel(context, mc.player);
        }
        
        // Render for other players if enabled
        if (others.getValue()) {
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player && !player.isInvisible()) {
                    renderCustomModel(context, player);
                }
            }
        }
    }
    
    private void loadModel(String modelName) {
        if (modelCache.containsKey(modelName)) return;
        
        try {
            Identifier modelId = Identifier.of("absolute", "entity/" + modelName);
            Identifier texture = Identifier.of("absolute", "models/" + modelName + ".png");
            CustomEntityModel model = new CustomEntityModel(modelId, texture);
            modelCache.put(modelName, model);
        } catch (Exception e) {
            System.err.println("Failed to load model: " + modelName);
            e.printStackTrace();
        }
    }
    
    private void renderCustomModel(WorldRenderContext context, PlayerEntity player) {
        String modelName = getSelectedModel();
        CustomEntityModel model = modelCache.get(modelName);
        
        if (model == null) {
            loadModel(modelName);
            model = modelCache.get(modelName);
            if (model == null) return;
        }
        
        MatrixStack matrices = context.matrixStack();
        Vec3d camPos = context.camera().getPos();
        float tickDelta = context.tickCounter().getTickDelta(true);
        
        // Smooth interpolation
        double x = MathHelper.lerp(tickDelta, player.lastRenderX, player.getX());
        double y = MathHelper.lerp(tickDelta, player.lastRenderY, player.getY());
        double z = MathHelper.lerp(tickDelta, player.lastRenderZ, player.getZ());
        
        // Camera offset
        double rX = x - camPos.x;
        double rY = y - camPos.y + yOffset.getValue();
        double rZ = z - camPos.z;
        
        matrices.push();
        matrices.translate(rX, rY, rZ);
        
        // Rotate with player
        if (rotate.getValue()) {
            float yaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevBodyYaw, player.bodyYaw);
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(-yaw + 180));
        }
        
        // Apply scale
        float scaleValue = scale.getValue().floatValue();
        matrices.scale(scaleValue, scaleValue, scaleValue);
        
        // Enable rendering
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        
        float alpha = opacity.getValue().floatValue() / 255.0f;
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);
        
        // Get buffer
        VertexConsumer buffer = context.consumers().getBuffer(
            RenderLayer.getEntityTranslucent(model.getTexture())
        );
        
        int fullBright = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        
        // Render model
        model.render(matrices, buffer, fullBright, OverlayTexture.DEFAULT_UV);
        
        // Reset state
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        
        matrices.pop();
    }
    
    public String getSelectedModel() {
        return modelType.getValue().toLowerCase();
    }
}
