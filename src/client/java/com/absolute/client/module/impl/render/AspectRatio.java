package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.NumberSetting;

public class AspectRatio extends Module {
    
    private final NumberSetting ratio = new NumberSetting("Ratio", 1.78, 0.1, 5.0, 0.01);
    
    public AspectRatio() {
        super("AspectRatio", "Changes the aspect ratio of the game", Category.RENDER, 0);
        addSetting(ratio);
    }
    
    public float getRatio() {
        return ratio.getValue().floatValue();
    }
}
