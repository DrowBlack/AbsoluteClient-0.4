package com.absolute.client.module.impl.client;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.sound.PositionedSoundInstance;
import org.lwjgl.glfw.GLFW;

/**
 * Sounds Module - Custom sound effects for various events
 * 
 * Features:
 * - Module toggle sounds
 * - Hit sounds
 * - Kill sounds
 * - Death sounds
 * - And more!
 */
public class SoundsModule extends Module {
    
    private static SoundsModule INSTANCE;
    
    // ========== Toggle Sounds ==========
    private final BooleanSetting toggleSounds = new BooleanSetting("Toggle Sounds", true);
    private final ModeSetting enableSound = new ModeSetting("Enable Sound", "enable",
        "None", "enable", "enable1", "akron", "bell", "skeet", "uwu", "cutie", "orthodox", "rifk", "pmsound", "nuron");
    private final ModeSetting disableSound = new ModeSetting("Disable Sound", "disable",
        "None", "disable", "disable1", "akroff", "bell", "skeet", "uwu", "cutie", "orthodox", "rifk", "pmsound", "nuron");
    
    // ========== Hit Sounds ==========
    private final BooleanSetting hitSounds = new BooleanSetting("Hit Sounds", true);
    private final ModeSetting hitSound = new ModeSetting("Hit Sound", "skeet",
        "None", "skeet", "hit", "bonk", "bell", "bubble", "cs-go-headshot-sound", "uwu", "cutie", "orthodox", "rifk", "pmsound", "moan1", "moan2", "moan3", "moan4", "metallic", "tf2");
    private final NumberSetting hitVolume = new NumberSetting("Hit Volume", 1.0, 0.0, 2.0, 0.1);
    private final NumberSetting hitPitch = new NumberSetting("Hit Pitch", 1.0, 0.5, 2.0, 0.1);
    
    // ========== Kill Sounds ==========
    private final BooleanSetting killSounds = new BooleanSetting("Kill Sounds", true);
    private final ModeSetting killSound = new ModeSetting("Kill Sound", "orthodox",
        "None", "orthodox", "gw2_killpop", "cs-go-headshot-sound", "tf2", "bell", "skeet", "uwu", "cutie", "rifk", "pmsound", "moan1", "moan2", "moan3", "moan4");
    private final NumberSetting killVolume = new NumberSetting("Kill Volume", 1.5, 0.0, 2.0, 0.1);
    private final NumberSetting killPitch = new NumberSetting("Kill Pitch", 1.0, 0.5, 2.0, 0.1);
    
    // ========== Death Sounds ==========
    private final BooleanSetting deathSounds = new BooleanSetting("Death Sounds", false);
    private final ModeSetting deathSound = new ModeSetting("Death Sound", "death",
        "None", "death", "moan1", "moan2", "moan3", "moan4", "skeet", "uwu", "cutie", "orthodox", "rifk", "pmsound");
    private final NumberSetting deathVolume = new NumberSetting("Death Volume", 1.0, 0.0, 2.0, 0.1);
    
    // ========== UI Sounds ==========
    private final BooleanSetting uiSounds = new BooleanSetting("UI Sounds", true);
    private final ModeSetting clickSound = new ModeSetting("Click Sound", "boolean",
        "None", "boolean", "keypress", "scroll", "swipein", "swipeout");
    private final NumberSetting uiVolume = new NumberSetting("UI Volume", 0.5, 0.0, 2.0, 0.1);
    
    // ========== Block Place Sounds ==========
    private final BooleanSetting blockPlaceSounds = new BooleanSetting("Block Place Sounds", false);
    private final ModeSetting blockPlaceSound = new ModeSetting("Block Place Sound", "skeet",
        "None", "skeet", "bonk", "bubble", "bell", "uwu", "cutie", "orthodox", "rifk", "pmsound");
    private final NumberSetting blockPlaceVolume = new NumberSetting("Block Place Volume", 0.5, 0.0, 2.0, 0.1);
    
    // ========== Projectile Throw Sounds ==========
    private final BooleanSetting projectileSounds = new BooleanSetting("Projectile Sounds", false);
    private final ModeSetting projectileSound = new ModeSetting("Projectile Sound", "swipein",
        "None", "swipein", "swipeout", "skeet", "uwu", "cutie");
    private final NumberSetting projectileVolume = new NumberSetting("Projectile Volume", 0.7, 0.0, 2.0, 0.1);
    
