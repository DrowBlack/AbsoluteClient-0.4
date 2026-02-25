package com.absolute.client.render.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Custom entity model loader for Blockbench JSON models
 */
public class CustomEntityModel {
    
    private final List<ModelPart> parts = new ArrayList<>();
    private final Identifier texture;
    private int textureWidth = 64;
    private int textureHeight = 64;
    
    public CustomEntityModel(Identifier modelId, Identifier texture) {
        this.texture = texture;
        loadModel(modelId);
    }
    
    private void loadModel(Identifier modelId) {
        try {
            String path = "/assets/" + modelId.getNamespace() + "/models/" + modelId.getPath() + ".json";
            InputStream stream = CustomEntityModel.class.getResourceAsStream(path);
            
            if (stream == null) {
                System.err.println("Failed to load model: " + path);
                return;
            }
            
            JsonObject root = JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject();
            
            // Parse texture size
            if (root.has("textureSize")) {
                JsonArray size = root.getAsJsonArray("textureSize");
                textureWidth = size.get(0).getAsInt();
                textureHeight = size.get(1).getAsInt();
            }
            
            // Parse bones/parts
            if (root.has("bones")) {
                JsonObject bones = root.getAsJsonObject("bones");
                for (String boneName : bones.keySet()) {
                    JsonObject bone = bones.getAsJsonObject(boneName);
                    parts.add(parseBone(boneName, bone));
                }
            }
            
            // Parse models (OptiFine format)
            if (root.has("models")) {
                JsonArray models = root.getAsJsonArray("models");
                for (JsonElement element : models) {
                    JsonObject model = element.getAsJsonObject();
                    parts.add(parseModel(model));
                }
            }
            
            stream.close();
        } catch (Exception e) {
            System.err.println("Error loading model: " + modelId);
            e.printStackTrace();
        }
    }
    
    private ModelPart parseBone(String name, JsonObject bone) {
        ModelPart part = new ModelPart(name);
        
        // Parse transform/origin
        if (bone.has("transform") && bone.getAsJsonObject("transform").has("origin")) {
            JsonArray origin = bone.getAsJsonObject("transform").getAsJsonArray("origin");
            part.pivotX = origin.get(0).getAsFloat();
            part.pivotY = origin.get(1).getAsFloat();
            part.pivotZ = origin.get(2).getAsFloat();
        }
        
        // Parse rotation
        if (bone.has("transform") && bone.getAsJsonObject("transform").has("rotation")) {
            JsonArray rotation = bone.getAsJsonObject("transform").getAsJsonArray("rotation");
            part.rotateX = (float) Math.toRadians(rotation.get(0).getAsFloat());
            part.rotateY = (float) Math.toRadians(rotation.get(1).getAsFloat());
            part.rotateZ = (float) Math.toRadians(rotation.get(2).getAsFloat());
        }
        
        // Parse cuboids/boxes
        if (bone.has("cuboids")) {
            JsonArray cuboids = bone.getAsJsonArray("cuboids");
            for (JsonElement element : cuboids) {
                JsonObject cuboid = element.getAsJsonObject();
                part.addCuboid(parseCuboid(cuboid));
            }
        }
        
        return part;
    }
    
    private ModelPart parseModel(JsonObject model) {
        String partName = model.has("part") ? model.get("part").getAsString() : "unknown";
        ModelPart part = new ModelPart(partName);
        
        // Parse translate
        if (model.has("translate")) {
            JsonArray translate = model.getAsJsonArray("translate");
            part.pivotX = translate.get(0).getAsFloat();
            part.pivotY = translate.get(1).getAsFloat();
            part.pivotZ = translate.get(2).getAsFloat();
        }
        
        // Parse rotate
        if (model.has("rotate")) {
            JsonArray rotate = model.getAsJsonArray("rotate");
            part.rotateX = (float) Math.toRadians(rotate.get(0).getAsFloat());
            part.rotateY = (float) Math.toRadians(rotate.get(1).getAsFloat());
            part.rotateZ = (float) Math.toRadians(rotate.get(2).getAsFloat());
        }
        
        // Parse boxes
        if (model.has("boxes")) {
            JsonArray boxes = model.getAsJsonArray("boxes");
            for (JsonElement element : boxes) {
                JsonObject box = element.getAsJsonObject();
                part.addCuboid(parseBox(box));
            }
        }
        
        // Parse submodels recursively
        if (model.has("submodels")) {
            JsonArray submodels = model.getAsJsonArray("submodels");
            for (JsonElement element : submodels) {
                part.children.add(parseModel(element.getAsJsonObject()));
            }
        }
        
        return part;
    }
    
    private Cuboid parseCuboid(JsonObject cuboid) {
        JsonArray uv = cuboid.getAsJsonArray("uv");
        JsonArray offset = cuboid.getAsJsonArray("offset");
        JsonArray dimensions = cuboid.getAsJsonArray("dimensions");
        
        return new Cuboid(
            offset.get(0).getAsFloat(),
            offset.get(1).getAsFloat(),
            offset.get(2).getAsFloat(),
            dimensions.get(0).getAsFloat(),
            dimensions.get(1).getAsFloat(),
            dimensions.get(2).getAsFloat(),
            uv.get(0).getAsInt(),
            uv.get(1).getAsInt()
        );
    }
    
