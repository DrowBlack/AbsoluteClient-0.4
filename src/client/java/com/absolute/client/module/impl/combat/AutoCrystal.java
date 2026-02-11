package com.absolute.client.module.impl.combat;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.*;
import net.minecraft.block.Blocks;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.UUID;

import static com.absolute.client.util.BlockUtil.getBlock;
import static com.absolute.client.util.BlockUtil.hasCrystal;

public class AutoCrystal extends Module {
    public static AutoCrystal INSTANCE;
    public static BlockPos crystalPos;
    public final Timer lastBreakTimer = new Timer();
    private final Timer placeTimer = new Timer(), noPosTimer = new Timer(), switchTimer = new Timer(), calcDelay = new Timer();

    private final ModeSetting page = new ModeSetting("Page", "General", "General", "Rotation", "Interact", "Render", "Calc", "Misc");
    //General
    private final BooleanSetting preferAnchor = new BooleanSetting("PreferAnchor", true).setVisible(() -> page.getValue().equals("General"));
    private final BooleanSetting breakOnlyHasCrystal = new BooleanSetting("OnlyHold", true).setVisible(() -> page.getValue().equals("General"));
    private final ModeSetting swingMode = new ModeSetting("Swing", "All", "All", "Client", "Server").setVisible(() -> page.getValue().equals("General"));
    private final BooleanSetting eatingPause = new BooleanSetting("EatingPause", true).setVisible(() -> page.getValue().equals("General"));
    private final NumberSetting switchCooldown = new NumberSetting("SwitchPause", 100, 0, 1000, 1).setVisible(() -> page.getValue().equals("General"));
    private final NumberSetting targetRange = new NumberSetting("TargetRange", 12.0, 0.0, 20.0, 0.5).setVisible(() -> page.getValue().equals("General"));
    private final NumberSetting updateDelay = new NumberSetting("UpdateDelay", 50, 0, 1000, 1).setVisible(() -> page.getValue().equals("General"));
    private final NumberSetting wallRange = new NumberSetting("WallRange", 6.0, 0.0, 6.0, 0.5).setVisible(() -> page.getValue().equals("General"));
    
    //Rotation
    private final BooleanSetting rotate = new BooleanSetting("Rotate", true).setVisible(() -> page.getValue().equals("Rotation"));
    private final BooleanSetting onBreak = new BooleanSetting("OnBreak", false).setVisible(() -> page.getValue().equals("Rotation") && rotate.getValue());
    private final NumberSetting yOffset = new NumberSetting("YOffset", 0.05, 0, 1, 0.01).setVisible(() -> page.getValue().equals("Rotation") && rotate.getValue() && onBreak.getValue());
    private final BooleanSetting yawStep = new BooleanSetting("YawStep", false).setVisible(() -> page.getValue().equals("Rotation") && rotate.getValue());
    private final NumberSetting steps = new NumberSetting("Steps", 0.05, 0, 1, 0.01).setVisible(() -> page.getValue().equals("Rotation") && rotate.getValue() && yawStep.getValue());
    private final BooleanSetting checkFov = new BooleanSetting("OnlyLooking", true).setVisible(() -> page.getValue().equals("Rotation") && rotate.getValue() && yawStep.getValue());
    private final NumberSetting fov = new NumberSetting("Fov", 30, 0, 50, 1).setVisible(() -> page.getValue().equals("Rotation") && rotate.getValue() && yawStep.getValue() && checkFov.getValue());
    private final NumberSetting priority = new NumberSetting("Priority", 10, 0, 100, 1).setVisible(() -> page.getValue().equals("Rotation") && rotate.getValue() && yawStep.getValue());
    
