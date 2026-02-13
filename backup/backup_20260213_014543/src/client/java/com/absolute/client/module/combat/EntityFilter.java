package com.absolute.client.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Defines entity filtering logic for target selection.
 */
public enum EntityFilter {
    /**
     * Only target player entities.
     */
    PLAYERS_ONLY("Players Only"),
    
    /**
     * Only target non-player living entities (mobs).
     */
    MOBS_ONLY("Mobs Only"),
    
    /**
     * Target both players and mobs.
     */
    BOTH("Both");

    private final String displayName;

    EntityFilter(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Checks if the given entity matches this filter criteria.
     * 
     * @param entity The entity to check
     * @return true if the entity matches the filter, false otherwise
     */
    public boolean matches(Entity entity) {
        if (!(entity instanceof LivingEntity)) {
            return false;
        }

        switch (this) {
            case PLAYERS_ONLY:
                return entity instanceof PlayerEntity;
            case MOBS_ONLY:
                return entity instanceof MobEntity || 
                       (entity instanceof LivingEntity && !(entity instanceof PlayerEntity));
            case BOTH:
                return entity instanceof PlayerEntity || 
                       entity instanceof MobEntity || 
                       entity instanceof LivingEntity;
            default:
                return false;
        }
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
