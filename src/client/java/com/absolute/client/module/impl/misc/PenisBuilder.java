package com.absolute.client.module.impl.misc;

import com.absolute.client.mixin.IClientWorld;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class PenisBuilder extends Module {
    private final NumberSetting delay = new NumberSetting("Tick Delay", 1, 10, 2, 1);
    private final List<PlacementStep> steps = new ArrayList<>();
    private int timer = 0;
    private int currentStep = 0;

    public PenisBuilder() {
        super("PenisBuilder", "Grim & Vulcan Bypass Builder", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(delay);
    }

    private record PlacementStep(BlockPos neighbor, Direction side, BlockPos target) {}

    public void onTick() {
        if (!isEnabled() || mc.player == null || mc.world == null) return;

        // Sabit Delay Mantığı
        if (timer > 0) {
            timer--;
            return;
        }

        // Eğer adımlar bittiyse ve tuşa basılıyorsa yeni yapı oluştur
        if (currentStep >= steps.size()) {
            steps.clear();
            currentStep = 0;
            if (mc.options.useKey.isPressed()) {
                generateSteps();
            }
            return;
        }

        // Sıradaki bloğu koy
        PlacementStep step = steps.get(currentStep);
        if (executePlacement(step)) {
            currentStep++;
            timer = ((Number) delay.getValue()).intValue(); // Her blok arası sabit delay
        }
    }

    private void generateSteps() {
        BlockPos base = getCrosshairBlock();
        if (base == null) return;

        Direction f = mc.player.getHorizontalFacing();
        Direction o = f.rotateYClockwise();
        BlockPos c = base.up();

        // Grim Bypass için mantıksal sıra
        steps.add(new PlacementStep(base, Direction.UP, c)); // 1. Merkez Alt
        steps.add(new PlacementStep(c, o, c.offset(o)));     // 2. Sol
        steps.add(new PlacementStep(c, o.getOpposite(), c.offset(o.getOpposite()))); // 3. Sağ
        steps.add(new PlacementStep(c, Direction.UP, c.up())); // 4. Üst 1
        steps.add(new PlacementStep(c.up(), Direction.UP, c.up(2))); // 5. Üst 2
    }

    private boolean executePlacement(PlacementStep step) {
        int slot = findBlockSlot();
        if (slot == -1) return false;

        // 1.21.4 Sequence ID (Grim Bypass için kritik)
        int sequence = ((IClientWorld) mc.world).getPendingUpdateManager().getSequence();

        int oldSlot = mc.player.getInventory().selectedSlot;
        if (oldSlot != slot) {
            sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        }

        // Grim "PositionPlace" düzeltmesi: HitVec tam merkez olmalı
        Vec3d hitVec = new Vec3d(
            step.neighbor.getX() + 0.5 + step.side.getOffsetX() * 0.4,
            step.neighbor.getY() + 0.5 + step.side.getOffsetY() * 0.4,
            step.neighbor.getZ() + 0.5 + step.side.getOffsetZ() * 0.4
        );

        BlockHitResult hit = new BlockHitResult(hitVec, step.side, step.neighbor, false);

        // Paketleri gönder
        sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, sequence));
        sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));

        if (currentStep == steps.size() - 1 && oldSlot != slot) {
            sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
        }
        
        return true;
    }

    private int findBlockSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (!s.isEmpty() && s.getItem() instanceof BlockItem) return i;
        }
        return -1;
    }

    private BlockPos getCrosshairBlock() {
        if (mc.crosshairTarget instanceof BlockHitResult bhr) return bhr.getBlockPos();
        return null;
    }

    private void sendPacket(net.minecraft.network.packet.Packet<?> p) {
        if (mc.getNetworkHandler() != null) mc.getNetworkHandler().sendPacket(p);
    }
}