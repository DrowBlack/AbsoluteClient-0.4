package com.absolute.client.module.impl.combat;

import com.absolute.client.event.EventTarget;
import com.absolute.client.event.Player.EventMotion;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.math.MathUtil;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class AutoCrystal extends Module {
    public static AutoCrystal INSTANCE;

    private final NumberSetting targetRange = new NumberSetting("Target Range", 5.0, 2.0, 8.0, 0.1);
    private final NumberSetting obbyDelay = new NumberSetting("Obby Delay (Ticks)", 1.0, 0.0, 10.0, 1.0); 
    private final NumberSetting aimSpeed = new NumberSetting("Aim Speed", 80.0, 10.0, 100.0, 1.0); 
    private final BooleanSetting autoSwitch = new BooleanSetting("Auto Switch", true); 

    private int delayTimer = 0;
    
    // İşlem yapılacak bloğun konumu
    private BlockPos targetBlock = null;
    
    // Yumuşak dönüş (Smooth Aim) açıları
    private float[] rotations = new float[2];
    private float[] lastRotations = new float[2];

    public AutoCrystal() {
        super("AutoCrystal", "Smart AC Safe Crystal Spammer.", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
        INSTANCE = this;
        addSetting(targetRange);
        addSetting(obbyDelay);
        addSetting(aimSpeed);
        addSetting(autoSwitch);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            rotations[0] = mc.player.getYaw();
            rotations[1] = mc.player.getPitch();
            lastRotations[0] = mc.player.getYaw();
            lastRotations[1] = mc.player.getPitch();
        }
        targetBlock = null;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        if (delayTimer > 0) {
            delayTimer--;
        }

        PlayerEntity target = findClosestTarget();
        if (target != null) {
            // Hedefin yanlarındaki en iyi ve EN BOŞ koordinatı zekice bul
            targetBlock = findBestPos(target);
            
            if (targetBlock != null) {
                calculateRotations(targetBlock);
            }
        } else {
            targetBlock = null;
        }
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (mc.player == null || mc.world == null || targetBlock == null) return;

        // GRIM BYPASS: Kafamız bloğa dönükken paket yollamak için Pre-Motion anı kullanıyoruz!
        if (!event.isPost()) {
            event.setYaw(rotations[0]);
            event.setPitch(rotations[1]);

            // Hedefe gerçekten baktığımızdan emin ol (Maksimum 15 derece sapma)
            float[] exactRot = MathUtil.calculateRotations(mc.player.getEyePos(), targetBlock.toCenterPos());
            float yawDiff = Math.abs(MathHelper.wrapDegrees(rotations[0] - exactRot[0]));
            float pitchDiff = Math.abs(rotations[1] - exactRot[1]);

            if (yawDiff < 15.0f && pitchDiff < 15.0f) {
                executePlacement(targetBlock);
            }
        }
    }

    private void executePlacement(BlockPos pos) {
        boolean isObby = mc.world.getBlockState(pos).isOf(Blocks.OBSIDIAN) || mc.world.getBlockState(pos).isOf(Blocks.BEDROCK);

        if (isObby) {
            // 1. DURUM: Orada Obsidyen varsa KRİSTAL KOY
            int crystalSlot = findItemInHotbar(Items.END_CRYSTAL);
            if (crystalSlot != -1) {
                // Kristali Obsidyenin tam üst yüzeyine (Direction.UP) tıklayarak yerleştirir
                placeItem(pos, Direction.UP, crystalSlot);
            }
        } else {
            // 2. DURUM: Orası boşsa OBSİDYEN KOY
            if (delayTimer > 0) return; // Sadece obsidyen koyarken ufak bir bekleme yap (Spam kick yememek için)

            int obbySlot = findItemInHotbar(Items.OBSIDIAN);
            if (obbySlot != -1) {
                // Havaya tıklamak AC flag atar. Bu yüzden zemindeki (pos.down) bloğun üstüne tıklıyoruz!
                placeItem(pos.down(), Direction.UP, obbySlot);
                delayTimer = obbyDelay.getValue().intValue(); 
            }
        }
    }

    private void placeItem(BlockPos clickPos, Direction direction, int slot) {
        if (mc.interactionManager == null || mc.getNetworkHandler() == null) return;

        int previousSlot = mc.player.getInventory().selectedSlot;
        boolean switched = false;

        if (autoSwitch.getValue() && slot != previousSlot) {
            mc.player.getInventory().selectedSlot = slot;
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
            switched = true;
        }

        // Vanilla tıklama simülasyonu
        BlockHitResult hitResult = new BlockHitResult(
                clickPos.toCenterPos().add(0, 0.5, 0), // Tıklanan yüzeyin tam merkezi
                direction, 
                clickPos, 
                false
        );

        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
        mc.player.swingHand(Hand.MAIN_HAND);

        // Eski silaha anında dön
        if (switched) {
            mc.player.getInventory().selectedSlot = previousSlot;
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));
        }
    }

    // --- ZEKİ HEDEF BULMA ALGORİTMASI ---
    private BlockPos findBestPos(PlayerEntity target) {
        BlockPos feet = target.getBlockPos();
        BlockPos bestObby = null;
        BlockPos bestAir = null;
        double minObbyDist = 999;
        double minAirDist = 999;

        // Adamın etrafındaki 5x3x5'lik geniş alanı tara (Hitbox sorunundan kurtulmak için)
        for (int x = -2; x <= 2; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -2; z <= 2; z++) {
                    // Adamın tam üstüne veya içine blok koymaya çalışma
                    if (x == 0 && z == 0) continue; 

                    BlockPos pos = feet.add(x, y, z);
                    
                    // Mesafe sınırımızı aşıyorsa atla
                    if (mc.player.getEyePos().distanceTo(pos.toCenterPos()) > targetRange.getValue()) continue;

                    double distToTarget = pos.toCenterPos().distanceTo(target.getPos());

                    // ÖNCELİK 1: Eğer orada zaten Obsidyen varsa ve üstü boşsa (Kristal koymaya hazırsa)
                    if ((mc.world.getBlockState(pos).isOf(Blocks.OBSIDIAN) || mc.world.getBlockState(pos).isOf(Blocks.BEDROCK)) && canPlaceCrystal(pos)) {
                        if (distToTarget < minObbyDist) {
                            minObbyDist = distToTarget;
                            bestObby = pos;
                        }
                    }
                    
                    // ÖNCELİK 2: Obsidyen yoksa, altı dolu (havada asılı olmayan) ve oyuncuya değmeyen boş bir yer bul
                    if (mc.world.getBlockState(pos).isReplaceable() && !mc.world.getBlockState(pos.down()).isReplaceable()) {
                        if (canPlaceObsidian(pos)) {
                            if (distToTarget < minAirDist) {
                                minAirDist = distToTarget;
                                bestAir = pos;
                            }
                        }
                    }
                }
            }
        }

        // Varsa Obsidyeni, yoksa Boş alanı döndür
        if (bestObby != null) return bestObby;
        return bestAir;
    }

    private boolean canPlaceCrystal(BlockPos pos) {
        // Kristal için bloğun üstü hava olmalı ve orada başka kristal vs. entity olmamalı
        BlockPos up = pos.up();
        return mc.world.getBlockState(up).isAir() && mc.world.getOtherEntities(null, new Box(up)).isEmpty();
    }

    private boolean canPlaceObsidian(BlockPos pos) {
        // Obsidyen konulacak yer tamamen boş olmalı (Oyuncuya çarpmamalı!)
        return mc.world.getOtherEntities(null, new Box(pos)).isEmpty();
    }

    // --- SMOOTH AIM ---
    private void calculateRotations(BlockPos targetPos) {
        float[] exactRot = MathUtil.calculateRotations(mc.player.getEyePos(), targetPos.toCenterPos());
        
        float speed = aimSpeed.getValue().floatValue();
        float yawDiff = MathHelper.wrapDegrees(exactRot[0] - lastRotations[0]);
        float pitchDiff = exactRot[1] - lastRotations[1];

        yawDiff = Math.max(-speed, Math.min(speed, yawDiff));
        pitchDiff = Math.max(-speed, Math.min(speed, pitchDiff));

        float targetYaw = lastRotations[0] + yawDiff;
        float targetPitch = MathHelper.clamp(lastRotations[1] + pitchDiff, -90f, 90f);

        // Vulcan Fare Yuvarlaması (GCD Fix)
        float f = (float) (mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2);
        float gcd = f * f * f * 1.2f;

        targetYaw = Math.round(targetYaw / gcd) * gcd;
        targetPitch = Math.round(targetPitch / gcd) * gcd;

        rotations[0] = targetYaw;
        rotations[1] = targetPitch;

        lastRotations[0] = targetYaw;
        lastRotations[1] = targetPitch;
    }

    private PlayerEntity findClosestTarget() {
        List<PlayerEntity> targets = StreamSupport.stream(mc.world.getPlayers().spliterator(), false)
                .filter(player -> player != mc.player && player.isAlive() && !player.isRemoved())
                .filter(player -> mc.player.distanceTo(player) <= targetRange.getValue())
                .sorted(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .collect(Collectors.toList());

        return targets.isEmpty() ? null : targets.get(0);
    }

    private int findItemInHotbar(net.minecraft.item.Item item) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) return i;
        }
        return -1;
    }
}