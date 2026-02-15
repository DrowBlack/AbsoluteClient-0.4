package com.absolute.client.module.combat;

/**
 * Defines how the aimbot handles target locking behavior.
 */
public enum TargetMode {
    /**
     * Lock onto a single target until it becomes invalid.
     */
    SINGLE_TARGET("Single Target"),
    
    /**
     * Re-evaluate and potentially switch targets every tick.
     */
    SWITCH_TARGET("Switch Target");

    private final String displayName;

    TargetMode(String displayName) {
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
