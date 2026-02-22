package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

public class TimeChanger extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Custom", "Day", "Night", "Sunset", "Custom");
    private final NumberSetting time = new NumberSetting("Time", 0, 0, 24000, 100);

    public TimeChanger() {
        super("TimeChanger", "Changes the client-side time", Category.RENDER, 0);
        addSetting(mode);
        addSetting(time);
    }

    @Override
    public void onTick() {
        if (mc.world == null) return;
        // Time logic is handled by TimeChangerMixin
    }

    @Override
    public void onPacketReceive(com.absolute.client.event.PacketEvent event) {
        if (event.getPacket() instanceof WorldTimeUpdateS2CPacket) {
            event.setCancelled(true);
        }
    }

    public long getOverrideTime() {
        switch (mode.getValue()) {
            case "Day":
                return 1000;
            case "Night":
                return 13000;
            case "Sunset": 
                return 23000;
            case "Custom":
                return time.getValue().longValue();
            default:
                return 0;
        }
    }
}
