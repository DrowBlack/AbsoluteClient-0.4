package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.NumberSetting;

public class Timer extends Module {

    public final NumberSetting speed = new NumberSetting("Speed", 1.2, 0.1, 5.0, 0.1);
    private static Timer instance;

    public Timer() {
        super("Timer", "Changes the client tick speed", Category.MOVEMENT, 0);
        addSetting(speed);
        instance = this;
    }

    public static Timer getInstance() {
        return instance;
    }
}