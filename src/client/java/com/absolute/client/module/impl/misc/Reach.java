package com.absolute.client.module.impl.misc;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.NumberSetting;

public class Reach extends Module {

    public final NumberSetting chance = new NumberSetting("Chance", 60.0, 0.0, 100.0, 1.0);
    public final NumberSetting minReach = new NumberSetting("Min Reach", 0.0, 0.0, 2.0, 0.1);
    public final NumberSetting maxReach = new NumberSetting("Max Reach", 0.1, 0.0, 2.0, 0.1);

    private static Reach instance;

    public Reach() {
        super("Reach", "Increases your attack reach randomly", Category.COMBAT, 0);
        addSetting(chance);
        addSetting(minReach);
        addSetting(maxReach);
        instance = this;
    }

    public static Reach getInstance() {
        return instance;
    }

    public double getExtraReach() {
        if (!isEnabled()) return 0.0;
        
        if (Math.random() * 100.0 <= chance.getValue()) {
            double min = minReach.getValue();
            double max = maxReach.getValue();
            
            if (min > max) {
                double temp = min;
                min = max;
                max = temp;
            }
            
            return min + (Math.random() * (max - min));
        }
        return 0.0;
    }
}