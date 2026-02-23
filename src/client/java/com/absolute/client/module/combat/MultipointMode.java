package com.absolute.client.module.combat;

/**
 * Defines the targeting strategy for aiming at different points within an entity's hitbox.
 */
public enum MultipointMode {
    /**
     * Aim at the center of the target's hitbox.
     */
    CENTER("Center"),
    
    /**
     * Aim at the closest point on the target's hitbox.
     */
    CLOSEST("Closest"),
    
    /**
     * Aim at a point between the center and closest point.
     */
    MIXED("Mixed");

    private final String displayName;

    MultipointMode(String displayName) {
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
