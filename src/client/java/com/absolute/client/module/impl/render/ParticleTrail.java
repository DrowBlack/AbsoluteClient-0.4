package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.impl.client.HudEditor;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.math.MathUtility;
import com.absolute.client.util.render.ThunderHackRenderUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import java.awt.Color;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * ParticleTrail Module
 * Creates beautiful particle trails behind the player based on movement
 * Features multiple trail types, colors, and physics modes
 */
public class ParticleTrail extends Module {

    // Trail Settings
    private final ModeSetting trailType = new ModeSetting("Trail Type", "Stars", 
        "Stars", "Hearts", "Bloom", "Orbiz");
    
    private final ModeSetting spawnMode = new ModeSetting("Spawn Mode", "Movement", 
        "Movement", "Always", "Sprint", "Jump", "Fly");
    
    private final ModeSetting colorMode = new ModeSetting("Color Mode", "Sync", 
        "Sync", "Custom", "Rainbow", "Gradient");
    
    private final ColorSetting customColor = new ColorSetting("Custom Color", 0xFF00FFFF);
    private final ColorSetting gradientColor = new ColorSetting("Gradient Color", 0xFFFF00FF);
    
    // Particle Properties
    private final NumberSetting density = new NumberSetting("Density", 3, 1, 10, 1);
    private final NumberSetting lifeTime = new NumberSetting("Life Time", 2, 0.5, 10, 0.5);
    private final NumberSetting size = new NumberSetting("Size", 3, 0.5, 10, 0.1);
    private final NumberSetting speed = new NumberSetting("Speed", 1, 0.1, 5, 0.1);
    
    // Physics
    private final ModeSetting physics = new ModeSetting("Physics", "Float", 
        "Float", "Fall", "Rise", "Explode", "Spiral");
    
    private final BooleanSetting fadeOut = new BooleanSetting("Fade Out", true);
    private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
    private final NumberSetting rotationSpeed = new NumberSetting("Rotation Speed", 5, 1, 20, 1);
    
    // Advanced
    private final BooleanSetting velocityBased = new BooleanSetting("Velocity Based", true);
    private final NumberSetting maxDistance = new NumberSetting("Max Distance", 32, 8, 128, 8);

    private final CopyOnWriteArrayList<TrailParticle> particles = new CopyOnWriteArrayList<>();
    private double lastX, lastY, lastZ;

