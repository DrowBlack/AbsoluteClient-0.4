package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.item.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class Prediction extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Glow", "Line", "Glow");
    private final BooleanSetting pearls = new BooleanSetting("Pearls", true);
    private final BooleanSetting arrows = new BooleanSetting("Arrows", false);
    private final BooleanSetting tridents = new BooleanSetting("Tridents", false);
    private final BooleanSetting potions = new BooleanSetting("Potions", false);
    private final BooleanSetting snowballs = new BooleanSetting("Snowballs", false);
    private final BooleanSetting inHand = new BooleanSetting("In Hand", true);
    private final BooleanSetting showLanding = new BooleanSetting("Show Landing", true);
    private final BooleanSetting walls = new BooleanSetting("Through Walls", false);
    
    // Glow settings
    private final NumberSetting glowPoints = new NumberSetting("Glow Points", 5, 1, 20, 1);
    private final NumberSetting glowBrightSize = new NumberSetting("Bright Glow Size", 5.0, 1.0, 10.0, 0.5);
    private final NumberSetting glowFaintSize = new NumberSetting("Faint Glow Size", 1.5, 0.5, 5.0, 0.1);
    private final NumberSetting glowFaintAlpha = new NumberSetting("Faint Glow Alpha", 0.03, 0.01, 0.5, 0.01);
    
    private final ColorSetting color = new ColorSetting("Color", 0xFF00CCFF);

    private final List<PredictedPath> predictedPaths = new ArrayList<>();
    private final List<LandingPoint> landingPoints = new ArrayList<>();

    public Prediction() {
        super("Prediction", "Shows projectile trajectory prediction", Category.RENDER, 0);
        addSetting(mode);
        addSetting(pearls);
        addSetting(arrows);
        addSetting(tridents);
        addSetting(potions);
        addSetting(snowballs);
        addSetting(inHand);
        addSetting(showLanding);
        addSetting(walls);
        addSetting(glowPoints);
        addSetting(glowBrightSize);
        addSetting(glowFaintSize);
        addSetting(glowFaintAlpha);
        addSetting(color);
        
        // Show glow settings only in Glow mode
        glowPoints.setVisible(() -> mode.getValue().equals("Glow"));
        glowBrightSize.setVisible(() -> mode.getValue().equals("Glow"));
        glowFaintSize.setVisible(() -> mode.getValue().equals("Glow"));
        glowFaintAlpha.setVisible(() -> mode.getValue().equals("Glow"));
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        predictedPaths.clear();
        landingPoints.clear();

        try {
            // Predict held item
            if (inHand.getValue()) {
                ItemStack handStack = mc.player.getMainHandStack();
                Entity projectile = null;

                if (handStack.getItem() instanceof EnderPearlItem && pearls.getValue()) {
                    projectile = new EnderPearlEntity(mc.world, mc.player, handStack);
                } else if (handStack.getItem() instanceof TridentItem && tridents.getValue() && mc.player.isUsingItem()) {
                    projectile = new TridentEntity(mc.world, mc.player, handStack);
                } else if (handStack.getItem() instanceof BowItem && arrows.getValue() && mc.player.isUsingItem()) {
                    ItemStack arrowStack = new ItemStack(Items.ARROW);
                    projectile = new ArrowEntity(mc.world, mc.player, arrowStack, handStack);
                }

                if (projectile instanceof ProjectileEntity proj) {
                    float speed = getProjectileSpeed(proj);
                    setProjectileVelocity(proj, mc.player, mc.player.getPitch(), mc.player.getYaw(), speed);
                    predictPath(proj, true);
                }
            }

            // Predict existing projectiles
            for (Entity entity : mc.world.getEntities()) {
                if (isValidProjectile(entity)) {
                    predictPath(entity, false);
                }
            }
        } catch (Exception e) {
            // Silently catch errors to prevent crashes
        }
    }

    private boolean isValidProjectile(Entity entity) {
        if (entity instanceof EnderPearlEntity && pearls.getValue()) return true;
        if (entity instanceof ArrowEntity && arrows.getValue()) return true;
        if (entity instanceof TridentEntity && tridents.getValue()) return true;
        if (entity instanceof PotionEntity && potions.getValue()) return true;
        if (entity instanceof SnowballEntity && snowballs.getValue()) return true;
        return false;
    }

    private float getProjectileSpeed(ProjectileEntity projectile) {
        if (projectile instanceof EnderPearlEntity) return 1.5f;
        if (projectile instanceof TridentEntity) return 2.5f;
        if (projectile instanceof ArrowEntity) return 3.0f;
        return 1.5f;
    }

    private void setProjectileVelocity(ProjectileEntity entity, Entity shooter, float pitch, float yaw, float speed) {
        float f = -MathHelper.sin(yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(pitch * (float) (Math.PI / 180.0));
        float g = -MathHelper.sin(pitch * (float) (Math.PI / 180.0));
        float h = MathHelper.cos(yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(pitch * (float) (Math.PI / 180.0));
        
        Vec3d velocity = new Vec3d(f, g, h).normalize().multiply(speed);
        entity.setVelocity(velocity);
        
        Vec3d shooterMotion = shooter.getVelocity();
        entity.setVelocity(entity.getVelocity().add(shooterMotion.x, shooter.isOnGround() ? 0.0 : shooterMotion.y, shooterMotion.z));
    }

    private void predictPath(Entity entity, boolean isInHand) {
        try {
            List<Vec3d> positions = new ArrayList<>();
            Vec3d lastPos = entity.getPos();
            Vec3d lastMotion = entity.getVelocity();
            BlockHitResult hitResult = null;

            for (int i = 0; i < 150; i++) {
                Vec3d motion = lastMotion.multiply(0.99).add(0.0, -entity.getFinalGravity(), 0.0);
                Vec3d pos = lastPos.add(motion);

                hitResult = mc.world.raycast(new RaycastContext(
                    lastPos,
                    pos,
                    RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE,
                    entity
                ));

                if (hitResult.getType() != HitResult.Type.MISS) {
                    positions.add(hitResult.getPos());
                    break;
                }

                positions.add(pos);
                lastPos = pos;
                lastMotion = motion;
            }

            if (!positions.isEmpty()) {
                if (isInHand) {
                    landingPoints.add(new LandingPoint(positions.get(positions.size() - 1), hitResult));
                } else {
                    predictedPaths.add(new PredictedPath(entity, positions));
                }
            }
        } catch (Exception e) {
            // Silently catch errors
        }
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.player == null || mc.world == null) return;
        if (predictedPaths.isEmpty() && landingPoints.isEmpty()) return;

        try {
            Vec3d camPos = mc.gameRenderer.getCamera().getPos();
            
            int argb = color.getValue();
            int r = (argb >> 16) & 0xFF;
            int g = (argb >> 8) & 0xFF;
            int b = argb & 0xFF;
            int a = (argb >> 24) & 0xFF;
            if (a == 0) a = 255;

            if (mode.getValue().equals("Line")) {
                renderLineMode(matrices, camPos, r, g, b, a);
            } else {
                renderGlowMode(matrices, camPos, r, g, b, a);
            }

            if (showLanding.getValue()) {
                renderLandingPoints(matrices, camPos, r, g, b, a);
            }
        } catch (Exception e) {
            // Silently catch errors
        }
    }

    private void renderLineMode(MatrixStack matrices, Vec3d camPos, int r, int g, int b, int a) {
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());

        for (PredictedPath path : predictedPaths) {
            Vec3d prevPos = path.entity.getPos();
            
            for (Vec3d pos : path.positions) {
                Vec3d from = prevPos.subtract(camPos);
                Vec3d to = pos.subtract(camPos);
                
                RenderUtil2.drawLine(matrices, buffer,
                    (float)from.x, (float)from.y, (float)from.z,
                    (float)to.x, (float)to.y, (float)to.z,
                    r, g, b, a);
                
                prevPos = pos;
            }
        }

        immediate.draw();
    }

    private void renderGlowMode(MatrixStack matrices, Vec3d camPos, int r, int g, int b, int a) {
        matrices.push();
        
        if (walls.getValue()) {
            RenderSystem.disableDepthTest();
        }
        
        RenderSystem.enableBlend();
        // Use additive blending like rockstar (SRC_ALPHA + ONE)
        RenderSystem.blendFunc(
            com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA,
            com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE
        );
        RenderSystem.disableCull();
        
        Identifier texture = Identifier.of("absolute", "textures/bloom.png");
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        int points = glowPoints.getValue().intValue();
        float brightSizeMult = glowBrightSize.getValue().floatValue();
        float faintSizeMult = glowFaintSize.getValue().floatValue();
        float faintAlpha = glowFaintAlpha.getValue().floatValue();

        for (PredictedPath path : predictedPaths) {
            Vec3d prevPos = path.entity.getPos();
            
            // Draw glow from entity position to first path point
            if (!path.positions.isEmpty()) {
                Vec3d firstPos = path.positions.get(0);
                double distance = prevPos.distanceTo(firstPos);
                
                if (distance > 0.01 && prevPos.distanceTo(mc.player.getEyePos()) > 2.0) {
                    for (int i = 0; i < points; i++) {
                        float t = i / (float)points;
                        Vec3d interpolatedPos = prevPos.lerp(firstPos, t);
                        
                        // Small bright glow
                        drawGlowQuad(matrices, interpolatedPos.subtract(camPos), buffer, 
                            (float)distance / brightSizeMult, r, g, b, a);
                        // Large faint glow
                        drawGlowQuad(matrices, interpolatedPos.subtract(camPos), buffer, 
                            (float)distance * faintSizeMult, r, g, b, (int)(a * faintAlpha));
                    }
                }
                prevPos = firstPos;
            }
            
            // Draw glow along the path
            for (Vec3d pos : path.positions) {
                double distance = prevPos.distanceTo(pos);
                
                if (distance > 0.01 && pos.distanceTo(mc.player.getEyePos()) > 2.0) {
                    for (int i = 0; i < points; i++) {
                        float t = i / (float)points;
                        Vec3d interpolatedPos = prevPos.lerp(pos, t);
                        
                        // Small bright glow
                        drawGlowQuad(matrices, interpolatedPos.subtract(camPos), buffer, 
                            (float)distance / brightSizeMult, r, g, b, a);
                        // Large faint glow
                        drawGlowQuad(matrices, interpolatedPos.subtract(camPos), buffer, 
                            (float)distance * faintSizeMult, r, g, b, (int)(a * faintAlpha));
                    }
                }
                
                prevPos = pos;
            }
            
            // Draw large glow at potion landing position (like rockstar)
            if (path.entity instanceof PotionEntity && !path.positions.isEmpty()) {
                Vec3d lastPos = path.positions.get(path.positions.size() - 1);
                matrices.push();
                matrices.translate(lastPos.x - camPos.x, lastPos.y - camPos.y, lastPos.z - camPos.z);
                matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-90.0f));
                
                float size = 9.0f;
                Matrix4f matrix = matrices.peek().getPositionMatrix();
                
                buffer.vertex(matrix, -size/2, -size/2, 0).texture(0, 1).color(r, g, b, a);
                buffer.vertex(matrix, size/2, -size/2, 0).texture(1, 1).color(r, g, b, a);
                buffer.vertex(matrix, size/2, size/2, 0).texture(1, 0).color(r, g, b, a);
                buffer.vertex(matrix, -size/2, size/2, 0).texture(0, 0).color(r, g, b, a);
                
                matrices.pop();
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        matrices.pop();
    }

    private void drawGlowQuad(MatrixStack matrices, Vec3d pos, BufferBuilder buffer, float size, int r, int g, int b, int a) {
        matrices.push();
        matrices.translate(pos.x, pos.y, pos.z);
        matrices.multiply(mc.gameRenderer.getCamera().getRotation());
        
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        
        buffer.vertex(matrix, -size, -size, 0).texture(0, 1).color(r, g, b, a);
        buffer.vertex(matrix, size, -size, 0).texture(1, 1).color(r, g, b, a);
        buffer.vertex(matrix, size, size, 0).texture(1, 0).color(r, g, b, a);
        buffer.vertex(matrix, -size, size, 0).texture(0, 0).color(r, g, b, a);
        
        matrices.pop();
    }

    private void renderLandingPoints(MatrixStack matrices, Vec3d camPos, int r, int g, int b, int a) {
        matrices.push();
        
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        
        Identifier texture = Identifier.of("absolute", "textures/hit.png");
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        for (LandingPoint landing : landingPoints) {
            if (landing.hitResult != null && landing.hitResult.getType() == HitResult.Type.BLOCK) {
                matrices.push();
                matrices.translate(
                    landing.pos.x - camPos.x,
                    landing.pos.y - camPos.y,
                    landing.pos.z - camPos.z
                );
                matrices.multiply(landing.hitResult.getSide().getRotationQuaternion());
                matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-90.0f));
                
                float size = 1.0f;
                Matrix4f matrix = matrices.peek().getPositionMatrix();
                
                buffer.vertex(matrix, -size/2, -size/2, 0).texture(0, 1).color(r, g, b, 255);
                buffer.vertex(matrix, size/2, -size/2, 0).texture(1, 1).color(r, g, b, 255);
                buffer.vertex(matrix, size/2, size/2, 0).texture(1, 0).color(r, g, b, 255);
                buffer.vertex(matrix, -size/2, size/2, 0).texture(0, 0).color(r, g, b, 255);
                
                matrices.pop();
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
        matrices.pop();
    }

    private static class PredictedPath {
        Entity entity;
        List<Vec3d> positions;

        PredictedPath(Entity entity, List<Vec3d> positions) {
            this.entity = entity;
            this.positions = positions;
        }
    }

    private static class LandingPoint {
        Vec3d pos;
        BlockHitResult hitResult;

        LandingPoint(Vec3d pos, BlockHitResult hitResult) {
            this.pos = pos;
            this.hitResult = hitResult;
        }
    }
}
