package com.absolute.client.module.impl.misc;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AutoEZ extends Module {
    private final ModeSetting mode = new ModeSetting("Mode", "Basic", "Basic", "Custom");
    private final BooleanSetting global = new BooleanSetting("Global", true);
    
    private final List<String> ezMessages = new ArrayList<>();
    private final Random random = new Random();

    public AutoEZ() {
        super("AutoEZ", "Insults players you kill", Category.MISC, GLFW.GLFW_KEY_UNKNOWN); // Ported logic
        addSetting(mode);
        addSetting(global);
        
        ezMessages.add("%player% GOT EZ'D BY ABSOLUTE CLIENT");
        ezMessages.add("Imagine dying to %player%... oh wait you just did.");
        ezMessages.add("Absolute dominance by %player%.");
        ezMessages.add("Nice try, go download Absolute.");
    }

    @Override
    public void onPacketReceive(PacketEvent event) {
        if (mc.player == null) return;
        
        if (event.getPacket() instanceof GameMessageS2CPacket) {
            GameMessageS2CPacket packet = (GameMessageS2CPacket) event.getPacket();
            String content = packet.content().getString();
            
            // Basic detection for "You killed..." or similar messages
            // This varies by server and language. ThunderHack checks "Вы убили игрока" (Russian).
            // We'll check English and maybe some common server formats or just generic "killed" if possible.
            // Since we can't easily robustly detect kills without more complex logic (tracking entities etc.),
            // we will implement a basic check for now as requested.
            
            if (content.toLowerCase().contains("slain by " + mc.player.getName().getString().toLowerCase()) || 
                content.toLowerCase().contains("killed by " + mc.player.getName().getString().toLowerCase())) {
                
                String targetName = "target"; // hard to parse target name from generic strings reliably without regex
                // ThunderHack parses the name. 
                // For now, simply sending the EZ message.
                
                String ez = ezMessages.get(random.nextInt(ezMessages.size()));
                ez = ez.replace("%player%", mc.player.getName().getString());
                
                mc.getNetworkHandler().sendChatMessage(ez);
            }
        }
    }
}
