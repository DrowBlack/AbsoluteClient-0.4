package com.absolute.client.sound;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class CustomSounds {
    
    public static final SoundEvent ENABLE = registerSound("enable");
    public static final SoundEvent DISABLE = registerSound("disable");
    public static final SoundEvent SKEET = registerSound("skeet");
    public static final SoundEvent UWU = registerSound("uwu");
    public static final SoundEvent CUTIE = registerSound("cutie");
    public static final SoundEvent ORTHODOX = registerSound("orthodox");
    public static final SoundEvent RIFK = registerSound("rifk");
    public static final SoundEvent PMSOUND = registerSound("pmsound");
    public static final SoundEvent MOAN1 = registerSound("moan1");
    public static final SoundEvent MOAN2 = registerSound("moan2");
    public static final SoundEvent MOAN3 = registerSound("moan3");
    public static final SoundEvent MOAN4 = registerSound("moan4");
    public static final SoundEvent BOOLEAN = registerSound("boolean");
    public static final SoundEvent KEYPRESS = registerSound("keypress");
    public static final SoundEvent KEYRELEASE = registerSound("keyrelease");
    public static final SoundEvent SCROLL = registerSound("scroll");
    public static final SoundEvent SWIPEIN = registerSound("swipein");
    public static final SoundEvent SWIPEOUT = registerSound("swipeout");
    
    private static SoundEvent registerSound(String id) {
        Identifier identifier = Identifier.of("absolute", id);
        return Registry.register(Registries.SOUND_EVENT, identifier, SoundEvent.of(identifier));
    }
    
    public static void initialize() {
        System.out.println("[AbsoluteClient] Registering custom sounds");
    }
    
    public static SoundEvent getSound(String name) {
        return switch (name.toLowerCase()) {
            case "enable" -> ENABLE;
            case "disable" -> DISABLE;
            case "skeet" -> SKEET;
            case "uwu" -> UWU;
            case "cutie" -> CUTIE;
            case "orthodox" -> ORTHODOX;
            case "rifk" -> RIFK;
            case "pmsound" -> PMSOUND;
            case "moan1" -> MOAN1;
            case "moan2" -> MOAN2;
            case "moan3" -> MOAN3;
            case "moan4" -> MOAN4;
            case "boolean" -> BOOLEAN;
            case "keypress" -> KEYPRESS;
            case "keyrelease" -> KEYRELEASE;
            case "scroll" -> SCROLL;
            case "swipein" -> SWIPEIN;
            case "swipeout" -> SWIPEOUT;
            default -> null;
        };
    }
}