    //Interact (Place/Break)
    private final NumberSetting autoMinDamage = new NumberSetting("PistonMin", 5.0, 0.0, 36.0, 0.5).setVisible(() -> page.getValue().equals("Interact"));
    private final NumberSetting minDamage = new NumberSetting("Min", 5.0, 0.0, 36.0, 0.5).setVisible(() -> page.getValue().equals("Interact"));
    private final NumberSetting maxSelf = new NumberSetting("Self", 12.0, 0.0, 36.0, 0.5).setVisible(() -> page.getValue().equals("Interact"));
    private final NumberSetting range = new NumberSetting("Range", 5.0, 0.0, 6, 0.5).setVisible(() -> page.getValue().equals("Interact"));
    private final NumberSetting noSuicide = new NumberSetting("NoSuicide", 3.0, 0.0, 10.0, 0.5).setVisible(() -> page.getValue().equals("Interact"));
    private final BooleanSetting smart = new BooleanSetting("Smart", true).setVisible(() -> page.getValue().equals("Interact"));
    private final BooleanSetting place = new BooleanSetting("Place", true).setVisible(() -> page.getValue().equals("Interact"));
    private final NumberSetting placeDelay = new NumberSetting("PlaceDelay", 300, 0, 1000, 1).setVisible(() -> page.getValue().equals("Interact") && place.getValue());
    private final ModeSetting autoSwap = new ModeSetting("AutoSwap", "Off", "Off", "Normal", "Silent", "Inventory").setVisible(() -> page.getValue().equals("Interact") && place.getValue());
    private final BooleanSetting afterBreak = new BooleanSetting("AfterBreak", true).setVisible(() -> page.getValue().equals("Interact") && place.getValue());
    private final BooleanSetting breakSetting = new BooleanSetting("Break", true).setVisible(() -> page.getValue().equals("Interact"));
    private final NumberSetting breakDelay = new NumberSetting("BreakDelay", 300, 0, 1000, 1).setVisible(() -> page.getValue().equals("Interact") && breakSetting.getValue());
    private final NumberSetting minAge = new NumberSetting("MinAge", 0, 0, 20, 1).setVisible(() -> page.getValue().equals("Interact") && breakSetting.getValue());
    private final BooleanSetting breakRemove = new BooleanSetting("Remove", false).setVisible(() -> page.getValue().equals("Interact") && breakSetting.getValue());
    private final BooleanSetting onlyTick = new BooleanSetting("OnlyTick", true).setVisible(() -> page.getValue().equals("Interact"));

    //Render
    private final ColorSetting text = new ColorSetting("Text", new Color(255, 255, 255)).setVisible(() -> page.getValue().equals("Render"));
    private final BooleanSetting render = new BooleanSetting("Render", true).setVisible(() -> page.getValue().equals("Render"));
    private final BooleanSetting sync = new BooleanSetting("Sync", true).setVisible(() -> page.getValue().equals("Render") && render.getValue());
    private final BooleanSetting shrink = new BooleanSetting("Shrink", true).setVisible(() -> page.getValue().equals("Render") && render.getValue());
    private final ColorSetting box = new ColorSetting("Box", new Color(255, 255, 255, 255)).setVisible(() -> page.getValue().equals("Render") && render.getValue());
    private final NumberSetting lineWidth = new NumberSetting("LineWidth", 1.5d, 0.01d, 3d, 0.01).setVisible(() -> page.getValue().equals("Render") && render.getValue());
    private final ColorSetting fill = new ColorSetting("Fill", new Color(255, 255, 255, 100)).setVisible(() -> page.getValue().equals("Render") && render.getValue());
    private final NumberSetting sliderSpeed = new NumberSetting("SliderSpeed", 0.2, 0.01, 1, 0.01).setVisible(() -> page.getValue().equals("Render") && render.getValue());
    private final NumberSetting startFadeTime = new NumberSetting("StartFade", 0.3d, 0d, 2d, 0.01).setVisible(() -> page.getValue().equals("Render") && render.getValue());
    private final NumberSetting fadeSpeed = new NumberSetting("FadeSpeed", 0.2d, 0.01d, 1d, 0.01).setVisible(() -> page.getValue().equals("Render") && render.getValue());

    private final ModeSetting mode = new ModeSetting("TargetESP", "Jello", "Box", "Jello", "None").setVisible(() -> page.getValue().equals("Render"));
    private final ColorSetting color = new ColorSetting("TargetColor", new Color(255, 255, 255, 50)).setVisible(() -> page.getValue().equals("Render"));
    private final ColorSetting hitColor = new ColorSetting("HitColor", new Color(255, 255, 255, 150)).setVisible(() -> page.getValue().equals("Render"));
    public final NumberSetting animationTime = new NumberSetting("AnimationTime", 200, 0, 2000, 1).setVisible(() -> page.getValue().equals("Render") && mode.is("Box"));
    
