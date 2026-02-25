package com.absolute.client.module.impl.combat;

import com.absolute.client.event.EventTarget;
import com.absolute.client.event.Player.EventMoveInput;
import com.absolute.client.event.Player.EventMotion;
import com.absolute.client.event.Render.EventRender3D;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.math.MathUtil;
import com.absolute.client.util.render.ShaderESPUtil;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class Aura extends Module {
    public static Aura INSTANCE;

    private final NumberSetting targetRange = new NumberSetting("Target Range", 8.0, 4.0, 15.0, 0.5);
    private final NumberSetting attackRange = new NumberSetting("Attack Range", 3.0, 1.0, 6.0, 0.1);
    
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    private final BooleanSetting animals = new BooleanSetting("Animals", false);
    private final BooleanSetting ignoreWalls = new BooleanSetting("Ignore Walls", false);
    
    private final BooleanSetting onlyCrit = new BooleanSetting("Only Crits", true);
    private final BooleanSetting autoAxe = new BooleanSetting("Auto Shield Break", true);

    private final ModeSetting rotationMode = new ModeSetting("Rotation", "LockView", "LockView", "Silent");
    private final BooleanSetting movementFix = new BooleanSetting("Movement Fix (Silent)", false);
    private final NumberSetting aimSpeed = new NumberSetting("Aim Speed", 45.0, 10.0, 100.0, 1.0); 
    
    private final BooleanSetting render = new BooleanSetting("Render Glow", true);
    private final ColorSetting glowColor = new ColorSetting("Glow Color", 0xFFFF0000); 

    private LivingEntity target = null;
    private float[] rotations = new float[2];
    private float[] lastRotations = new float[2];

    public Aura() {
        super("Aura", "100% Vanilla Packet Sequence.", Category.COMBAT, GLFW.GLFW_KEY_R);
        INSTANCE = this;
        
        addSetting(targetRange);
        addSetting(attackRange);
        addSetting(players);
        addSetting(mobs);
        addSetting(animals);
        addSetting(ignoreWalls);
        addSetting(onlyCrit);
        addSetting(autoAxe);
        addSetting(rotationMode);
        addSetting(movementFix);
        addSetting(aimSpeed);
        addSetting(render);
        addSetting(glowColor);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            rotations[0] = mc.player.getYaw();
            rotations[1] = mc.player.getPitch();
            lastRotations[0] = mc.player.getYaw();
            lastRotations[1] = mc.player.getPitch();
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        target = findTarget();

        if (target != null) {
            calculateRotations(target);

            // LockView açıksa rotasyonu gerçek kameraya uygula
            if (rotationMode.getValue().equals("LockView")) {
                mc.player.setYaw(rotations[0]);
                mc.player.setPitch(rotations[1]);
            }
        }
    }

    @EventTarget
    public void onMoveInput(EventMoveInput event) {
        if (target == null || !rotationMode.getValue().equals("Silent") || !movementFix.getValue()) return;
        MathUtil.fixMovement(event, rotations[0]);
    }

    // GRIM & VULCAN KESİN ÇÖZÜM: Vuruşu hareket (Move) paketinden tam bir milisaniye ÖNCE yapıyoruz.
    // Orijinal Minecraft tam olarak böyle çalışır!
    @EventTarget
    public void onMotion(EventMotion event) {
        if (mc.player == null || mc.world == null || target == null) return;

        if (!event.isPost()) {
            // Silent Mode açıksa pakete sahte açıları yerleştir
            if (rotationMode.getValue().equals("Silent")) {
                event.setYaw(rotations[0]);
                event.setPitch(rotations[1]);
            }

            // Vuruş işlemini hareket paketinden hemen önce yap!
            if (canAttack()) {
                performAttack(target);
            }
        }
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (target != null && render.getValue()) {
            ShaderESPUtil.renderEntityGlow(event.getMatrix(), target, glowColor.getRGB(), 5.0f);
        }
    }

    private void calculateRotations(LivingEntity target) {
        Vec3d targetPos = target.getBoundingBox().getCenter();
        float[] exactRot = MathUtil.calculateRotations(mc.player.getEyePos(), targetPos);
        
        float speed = aimSpeed.getValue().floatValue();
        float yawDiff = MathHelper.wrapDegrees(exactRot[0] - lastRotations[0]);
        float pitchDiff = exactRot[1] - lastRotations[1];

        yawDiff = Math.max(-speed, Math.min(speed, yawDiff));
        pitchDiff = Math.max(-speed, Math.min(speed, pitchDiff));

        float targetYaw = lastRotations[0] + yawDiff;
        float targetPitch = MathHelper.clamp(lastRotations[1] + pitchDiff, -90f, 90f);

        // Vulcan Type Q Fix: Mouse Yuvarlama
        float f = (float) (mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2);
        float gcd = f * f * f * 1.2f;

        targetYaw = Math.round(targetYaw / gcd) * gcd;
        targetPitch = Math.round(targetPitch / gcd) * gcd;

        rotations[0] = targetYaw;
        rotations[1] = targetPitch;

        lastRotations[0] = targetYaw;
        lastRotations[1] = targetPitch;
    }

    private boolean canAttack() {
        if (mc.player.distanceTo(target) > attackRange.getValue()) return false;
        if (mc.player.getAttackCooldownProgress(0.0f) < 1.0f) return false; 
        if (mc.player.isUsingItem()) return false;

        if (onlyCrit.getValue()) {
            boolean isFalling = mc.player.fallDistance > 0.0f && !mc.player.isOnGround();
            if (!isFalling && !mc.player.isInFluid()) return false; 
        }

        // VULCAN REACH FIX
        double eyeDist = mc.player.getEyePos().distanceTo(target.getBoundingBox().getCenter());
        if (eyeDist > attackRange.getValue() + 0.2) return false;

        // GRIM SIMULATION FIX:
        // Eğer LockView ise Vanilla "RayCast" yap. Senin elinle vurman gibi!
        if (rotationMode.getValue().equals("LockView")) {
            HitResult hit = mc.crosshairTarget;
            if (hit == null || hit.getType() != HitResult.Type.ENTITY) return false;
            
            EntityHitResult entityHit = (EntityHitResult) hit;
            if (entityHit.getEntity() != target) return false;
        } else {
            // Silent Mode için matematiksel kontrol
            float[] exactRot = MathUtil.calculateRotations(mc.player.getEyePos(), target.getBoundingBox().getCenter());
            float yawDiff = Math.abs(MathHelper.wrapDegrees(rotations[0] - exactRot[0]));
            if (yawDiff > 10.0f) return false; 
        }

        return true;
    }

    private void performAttack(LivingEntity target) {
        if (mc.interactionManager == null || mc.getNetworkHandler() == null) return;

        int previousSlot = mc.player.getInventory().selectedSlot;
        boolean switchedToAxe = false;

        if (autoAxe.getValue() && target instanceof PlayerEntity playerTarget && playerTarget.isBlocking()) {
            int axeSlot = findAxeInHotbar();
            if (axeSlot != -1 && axeSlot != previousSlot) {
                mc.player.getInventory().selectedSlot = axeSlot;
                mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(axeSlot));
                switchedToAxe = true;
            }
        }

        // BÜTÜN SAHTE SPRINT VE VELOCITY HACKLERİ SİLİNDİ!
        // Sadece orijinal Interaction Manager kullanıyoruz. Minecraft koşmayı kendisi durduracak!
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);

        if (switchedToAxe) {
            mc.player.getInventory().selectedSlot = previousSlot;
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));
        }
    }

    private LivingEntity findTarget() {
        List<LivingEntity> targets = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(entity -> entity instanceof LivingEntity)
                .map(entity -> (LivingEntity) entity)
                .filter(this::isValidTarget)
                .sorted(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .collect(Collectors.toList());

        return targets.isEmpty() ? null : targets.get(0);
    }

    private boolean isValidTarget(LivingEntity entity) {
        if (entity == mc.player || !entity.isAlive() || entity.isRemoved()) return false;
        
        if (mc.player.distanceTo(entity) > targetRange.getValue()) return false;
        if (!ignoreWalls.getValue() && !mc.player.canSee(entity)) return false;

        if (entity instanceof PlayerEntity) return players.getValue();
        if (entity instanceof HostileEntity) return mobs.getValue();
        if (entity instanceof AnimalEntity) return animals.getValue();

        return false;
    }

    private int findAxeInHotbar() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem) return i;
        }
        return -1;
    }

    public LivingEntity getTarget() {
        return target;
    }
}