    // ========== Eat Sounds ==========
    private final BooleanSetting eatSounds = new BooleanSetting("Eat Sounds", false);
    private final ModeSetting eatSound = new ModeSetting("Eat Sound", "moan1",
        "None", "moan1", "moan2", "moan3", "moan4", "uwu", "cutie");
    private final NumberSetting eatVolume = new NumberSetting("Eat Volume", 0.8, 0.0, 2.0, 0.1);
    
    // ========== Totem Pop Sounds ==========
    private final BooleanSetting totemPopSounds = new BooleanSetting("Totem Pop Sounds", true);
    private final ModeSetting totemPopSound = new ModeSetting("Totem Pop Sound", "orthodox",
        "None", "orthodox", "use_totem_fortnite", "bell", "skeet", "uwu", "cutie", "rifk", "pmsound");
    private final NumberSetting totemPopVolume = new NumberSetting("Totem Pop Volume", 1.5, 0.0, 2.0, 0.1);
    
    // ========== Advanced Settings ==========
    private final NumberSetting masterVolume = new NumberSetting("Master Volume", 1.0, 0.0, 2.0, 0.1);
    private final BooleanSetting randomizePitch = new BooleanSetting("Randomize Pitch", false);
    private final NumberSetting pitchVariation = new NumberSetting("Pitch Variation", 0.1, 0.0, 0.5, 0.05);