    //Calc
    private final BooleanSetting thread = new BooleanSetting("Thread", true).setVisible(() -> page.getValue().equals("Calc"));
    private final BooleanSetting doCrystalCalc = new BooleanSetting("ThreadInteract", false).setVisible(() -> page.getValue().equals("Calc")); 
    private final BooleanSetting lite = new BooleanSetting("LessCPU", false).setVisible(() -> page.getValue().equals("Calc"));
    private final NumberSetting predictTicks = new NumberSetting("Predict", 4, 0, 10, 1).setVisible(() -> page.getValue().equals("Calc"));
    private final BooleanSetting terrainIgnoreSetting = new BooleanSetting("TerrainIgnore", true).setVisible(() -> page.getValue().equals("Calc"));

    //Misc
    private final BooleanSetting ignoreMine = new BooleanSetting("IgnoreMine", true).setVisible(() -> page.getValue().equals("Misc"));
    private final NumberSetting constantProgress = new NumberSetting("Progress", 90.0, 0.0, 100.0, 1).setVisible(() -> page.getValue().equals("Misc") && ignoreMine.getValue());
    private final BooleanSetting antiSurround = new BooleanSetting("AntiSurround", false).setVisible(() -> page.getValue().equals("Misc"));
    private final NumberSetting antiSurroundMax = new NumberSetting("WhenLower", 5.0, 0.0, 36.0, 0.5).setVisible(() -> page.getValue().equals("Misc") && antiSurround.getValue());
    private final BooleanSetting slowPlace = new BooleanSetting("Timeout", true).setVisible(() -> page.getValue().equals("Misc"));
    private final NumberSetting slowDelay = new NumberSetting("TimeoutDelay", 600, 0, 2000, 10).setVisible(() -> page.getValue().equals("Misc") && slowPlace.getValue());
    private final NumberSetting slowMinDamage = new NumberSetting("TimeoutMin", 1.5, 0.0, 36.0, 0.5).setVisible(() -> page.getValue().equals("Misc") && slowPlace.getValue());
    private final BooleanSetting forcePlace = new BooleanSetting("ForcePlace", true).setVisible(() -> page.getValue().equals("Misc"));
    private final NumberSetting forceMaxHealth = new NumberSetting("LowerThan", 7, 0, 36, 1).setVisible(() -> page.getValue().equals("Misc") && forcePlace.getValue());
    private final NumberSetting forceMin = new NumberSetting("ForceMin", 1.5, 0.0, 36.0, 0.5).setVisible(() -> page.getValue().equals("Misc") && forcePlace.getValue());
    private final BooleanSetting armorBreaker = new BooleanSetting("ArmorBreaker", true).setVisible(() -> page.getValue().equals("Misc"));
    private final NumberSetting maxDurable = new NumberSetting("MaxDurable", 8, 0, 100, 1).setVisible(() -> page.getValue().equals("Misc") && armorBreaker.getValue());
    private final NumberSetting armorBreakerDamage = new NumberSetting("BreakerMin", 3.0, 0.0, 36.0, 0.5).setVisible(() -> page.getValue().equals("Misc") && armorBreaker.getValue());
    private final NumberSetting hurtTime = new NumberSetting("HurtTime", 10, 0, 10, 1).setVisible(() -> page.getValue().equals("Misc"));
    private final NumberSetting waitHurt = new NumberSetting("WaitHurt", 10, 0, 10, 1).setVisible(() -> page.getValue().equals("Misc"));
    private final NumberSetting syncTimeout = new NumberSetting("WaitTimeOut", 500, 0, 2000, 10).setVisible(() -> page.getValue().equals("Misc"));
    private final BooleanSetting forceWeb = new BooleanSetting("ForceWeb", true).setVisible(() -> page.getValue().equals("Misc")); 
    public final BooleanSetting airPlace = new BooleanSetting("AirPlace", false).setVisible(() -> page.getValue().equals("Misc") && forceWeb.getValue());
    public final BooleanSetting replace = new BooleanSetting("Replace", false).setVisible(() -> page.getValue().equals("Misc") && forceWeb.getValue());


