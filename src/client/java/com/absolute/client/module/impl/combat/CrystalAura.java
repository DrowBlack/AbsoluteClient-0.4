package com.absolute.client.module.impl.combat;

import com.absolute.client.event.Event;
import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.DamageUtils;
import com.absolute.client.util.RenderUtils;
import com.absolute.client.util.RotationUtils;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.Difficulty;
import org.lwjgl.glfw.GLFW;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

public class CrystalAura extends Module {

    // Page
    private final ModeSetting page = new ModeSetting("Page", "Place", "Place", "Break", "Damages", "Render");

    // Place
    private final BooleanSetting doPlace = new BooleanSetting("Place", true);
    private final NumberSetting placeRange = new NumberSetting("Place Range", 5.0, 1.0, 6.0, 0.1);
    private final NumberSetting placeDelay = new NumberSetting("Place Delay", 0.0, 0.0, 20.0, 1.0);
    private final BooleanSetting placeRotate = new BooleanSetting("Place Rotate", true);
    private final BooleanSetting placeSwing = new BooleanSetting("Place Swing", true);
    private final BooleanSetting placeIgnoreItems = new BooleanSetting("Ignore Items", true);
    private final BooleanSetting placeIgnoreCrystals = new BooleanSetting("Ignore Crystals", true);
    private final BooleanSetting placeStrictDirection = new BooleanSetting("Strict Direction", true);
    private final BooleanSetting placeSwapBack = new BooleanSetting("Swap Back", true); // Not fully implemented
    private final BooleanSetting placeMultitask = new BooleanSetting("Multitask Place", false);
    private final BooleanSetting placeIgnoreTerrain = new BooleanSetting("Ignore Terrain", true);
    private final BooleanSetting placeAntiFeetTrap = new BooleanSetting("Anti Feet Trap", true);
    private final NumberSetting placeAntiFeetTrapFactor = new NumberSetting("Feet Trap Factor", 0.8, 0.5, 1.0, 0.05);

    // Break
    private final BooleanSetting doBreak = new BooleanSetting("Break", true);
    private final NumberSetting breakRange = new NumberSetting("Break Range", 5.0, 1.0, 7.0, 0.1);
    private final NumberSetting breakInhibit = new NumberSetting("Inhibit", 4.0, 1.0, 20.0, 1.0);
    private final NumberSetting breakDelay = new NumberSetting("Break Delay", 0.0, 0.0, 20.0, 1.0);
    private final BooleanSetting breakRotate = new BooleanSetting("Break Rotate", true);
    private final BooleanSetting breakSwing = new BooleanSetting("Break Swing", true);
    private final BooleanSetting breakMultitask = new BooleanSetting("Multitask Break", false);
    private final NumberSetting breakAge = new NumberSetting("Break Age", 0.0, 0.0, 20.0, 1.0);
    private final ModeSetting breakSequential = new ModeSetting("Sequential", "None", "None", "Full");

    // Damages
    private final BooleanSetting assumeBestArmor = new BooleanSetting("Assume Best Armor", true);
    private final BooleanSetting noSelfPop = new BooleanSetting("No Self Pop", true);
    private final NumberSetting minDamage = new NumberSetting("Min Damage", 4.0, 0.0, 36.0, 0.5);
    private final NumberSetting maxSelfDamage = new NumberSetting("Max Self Damage", 8.0, 0.0, 36.0, 0.5);
    private final NumberSetting balance = new NumberSetting("Balance", 4.0, 2.0, 6.0, 1.0);
    private final NumberSetting healthBalance = new NumberSetting("Health Balance", 0.2, 0.0, 1.0, 0.05);
    private final NumberSetting armorBalance = new NumberSetting("Armor Balance", 0.2, 0.0, 1.0, 0.05);

    // Targeting
    private final BooleanSetting targetPlayers = new BooleanSetting("Players", true);
    private final BooleanSetting targetMobs = new BooleanSetting("Mobs", false);
    private final BooleanSetting targetAnimals = new BooleanSetting("Animals", false);

    // Render
    private final BooleanSetting render = new BooleanSetting("Render", true);
    private final BooleanSetting debug = new BooleanSetting("Debug", false);

