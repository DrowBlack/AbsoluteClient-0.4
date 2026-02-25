package com.absolute.client.module.impl.combat;

import com.absolute.client.event.EventTarget;
import com.absolute.client.event.Player.EventMoveInput;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.math.MathUtil;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class TargetStrafe extends Module {
    public static TargetStrafe INSTANCE;

    // YENİ: Vulcan ve Grim için "Legit" (Sadece input ve Sprint kullanan) mod
    private final ModeSetting mode = new ModeSetting("Mode", "Legit", "Legit", "Velocity");
    
    private final NumberSetting targetRange = new NumberSetting("Target Range", 8.0, 3.0, 15.0, 0.5);
    private final NumberSetting range = new NumberSetting("Keep Distance", 2.5, 1.0, 8.0, 0.1);
    
    private final BooleanSetting jump = new BooleanSetting("Auto Jump", true);
    private final BooleanSetting spiral = new BooleanSetting("Spiral", true);
    private final NumberSetting speedMultiplier = new NumberSetting("Speed Multiplier", 0.28, 0.1, 0.5, 0.01); // Sadece Velocity modunda işe yarar

    private float direction = 1.0f;
    private LivingEntity target = null;

    public TargetStrafe() {
        super("TargetStrafe", "Actively moves around the target flawlessly.", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
        INSTANCE = this;

        addSetting(mode);
        addSetting(targetRange);
        addSetting(range);
        addSetting(jump);
        addSetting(spiral);
        addSetting(speedMultiplier);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        target = findTarget();
        if (target == null) return;

        // VELOCITY MODU: Sadece eski, hizli ama riskli modu secmek istersen burasi calisir
        if (mode.getValue().equals("Velocity")) {
            double distance = mc.player.distanceTo(target);
            if (mc.player.horizontalCollision && mc.player.isOnGround()) direction = -direction;

            double forward = 0.0;
            double strafe = 0.0;
            double sRange = range.getValue();

            if (distance > sRange + 0.8) {
                forward = 1.0;
            } else if (distance < sRange - 0.3) {
                forward = -1.0;
            }

            if (spiral.getValue()) {
                strafe = direction;
            }

            if (forward != 0.0 || strafe != 0.0) {
                float[] rotations = MathUtil.calculateRotations(mc.player.getEyePos(), target.getBoundingBox().getCenter());
                setSpeed(rotations[0], forward, strafe, speedMultiplier.getValue().floatValue());
            }
        }
    }

    @EventTarget
    public void onMoveInput(EventMoveInput event) {
        if (mc.player == null || mc.world == null || target == null) return;

        double distance = mc.player.distanceTo(target);

        if (mc.player.horizontalCollision && mc.player.isOnGround()) {
            direction = -direction;
        }

        float moveForward = 0.0f;
        float moveStrafe = 0.0f;

        // TİTREME (JITTER) FİX: İleri gitmek için 0.8 pay ver, geri gelmek için 0.3 pay ver.
        // Bu sayede hedef aralığına girdiğinde "dur/koş" döngüsüne girip kafayı yemeyecek.
        double sRange = range.getValue();
        if (distance > sRange + 0.8) {
            moveForward = 1.0f; 
        } else if (distance < sRange - 0.3) {
            moveForward = -1.0f;
        }

        if (spiral.getValue()) {
            moveStrafe = direction;
        }

        boolean isMoving = moveForward != 0.0f || moveStrafe != 0.0f;

        // ZIPLAMA FİX: Hedef menzilinden çıkmasıyla alakası yok. Hareket ediyorsa zıpla.
        if (jump.getValue() && isMoving && mc.player.isOnGround()) {
            mc.player.jump();
        }

        if (mode.getValue().equals("Legit")) {
            // Sadece sprint tuşunu basılı tut
            if (moveForward > 0) mc.player.setSprinting(true);

            // LEGIT MOVEMENT FIX: Kameran nereye bakarsa baksın, hedefe göre W, A, S, D inputlarını hesapla.
            float[] rotations = MathUtil.calculateRotations(mc.player.getEyePos(), target.getBoundingBox().getCenter());
            float targetYaw = rotations[0];
            float yawDiff = MathHelper.wrapDegrees(mc.player.getYaw() - targetYaw);
            
            // Matematiksel Input Rotasyonu (Karakteri klavye ile itiyormuş gibi simüle eder)
            double rad = Math.toRadians(yawDiff);
            float calcForward = (float) (moveForward * Math.cos(rad) + moveStrafe * Math.sin(rad));
            float calcStrafe = (float) (moveStrafe * Math.cos(rad) - moveForward * Math.sin(rad));

            // Inputların oyun sınırlarını (-1 ile 1) geçmesini engelle
            float max = Math.max(Math.abs(calcForward), Math.abs(calcStrafe));
            if (max > 1.0f) {
                calcForward /= max;
                calcStrafe /= max;
            }

            event.setForward(calcForward);
            event.setStrafe(calcStrafe);

        } else if (mode.getValue().equals("Velocity")) {
            // Velocity modunda karakteri biz ittiğimiz için senin W, A, S, D basmalarını iptal et.
            if (isMoving) {
                event.setForward(0.0f);
                event.setStrafe(0.0f);
            }
        }
    }

    private LivingEntity findTarget() {
        List<LivingEntity> targets = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(entity -> entity instanceof PlayerEntity)
                .map(entity -> (LivingEntity) entity)
                .filter(entity -> entity != mc.player && entity.isAlive() && !entity.isRemoved())
                .filter(entity -> mc.player.distanceTo(entity) <= targetRange.getValue())
                .sorted(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .collect(Collectors.toList());

        return targets.isEmpty() ? null : targets.get(0);
    }

    // Bu metod sadece ayardan "Velocity" seçildiğinde çalışır. Legit'te devre dışıdır.
    private void setSpeed(float yaw, double forward, double strafe, double speed) {
        if (forward != 0.0 && strafe != 0.0) {
            forward *= 0.7071;
            strafe *= 0.7071;
        }

        double angle = Math.toRadians(yaw + 90.0);
        
        if (forward > 0) {
            if (strafe > 0) angle -= Math.toRadians(45);
            else if (strafe < 0) angle += Math.toRadians(45);
        } else if (forward < 0) {
            angle += Math.toRadians(180);
            if (strafe > 0) angle += Math.toRadians(45);
            else if (strafe < 0) angle -= Math.toRadians(45);
        } else {
            if (strafe > 0) angle -= Math.toRadians(90);
            else if (strafe < 0) angle += Math.toRadians(90);
        }

        double motionX = Math.cos(angle) * speed;
        double motionZ = Math.sin(angle) * speed;

        mc.player.setVelocity(motionX, mc.player.getVelocity().y, motionZ);
    }
}