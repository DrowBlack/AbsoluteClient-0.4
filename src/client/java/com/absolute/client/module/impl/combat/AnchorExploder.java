package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class AnchorExploder extends Module {

    public final NumberSetting delay = new NumberSetting("Delay", 30.0, 0.0, 200.0, 1.0);
    public final NumberSetting switchTo = new NumberSetting("Switch To", 1.0, 1.0, 9.0, 1.0);

    private long lastActionTime = 0;

    public AnchorExploder() {
        super("AnchorExploder", "Explodes charged anchors when looking at them", Category.COMBAT, 0);
        addSetting(delay);
        addSetting(switchTo);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        if (System.currentTimeMillis() - lastActionTime >= delay.getValue().longValue()) {
            
            // Eğer kalkan vs. kullanıyorsak patlatma
            if (mc.player.isUsingItem() && mc.player.getActiveItem().isOf(Items.SHIELD)) {
                return;
            }

            HitResult result = mc.crosshairTarget;
            if (result != null && result.getType() == HitResult.Type.BLOCK && result instanceof BlockHitResult) {
                BlockHitResult blockHit = (BlockHitResult) result;
                BlockState blockState = mc.world.getBlockState(blockHit.getBlockPos());

                if (blockState.isOf(Blocks.RESPAWN_ANCHOR) && blockState.get(Properties.CHARGES) != 0) {
                    
                    // Elinde glowstone varken patlatmaya çalışırsa şarj olur, bunu engellemek için başka slota geçiyoruz
                    if (mc.player.getMainHandStack().isOf(Items.GLOWSTONE)) {
                        mc.player.getInventory().selectedSlot = switchTo.getValue().intValue() - 1;
                        lastActionTime = System.currentTimeMillis();
                        return;
                    }

                    // Tıkla ve Patlat!
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockHit);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    lastActionTime = System.currentTimeMillis();
                }
            } else {
                // Ekranda hedef yoksa süreyi güncel tut
                lastActionTime = System.currentTimeMillis();
            }
        }
    }
}