    private int breakTimer, placeTimer = 0;
    private PlaceTarget lastPlaceTarget = null;
    public float lastTotalDamage;
    float lastCalcTimeMs = 0;
    private final Map<Integer, Integer> crystalHits = new HashMap<>();
    private final Map<Long, Integer> crystalPlaces = new HashMap<>();
    private final ExecutorService calcExecutor = Executors.newSingleThreadExecutor();
    private volatile Future<?> runningTask;
    private final AtomicReference<PlaceTarget> asyncBest = new AtomicReference<>();
    private volatile PlaceTarget bestPlace;

    public CrystalAura() {
        super("CrystalAura", "Automatically places and breaks crystals", Category.COMBAT, GLFW.GLFW_KEY_Y);

        addSetting(page);

        // Place
        addSetting(doPlace.setVisible(() -> page.getValue().equals("Place")));
        addSetting(placeRange.setVisible(() -> page.getValue().equals("Place") && doPlace.getValue()));
        addSetting(placeDelay.setVisible(() -> page.getValue().equals("Place") && doPlace.getValue()));
        addSetting(placeRotate.setVisible(() -> page.getValue().equals("Place") && doPlace.getValue()));
        addSetting(placeSwing.setVisible(() -> page.getValue().equals("Place") && doPlace.getValue()));
        addSetting(placeIgnoreItems.setVisible(() -> page.getValue().equals("Place") && doPlace.getValue()));
        addSetting(placeIgnoreCrystals.setVisible(() -> page.getValue().equals("Place") && doPlace.getValue()));
        addSetting(placeStrictDirection.setVisible(() -> page.getValue().equals("Place") && doPlace.getValue()));
        addSetting(placeSwapBack.setVisible(() -> page.getValue().equals("Place") && doPlace.getValue()));
        addSetting(placeMultitask.setVisible(() -> page.getValue().equals("Place") && doPlace.getValue()));
        addSetting(placeIgnoreTerrain.setVisible(() -> page.getValue().equals("Place") && doPlace.getValue()));
        addSetting(placeAntiFeetTrap.setVisible(() -> page.getValue().equals("Place") && doPlace.getValue()));
        addSetting(placeAntiFeetTrapFactor.setVisible(
                () -> page.getValue().equals("Place") && doPlace.getValue() && placeAntiFeetTrap.getValue()));

        // Break
        addSetting(doBreak.setVisible(() -> page.getValue().equals("Break")));
        addSetting(breakRange.setVisible(() -> page.getValue().equals("Break") && doBreak.getValue()));
        addSetting(breakInhibit.setVisible(() -> page.getValue().equals("Break") && doBreak.getValue()));
        addSetting(breakDelay.setVisible(() -> page.getValue().equals("Break") && doBreak.getValue()));
        addSetting(breakRotate.setVisible(() -> page.getValue().equals("Break") && doBreak.getValue()));
        addSetting(breakSwing.setVisible(() -> page.getValue().equals("Break") && doBreak.getValue()));
        addSetting(breakMultitask.setVisible(() -> page.getValue().equals("Break") && doBreak.getValue()));
        addSetting(breakAge.setVisible(() -> page.getValue().equals("Break") && doBreak.getValue()));
        addSetting(breakSequential.setVisible(() -> page.getValue().equals("Break") && doBreak.getValue()));

        // Damages
        addSetting(assumeBestArmor.setVisible(() -> page.getValue().equals("Damages")));
        addSetting(noSelfPop.setVisible(() -> page.getValue().equals("Damages")));
        addSetting(minDamage.setVisible(() -> page.getValue().equals("Damages")));
        addSetting(maxSelfDamage.setVisible(() -> page.getValue().equals("Damages")));
        addSetting(balance.setVisible(() -> page.getValue().equals("Damages")));
        addSetting(healthBalance.setVisible(() -> page.getValue().equals("Damages")));
        addSetting(armorBalance.setVisible(() -> page.getValue().equals("Damages")));

        addSetting(targetPlayers.setVisible(() -> page.getValue().equals("Damages")));
        addSetting(targetMobs.setVisible(() -> page.getValue().equals("Damages")));
        addSetting(targetAnimals.setVisible(() -> page.getValue().equals("Damages")));

        // Render
        addSetting(render.setVisible(() -> page.getValue().equals("Render")));
        addSetting(debug.setVisible(() -> page.getValue().equals("Render")));
    }

