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
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class Aura extends Module {
    public static Aura INSTANCE;

    // --- CLICKGUI AYARLARI ---
    private final NumberSetting range = new NumberSetting("Range", 3.0, 1.0, 6.0, 0.1);
    
    private final BooleanSetting rotate = new BooleanSetting("Rotate (Silent)", true);
    private final BooleanSetting movementFix = new BooleanSetting("Movement Fix", true);
    
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    private final BooleanSetting animals = new BooleanSetting("Animals", false);
    
    private final BooleanSetting ignoreWalls = new BooleanSetting("Ignore Walls", true);
    private final BooleanSetting onlyCrit = new BooleanSetting("Only Crits", true);
    private final BooleanSetting attackWhileUsing = new BooleanSetting("Attack While Using", false);
    
    // Shader ESP Ayarları
    private final BooleanSetting render = new BooleanSetting("Render Glow", true);
    private final ColorSetting glowColor = new ColorSetting("Glow Color", 0xFFFF0000); // Kırmızı

    private LivingEntity target = null;
    private float[] rotations = new float[2]; // 0 = Yaw, 1 = Pitch

    public Aura() {
        super("Aura", "Premium, highly optimized KillAura for HvH.", Category.COMBAT, GLFW.GLFW_KEY_R);
        INSTANCE = this;
        
        // ClickGUI'ye ayarları ekliyoruz
        addSetting(range);
        addSetting(rotate);
        addSetting(movementFix);
        addSetting(players);
        addSetting(mobs);
        addSetting(animals);
        addSetting(ignoreWalls);
        addSetting(onlyCrit);
        addSetting(attackWhileUsing);
        addSetting(render);
        addSetting(glowColor);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (event.isPost() || mc.player == null || mc.world == null) return;

        target = findTarget();
        if (target == null) return;

        Vec3d targetPos = target.getBoundingBox().getCenter();

        // Rotasyon işlemleri
        if (rotate.getValue()) {
            rotations = MathUtil.calculateRotations(mc.player.getEyePos(), targetPos);
            // Sunucuya karakterin baktığı yönü değiştirerek yolla (Silent)
            event.setYaw(rotations[0]);
            event.setPitch(rotations[1]);
        }

        // Saldırı işlemi
        if (canAttack()) {
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    @EventTarget
    public void onMoveInput(EventMoveInput event) {
        if (target == null || !rotate.getValue() || !movementFix.getValue()) return;
        
        // Karakterin kafası hedefe kilitliyken düz yürümesini sağlar
        MathUtil.fixMovement(event, rotations[0]);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (target != null && render.getValue()) {
            // ClickGUI'den seçilen ColorSetting rengini doğrudan Shader ESP'ye veriyoruz!
            int hexColor = glowColor.getRGB();
                ShaderESPUtil.renderEntityGlow(event.getMatrix(), target, hexColor, 5.0f);
        }
    }

    // --- YARDIMCI METOTLAR ---

    private LivingEntity findTarget() {
        List<LivingEntity> targets = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(entity -> entity instanceof LivingEntity)
                .map(entity -> (LivingEntity) entity)
                .filter(this::isValidTarget)
                .sorted(Comparator.comparingDouble(e -> mc.player.distanceTo(e))) // En yakını bul
                .collect(Collectors.toList());

        if (targets.isEmpty()) return null;
        return targets.get(0);
    }

    private boolean isValidTarget(LivingEntity entity) {
        if (entity == mc.player || !entity.isAlive() || entity.isRemoved()) return false;
        if (mc.player.distanceTo(entity) > range.getValue()) return false;
        
        // Duvar arkası kontrolü
        if (!ignoreWalls.getValue() && !mc.player.canSee(entity)) return false;

        // Hedef türleri
        if (entity instanceof PlayerEntity) return players.getValue();
        if (entity instanceof HostileEntity) return mobs.getValue();
        if (entity instanceof AnimalEntity) return animals.getValue();

        return false;
    }

    private boolean canAttack() {
        if (mc.player.isUsingItem() && !attackWhileUsing.getValue()) return false;
        
        // Silah bekleme süresi (1.0f = Tam dolu)
        if (mc.player.getAttackCooldownProgress(0.5f) < 1.0f) return false;

        // Sadece Kritik vurma mantığı
        if (onlyCrit.getValue()) {
            boolean isFalling = mc.player.fallDistance > 0.0f && !mc.player.isOnGround();
            if (!isFalling && !mc.player.isInFluid()) return false; 
        }

        return true;
    }

    public LivingEntity getTarget() {
        return target;
    }
}