    private Cuboid parseBox(JsonObject box) {
        JsonArray coordinates = box.getAsJsonArray("coordinates");
        JsonArray textureOffset = box.getAsJsonArray("textureOffset");
        
        return new Cuboid(
            coordinates.get(0).getAsFloat(),
            coordinates.get(1).getAsFloat(),
            coordinates.get(2).getAsFloat(),
            coordinates.get(3).getAsFloat(),
            coordinates.get(4).getAsFloat(),
            coordinates.get(5).getAsFloat(),
            textureOffset.get(0).getAsInt(),
            textureOffset.get(1).getAsInt()
        );
    }
    
    public void render(MatrixStack matrices, VertexConsumer buffer, int light, int overlay) {
        for (ModelPart part : parts) {
            part.render(matrices, buffer, light, overlay, textureWidth, textureHeight);
        }
    }
    
    public Identifier getTexture() {
        return texture;
    }
    
    // Model part class
    public static class ModelPart {
        public String name;
        public float pivotX, pivotY, pivotZ;
        public float rotateX, rotateY, rotateZ;
        public List<Cuboid> cuboids = new ArrayList<>();
        public List<ModelPart> children = new ArrayList<>();
        
        public ModelPart(String name) {
            this.name = name;
        }
        
        public void addCuboid(Cuboid cuboid) {
            cuboids.add(cuboid);
        }
        
        public void render(MatrixStack matrices, VertexConsumer buffer, int light, int overlay, int texWidth, int texHeight) {
            matrices.push();
            
            // Apply pivot
            matrices.translate(pivotX / 16.0f, pivotY / 16.0f, pivotZ / 16.0f);
            
            // Apply rotation
            if (rotateX != 0) matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotation(rotateX));
            if (rotateY != 0) matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotation(rotateY));
            if (rotateZ != 0) matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(rotateZ));
            
            // Render cuboids
            for (Cuboid cuboid : cuboids) {
                cuboid.render(matrices, buffer, light, overlay, texWidth, texHeight);
            }
            
            // Render children
            for (ModelPart child : children) {
                child.render(matrices, buffer, light, overlay, texWidth, texHeight);
            }
            
            matrices.pop();
        }
    }
    
    // Cuboid class
    public static class Cuboid {
        public float x, y, z;
        public float width, height, depth;
        public int u, v;
        
        public Cuboid(float x, float y, float z, float width, float height, float depth, int u, int v) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.width = width;
            this.height = height;
            this.depth = depth;
            this.u = u;
            this.v = v;
        }
        
        public void render(MatrixStack matrices, VertexConsumer buffer, int light, int overlay, int texWidth, int texHeight) {
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            Matrix3f normal = matrices.peek().getNormalMatrix();
            
            float x1 = x / 16.0f;
            float y1 = y / 16.0f;
            float z1 = z / 16.0f;
            float x2 = (x + width) / 16.0f;
            float y2 = (y + height) / 16.0f;
            float z2 = (z + depth) / 16.0f;
            
            // Calculate UV coordinates
            float u1 = u / (float) texWidth;
            float v1 = v / (float) texHeight;
            float u2 = (u + width) / (float) texWidth;
            float v2 = (v + height) / (float) texHeight;
            
            // Render all 6 faces
            renderQuad(matrix, normal, buffer, light, overlay,
                x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1, // Front
                u1, v1, u2, v2, 0, 0, -1);
            
            renderQuad(matrix, normal, buffer, light, overlay,
                x2, y1, z2, x1, y1, z2, x1, y2, z2, x2, y2, z2, // Back
                u1, v1, u2, v2, 0, 0, 1);
            
            renderQuad(matrix, normal, buffer, light, overlay,
                x1, y1, z2, x1, y1, z1, x1, y2, z1, x1, y2, z2, // Left
                u1, v1, u2, v2, -1, 0, 0);
            
            renderQuad(matrix, normal, buffer, light, overlay,
                x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1, // Right
                u1, v1, u2, v2, 1, 0, 0);
            
            renderQuad(matrix, normal, buffer, light, overlay,
                x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2, // Top
                u1, v1, u2, v2, 0, 1, 0);
            
            renderQuad(matrix, normal, buffer, light, overlay,
                x1, y1, z2, x2, y1, z2, x2, y1, z1, x1, y1, z1, // Bottom
                u1, v1, u2, v2, 0, -1, 0);
        }
        
        private void renderQuad(Matrix4f matrix, Matrix3f normal, VertexConsumer buffer, int light, int overlay,
                               float x1, float y1, float z1, float x2, float y2, float z2,
                               float x3, float y3, float z3, float x4, float y4, float z4,
                               float u1, float v1, float u2, float v2,
                               float nx, float ny, float nz) {
            buffer.vertex(matrix, x1, y1, z1).color(255, 255, 255, 255).texture(u1, v1).overlay(overlay).light(light).normal(nx, ny, nz);
            buffer.vertex(matrix, x2, y2, z2).color(255, 255, 255, 255).texture(u2, v1).overlay(overlay).light(light).normal(nx, ny, nz);
            buffer.vertex(matrix, x3, y3, z3).color(255, 255, 255, 255).texture(u2, v2).overlay(overlay).light(light).normal(nx, ny, nz);
            buffer.vertex(matrix, x4, y4, z4).color(255, 255, 255, 255).texture(u1, v2).overlay(overlay).light(light).normal(nx, ny, nz);
        }
    }
}