    public SoundsModule() {
        super("Sounds", "Custom sound effects for events", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
        INSTANCE = this;
        
        // Add toggle sounds
        addSetting(toggleSounds);
        addSetting(enableSound);
        addSetting(disableSound);
        
        // Add hit sounds
        addSetting(hitSounds);
        addSetting(hitSound);
        addSetting(hitVolume);
        addSetting(hitPitch);
        
        // Add kill sounds
        addSetting(killSounds);
        addSetting(killSound);
        addSetting(killVolume);
        addSetting(killPitch);
        
        // Add death sounds
        addSetting(deathSounds);
        addSetting(deathSound);
        addSetting(deathVolume);
        
        // Add UI sounds
        addSetting(uiSounds);
        addSetting(clickSound);
        addSetting(uiVolume);
        
        // Add block place sounds
        addSetting(blockPlaceSounds);
        addSetting(blockPlaceSound);
        addSetting(blockPlaceVolume);
        
        // Add projectile sounds
        addSetting(projectileSounds);
        addSetting(projectileSound);
        addSetting(projectileVolume);
        
        // Add eat sounds
        addSetting(eatSounds);
        addSetting(eatSound);
        addSetting(eatVolume);
        
        // Add totem pop sounds
        addSetting(totemPopSounds);
        addSetting(totemPopSound);
        addSetting(totemPopVolume);
        
        // Add advanced settings
        addSetting(masterVolume);
        addSetting(randomizePitch);
        addSetting(pitchVariation);
    }
    
    public static SoundsModule getInstance() {
        return INSTANCE;
    }
    
    /**
     * Play module enable sound
     */
    public void playEnableSound() {
        if (!isEnabled() || !toggleSounds.getValue()) return;
        
        String sound = enableSound.getValue();
        if (sound.equals("None")) return;
        
        playSound(sound, 1.0f, 1.0f);
    }
    
    /**
     * Play module disable sound
     */
    public void playDisableSound() {
        if (!isEnabled() || !toggleSounds.getValue()) return;
        
        String sound = disableSound.getValue();
        if (sound.equals("None")) return;
        
        playSound(sound, 1.0f, 1.0f);
    }
    
    /**
     * Play hit sound
     */
    public void playHitSound() {
        if (!isEnabled() || !hitSounds.getValue()) return;
        
        String sound = hitSound.getValue();
        if (sound.equals("None")) return;
        
        float volume = hitVolume.getValue().floatValue();
        float pitch = hitPitch.getValue().floatValue();
        
        if (randomizePitch.getValue()) {
            pitch += (Math.random() - 0.5) * pitchVariation.getValue().floatValue() * 2;
        }
        
        playSound(sound, volume, pitch);
    }
    
    /**
     * Play kill sound
     */
    public void playKillSound() {
        if (!isEnabled() || !killSounds.getValue()) return;
        
        String sound = killSound.getValue();
        if (sound.equals("None")) return;
        
        float volume = killVolume.getValue().floatValue();
        float pitch = killPitch.getValue().floatValue();
        
        if (randomizePitch.getValue()) {
            pitch += (Math.random() - 0.5) * pitchVariation.getValue().floatValue() * 2;
        }
        
        playSound(sound, volume, pitch);
    }
    
    /**
     * Play death sound
     */
    public void playDeathSound() {
        if (!isEnabled() || !deathSounds.getValue()) return;
        
        String sound = deathSound.getValue();
        if (sound.equals("None")) return;
        
        float volume = deathVolume.getValue().floatValue();
        
        playSound(sound, volume, 1.0f);
    }
    
    /**
     * Play UI sound
     */
    public void playUISound() {
        if (!isEnabled() || !uiSounds.getValue()) return;
        
        String sound = clickSound.getValue();
        if (sound.equals("None")) return;
        
        float volume = uiVolume.getValue().floatValue();
        
        playSound(sound, volume, 1.0f);
    }
    
    /**
     * Play block place sound
     */
    public void playBlockPlaceSound() {
        if (!isEnabled() || !blockPlaceSounds.getValue()) return;
        
        String sound = blockPlaceSound.getValue();
        if (sound.equals("None")) return;
        
        float volume = blockPlaceVolume.getValue().floatValue();
        float pitch = 1.0f;
        
        if (randomizePitch.getValue()) {
            pitch += (Math.random() - 0.5) * pitchVariation.getValue().floatValue() * 2;
        }
        
        playSound(sound, volume, pitch);
    }
    
    /**
     * Play projectile throw sound
     */
    public void playProjectileSound() {
        if (!isEnabled() || !projectileSounds.getValue()) return;
        
        String sound = projectileSound.getValue();
        if (sound.equals("None")) return;
        
        float volume = projectileVolume.getValue().floatValue();
        float pitch = 1.0f;
        
        if (randomizePitch.getValue()) {
            pitch += (Math.random() - 0.5) * pitchVariation.getValue().floatValue() * 2;
        }
        
        playSound(sound, volume, pitch);
    }
    
    /**
     * Play eat sound
     */
    public void playEatSound() {
        if (!isEnabled() || !eatSounds.getValue()) return;
        
        String sound = eatSound.getValue();
        if (sound.equals("None")) return;
        
        float volume = eatVolume.getValue().floatValue();
        
        playSound(sound, volume, 1.0f);
    }
    
    /**
     * Play totem pop sound
     */
    public void playTotemPopSound() {
        if (!isEnabled() || !totemPopSounds.getValue()) return;
        
        String sound = totemPopSound.getValue();
        if (sound.equals("None")) return;
        
        float volume = totemPopVolume.getValue().floatValue();
        float pitch = 1.0f;
        
        if (randomizePitch.getValue()) {
            pitch += (Math.random() - 0.5) * pitchVariation.getValue().floatValue() * 2;
        }
        
        playSound(sound, volume, pitch);
    }
    
    /**
     * Play a sound with volume and pitch
     */
    private void playSound(String soundName, float volume, float pitch) {
        if (mc == null || mc.getSoundManager() == null) return;
        
        try {
            // Get sound event from CustomSounds
            net.minecraft.sound.SoundEvent soundEvent = com.absolute.client.sound.CustomSounds.getSound(soundName);
            if (soundEvent == null) {
                System.err.println("[Sounds] Sound not found: " + soundName);
                return;
            }
            
            // Apply master volume
            volume *= masterVolume.getValue().floatValue();
            
            // Clamp values
            volume = Math.max(0.0f, Math.min(2.0f, volume));
            pitch = Math.max(0.5f, Math.min(2.0f, pitch));
            
            // Create and play sound instance
            mc.getSoundManager().play(
                PositionedSoundInstance.master(soundEvent, pitch, volume)
            );
        } catch (Exception e) {
            System.err.println("[Sounds] Failed to play sound: " + soundName);
            e.printStackTrace();
        }
    }
    
    /**
     * Get available sound names
     */
    public static String[] getAvailableSounds() {
        return new String[]{
            "None",
            "enable", "disable",
            "skeet", "uwu", "cutie", "orthodox", "rifk", "pmsound",
            "moan1", "moan2", "moan3", "moan4",
            "boolean", "keypress", "keyrelease", "scroll", "swipein", "swipeout"
        };
    }
}