    public PlayerEntity displayTarget;
    public float breakDamage, tempDamage, lastDamage;
    public Vec3d directionVec = null;
    double currentFade = 0;
    private BlockPos tempPos, breakPos, syncPos;
    private Vec3d placeVec3d, curVec3d;
    
    public AutoCrystal() {
        super("AutoCrystal", "Advanced AutoCrystal module", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN); 
        INSTANCE = this;
        addSetting(page);
        
        // General
        addSetting(preferAnchor); addSetting(breakOnlyHasCrystal); addSetting(swingMode); addSetting(eatingPause);
        addSetting(switchCooldown); addSetting(targetRange); addSetting(updateDelay); addSetting(wallRange);
        
        // Rotation
        addSetting(rotate); addSetting(onBreak); addSetting(yOffset); addSetting(yawStep);
        addSetting(steps); addSetting(checkFov); addSetting(fov); addSetting(priority);
        
        // Interact
        addSetting(autoMinDamage); addSetting(minDamage); addSetting(maxSelf); addSetting(range);
        addSetting(noSuicide); addSetting(smart); addSetting(place); addSetting(placeDelay);
        addSetting(autoSwap); addSetting(afterBreak); addSetting(breakSetting); addSetting(breakDelay);
        addSetting(minAge); addSetting(breakRemove); addSetting(onlyTick);
        
        // Render
        addSetting(text); addSetting(render); addSetting(sync); addSetting(shrink); addSetting(box);
        addSetting(lineWidth); addSetting(fill); addSetting(sliderSpeed); addSetting(startFadeTime);
        addSetting(fadeSpeed); addSetting(mode); addSetting(color); addSetting(hitColor); addSetting(animationTime);
        
        // Calc
        addSetting(thread); addSetting(doCrystalCalc); addSetting(lite); addSetting(predictTicks); addSetting(terrainIgnoreSetting);
        
        // Misc
        addSetting(ignoreMine); addSetting(constantProgress); addSetting(antiSurround); addSetting(antiSurroundMax);
        addSetting(slowPlace); addSetting(slowDelay); addSetting(slowMinDamage); addSetting(forcePlace);
        addSetting(forceMaxHealth); addSetting(forceMin); addSetting(armorBreaker); addSetting(maxDurable);
        addSetting(armorBreakerDamage); addSetting(hurtTime); addSetting(waitHurt); addSetting(syncTimeout);
        addSetting(forceWeb); addSetting(airPlace); addSetting(replace);
    }