    public ParticleTrail() {
        super("ParticleTrail", "Creates particle trails behind your movement", Category.RENDER, 0);
        
        addSetting(trailType);
        addSetting(spawnMode);
        addSetting(colorMode);
        addSetting(customColor);
        addSetting(gradientColor);
        addSetting(density);
        addSetting(lifeTime);
        addSetting(size);
        addSetting(speed);
        addSetting(physics);
        addSetting(fadeOut);
        addSetting(rotate);
        addSetting(rotationSpeed);
        addSetting(velocityBased);
        addSetting(maxDistance);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            lastX = mc.player.getX();
            lastY = mc.player.getY();
            lastZ = mc.player.getZ();
        }
        particles.clear();
    }

    @Override
    public void onDisable() {
        particles.clear();
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        
        // Remove old particles
        particles.removeIf(TrailParticle::update);
        
        // Check if we should spawn particles
        if (!shouldSpawnParticles()) return;
        
        // Calculate movement
        double dx = mc.player.getX() - lastX;
        double dy = mc.player.getY() - lastY;
        double dz = mc.player.getZ() - lastZ;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        
        // Spawn particles based on density and movement
        int particlesToSpawn = density.getValue().intValue();
        
        if (velocityBased.getValue()) {
            particlesToSpawn = (int) Math.max(1, particlesToSpawn * Math.min(distance * 10, 3));
        }
        
        if (distance > 0.01 || spawnMode.is("Always")) {
            for (int i = 0; i < particlesToSpawn; i++) {
                spawnParticle();
            }
        }
        
        lastX = mc.player.getX();
        lastY = mc.player.getY();
        lastZ = mc.player.getZ();
    }

    private boolean shouldSpawnParticles() {
        if (mc.player == null) return false;
        
        switch (spawnMode.getValue()) {
            case "Always":
                return true;
            case "Movement":
                return mc.player.getVelocity().lengthSquared() > 0.001;
            case "Sprint":
                return mc.player.isSprinting();
            case "Jump":
                return !mc.player.isOnGround();
            case "Fly":
                return mc.player.getAbilities().flying;
            default:
                return false;
        }
    }

    private void spawnParticle() {
        if (mc.player == null) return;
        
        // Spawn position with slight randomization
        float offsetX = MathUtility.random(-0.3f, 0.3f);
        float offsetY = MathUtility.random(0f, 0.5f);
        float offsetZ = MathUtility.random(-0.3f, 0.3f);
        
        float x = (float) mc.player.getX() + offsetX;
        float y = (float) mc.player.getY() + offsetY;
        float z = (float) mc.player.getZ() + offsetZ;
        
        // Get color
        Color color = getParticleColor();
        
        // Create particle
        TrailParticle particle = new TrailParticle(x, y, z, color);
        particles.add(particle);
    }

    private Color getParticleColor() {
        switch (colorMode.getValue()) {
            case "Custom":
                return new Color(customColor.getValue(), true);
            case "Rainbow":
                return Color.getHSBColor((System.currentTimeMillis() % 3000) / 3000f, 1f, 1f);
            case "Gradient":
                float progress = (particles.size() % 20) / 20f;
                return blendColors(new Color(customColor.getValue(), true), 
                                 new Color(gradientColor.getValue(), true), progress);
            case "Sync":
            default:
                return HudEditor.getColor((int) MathUtility.random(1, 228));
        }
    }

    private Color blendColors(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() * (1 - ratio) + c2.getRed() * ratio);
        int g = (int) (c1.getGreen() * (1 - ratio) + c2.getGreen() * ratio);
        int b = (int) (c1.getBlue() * (1 - ratio) + c2.getBlue() * ratio);
        int a = (int) (c1.getAlpha() * (1 - ratio) + c2.getAlpha() * ratio);
        return new Color(r, g, b, a);
    }

    @Override
    public void onRender3D(MatrixStack stack) {
        if (mc.player == null || mc.world == null) return;
        
        RenderSystem.disableDepthTest();
        
        for (TrailParticle particle : particles) {
            // Distance culling
            double dist = mc.player.squaredDistanceTo(particle.x, particle.y, particle.z);
            if (dist > maxDistance.getValue() * maxDistance.getValue()) continue;
            
            particle.render(stack);
        }
        
        RenderSystem.enableDepthTest();
    }

    public class TrailParticle {
        float x, y, z;
        float px, py, pz;
        float motionX, motionY, motionZ;
        float rotationAngle;
        float spiralAngle;
        long spawnTime;
        Color color;

        public TrailParticle(float x, float y, float z, Color color) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.px = x;
            this.py = y;
            this.pz = z;
            this.color = color;
            this.spawnTime = System.currentTimeMillis();
            this.rotationAngle = MathUtility.random(0, 360);
            this.spiralAngle = 0;
            
            // Initialize motion based on physics mode
            initializeMotion();
        }

        private void initializeMotion() {
            float speedMult = speed.getValue().floatValue() / 10f;
            
            switch (physics.getValue()) {
                case "Float":
                    motionX = MathUtility.random(-0.02f, 0.02f) * speedMult;
                    motionY = MathUtility.random(-0.01f, 0.01f) * speedMult;
                    motionZ = MathUtility.random(-0.02f, 0.02f) * speedMult;
                    break;
                case "Fall":
                    motionX = MathUtility.random(-0.01f, 0.01f) * speedMult;
                    motionY = -0.05f * speedMult;
                    motionZ = MathUtility.random(-0.01f, 0.01f) * speedMult;
                    break;
                case "Rise":
                    motionX = MathUtility.random(-0.01f, 0.01f) * speedMult;
                    motionY = 0.05f * speedMult;
                    motionZ = MathUtility.random(-0.01f, 0.01f) * speedMult;
                    break;
                case "Explode":
                    motionX = MathUtility.random(-0.1f, 0.1f) * speedMult;
                    motionY = MathUtility.random(-0.1f, 0.1f) * speedMult;
                    motionZ = MathUtility.random(-0.1f, 0.1f) * speedMult;
                    break;
                case "Spiral":
                    motionX = 0;
                    motionY = 0.02f * speedMult;
                    motionZ = 0;
                    break;
            }
        }

        public boolean update() {
            px = x;
            py = y;
            pz = z;
            
            // Update position
            if (physics.is("Spiral")) {
                spiralAngle += 10f * speed.getValue().floatValue();
                float radius = 0.3f;
                x += Math.cos(Math.toRadians(spiralAngle)) * radius * 0.1f;
                z += Math.sin(Math.toRadians(spiralAngle)) * radius * 0.1f;
                y += motionY;
            } else {
                x += motionX;
                y += motionY;
                z += motionZ;
            }
            
            // Apply physics
            if (physics.is("Fall")) {
                motionY -= 0.003f;
            } else if (physics.is("Float")) {
                motionY += Math.sin(System.currentTimeMillis() / 200.0) * 0.001f;
            }
            
            // Damping
            motionX *= 0.98f;
            motionY *= 0.98f;
            motionZ *= 0.98f;
            
            // Rotation
            if (rotate.getValue()) {
                rotationAngle += rotationSpeed.getValue().floatValue();
            }
            
            // Check lifetime
            long age = System.currentTimeMillis() - spawnTime;
            return age > lifeTime.getValue().floatValue() * 1000;
        }

        public void render(MatrixStack matrixStack) {
            float particleSize = size.getValue().floatValue();
            float scale = 0.07f;
            
            // Calculate interpolated position
            float tickDelta = mc.getRenderTickCounter().getTickDelta(false);
            double posX = lerp(px, x, tickDelta) - mc.getEntityRenderDispatcher().camera.getPos().getX();
            double posY = lerp(py, y, tickDelta) - mc.getEntityRenderDispatcher().camera.getPos().getY();
            double posZ = lerp(pz, z, tickDelta) - mc.getEntityRenderDispatcher().camera.getPos().getZ();
            
            // Calculate alpha for fade out
            Color renderColor = color;
            if (fadeOut.getValue()) {
                long age = System.currentTimeMillis() - spawnTime;
                float lifeProgress = age / (lifeTime.getValue().floatValue() * 1000f);
                int alpha = (int) ((1f - lifeProgress) * color.getAlpha());
                renderColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, alpha));
            }
            
            matrixStack.push();
            matrixStack.translate(posX, posY, posZ);
            matrixStack.scale(scale, scale, scale);
            
            // Billboard rotation
            matrixStack.translate(particleSize / 2, particleSize / 2, particleSize / 2);
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
            
            if (rotate.getValue()) {
                matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotationAngle));
            }
            
            matrixStack.translate(-particleSize / 2, -particleSize / 2, -particleSize / 2);
            
            // Render based on trail type
            renderParticleType(matrixStack, renderColor, particleSize);
            
            matrixStack.pop();
        }

        private void renderParticleType(MatrixStack matrixStack, Color color, float size) {
            switch (trailType.getValue()) {
                case "Stars":
                    ThunderHackRenderUtil.drawStar(matrixStack, color, size);
                    break;
                case "Hearts":
                    ThunderHackRenderUtil.drawHeart(matrixStack, color, size);
                    break;
                case "Bloom":
                    ThunderHackRenderUtil.drawBloom(matrixStack, color, size);
                    break;
                case "Orbiz":
                    ThunderHackRenderUtil.drawOrbiz(matrixStack, 0.0f, 0.3, color);
                    break;
            }
        }

        private double lerp(double start, double end, float delta) {
            return start + (end - start) * delta;
        }
    }
}