    @Override
    public void onEnable() {
        breakTimer = 0;
        placeTimer = 0;
        lastTotalDamage = 0;
        lastCalcTimeMs = 0;
        lastPlaceTarget = null;
        crystalPlaces.clear();
        crystalHits.clear();
    }

    @Override
    public void onTick() {
        long start = System.nanoTime();
        if (mc.player == null || mc.player.isDead())
            return;

        update();

        long tickId = mc.world.getTime();

        if (runningTask == null || runningTask.isDone()) {
            AutoCrystalSnapshot.AsyncDebugInfo dbg = new AutoCrystalSnapshot.AsyncDebugInfo(tickId);

            AutoCrystalSnapshot snap = doSnapshot(tickId, dbg);
            runningTask = calcExecutor.submit(() -> {
                PlaceTarget best = findNextPlaceTargetForSnapshot(snap, dbg);
                asyncBest.set(best);

                if (debug.getValue()) {
                    float ms = (System.nanoTime() - dbg.startNs) / 1_000_000f;
                    mc.execute(() -> {
                        // Print to chat safely if needed, avoided for span
                    });
                }
            });
        }

        if (this.asyncBest.get() != null) {
            BlockPos pos = this.asyncBest.get().pos;
            BlockPos base = pos.down();

            Vec3d crystalPos = new Vec3d(base.getX() + 0.5, base.getY() + 1.0, base.getZ() + 0.5);

            float realDamage = calculateDamage(crystalPos, true);

            if (realDamage > 0.0f) {
                bestPlace = new PlaceTarget(pos, realDamage);
                lastTotalDamage = realDamage;
            } else {
                bestPlace = null;
            }
        } else {
            bestPlace = null;
        }

        if (doBreak.getValue()) {
            if (breakTimer > 0)
                breakTimer--;
            else
                doBreakLogic();
        }

        if (doPlace.getValue()) {
            if (placeTimer > 0)
                placeTimer--;
            else {
                if (bestPlace != null) {
                    doPlaceLogic(bestPlace);
                }
            }
        }

        lastCalcTimeMs = (System.nanoTime() - start) / 1_000_000f;
    }

    @Override
    public void onPacketReceive(PacketEvent event) {
        if (event.getPacket() instanceof EntitiesDestroyS2CPacket packet) {
            for (int id : packet.getEntityIds()) {
                crystalHits.remove(id);
            }
        }

        if (event.getPacket() instanceof EntitySpawnS2CPacket packet) {
            if (breakSequential.getValue().equals("Full")) {
                if (packet.getEntityType() == net.minecraft.entity.EntityType.END_CRYSTAL) {
                    Vec3d pos = new Vec3d(packet.getX(), packet.getY(), packet.getZ());
                    EndCrystalEntity fake = new EndCrystalEntity(mc.world, pos.x, pos.y, pos.z);
                    fake.setId(packet.getEntityId());
                    doBreakOnNetty(fake);
                }
            }
        }
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null || lastPlaceTarget == null || !render.getValue())
            return;

        BlockPos pos = lastPlaceTarget.pos.down();
        Box box = new Box(pos);

        // Simple color
        float r = 1.0f;
        float g = 0.0f;
        float b = 0.0f;
        float a = 0.4f;

