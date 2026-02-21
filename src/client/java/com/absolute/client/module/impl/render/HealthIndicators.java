package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Formatting;

public class HealthIndicators extends Module {

    private static HealthIndicators instance;

    public HealthIndicators() {
        super("HealthIndicators", "Shows health on players", Category.RENDER, 0);
        instance = this;
    }

    public static HealthIndicators getInstance() {
        return instance;
    }

    public String getHealthText(PlayerEntity player) {
        float health = (float) Math.ceil(player.getHealth() + player.getAbsorptionAmount());
        Formatting color;

        if (health <= 5) {
            color = Formatting.RED;
        } else if (health <= 10) {
            color = Formatting.GOLD;
        } else if (health <= 15) {
            color = Formatting.YELLOW;
        } else {
            color = health <= 20 ? Formatting.GREEN : Formatting.DARK_GREEN;
        }

        return " | " + color + health + Formatting.RESET + " |";
    }
}