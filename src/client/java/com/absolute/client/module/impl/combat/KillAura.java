package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

import net.minecraft.item.Item;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class KillAura extends Module {
    private final NumberSetting range = new NumberSetting("Range", 4.0, 1.0, 6.0, 0.1);
    private final NumberSetting delay = new NumberSetting("Delay", 10, 0, 20, 1);
    private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", true);
    private final BooleanSetting animals = new BooleanSetting("Animals", false);
    private final BooleanSetting onlyWeapon = new BooleanSetting("Weapon Only", false);
    private final BooleanSetting autoDelay = new BooleanSetting("Auto Delay", true);

    private final BooleanSetting render = new BooleanSetting("Render", true);
    private final ColorSetting boxColor = new ColorSetting("Box Color", 0x40FF0000); // Semi-transparent Red
    private final ColorSetting outlineColor = new ColorSetting("Outline Color", 0xFFFF0000); // Red
    private final NumberSetting opacity = new NumberSetting("Opacity", 100, 0, 255, 1);

    private Entity target;
    private int timer = 0;

    private static KillAura INSTANCE;

    public KillAura() {
        super("KillAura", "Automatically attacks entities", Category.COMBAT, GLFW.GLFW_KEY_R);
        INSTANCE = this;
        addSetting(range);
// ... existing settings ...
        addSetting(delay);
        addSetting(autoDelay);
        addSetting(rotate);
        addSetting(players);
        addSetting(mobs);
        addSetting(animals);
        addSetting(onlyWeapon);
        addSetting(render);
        addSetting(boxColor);
        addSetting(outlineColor);
        addSetting(opacity);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            target = null;
            return;
        }

        if (onlyWeapon.getValue() && !isHoldingWeapon()) {
            target = null;
            return;
        }

        target = getClosestEntity();
        if (target != null) {
            if (autoDelay.getValue()) {
                if (mc.player.getAttackCooldownProgress(0.5f) < 1.0f)
                    return;
            } else {
                timer++;
                if (timer < delay.getValue())
                    return;
            }

            timer = 0;
            if (rotate.getValue()) {
                float[] rotations = getRotations(target);
                com.absolute.client.util.RotationUtils.setRotation(rotations[0], rotations[1]);
            }
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    @Override
    public void onRender3D(net.minecraft.client.util.math.MatrixStack matrices) {
        if (target != null && render.getValue()) {
            int boxHex = boxColor.getRGB();
            int outlineHex = outlineColor.getRGB();
            double op = opacity.getValue() / 255.0;

            // Extract ARGB for Box
            float a = (float) op; // Use opacity setting for fill
            float r = ((boxHex >> 16) & 0xFF) / 255.0f;
            float g = ((boxHex >> 8) & 0xFF) / 255.0f;
            float b = (boxHex & 0xFF) / 255.0f;

            // Extract ARGB for Outline
            float oA = ((outlineHex >> 24) & 0xFF) / 255.0f;
            float oR = ((outlineHex >> 16) & 0xFF) / 255.0f;
            float oG = ((outlineHex >> 8) & 0xFF) / 255.0f;
            float oB = (outlineHex & 0xFF) / 255.0f;

            com.absolute.client.util.RenderUtil2.drawFilledBox(matrices,
                    target.getBoundingBox().offset(-mc.getEntityRenderDispatcher().camera.getPos().x,
                            -mc.getEntityRenderDispatcher().camera.getPos().y,
                            -mc.getEntityRenderDispatcher().camera.getPos().z),
                    r, g, b, a);
            com.absolute.client.util.RenderUtil2.drawBox(matrices,
                    target.getBoundingBox().offset(-mc.getEntityRenderDispatcher().camera.getPos().x,
                            -mc.getEntityRenderDispatcher().camera.getPos().y,
                            -mc.getEntityRenderDispatcher().camera.getPos().z),
                    oR, oG, oB, oA);
        }
    }

    private boolean isHoldingWeapon() {
        if (mc.player == null)
            return false;
        Item item = mc.player.getMainHandStack().getItem();
        String name = item.getClass().getSimpleName();
        return name.contains("Sword") || name.contains("Axe") || name.contains("Trident");
    }

    private Entity getClosestEntity() {
        if (mc.player == null || mc.world == null)
            return null;

        List<Entity> targets = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(entity -> entity instanceof LivingEntity)
                .filter(entity -> entity != mc.player)
                .filter(entity -> mc.player.distanceTo(entity) <= range.getValue())
                .filter(entity -> !entity.isRemoved())
                .filter(this::isValidTarget)
                .sorted(Comparator.comparingDouble(entity -> mc.player.distanceTo(entity)))
                .collect(Collectors.toList());

        if (targets.isEmpty())
            return null;
        return targets.get(0);
    }

    private boolean isValidTarget(Entity entity) {
        if (entity instanceof PlayerEntity)
            return players.getValue();
        if (entity instanceof net.minecraft.entity.mob.Monster)
            return mobs.getValue(); // Hostiles
        if (entity instanceof net.minecraft.entity.passive.AnimalEntity
                || entity instanceof net.minecraft.entity.passive.PassiveEntity)
            return animals.getValue(); // Passives
        return false;
    }

    private float[] getRotations(Entity entity) {
        if (mc.player == null)
            return new float[] { 0, 0 };

        Vec3d eyePos = mc.player.getEyePos();
        Vec3d targetPos = entity.getPos().add(0, entity.getHeight() / 2, 0); // Aim at center

        double diffX = targetPos.x - eyePos.x;
        double diffY = targetPos.y - eyePos.y;
        double diffZ = targetPos.z - eyePos.z;
        double dist = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) (Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f);
        float pitch = (float) -Math.toDegrees(Math.atan2(diffY, dist));

        return new float[] {
                mc.player.getYaw() + MathHelper.wrapDegrees(yaw - mc.player.getYaw()),
                mc.player.getPitch() + MathHelper.wrapDegrees(pitch - mc.player.getPitch())
        };
    }

    public Entity getTarget() {
        return target;
    }

    public static KillAura getInstance() {
        return INSTANCE;
    }
}
