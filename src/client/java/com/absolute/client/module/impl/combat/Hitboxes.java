package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;

public class Hitboxes extends Module {

    public final NumberSetting expand = new NumberSetting("Expand", 0.5, 0.0, 5.0, 0.1);
    public final BooleanSetting targetPlayers = new BooleanSetting("Target Players", true);
    public final BooleanSetting targetCrystals = new BooleanSetting("Target Crystals", true);

    private static Hitboxes instance;

    public Hitboxes() {
        super("Hitboxes", "Expands entity hitboxes", Category.COMBAT, 0);
        addSetting(expand);
        addSetting(targetPlayers);
        addSetting(targetCrystals);
        instance = this;
    }

    public static Hitboxes getInstance() {
        return instance;
    }
}