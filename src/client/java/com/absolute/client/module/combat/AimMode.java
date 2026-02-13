package com.absolute.client.module.combat;

/**
 * Defines the different aim behavior modes for the Combat Aimbot.
 */
public enum AimMode {
    /**
     * Speed inversely proportional to angular distance (faster when farther from target).
     */
    REGULAR("Regular"),
    
    /**
     * Constant rotation speed toward target.
     */
    LINEAR("Linear"),
    
    /**
     * Immediate snap to target (no interpolation).
     */
    INSTANT("Instant"),
    
    /**
     * Server-side only aiming (no client camera rotation).
     */
    SILENT("Silent");

    private final String displayName;

    AimMode(String displayName) {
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