    public boolean canSee(Vec3d from, Vec3d to) {
        HitResult result = mc.world.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player));
        return result == null || result.getType() == HitResult.Type.MISS;
    }

    DecimalFormat df = new DecimalFormat("0.0");
    
    @Override
    public void onDisable() {
        crystalPos = null;
        tempPos = null;
    }

    @Override
    public void onEnable() {
        crystalPos = null;
        tempPos = null;
        breakPos = null;
        displayTarget = null;
        syncTimer.reset();
        lastBreakTimer.reset();
    }
    
    @Override
    public void onTick() { 
        if (nullCheck()) return;
        if (!thread.getValue()) {
            updateCrystalPos();
        }
        doInteract();
    }
    
    @Override
    public void onRender3D(MatrixStack matrixStack) {
        if (nullCheck()) return;
        if (!thread.getValue()) updateCrystalPos();
        if (!onlyTick.getValue()) doInteract();
        
        if (displayTarget != null && !noPosTimer.passedMs(500)) {
            doRender(matrixStack, 1.0f, displayTarget, mode.getValue());
        }
        
        renderCrystal(matrixStack);
    }

    public void doRender(MatrixStack matrixStack, float partialTicks, Entity entity, String mode) {
        if (mode.equals("Box")) {
             RenderUtils.drawBox(matrixStack, entity.getBoundingBox(), color.getColor().getRed()/255f, color.getColor().getGreen()/255f, color.getColor().getBlue()/255f, color.getColor().getAlpha()/255f);
        } else if (mode.equals("Jello")) {
             RenderUtils.drawBox(matrixStack, entity.getBoundingBox(), color.getColor().getRed()/255f, color.getColor().getGreen()/255f, color.getColor().getBlue()/255f, color.getColor().getAlpha()/255f);
        }
    }
    
    private void renderCrystal(MatrixStack matrixStack) {
         BlockPos cpos = sync.getValue() && crystalPos != null ? syncPos : crystalPos;
            if (cpos != null) {
                placeVec3d = cpos.down().toCenterPos();
            }
            if (placeVec3d == null) {
                return;
            }
            if (fadeSpeed.getValue() >= 1) {
                currentFade = noPosTimer.passedMs((long) (startFadeTime.getValue() * 1000)) ? 0 : 0.5;
            } else {
                currentFade = AnimateUtil.animate(currentFade, noPosTimer.passedMs((long) (startFadeTime.getValue() * 1000)) ? 0 : 0.5, fadeSpeed.getValue() / 10);
            }
            if (currentFade == 0) {
                curVec3d = null;
                return;
            }
            if (curVec3d == null || sliderSpeed.getValue() >= 1) {
                curVec3d = placeVec3d;
            } else {
                curVec3d = new Vec3d(AnimateUtil.animate(curVec3d.x, placeVec3d.x, sliderSpeed.getValue() / 10), AnimateUtil.animate(curVec3d.y, placeVec3d.y, sliderSpeed.getValue() / 10), AnimateUtil.animate(curVec3d.z, placeVec3d.z, sliderSpeed.getValue() / 10));
            }
            if (render.getValue()) {
                Box cbox = new Box(curVec3d, curVec3d);
                if (shrink.getValue()) {
                    cbox = cbox.expand(currentFade);
                } else {
                    cbox = cbox.expand(0.5);
                }
                if (fill.getColor() != null) { 
                     Color c = fill.getColor();
                    RenderUtils.drawFilledBox(matrixStack, cbox, c.getRed()/255f, c.getGreen()/255f, c.getBlue()/255f, (float)(c.getAlpha() * currentFade * 2D)/255f);
                }
                if (box.getColor() != null) {
                    Color c = box.getColor();
                    RenderUtils.drawBox(matrixStack, cbox, c.getRed()/255f, c.getGreen()/255f, c.getBlue()/255f, (float)(c.getAlpha() * currentFade * 2D)/255f);
                }
            }
    }

    private void doInteract() {
        if (shouldReturn()) {
            return;
        }
        if (breakPos != null) {
            doBreak(breakPos);
            breakPos = null;
        }
        if (crystalPos != null) {
            doCrystal(crystalPos);
        }
    }

    public void onUpdateWalking() { 
         if (nullCheck()) return;
         if (!thread.getValue()) updateCrystalPos();
         if (!onlyTick.getValue()) doInteract();
    }
    
    @Override
    public void onPacketSend(PacketEvent event) {
        // Ignored
    }

    private void updateCrystalPos() {
        getCrystalPos();
        lastDamage = tempDamage;
        crystalPos = tempPos;
    }

    private boolean shouldReturn() {
        if (nullCheck()) return true;
        if (eatingPause.getValue() && mc.player.isUsingItem()) {
            lastBreakTimer.reset();
            return true;
        }
        return false;
    }

    private void getCrystalPos() {
        if (nullCheck()) {
            lastBreakTimer.reset();
            tempPos = null;
            return;
        }
        if (!calcDelay.passedMs(updateDelay.getValue().longValue())) return;
        
        if (breakOnlyHasCrystal.getValue() && !mc.player.getMainHandStack().getItem().equals(Items.END_CRYSTAL) && !mc.player.getOffHandStack().getItem().equals(Items.END_CRYSTAL) && !findCrystal()) {
            lastBreakTimer.reset();
            tempPos = null;
            return;
        }
        boolean shouldReturn = shouldReturn();
        calcDelay.reset();
        breakPos = null;
        breakDamage = 0;
        tempPos = null;
        tempDamage = 0f;
        // Simplified prediction
        PlayerEntity predictTarget = null;
        for (PlayerEntity target : CombatUtil.getEnemies(targetRange.getValue().floatValue())) {
            if (target.hurtTime <= hurtTime.getValue()) {
                predictTarget = target; 
            }
        }
        PlayerEntity self = mc.player;
        if (predictTarget == null) {
            lastBreakTimer.reset();
        } else {
            for (BlockPos pos : BlockUtil.getSphere(range.getValue().floatValue() + 1)) {
                if (behindWall(pos)) continue;
                if (mc.player.getEyePos().distanceTo(pos.toCenterPos().add(0, -0.5, 0)) > range.getValue()) {
                    continue;
                }
                if (!canTouch(pos.down())) continue;
                if (!canPlaceCrystal(pos, true, false)) continue;
                
                if (lite.getValue() && liteCheck(pos.toCenterPos().add(0, -0.5, 0), predictTarget.getPos())) {
                    continue;
                }
                float damage = calculateDamage(pos, predictTarget, predictTarget);
                if (tempPos == null || damage > tempDamage) {
                    float selfDamage = calculateDamage(pos, self, self);
                    if (selfDamage > maxSelf.getValue()) continue;
                    if (noSuicide.getValue() > 0 && selfDamage > mc.player.getHealth() + mc.player.getAbsorptionAmount() - noSuicide.getValue())
                        continue;
                    if (damage < EntityUtil.getHealth(predictTarget)) {
                        if (damage < getDamage(predictTarget)) continue;
                        if (smart.getValue()) {
                            if (getDamage(predictTarget) == forceMin.getValue()) {
                                if (damage < selfDamage - 2.5) {
                                    continue;
                                }
                            } else {
                                if (damage < selfDamage) {
                                    continue;
                                }
                            }
                        }
                    }
                    displayTarget = predictTarget;
                    tempPos = pos;
                    tempDamage = damage;
                }
                
            }
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof EndCrystalEntity crystal) {
                    if (!mc.player.canSee(crystal) && mc.player.getEyePos().distanceTo(crystal.getPos()) > wallRange.getValue())
                        continue;
                    if (mc.player.getEyePos().distanceTo(crystal.getPos()) > range.getValue()) {
                        continue;
                    }
                    float damage = calculateDamage(crystal.getPos(), predictTarget, predictTarget);
                    if (breakPos == null || damage > breakDamage) {
                        float selfDamage = calculateDamage(crystal.getPos(), self, self);
                        if (selfDamage > maxSelf.getValue()) continue;
                        if (noSuicide.getValue() > 0 && selfDamage > mc.player.getHealth() + mc.player.getAbsorptionAmount() - noSuicide.getValue())
                            continue;
                        if (damage < EntityUtil.getHealth(predictTarget)) {
                            if (damage < getDamage(predictTarget)) continue;
                            if (smart.getValue()) {
                                if (getDamage(predictTarget) == forceMin.getValue()) {
                                    if (damage < selfDamage - 2.5) {
                                        continue;
                                    }
                                } else {
                                    if (damage < selfDamage) {
                                        continue;
                                    }
                                }
                            }
                        }
                        breakPos = crystal.getBlockPos();
                        if (damage > tempDamage) {
                            displayTarget = predictTarget;
                        }
                    }
                }
            }
            if (doCrystalCalc.getValue() && breakPos != null && !shouldReturn) {
                doBreak(breakPos);
                breakPos = null;
            }
        }
        if (doCrystalCalc.getValue() && tempPos != null && !shouldReturn) {
            doCrystal(tempPos);
        }
    }

    public boolean canPlaceCrystal(BlockPos pos, boolean ignoreCrystal, boolean ignoreItem) {
        BlockPos obsPos = pos.down();
        BlockPos boost = obsPos.up();
        BlockPos boost2 = boost.up();

        return (getBlock(obsPos) == Blocks.BEDROCK || getBlock(obsPos) == Blocks.OBSIDIAN)
                && BlockUtil.getClickSideStrict(obsPos) != null
                && noEntityBlockCrystal(boost, ignoreCrystal, ignoreItem)
                && noEntityBlockCrystal(boost2, ignoreCrystal, ignoreItem)
                && (mc.world.isAir(boost) || hasCrystal(boost) && getBlock(boost) == Blocks.FIRE)
                && (mc.world.isAir(boost2)); 
    }

    private boolean liteCheck(Vec3d from, Vec3d to) {
        return !canSee(from, to) && !canSee(from, to.add(0, 1.8, 0));
    }

    private boolean noEntityBlockCrystal(BlockPos pos, boolean ignoreCrystal, boolean ignoreItem) {
        for (Entity entity : BlockUtil.getEntities(new Box(pos))) {
            if (!entity.isAlive() || ignoreItem && entity instanceof ItemEntity || entity instanceof ArmorStandEntity)
                continue; 
            if (entity instanceof EndCrystalEntity) {
                if (!ignoreCrystal) return false;
                if (mc.player.canSee(entity) || mc.player.getEyePos().distanceTo(entity.getPos()) <= wallRange.getValue()) {
                    continue;
                }
            }
            return false;
        }
        return true;
    }

    public boolean behindWall(BlockPos pos) {
        Vec3d testVec;
        testVec = new Vec3d(pos.getX() + 0.5, pos.getY() + 2 * 0.85, pos.getZ() + 0.5);
        HitResult result = mc.world.raycast(new RaycastContext(mc.player.getEyePos(), testVec, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player));
        if (result == null || result.getType() == HitResult.Type.MISS) return false;
        return mc.player.getEyePos().distanceTo(pos.toCenterPos().add(0, -0.5, 0)) > wallRange.getValue();
    }

    private boolean canTouch(BlockPos pos) {
        Direction side = BlockUtil.getClickSideStrict(pos);
        return side != null && pos.toCenterPos().add(new Vec3d(side.getVector().getX() * 0.5, side.getVector().getY() * 0.5, side.getVector().getZ() * 0.5)).distanceTo(mc.player.getEyePos()) <= range.getValue();
    }

    private void doCrystal(BlockPos pos) {
        if (canPlaceCrystal(pos, false, false)) {
            doPlace(pos);
        } else {
            doBreak(pos);
        }
    }

    public float calculateDamage(BlockPos pos, PlayerEntity player, PlayerEntity predict) {
        return calculateDamage(new Vec3d(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5), player, predict);
    }

    public float calculateDamage(Vec3d pos, PlayerEntity player, PlayerEntity predict) {
        if (terrainIgnoreSetting.getValue()) {
            CombatUtil.terrainIgnore = true;
        }
        float damage = DamageUtils.getExplosionDamage(pos, 6, predict);
        CombatUtil.modifyPos = null;
        CombatUtil.terrainIgnore = false;
        return damage;
    }

    private double getDamage(PlayerEntity target) {
        if (slowPlace.getValue() && lastBreakTimer.passedMs(slowDelay.getValue().longValue())) {
            return slowMinDamage.getValue();
        }
        if (forcePlace.getValue() && EntityUtil.getHealth(target) <= forceMaxHealth.getValue()) {
            return forceMin.getValue();
        }
        if (armorBreaker.getValue()) {
            for (int i = 0; i < 4; i++) {
                ItemStack armor = target.getInventory().getStack(36 + i); // Armor slots 36-39
                if (armor.isEmpty()) continue;
                if (EntityUtil.getDamagePercent(armor) > maxDurable.getValue()) continue;
                return armorBreakerDamage.getValue();
            }
        }
        return minDamage.getValue();
    }

    public boolean findCrystal() {
        if (autoSwap.getValue().equals("Off")) return false;
        return getCrystal() != -1;
    }

    private final Timer syncTimer = new Timer();

    private void doBreak(BlockPos pos) {
        noPosTimer.reset();
        if (!breakSetting.getValue()) return;
        if (displayTarget != null && displayTarget.hurtTime > waitHurt.getValue() && !syncTimer.passedMs(syncTimeout.getValue().longValue())) {
            return;
        }
        lastBreakTimer.reset();
        if (!switchTimer.passedMs(switchCooldown.getValue().longValue())) {
            return;
        }
        syncTimer.reset();
        for (EndCrystalEntity entity : BlockUtil.getEndCrystals(new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 2, pos.getZ() + 1))) {
            if (entity.age < minAge.getValue()) continue;
            if (rotate.getValue() && onBreak.getValue()) {
                if (!faceVector(entity.getPos().add(0, yOffset.getValue(), 0))) return;
            }
            if (!CombatUtil.breakTimer.passedMs(breakDelay.getValue().longValue())) return;
            
            CombatUtil.breakTimer.reset();
            syncPos = pos;
            mc.interactionManager.attackEntity(mc.player, entity);
            EntityUtil.swingHand(Hand.MAIN_HAND, swingMode.getValue());
            if (breakRemove.getValue()) {
                mc.world.removeEntity(entity.getId(), Entity.RemovalReason.KILLED);
            }
            if (crystalPos != null && displayTarget != null && lastDamage >= getDamage(displayTarget) && afterBreak.getValue()) {
                if (!yawStep.getValue() || !checkFov.getValue() || true) { 
                    doPlace(crystalPos);
                }
            }
           return;
        }
    }

    private void doPlace(BlockPos pos) {
        noPosTimer.reset();
        if (!place.getValue()) return;
        if (!mc.player.getMainHandStack().getItem().equals(Items.END_CRYSTAL) && !mc.player.getOffHandStack().getItem().equals(Items.END_CRYSTAL) && !findCrystal()) {
            return;
        }
        if (!canTouch(pos.down())) {
            return;
        }
        BlockPos obsPos = pos.down();
        Direction facing = BlockUtil.getClickSide(obsPos);
        Vec3d vec = obsPos.toCenterPos().add(facing.getVector().getX() * 0.5, facing.getVector().getY() * 0.5, facing.getVector().getZ() * 0.5);
        if (facing != Direction.UP && facing != Direction.DOWN) {
            vec = vec.add(0, 0.45, 0);
        }
        if (rotate.getValue()) {
            if (!faceVector(vec)) return;
        }
        if (!placeTimer.passedMs(placeDelay.getValue().longValue())) return;
        if (mc.player.getMainHandStack().getItem().equals(Items.END_CRYSTAL) || mc.player.getOffHandStack().getItem().equals(Items.END_CRYSTAL)) {
            placeTimer.reset();
            syncPos = pos;
            placeCrystal(pos);
        } else {
            placeTimer.reset();
            syncPos = pos;
            int old = InventoryUtils.getSelectedSlot();
            int crystal = getCrystal();
            if (crystal == -1) return;
            doSwap(crystal);
            placeCrystal(pos);
            if (autoSwap.getValue().equals("Silent")) {
                doSwap(old);
            } else if (autoSwap.getValue().equals("Inventory")) {
                doSwap(crystal);
                EntityUtil.syncInventory();
            }
        }
    }

    private void doSwap(int slot) {
        if (autoSwap.getValue().equals("Silent") || autoSwap.getValue().equals("Normal")) {
            InventoryUtils.switchToSlot(slot);
        } else if (autoSwap.getValue().equals("Inventory")) {
            InventoryUtils.inventorySwap(slot, InventoryUtils.getSelectedSlot());
        }
    }

    private int getCrystal() {
        if (autoSwap.getValue().equals("Silent") || autoSwap.getValue().equals("Normal")) {
            return InventoryUtils.findItem(Items.END_CRYSTAL);
        } else if (autoSwap.getValue().equals("Inventory")) {
            return InventoryUtils.findItemInventorySlot(Items.END_CRYSTAL);
        }
        return -1;
    }

    private void placeCrystal(BlockPos pos) {
        boolean offhand = mc.player.getOffHandStack().getItem() == Items.END_CRYSTAL;
        BlockPos obsPos = pos.down();
        Direction facing = BlockUtil.getClickSide(obsPos);
        BlockUtil.clickBlock(obsPos, facing, false, offhand ? Hand.OFF_HAND : Hand.MAIN_HAND, swingMode.getValue());
    }

    private boolean faceVector(Vec3d directionVec) {
        if (!yawStep.getValue()) {
            float[] rots = RotationUtils.getRotations(mc.player.getEyePos(), directionVec);
            RotationUtils.setRotation(rots[0], rots[1]);
            return true;
        } else {
            this.directionVec = directionVec;
            return true;
        }
    }
    
    private boolean nullCheck() {
        return mc.player == null || mc.world == null;
    }
}