        RenderUtils.drawBox(matrices, box, r, g, b, a);
    }

    private void doBreakOnNetty(EndCrystalEntity crystal) {
        if (!breakMultitask.getValue() && mc.player.isUsingItem()) {
            return;
        }

        if (breakRotate.getValue()) {
            // Logic to rotate
            float[] rots = RotationUtils.getRotations(mc.player.getEyePos(), crystal.getBoundingBox().getCenter());
            RotationUtils.setRotation(rots[0], rots[1]);
        }

        if (!canBreak(crystal)) {
            return;
        }

        mc.getNetworkHandler().sendPacket(PlayerInteractEntityC2SPacket.attack(crystal, mc.player.isSneaking()));

        if (breakSwing.getValue())
            mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

    private void doBreakLogic() {
        BreakTarget target = bestCrystal();
        if (target == null)
            return;

        if (!breakMultitask.getValue() && mc.player.isUsingItem())
            return;

        if (breakRotate.getValue()) {
            float[] rots = RotationUtils.getRotations(mc.player.getEyePos(),
                    target.crystal.getBoundingBox().getCenter());
            RotationUtils.setRotation(rots[0], rots[1]);
        }

        if (!canBreak(target.crystal))
            return;

        int id = target.crystal.getId();
        int hits = crystalHits.getOrDefault(id, 0);

        if (hits >= breakInhibit.getValue() && target.crystal.age < 20)
            return;

        mc.interactionManager.attackEntity(mc.player, target.crystal);

        if (breakSwing.getValue())
            mc.player.swingHand(Hand.MAIN_HAND);

        crystalHits.put(id, hits + 1);

        breakTimer = (int) breakDelay.getValue().doubleValue();
    }

    private BreakTarget bestCrystal() {
        BreakTarget best = null;

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof EndCrystalEntity crystal))
                continue;

            if (e.age < breakAge.getValue())
                continue; // age vs tickCount

            long posKey = crystal.getBlockPos().asLong();

            if (crystal.age < 20 && !crystalPlaces.containsKey(posKey))
                continue;

            float totalDamage = calculateDamage(crystal.getPos(), false);
            if (totalDamage <= -0.9f)
                continue;

            if (best == null || totalDamage > best.totalDamage)
                best = new BreakTarget(crystal, totalDamage);
        }

        if (best != null && best.totalDamage <= 0.0f)
            return null;

        return best;
    }

    private boolean canBreak(EndCrystalEntity crystal) {
        if (!breakRotate.getValue())
            return true;

        // Simplified reach check
        return mc.player.distanceTo(crystal) <= breakRange.getValue();
    }

    private void doPlaceLogic(PlaceTarget target) {
        if (target == null)
            return;
        if (target.totalDamage < 0)
            return;

        // Use RotationUtils
        if (placeRotate.getValue()) {
            Vec3d center = Vec3d.ofCenter(target.pos);
            float[] rots = RotationUtils.getRotations(mc.player.getEyePos(), center);
            RotationUtils.setRotation(rots[0], rots[1]);
        }

        BlockHitResult result = new BlockHitResult(Vec3d.ofCenter(target.pos), Direction.UP, target.pos.down(), false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, result);

        if (placeSwing.getValue())
            mc.player.swingHand(Hand.MAIN_HAND);

        lastPlaceTarget = target;

        crystalPlaces.put(target.pos.asLong(), 0);
        placeTimer = (int) placeDelay.getValue().doubleValue();
    }

    private AutoCrystalSnapshot doSnapshot(long tickId, AutoCrystalSnapshot.AsyncDebugInfo dbg) {
        Vec3d eyePos = mc.player.getEyePos();
        BlockPos playerPos = mc.player.getBlockPos();

        double pr = placeRange.getValue();
        double br = breakRange.getValue();
        double minDmg = minDamage.getValue();

        List<? extends PlayerEntity> players = mc.world.getPlayers();
        // We will ignore this and iterate over all entities instead
        // dbg.targetsTotal = players.size();

        ArrayList<AutoCrystalSnapshot.TargetData> targets = new ArrayList<>();

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity living))
                continue;
            if (e == mc.player)
                continue;

            if (e instanceof PlayerEntity) {
                if (!targetPlayers.getValue())
                    continue;
            } else if (e instanceof net.minecraft.entity.mob.Monster) {
                if (!targetMobs.getValue())
                    continue;
            } else if (e instanceof net.minecraft.entity.passive.AnimalEntity) {
                if (!targetAnimals.getValue())
                    continue;
            } else {
                continue;
            }

            dbg.targetsValid++;

            int resistanceAmp = -1;
            if (living.hasStatusEffect(StatusEffects.RESISTANCE))
                resistanceAmp = living.getStatusEffect(StatusEffects.RESISTANCE).getAmplifier();

            // Armor check simplified for snapshot
            float armor = (float) living.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.ARMOR);
            float toughness = (float) living
                    .getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.ARMOR_TOUGHNESS);

            targets.add(new AutoCrystalSnapshot.TargetData(e.getId(), e.getPos(), e.getBoundingBox(), armor, toughness,
                    resistanceAmp, 0, 0, 0, living.getHealth(), living.getAbsorptionAmount(), false));
        }

        int r = (int) Math.ceil(pr);
        int rr = r * r;

        ArrayList<BlockPos> candidates = new ArrayList<>();

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (x * x + y * y + z * z > rr)
                        continue;

                    BlockPos pos = playerPos.add(x, y, z);
                    BlockPos base = pos.down();

                    BlockState baseState = mc.world.getBlockState(base);
                    if (!baseState.isOf(Blocks.OBSIDIAN) && !baseState.isOf(Blocks.BEDROCK)) {
                        dbg.candidatesBadBase++;
                        continue;
                    }

                    if (!mc.world.getBlockState(pos).isAir()) {
                        dbg.candidatesNotAir++;
                        continue;
                    }

                    if (mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos)) > pr) {
                        dbg.candidatesOutPlaceRange++;
                        continue;
                    }

                    // Entity collision check
                    Box checkIntersects = new Box(
                            base.getX(), base.getY() + 1, base.getZ(),
                            base.getX() + 1, base.getY() + 2, base.getZ() + 1);

                    boolean blocked = false;
                    for (Entity e : mc.world.getOtherEntities(null, checkIntersects)) {
                        if (placeIgnoreItems.getValue() && e instanceof net.minecraft.entity.ItemEntity)
                            continue;
                        if (placeIgnoreCrystals.getValue() && e instanceof EndCrystalEntity && e.age < 5)
                            continue;
                        if (e instanceof EndCrystalEntity && e.getBlockPos().equals(pos))
                            continue;
                        blocked = true;
                        break;
                    }

                    if (blocked) {
                        dbg.candidatesBlocked++;
                        continue;
                    }
                    dbg.candidatesTotal++;
                    candidates.add(pos);
                }
            }
        }

        return new AutoCrystalSnapshot(tickId, mc.player.getId(), eyePos, playerPos, pr, br, minDmg,
                assumeBestArmor.getValue(), mc.world.getDifficulty(), true, mc.world,
                targets.toArray(new AutoCrystalSnapshot.TargetData[0]), candidates.toArray(new BlockPos[0]));
    }

    private PlaceTarget findNextPlaceTargetForSnapshot(AutoCrystalSnapshot snap,
            AutoCrystalSnapshot.AsyncDebugInfo dbg) {
        PlaceTarget best = null;

        for (BlockPos pos : snap.candidatePos()) {
            BlockPos base = pos.down();
            Vec3d crystalPos = new Vec3d(base.getX() + 0.5, base.getY() + 1.0, base.getZ() + 0.5);

            float dmg = calculateDamageForSnapshot(crystalPos, snap, dbg);
            if (dmg < 0)
                continue;

            if (best == null || dmg > best.totalDamage) {
                best = new PlaceTarget(pos, dmg);
            }
        }

        if (best != null)
            dbg.bestFound = 1;
        return best;
    }

    private float calculateDamageForSnapshot(Vec3d explosionPos, AutoCrystalSnapshot snap,
            AutoCrystalSnapshot.AsyncDebugInfo dbg) {
        float total = 0.0f;
        boolean any = false;

        for (var t : snap.targets()) {
            double dist = t.pos().distanceTo(explosionPos);
            if (dist > 12.0)
                continue;

            float exposure = calculateExposure(explosionPos, t.box(), snap.level());

            double impact = (1.0 - (dist / 12.0)) * exposure;
            if (impact <= 0.0)
                continue;

            float baseDamage = (float) ((impact * impact + impact) / 2.0 * 7.0 * 12.0 + 1.0);

            Difficulty difficulty = snap.difficulty();
            if (difficulty == Difficulty.PEACEFUL)
                baseDamage = 0;
            else if (difficulty == Difficulty.EASY)
                baseDamage = Math.min(baseDamage / 2f + 1f, baseDamage);
            else if (difficulty == Difficulty.HARD)
                baseDamage = baseDamage * 3f / 2f;

            if (t.resistanceAmp() >= 0) {
                int amplifier = (t.resistanceAmp() + 1) * 5;
                baseDamage = baseDamage * (1 - (amplifier / 25f));
            }

            baseDamage = DamageUtils.getDamageLeft(baseDamage, t.armor(), t.toughness());

            if (snap.assumeBestArmor()) {
                baseDamage = baseDamage * (1 - (20f / 25f));
            }

            if (t.id() == snap.selfId()) {
                if (baseDamage > maxSelfDamage.getValue()) {
                    dbg.dmgRejectedSelf++;
                    return -1f;
                }
                if (noSelfPop.getValue() && baseDamage + 1.5f >= t.health() + t.absorption()) {
                    dbg.dmgRejectedNoSelfPop++;
                    return -1f;
                }
                continue;
            }

            if (baseDamage < minDamage.getValue()) {
                dbg.dmgRejectedMin++;
                continue;
            }

            total += baseDamage;
            any = true;
        }
        return any ? total : -1.0f;
    }

    private float calculateExposure(Vec3d source, Box box, net.minecraft.world.World world) {
        double d = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
        double e = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
        double f = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
        double g = (1.0 - Math.floor(1.0 / d) * d) / 2.0;
        double h = (1.0 - Math.floor(1.0 / e) * e) / 2.0;
        double i = (1.0 - Math.floor(1.0 / f) * f) / 2.0;
        if (d >= 0.0 && e >= 0.0 && f >= 0.0) {
            int j = 0;
            int k = 0;
            for (float l = 0.0F; l <= 1.0F; l = (float) ((double) l + d)) {
                for (float m = 0.0F; m <= 1.0F; m = (float) ((double) m + e)) {
                    for (float n = 0.0F; n <= 1.0F; n = (float) ((double) n + f)) {
                        double o = MathHelper.lerp((double) l, box.minX, box.maxX);
                        double p = MathHelper.lerp((double) m, box.minY, box.maxY);
                        double q = MathHelper.lerp((double) n, box.minZ, box.maxZ);
                        Vec3d vec3d = new Vec3d(o + g, p + h, q + i);

                        try {
                            if (world
                                    .raycast(new RaycastContext(vec3d, source, RaycastContext.ShapeType.COLLIDER,
                                            RaycastContext.FluidHandling.NONE, (Entity) null))
                                    .getType() == HitResult.Type.MISS) {
                                ++j;
                            }
                        } catch (Exception ex) {
                        }
                        ++k;
                    }
                }
            }
            return (float) j / (float) k;
        } else {
            return 0.0F;
        }
    }

    private float calculateDamage(Vec3d crystalPos, boolean b) {
        float total = -1f;
        boolean any = false;

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity living))
                continue;
            if (e == mc.player)
                continue;

            if (e instanceof PlayerEntity) {
                if (!targetPlayers.getValue())
                    continue;
            } else if (e instanceof net.minecraft.entity.mob.Monster) {
                if (!targetMobs.getValue())
                    continue;
            } else if (e instanceof net.minecraft.entity.passive.AnimalEntity) {
                if (!targetAnimals.getValue())
                    continue;
            } else {
                continue;
            }

            float dmg = DamageUtils.getExplosionDamage(crystalPos, 6.0f, living);
            if (dmg < minDamage.getValue())
                continue;

            total += dmg;
            any = true;
        }

        float self = DamageUtils.getExplosionDamage(crystalPos, 6.0f, mc.player);
        if (self > maxSelfDamage.getValue())
            return -1f;

        return any ? total : -1.0f;
    }

    private void update() {
        lastPlaceTarget = null;
        lastTotalDamage = 0;
        lastCalcTimeMs = 0;

        Iterator<Long> it = crystalPlaces.keySet().iterator();
        while (it.hasNext()) {
            long key = it.next();
            int age = crystalPlaces.get(key) + 1;

            if (age > 35) {
                it.remove();
            } else {
                crystalPlaces.put(key, age);
            }
        }
    }

    private record PlaceTarget(BlockPos pos, float totalDamage) {
    }

    private record BreakTarget(EndCrystalEntity crystal, float totalDamage) {
    }
}
