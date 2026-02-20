package com.absolute.client.module.combat;

/**
 * Defines the algorithm used to select which target to aim at when multiple are available.
 */
public enum PriorityMode {
    /**
     * Select the closest entity within range.
     */
    DISTANCE("Distance"),
    
    /**
     * Select the entity with the lowest health within range.
     */
    HEALTH("Health"),
    
    /**
     * Select the entity closest to the player's current look direction.
     */
    FOV("FOV"),
    
    /**
     * Select the entity that the player most recently damaged.
     */
    LAST_DAMAGED("Last Damaged");

    private final String displayName;

    PriorityMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
