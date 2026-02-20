package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.impl.client.HudEditor;
import com.absolute.client.settings.Setting;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.math.MathUtility;
import com.absolute.client.util.render.ThunderHackRenderUtil;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.HashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class HitParticles extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Stars", "Orbiz", "Stars", "Hearts", "Bloom", "Text");
    private final ModeSetting physics = new ModeSetting("Physics", "Fall", "Fall", "Fly");
    private final ColorSetting colorrr = new ColorSetting("Color", 0xFF00FF00); // Green with alpha 255
    private final BooleanSetting onlySelf = new BooleanSetting("Self", false);
    private final NumberSetting amount = new NumberSetting("Amount", 2, 1, 5, 1);
    private final NumberSetting lifeTime = new NumberSetting("LifeTime", 2, 1, 10, 1);
    private final NumberSetting speed = new NumberSetting("Speed", 2, 1, 20, 1);
    private final NumberSetting starsScale = new NumberSetting("Scale", 3, 1, 10, 0.1);
    private final ModeSetting colorMode = new ModeSetting("ColorMode", "Sync", "Custom", "Sync");
    private final ColorSetting colorH = new ColorSetting("HealColor", 0xFF2FFF50);
    private final ColorSetting colorD = new ColorSetting("DamageColor", 0xFFF14133);

    private final HashMap<Integer, Float> healthMap = new HashMap<>();
    private final CopyOnWriteArrayList<Particle> particles = new CopyOnWriteArrayList<>();

    public HitParticles() {
        super("HitParticles", "Renders particles when you hit entities.", Category.RENDER, 0);
        addSetting(mode);
        addSetting(physics);
        addSetting(colorrr);
        addSetting(onlySelf);
        addSetting(amount);
        addSetting(lifeTime);
        addSetting(speed);
        addSetting(starsScale);
        addSetting(colorMode);
        addSetting(colorH);
        addSetting(colorD);
    }

    @Override
    public void onTick() {
        if (mc.world == null || mc.player == null) return;
        
        particles.removeIf(Particle::update);

        if (mode.is("Text")) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity == null || mc.player.squaredDistanceTo(entity) > 256f || !entity.isAlive() || !(entity instanceof LivingEntity lent))
                    continue;

                int cVal = colorMode.is("Sync") ? HudEditor.getColor((int) MathUtility.random(1, 228)).getRGB() : colorrr.getValue();
                Color c = new Color(cVal);
                float health = lent.getHealth() + lent.getAbsorptionAmount();
                float lastHealth = healthMap.getOrDefault(entity.getId(), health);
                healthMap.put(entity.getId(), health);
                if (lastHealth == health)
                    continue;

                particles.add(new Particle((float) lent.getX(), MathUtility.random((float) (lent.getY() + lent.getHeight()), (float) lent.getY()), (float) lent.getZ(), c,
                        (float)MathUtility.random(0, 180), (float)MathUtility.random(10f, 60f), health - lastHealth));
            }
            return;
        }

        for (Entity entity : mc.world.getEntities()) {
            if (entity == null || !entity.isAlive() || !(entity instanceof LivingEntity))
                continue;
            
            LivingEntity livingEntity = (LivingEntity) entity;
            if (onlySelf.getValue() && livingEntity != mc.player)
                continue;
                
            // Check for hurt time to spawn particles
            if (livingEntity.hurtTime > 0) { // Spawn on any hit frame
                 int cVal = colorMode.is("Sync") ? HudEditor.getColor((int) MathUtility.random(1, 228)).getRGB() : colorrr.getValue();
                 Color c = new Color(cVal);
                for (int i = 0; i < amount.getValue().intValue(); i++) {
                    particles.add(new Particle((float) livingEntity.getX(), MathUtility.random((float) (livingEntity.getY() + livingEntity.getHeight()), (float) livingEntity.getY()), (float) livingEntity.getZ(), c, (float)MathUtility.random(0, 180), (float)MathUtility.random(10f, 60f), 0));
                }
            }
        }
    }

    @Override
    public void onRender3D(MatrixStack stack) {
        RenderSystem.disableDepthTest();
        if (mc.player != null && mc.world != null) {
            for (Particle particle : particles) {
                particle.render(stack);
            }
        }
        RenderSystem.enableDepthTest();
    }

    public class Particle {
        float x;
        float y;
        float z;

        float px;
        float py;
        float pz;

        float motionX;
        float motionY;
        float motionZ;

        float rotationAngle;
        float rotationSpeed;
        float health;

        long time;
        Color color;

        public Particle(float x, float y, float z, Color color, float rotationAngle, float rotationSpeed, float health) {
            this.x = x;
            this.y = y;
            this.z = z;
            px = x;
            py = y;
            pz = z;
            motionX = MathUtility.random(-(float) speed.getValue().floatValue() / 50f, (float) speed.getValue().floatValue() / 50f);
            motionY = MathUtility.random(-(float) speed.getValue().floatValue() / 50f, (float) speed.getValue().floatValue() / 50f);
            motionZ = MathUtility.random(-(float) speed.getValue().floatValue() / 50f, (float) speed.getValue().floatValue() / 50f);
            time = System.currentTimeMillis();
            this.color = color;
            this.rotationAngle = rotationAngle;
            this.rotationSpeed = rotationSpeed;
            this.health = health;
        }

        public long getTime() {
            return time;
        }

        public boolean update() {
            double sp = Math.sqrt(motionX * motionX + motionZ * motionZ);
            px = x;
            py = y;
            pz = z;

            x += motionX;
            y += motionY;
            z += motionZ;

            if (posBlock(x, y - starsScale.getValue().floatValue() / 10f, z)) {
                motionY = -motionY / 1.1f;
                motionX = motionX / 1.1f;
                motionZ = motionZ / 1.1f;
            } else {
                if (posBlock(x - sp, y, z - sp)
                        || posBlock(x + sp, y, z + sp)
                        || posBlock(x + sp, y, z - sp)
                        || posBlock(x - sp, y, z + sp)
                        || posBlock(x + sp, y, z)
                        || posBlock(x - sp, y, z)
                        || posBlock(x, y, z + sp)
                        || posBlock(x, y, z - sp)
                ) {
                    motionX = -motionX;
                    motionZ = -motionZ;
                }
            }

            if (physics.is("Fall"))
                motionY -= 0.035f;

            motionX /= 1.005f;
            motionZ /= 1.005f;
            motionY /= 1.005f;

            return System.currentTimeMillis() - getTime() > lifeTime.getValue().intValue() * 1000;
        }

        public void render(MatrixStack matrixStack) {
            float size = starsScale.getValue().floatValue();
            float scale = mode.is("Text") ? 0.025f * size : 0.07f;

            // Simple linear interpolation
            float tickDelta = mc.getRenderTickCounter().getTickDelta(false);
            final double posX = lerp(px, x, tickDelta) - mc.getEntityRenderDispatcher().camera.getPos().getX();
            final double posY = lerp(py, y, tickDelta) + 0.1 - mc.getEntityRenderDispatcher().camera.getPos().getY();
            final double posZ = lerp(pz, z, tickDelta) - mc.getEntityRenderDispatcher().camera.getPos().getZ();

            matrixStack.push();
            matrixStack.translate(posX, posY, posZ);

            matrixStack.scale(scale, scale, scale);

            matrixStack.translate(size / 2, size / 2, size / 2);
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));

            if (mode.is("Text"))
                matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180));
            else {
                 rotationAngle += (float) (com.absolute.client.util.AnimationUtil.getDelta() * rotationSpeed * 10f); // Scale up a bit as typical rotation speeds might expect different units or be faster
                 matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotationAngle));
            }

            matrixStack.translate(-size / 2, -size / 2, -size / 2);

            // Use the particle's stored color (which is java.awt.Color, but we need int for RenderUtil)
            // RenderUtil methods accept both or int, checking ThunderHackRenderUtil..
            // Assuming ThunderHackRenderUtil methods accept int or Color. 
            // Previous code passed 'color' which is java.awt.Color.
            
            switch (mode.getValue()) {
                case "Orbiz":
                    ThunderHackRenderUtil.drawOrbiz(matrixStack, 0.0f, 0.3, color);
                    ThunderHackRenderUtil.drawOrbiz(matrixStack, -0.1f, 0.5, color);
                    ThunderHackRenderUtil.drawOrbiz(matrixStack, -0.2f, 0.7, color);
                    break;
                case "Stars":
                    ThunderHackRenderUtil.drawStar(matrixStack, color, size);
                    break;
                case "Hearts":
                    ThunderHackRenderUtil.drawHeart(matrixStack, color, size);
                    break;
                case "Bloom":
                    ThunderHackRenderUtil.drawBloom(matrixStack, color, size);
                    break;
                case "Text":
                     // Use mc.textRenderer for now
                     matrixStack.scale(-1, -1, 1); // Flip for text
                     mc.textRenderer.draw(MathUtility.round(health, 2) + " ", 0f, 0f, (health > 0 ? colorH.getValue() : colorD.getValue()), false, matrixStack.peek().getPositionMatrix(), mc.getBufferBuilders().getEntityVertexConsumers(), net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL, 0, 0xF000F0);
                     matrixStack.scale(-1, -1, 1);
                    break;
            }

            matrixStack.scale(0.8f, 0.8f, 0.8f);
            matrixStack.pop();
        }

        private boolean posBlock(double x, double y, double z) {
            Block b = mc.world.getBlockState(BlockPos.ofFloored(x, y, z)).getBlock();
            return (!(b instanceof AirBlock) && b != Blocks.WATER && b != Blocks.LAVA);
        }
        
        private double lerp(double start, double end, float delta) {
            return start + (end - start) * delta;
        }
    }
}
