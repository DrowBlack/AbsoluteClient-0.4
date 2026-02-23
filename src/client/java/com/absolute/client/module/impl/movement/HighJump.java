package com.absolute.client.module.impl.movement;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HighJump extends Module {
    // Ground Jump Settings
    private final BooleanSetting groundJump = new BooleanSetting("Ground Jump", true);
    private final ModeSetting jumpMode = new ModeSetting("Jump Mode", "MatrixNew",
        "Normal", "MatrixOld", "MatrixNew", "MatrixWait", "MatrixDestruct");
    private final NumberSetting jumpPulse = new NumberSetting("Jump Pulse", 1.0, 0.0, 10.0, 0.1);
    private final NumberSetting motionY = new NumberSetting("Motion Y", 3.0, 0.6, 10.0, 0.1);
    
    // Water Jump Settings
    private final BooleanSetting waterJump = new BooleanSetting("Water Jump", false);
    private final NumberSetting waterPulse = new NumberSetting("Water Pulse", 10.0, 0.0, 16.0, 0.5);
    private final BooleanSetting waterYPort = new BooleanSetting("Water Y Port", true);
    
    // Cactus Jump Settings
    private final BooleanSetting cactusJump = new BooleanSetting("Cactus Jump", true);
    private final NumberSetting cactusPulse = new NumberSetting("Cactus Pulse", 3.0, 0.0, 10.0, 0.1);
    private final BooleanSetting cactusVastum = new BooleanSetting("Cactus Vastum", false);
    
    // Web Jump Settings
    private final BooleanSetting webJump = new BooleanSetting("Web Jump", true);
    private final NumberSetting webPulse = new NumberSetting("Web Pulse", 3.0, 0.0, 10.0, 0.1);
    private final BooleanSetting webBoost = new BooleanSetting("Web Boost", false);
    private final BooleanSetting selfWebPlace = new BooleanSetting("Self Web Place", true);
    
    // State variables
    private long lastActionTime = 0;
    private boolean shouldJump = false;
    private double togglePosY = 0;
    private BlockPos targetBlock = null;
    private int ticksLeft = 0;
    private long lastCactusHit = 0;

    public HighJump() {
        super("HighJump", "Jump higher with various modes", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
        
        // Ground Jump
        addSetting(groundJump);
        addSetting(jumpMode);
        jumpMode.setVisible(() -> groundJump.getValue());
        addSetting(jumpPulse);
        jumpPulse.setVisible(() -> groundJump.getValue() && 
            (jumpMode.getValue().equals("Normal") || jumpMode.getValue().equals("MatrixWait")));
        addSetting(motionY);
        motionY.setVisible(() -> groundJump.getValue() && 
            (jumpMode.getValue().equals("MatrixNew") || jumpMode.getValue().equals("MatrixDestruct")));
        
        // Water Jump
        addSetting(waterJump);
        addSetting(waterPulse);
        waterPulse.setVisible(() -> waterJump.getValue());
        addSetting(waterYPort);
        waterYPort.setVisible(() -> waterJump.getValue());
        
        // Cactus Jump
        addSetting(cactusJump);
        addSetting(cactusPulse);
        cactusPulse.setVisible(() -> cactusJump.getValue());
        addSetting(cactusVastum);
        cactusVastum.setVisible(() -> cactusJump.getValue());
        
        // Web Jump
        addSetting(webJump);
        addSetting(webPulse);
        webPulse.setVisible(() -> webJump.getValue());
        addSetting(webBoost);
        webBoost.setVisible(() -> webJump.getValue());
        addSetting(selfWebPlace);
        selfWebPlace.setVisible(() -> webJump.getValue());
    }

    @Override
    public void onEnable() {
        if (mc.player == null) return;
        
        ticksLeft = 0;
        lastActionTime = 0;
        shouldJump = false;
        togglePosY = mc.player.getY();
        lastCactusHit = 0;
        
        // MatrixDestruct mode - instant jump on enable
        if (groundJump.getValue() && jumpMode.getValue().equals("MatrixDestruct")) {
            performMatrixDestructJump();
        }
    }

    @Override
    public void onDisable() {
        ticksLeft = 0;
        lastActionTime = 0;
        shouldJump = false;
        targetBlock = null;
    }

    @Override
    public void onPacketReceive(PacketEvent event) {
        if (mc.player == null || !isEnabled()) return;
        
        // MatrixWait mode - detect server response
        if (groundJump.getValue() && jumpMode.getValue().equals("MatrixWait")) {
            if (event.getPacket() instanceof GameMessageS2CPacket) {
                GameMessageS2CPacket packet = (GameMessageS2CPacket) event.getPacket();
                String message = packet.content().getString();
                
                // Detect "Sorry, but you cannot" message (Russian servers)
                if (message.contains("Извините") || message.contains("не можете")) {
                    shouldJump = true;
                    event.cancel();
                }
            }
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || !isEnabled()) return;
        
        if (groundJump.getValue()) {
            handleGroundJump();
        }
        
        if (cactusJump.getValue()) {
            handleCactusJump();
        }
        
        if (waterJump.getValue()) {
            handleWaterJump();
        }
        
        if (webJump.getValue()) {
            handleWebJump();
        }
    }

    private void handleGroundJump() {
        String mode = jumpMode.getValue();
        
        switch (mode) {
            case "MatrixNew":
                handleMatrixNew();
                break;
            case "MatrixOld":
                handleMatrixOld();
                break;
            case "MatrixWait":
                handleMatrixWait();
                break;
            case "Normal":
                handleNormalJump();
                break;
        }
    }

    private void handleMatrixNew() {
        if (mc.player.isOnGround() && !mc.options.jumpKey.isPressed()) {
            // Send ground packet
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                mc.player.getX(), mc.player.getY(), mc.player.getZ(), true, false));
            
            // Apply jump
            new Thread(() -> {
                try {
                    if (togglePosY == 0.0) {
                        togglePosY = mc.player.getY();
                    }
                    
                    // Apply upward motion
                    mc.player.setVelocity(mc.player.getVelocity().x, motionY.getValue(), mc.player.getVelocity().z);
                    
                    // Brief speed boost
                    Thread.sleep(75);
                    
                    // Adjust motion
                    double adjustedY = motionY.getValue() - (0.098 + 0.01 * (motionY.getValue() * 2.0 - 2.0));
                    mc.player.setVelocity(0, adjustedY, 0);
                    
                    // Reset position
                    if (togglePosY != 0.0) {
                        mc.player.setPosition(mc.player.getX(), togglePosY, mc.player.getZ());
                    }
                    
                    // Auto-disable
                    if (isEnabled()) {
                        disable();
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }

    private void handleMatrixOld() {
        if (mc.options.jumpKey.isPressed()) {
            mc.player.jump();
            setSpeed(0.0);
            mc.player.setVelocity(mc.player.getVelocity().add(0, 0.55, 0));
        }
    }

    private void handleMatrixWait() {
        // Find and break blocks to trigger server response
        if (targetBlock != null && System.currentTimeMillis() - lastActionTime > 250) {
            BlockState state = mc.world.getBlockState(targetBlock);
            float hardness = state.getHardness(mc.world, targetBlock);
            
            if (System.currentTimeMillis() - lastActionTime > 250 + hardness * 1400) {
                if ((mc.player.isOnGround() || shouldJump)) {
                    mc.player.setVelocity(mc.player.getVelocity().x, jumpPulse.getValue(), mc.player.getVelocity().z);
                    setSpeed(0.0);
                    lastActionTime = System.currentTimeMillis();
                    shouldJump = false;
                }
            }
        }
        
        // Find nearby blocks to break
        List<BlockPos> nearbyBlocks = new ArrayList<>();
        BlockPos playerPos = mc.player.getBlockPos();
        
        for (int x = -5; x <= 5; x++) {
            for (int y = -5; y <= 0; y++) {
                for (int z = -5; z <= 5; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    Block block = mc.world.getBlockState(pos).getBlock();
                    
                    if (block != Blocks.AIR && block != Blocks.BARRIER && block != Blocks.BEDROCK) {
                        double distance = mc.player.squaredDistanceTo(pos.getX(), pos.getY(), pos.getZ());
                        if (distance <= 25.0) { // 5 blocks radius
                            nearbyBlocks.add(pos);
                        }
                    }
                }
            }
        }
        
        if (!nearbyBlocks.isEmpty()) {
            // Sort by hardness (easiest first)
            nearbyBlocks.sort(Comparator.comparing(pos -> 
                mc.world.getBlockState(pos).getHardness(mc.world, pos)));
            
            targetBlock = nearbyBlocks.get(0);
            
            if (targetBlock != null && !shouldJump) {
                // Send break packets
                mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(
                    PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, targetBlock, Direction.UP));
                mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(
                    PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, targetBlock, Direction.UP));
            }
        }
    }

    private void handleNormalJump() {
        if (mc.player.isOnGround() && mc.options.jumpKey.isPressed()) {
            mc.player.setVelocity(mc.player.getVelocity().x, jumpPulse.getValue(), mc.player.getVelocity().z);
        }
    }

    private void performMatrixDestructJump() {
        if (mc.player == null) return;
        
        if (motionY.getValue() == 0.0 || !mc.player.isOnGround()) {
            disable();
            return;
        }
        
        // Place block under player
        placeBlockUnderPlayer(true);
        
        // Apply jump
        mc.player.setVelocity(mc.player.getVelocity().x, motionY.getValue(), mc.player.getVelocity().z);
        
        disable();
    }

    private void handleCactusJump() {
        // Detect cactus damage
        if (mc.player.hurtTime > 0) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastCactusHit > 500) { // Cooldown
                BlockPos playerPos = mc.player.getBlockPos();
                
                // Check if near cactus
                boolean nearCactus = false;
                for (int x = -1; x <= 1; x++) {
                    for (int z = -1; z <= 1; z++) {
                        if (mc.world.getBlockState(playerPos.add(x, 0, z)).getBlock() == Blocks.CACTUS ||
                            mc.world.getBlockState(playerPos.add(x, -1, z)).getBlock() == Blocks.CACTUS) {
                            nearCactus = true;
                            break;
                        }
                    }
                }
                
                if (nearCactus) {
                    if (cactusVastum.getValue() && mc.player.isOnGround()) {
                        // Vastum mode - teleport up
                        double yOffset = 1000.0 * (cactusPulse.getValue() / 10.0);
                        mc.player.setPosition(
                            mc.player.getX() + 0.000001,
                            mc.player.getY() + yOffset,
                            mc.player.getZ() + 0.000001
                        );
                        mc.player.setVelocity(mc.player.getVelocity().x, 0, mc.player.getVelocity().z);
                    } else {
                        // Normal mode - jump
                        mc.player.setVelocity(mc.player.getVelocity().x, cactusPulse.getValue(), mc.player.getVelocity().z);
                    }
                    lastCactusHit = currentTime;
                }
            }
        }
    }

    private void handleWaterJump() {
        BlockPos playerPos = mc.player.getBlockPos();
        BlockState stateAbove = mc.world.getBlockState(playerPos.up());
        BlockState stateCurrent = mc.world.getBlockState(playerPos);
        BlockState stateBelow = mc.world.getBlockState(playerPos.down());
        
        // Check if in water
        boolean inWater = stateCurrent.getBlock() == Blocks.WATER || 
                         stateBelow.getBlock() == Blocks.WATER;
        
        if (inWater) {
            // At water surface
            if (stateAbove.getBlock() == Blocks.AIR && mc.player.fallDistance == 0.0f) {
                if (waterYPort.getValue() && mc.player.isOnGround()) {
                    // Teleport up
                    double yOffset = 50.0;
                    teleportUp(yOffset);
                } else {
                    // Normal jump
                    mc.player.setVelocity(mc.player.getVelocity().x, waterPulse.getValue() - 0.2, mc.player.getVelocity().z);
                }
            } else {
                // In water - swim up
                mc.options.jumpKey.setPressed(false);
                mc.player.setVelocity(mc.player.getVelocity().x, 0.19, mc.player.getVelocity().z);
            }
        }
    }

    private void handleWebJump() {
        BlockPos playerPos = mc.player.getBlockPos();
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        
        // Place web if enabled
        if (selfWebPlace.getValue() && hasWebInInventory() && canPlaceWeb(x, y, z)) {
            ticksLeft++;
            
            if (mc.player.isOnGround() && !mc.options.jumpKey.isPressed()) {
                mc.player.jump();
            }
            
            if (ticksLeft == 1) {
                placeWebAtPosition(playerPos);
            } else if (ticksLeft < 1) {
                mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
            }
        }
        
        // Check if in web (cobweb block)
        BlockState currentState = mc.world.getBlockState(playerPos);
        if (currentState.getBlock() == Blocks.COBWEB) {
            mc.player.setVelocity(mc.player.getVelocity().x, 1.98, mc.player.getVelocity().z);
            setSpeed(0.0);
        }
        
        // Check if above web
        float offset = 0.2f;
        boolean aboveWeb = false;
        for (double dx = -0.3; dx <= 0.3; dx += 0.3) {
            for (double dz = -0.3; dz <= 0.3; dz += 0.3) {
                BlockPos checkPos = BlockPos.ofFloored(x + dx, y - offset, z + dz);
                if (mc.world.getBlockState(checkPos).getBlock() == Blocks.COBWEB) {
                    aboveWeb = true;
                    break;
                }
            }
        }
        
        if (aboveWeb && mc.world.getBlockState(playerPos).getBlock() != Blocks.COBWEB && 
            mc.player.fallDistance == 0.0f && currentState.getBlock() != Blocks.COBWEB && mc.player.getVelocity().y < 0) {
            mc.player.setVelocity(mc.player.getVelocity().x, webPulse.getValue(), mc.player.getVelocity().z);
            
            if (webBoost.getValue()) {
                setSpeed(2.9);
            }
        }
    }

    // Helper methods
    private void setSpeed(double speed) {
        if (mc.player == null || !isMoving()) return;
        
        double forward = mc.player.input.movementForward;
        double strafe = mc.player.input.movementSideways;
        float yaw = mc.player.getYaw();
        
        if (forward == 0.0 && strafe == 0.0) {
            mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
            return;
        }
        
        if (forward != 0.0) {
            if (strafe > 0.0) {
                yaw += (float) (forward > 0.0 ? -45 : 45);
            } else if (strafe < 0.0) {
                yaw += (float) (forward > 0.0 ? 45 : -45);
            }
            strafe = 0.0;
            forward = forward > 0.0 ? 1.0 : -1.0;
        }
        
        double rad = Math.toRadians(yaw);
        double motionX = (forward * speed * -Math.sin(rad)) + (strafe * speed * Math.cos(rad));
        double motionZ = (forward * speed * Math.cos(rad)) - (strafe * speed * -Math.sin(rad));
        
        mc.player.setVelocity(motionX, mc.player.getVelocity().y, motionZ);
    }

    private boolean isMoving() {
        return mc.player != null && (mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0);
    }

    private boolean hasWebInInventory() {
        if (mc.player == null) return false;
        
        // Check offhand
        if (mc.player.getOffHandStack().getItem() == Items.COBWEB) {
            return true;
        }
        
        // Check hotbar
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.COBWEB) {
                return true;
            }
        }
        
        return false;
    }

    private boolean canPlaceWeb(double x, double y, double z) {
        BlockPos pos = BlockPos.ofFloored(x, y, z);
        return mc.world.getBlockState(pos).getBlock() == Blocks.AIR;
    }

    private void placeWebAtPosition(BlockPos pos) {
        if (mc.player == null || mc.world == null) return;
        
        int oldSlot = mc.player.getInventory().selectedSlot;
        int webSlot = -1;
        Hand hand = Hand.MAIN_HAND;
        
        // Check offhand first
        if (mc.player.getOffHandStack().getItem() == Items.COBWEB) {
            hand = Hand.OFF_HAND;
        } else {
            // Find web in hotbar
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).getItem() == Items.COBWEB) {
                    webSlot = i;
                    break;
                }
            }
            
            if (webSlot != -1 && webSlot != oldSlot) {
                mc.player.getInventory().selectedSlot = webSlot;
            }
        }
        
        // Place web
        float prevPitch = mc.player.getPitch();
        mc.player.setPitch(90.0f);
        
        BlockHitResult hitResult = new BlockHitResult(
            new Vec3d(pos.getX() + 0.5, pos.getY() - 1, pos.getZ() + 0.5),
            Direction.UP,
            pos.down(),
            false
        );
        
        mc.interactionManager.interactBlock(mc.player, hand, hitResult);
        
        mc.player.setPitch(prevPitch);
        
        // Restore slot
        if (webSlot != -1 && webSlot != oldSlot) {
            mc.player.getInventory().selectedSlot = oldSlot;
        }
    }

    private void placeBlockUnderPlayer(boolean useInventory) {
        if (mc.player == null) return;
        
        int oldSlot = mc.player.getInventory().selectedSlot;
        int blockSlot = -1;
        Hand hand = Hand.MAIN_HAND;
        
        // Find any block in inventory
        for (int i = 0; i < (useInventory ? 36 : 9); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof net.minecraft.item.BlockItem) {
                blockSlot = i;
                break;
            }
        }
        
        if (blockSlot != -1) {
            if (blockSlot < 9) {
                mc.player.getInventory().selectedSlot = blockSlot;
            } else if (useInventory) {
                // Swap with hotbar
                mc.interactionManager.clickSlot(
                    mc.player.currentScreenHandler.syncId,
                    blockSlot,
                    oldSlot,
                    SlotActionType.SWAP,
                    mc.player
                );
            }
            
            // Place block
            float prevPitch = mc.player.getPitch();
            mc.player.setPitch(90.0f);
            
            BlockPos belowPos = mc.player.getBlockPos().down();
            BlockHitResult hitResult = new BlockHitResult(
                new Vec3d(belowPos.getX() + 0.5, belowPos.getY() + 1, belowPos.getZ() + 0.5),
                Direction.UP,
                belowPos,
                false
            );
            
            mc.interactionManager.interactBlock(mc.player, hand, hitResult);
            
            mc.player.setPitch(prevPitch);
            
            // Restore slot
            if (blockSlot < 9) {
                mc.player.getInventory().selectedSlot = oldSlot;
            }
        }
    }

    private void teleportUp(double yOffset) {
        if (mc.player == null) return;
        
        double[] offsets = {0.42, 0.7532, 1.0013, 1.1661};
        double baseY = mc.player.getY();
        
        for (double offset : offsets) {
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                mc.player.getX(),
                baseY + offset,
                mc.player.getZ(),
                false,
                false
            ));
            mc.player.setPosition(mc.player.getX(), baseY + offset, mc.player.getZ());
        }
    }
}
