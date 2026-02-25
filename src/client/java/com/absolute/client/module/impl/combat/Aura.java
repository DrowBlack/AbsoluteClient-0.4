package com.absolute.client.module.impl.combat;

import com.absolute.client.event.EventTarget;
import com.absolute.client.event.Player.EventMoveInput;
import com.absolute.client.event.Player.EventMotion;
import com.absolute.client.event.Render.EventRender3D;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class Aura extends Module {
    public static Aura INSTANCE;

    // --- TARGETING SETTINGS ---
    private final NumberSetting range = new NumberSetting("Range", 3.0, 1.0, 6.0, 0.1);
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    private final BooleanSetting animals = new BooleanSetting("Animals", false);
    private final BooleanSetting ignoreWalls = new BooleanSetting("Ignore Walls", true);
    
    // --- COMBAT SETTINGS ---
    private final NumberSetting cooldown = new NumberSetting("Cooldown Progress", 95.0, 0.0, 100.0, 1.0);
    private final NumberSetting reactionDelay = new NumberSetting("Reaction Delay", 60.0, 0.0, 500.0, 1.0);
    private final BooleanSetting onlyCrit = new BooleanSetting("Only Crits", true);
    private final BooleanSetting attackWhileUsing = new BooleanSetting("Attack While Using", false);
    private final BooleanSetting autoAxe = new BooleanSetting("Auto Shield Break", true); // YENİ: Kalkan Kırıcı

    // --- ROTATION & MOVEMENT SETTINGS ---
    private final BooleanSetting rotate = new BooleanSetting("Rotate (Silent)", true);
    private final BooleanSetting movementFix = new BooleanSetting("Movement Fix", true);
    private final BooleanSetting ghostMode = new BooleanSetting("Ghost Mode", true); // YENİ: Ghost Mode
    private final NumberSetting ghostSpeed = new NumberSetting("Aim Speed", 25.0, 5.0, 50.0, 1.0); // YENİ: Yumuşatma Hızı
    
    // --- VISUAL SETTINGS ---
    private final BooleanSetting render = new BooleanSetting("Render Glow", true);
    private final ColorSetting glowColor = new ColorSetting("Glow Color", 0xFFFF0000); 

    private LivingEntity target = null;
    private float[] rotations = new float[2]; // 0 = Yaw, 1 = Pitch
    private long lastAttackTime = 0;

    public Aura() {
        super("Aura", "Premium KillAura with Ghost Mode & Auto Axe.", Category.COMBAT, GLFW.GLFW_KEY_R);
        INSTANCE = this;
        
        addSetting(range);
        addSetting(players);
        addSetting(mobs);
        addSetting(animals);
        addSetting(ignoreWalls);
        addSetting(cooldown);
        addSetting(reactionDelay);
        addSetting(onlyCrit);
        addSetting(attackWhileUsing);
        addSetting(autoAxe);
        addSetting(rotate);
        addSetting(movementFix);
        addSetting(ghostMode);
        addSetting(ghostSpeed);
        addSetting(render);
        addSetting(glowColor);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            rotations[0] = mc.player.getYaw();
            rotations[1] = mc.player.getPitch();
        }
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (mc.player == null || mc.world == null) return;

        if (!event.isPost()) {
            // PRE-MOTION
            target = findTarget();
            if (target != null && rotate.getValue()) {
                Vec3d targetPos = target.getBoundingBox().getCenter();
                float[] calcRot = MathUtil.calculateRotations(mc.player.getEyePos(), targetPos);
                
                if (ghostMode.getValue()) {
                    // Randomization (Jitter) ekliyoruz
                    float randomYaw = (float) ((Math.random() - 0.5) * 4.0);
                    float randomPitch = (float) ((Math.random() - 0.5) * 4.0);
                    
                    float targetYaw = calcRot[0] + randomYaw;
                    float targetPitch = calcRot[1] + randomPitch;

                    // Smoothing (Yumuşatma) işlemi
                    float yawDiff = MathHelper.wrapDegrees(targetYaw - rotations[0]);
                    float pitchDiff = targetPitch - rotations[1];
                    
                    float speed = ghostSpeed.getValue().floatValue();
                    yawDiff = Math.max(-speed, Math.min(speed, yawDiff));
                    pitchDiff = Math.max(-speed, Math.min(speed, pitchDiff));

                    rotations[0] += yawDiff;
                    rotations[1] = MathHelper.clamp(rotations[1] + pitchDiff, -90f, 90f);
                } else {
                    rotations[0] = calcRot[0];
                    rotations[1] = calcRot[1];
                }

                event.setYaw(rotations[0]);
                event.setPitch(rotations[1]);
            } else if (target == null) {
                // Hedef yoksa rotasyonları normal kameraya eşitle (ani snapleri önler)
                rotations[0] = mc.player.getYaw();
                rotations[1] = mc.player.getPitch();
            }
        } else {
            // POST-MOTION
            if (target != null && canAttack()) {
                performAttack(target);
            }
        }
    }

    @EventTarget
    public void onMoveInput(EventMoveInput event) {
        if (target == null || !rotate.getValue() || !movementFix.getValue()) return;
        MathUtil.fixMovement(event, rotations[0]);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (target != null && render.getValue()) {
            int hexColor = glowColor.getRGB();
            ShaderESPUtil.renderEntityGlow(event.getMatrix(), target, hexColor, 5.0f);
        }
    }

    // --- HELPER METHODS ---

    private LivingEntity findTarget() {
        List<LivingEntity> targets = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(entity -> entity instanceof LivingEntity)
                .map(entity -> (LivingEntity) entity)
                .filter(this::isValidTarget)
                .sorted(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .collect(Collectors.toList());

        if (targets.isEmpty()) return null;
        return targets.get(0);
    }

    private boolean isValidTarget(LivingEntity entity) {
        if (entity == mc.player || !entity.isAlive() || entity.isRemoved()) return false;
        if (mc.player.distanceTo(entity) > range.getValue()) return false;
        if (!ignoreWalls.getValue() && !mc.player.canSee(entity)) return false;

        if (entity instanceof PlayerEntity) return players.getValue();
        if (entity instanceof HostileEntity) return mobs.getValue();
        if (entity instanceof AnimalEntity) return animals.getValue();

        return false;
    }

    private boolean canAttack() {
        if (mc.player.isUsingItem() && !attackWhileUsing.getValue()) return false;
        if (mc.player.getAttackCooldownProgress(0.5f) < (cooldown.getValue().floatValue() / 100f)) return false;
        if (System.currentTimeMillis() - lastAttackTime < reactionDelay.getValue().longValue()) return false;

        if (onlyCrit.getValue()) {
            boolean isFalling = mc.player.fallDistance > 0.0f && !mc.player.isOnGround();
            if (!isFalling && !mc.player.isInFluid()) return false; 
        }

        // --- GRIM & VULCAN BYPASS (Strict Angle Check) ---
        if (target != null && ghostMode.getValue()) {
            float[] exactRot = MathUtil.calculateRotations(mc.player.getEyePos(), target.getBoundingBox().getCenter());
            float yawDiff = Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(rotations[0] - exactRot[0]));
            float pitchDiff = Math.abs(rotations[1] - exactRot[1]);
            
            if (yawDiff > 15.0f || pitchDiff > 15.0f) {
                return false;
            }
        }

        return true;
    }

    private void performAttack(LivingEntity target) {
        if (mc.interactionManager == null || mc.getNetworkHandler() == null) return;

        int previousSlot = mc.player.getInventory().selectedSlot;
        boolean switchedToAxe = false;

        // Auto Axe (Shield Break) Mantığı
        if (autoAxe.getValue() && target instanceof PlayerEntity playerTarget && playerTarget.isBlocking()) {
            int axeSlot = findAxeInHotbar();
            if (axeSlot != -1 && axeSlot != previousSlot) {
                // Sunucuya ve client'a slotu değiştiğimizi söylüyoruz
                mc.player.getInventory().selectedSlot = axeSlot;
                mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(axeSlot));
                switchedToAxe = true;
            }
        }

        // Saldırı İşlemi
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
        lastAttackTime = System.currentTimeMillis();

        // Baltayla kalkan kırdıktan sonra eski silaha (kılıca vs.) anında geri dön
        if (switchedToAxe) {
            mc.player.getInventory().selectedSlot = previousSlot;
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));
        }
    }

    private int findAxeInHotbar() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                return i;
            }
        }
        return -1;
    }

    public LivingEntity getTarget() {
        return target;
    }
}