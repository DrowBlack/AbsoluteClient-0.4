package com.absolute.client.mixin;

import com.absolute.client.util.RotationUtils;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public class ClientConnectionMixin {

    @Inject(method = "send(Lnet/minecraft/network/packet/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void onSend(Packet<?> packet, CallbackInfo ci) {
        // FakeLag / Blink
        com.absolute.client.module.impl.movement.FakeLag fakeLag = com.absolute.client.module.ModuleManager.INSTANCE.getModule(com.absolute.client.module.impl.movement.FakeLag.class);
        if (fakeLag != null && fakeLag.isEnabled()) {
            if (fakeLag.onSendPacket(packet)) {
                ci.cancel();
                return;
            }
        }
        
        // General Packet Hook
        com.absolute.client.event.PacketEvent event = new com.absolute.client.event.PacketEvent(packet, com.absolute.client.event.PacketEvent.Type.SEND);
        com.absolute.client.module.ModuleManager.INSTANCE.onPacketSend(event);
        if (event.isCancelled()) {
            ci.cancel();
            return;
        }

        // Silent Rotation Update Fix
        if (packet instanceof PlayerMoveC2SPacket && RotationUtils.isSilentUpdate()) {
            PlayerMoveC2SPacket movePacket = (PlayerMoveC2SPacket) packet;
            if (movePacket.changesLook()) {
                try {
                    java.lang.reflect.Field yawField = PlayerMoveC2SPacket.class.getDeclaredField("yaw");
                    java.lang.reflect.Field pitchField = PlayerMoveC2SPacket.class.getDeclaredField("pitch");
                    yawField.setAccessible(true);
                    pitchField.setAccessible(true);

                    yawField.setFloat(movePacket, RotationUtils.getServerYaw());
                    pitchField.setFloat(movePacket, RotationUtils.getServerPitch());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Inject(method = "channelRead0", at = @At("HEAD"), cancellable = true)
    private void onChannelRead0(ChannelHandlerContext context, Packet<?> packet, CallbackInfo ci) {
        com.absolute.client.event.PacketEvent event = new com.absolute.client.event.PacketEvent(packet, com.absolute.client.event.PacketEvent.Type.RECEIVE);
        com.absolute.client.module.ModuleManager.INSTANCE.onPacketReceive(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}