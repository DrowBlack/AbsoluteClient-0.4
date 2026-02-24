package com.absolute.client.module.impl.misc;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.mixin.IMinecraftClientAccessor;
import com.absolute.client.util.RenderUtil2;
import com.absolute.client.util.RotationUtils; 
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.*;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;
import java.util.concurrent.ConcurrentHashMap;

public class FastPlace extends Module {
    private final BooleanSetting everything = new BooleanSetting("Everything", true);
    private final NumberSetting speed = new NumberSetting("Speed (Delay)", 0.0, 0.0, 4.0, 1.0); // 0 = Bekleme yok
    private final NumberSetting multiPlace = new NumberSetting("Multi Place", 1.0, 1.0, 3.0, 1.0); 
    private final BooleanSetting silentRotation = new BooleanSetting("Silent Rotate", true);
    private final BooleanSetting shrinkEffect = new BooleanSetting("Shrink Effect", true);
    private final ColorSetting color = new ColorSetting("Color", new Color(0, 255, 255, 100).getRGB());

    private final ConcurrentHashMap<BlockPos, Long> highlightedBlocks = new ConcurrentHashMap<>();

    public FastPlace() {
        super("Fast Place", "Minecraft gecikmesini kırarak hızlı blok koyar", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(everything);
        addSetting(speed);
        addSetting(multiPlace);
        addSetting(silentRotation);
        addSetting(shrinkEffect);
        addSetting(color);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        highlightedBlocks.entrySet().removeIf(entry -> System.currentTimeMillis() > entry.getValue());

        if (mc.options.useKey.isPressed()) {
            ItemStack heldStack = mc.player.getMainHandStack();
            Item heldItem = heldStack.getItem();
            
            boolean isFood = heldStack.get(DataComponentTypes.FOOD) != null;
            boolean isSpecial = heldItem instanceof EndCrystalItem || heldItem instanceof ExperienceBottleItem || 
                               heldItem instanceof FireworkRocketItem || isFood;

            if (!everything.getValue() && !(heldItem instanceof BlockItem) && !isSpecial) return;

            // --- 1. ASIL HIZLANDIRICI (COOLDOWN BYPASS) ---
            // Minecraft'ın kendi 4 tick'lik gecikmesini senin Speed ayarına göre eziyoruz.
            int targetDelay = speed.getValue().intValue();
            if (((IMinecraftClientAccessor) mc).getItemUseCooldown() > targetDelay) {
                ((IMinecraftClientAccessor) mc).setItemUseCooldown(targetDelay);
            }

            if (mc.crosshairTarget instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
                
                // --- 2. SILENT ROTATION ---
                if (silentRotation.getValue()) {
                    float[] rotations = RotationUtils.getRotations(mc.player.getEyePos(), bhr.getPos());
                    RotationUtils.setRotation(rotations[0], rotations[1]);
                }

                // --- 3. MULTI PLACE (Tek Tıkla Çoklu Blok) ---
                int multi = multiPlace.getValue().intValue();
                // Cooldown sıfırlandıysa ve multiplace açıksa orijinal sağ tıkı simüle et
                if (multi > 1 && ((IMinecraftClientAccessor) mc).getItemUseCooldown() == 0) {
                    for (int i = 0; i < multi - 1; i++) {
                        ((IMinecraftClientAccessor) mc).invokeDoItemUse();
                    }
                }

                // --- 4. RENDER ---
                if (heldItem instanceof BlockItem || heldItem instanceof EndCrystalItem) {
                    highlightedBlocks.put(bhr.getBlockPos().offset(bhr.getSide()), System.currentTimeMillis() + 800);
                }
            }
        } else if (silentRotation.getValue()) {
            // Sağ tık bırakıldığında bakış açını serbest bırak
            RotationUtils.reset();
        }
    }

    public void onRender3D(MatrixStack matrices, VertexConsumer buffer) {
        highlightedBlocks.forEach((pos, expireTime) -> {
            long remaining = expireTime - System.currentTimeMillis();
            float pct = MathHelper.clamp(remaining / 800f, 0, 1);
            
            Box box = new Box(pos);
            if (shrinkEffect.getValue()) {
                box = box.expand(-(1.0 - pct) / 2.5);
            }

            Color c = new Color(color.getValue());
            
            RenderUtil2.drawFilledBoxBatched(matrices, buffer, box, c.getRed(), c.getGreen(), c.getBlue(), (int) (c.getAlpha() * pct));
            RenderUtil2.drawBox(matrices, buffer, box, c.getRed(), c.getGreen(), c.getBlue(), (int) (c.getAlpha() * pct));
        });
    }
}