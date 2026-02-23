package com.absolute.client.sound;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class CustomSounds {
    
    public static final SoundEvent ENABLE = registerSound("enable");
    public static final SoundEvent ENABLE1 = registerSound("enable1");
    public static final SoundEvent DISABLE = registerSound("disable");
    public static final SoundEvent DISABLE1 = registerSound("disable1");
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
    public static final SoundEvent AKROFF = registerSound("akroff");
    public static final SoundEvent AKRON = registerSound("akron");
    public static final SoundEvent BELL = registerSound("bell");
    public static final SoundEvent BONK = registerSound("bonk");
    public static final SoundEvent BUBBLE = registerSound("bubble");
    public static final SoundEvent CSGO_HEADSHOT = registerSound("cs-go-headshot-sound");
    public static final SoundEvent DEATH = registerSound("death");
    public static final SoundEvent GW2_KILLPOP = registerSound("gw2_killpop");
    public static final SoundEvent HIT = registerSound("hit");
    public static final SoundEvent METALLIC = registerSound("metallic");
    public static final SoundEvent NURON = registerSound("nuron");
    public static final SoundEvent TF2 = registerSound("tf2");
    public static final SoundEvent USE_TOTEM_FORTNITE = registerSound("use_totem_fortnite");
    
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
            case "enable1" -> ENABLE1;
            case "disable" -> DISABLE;
            case "disable1" -> DISABLE1;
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
            case "akroff" -> AKROFF;
            case "akron" -> AKRON;
            case "bell" -> BELL;
            case "bonk" -> BONK;
            case "bubble" -> BUBBLE;
            case "cs-go-headshot-sound", "csgo", "headshot" -> CSGO_HEADSHOT;
            case "death" -> DEATH;
            case "gw2_killpop", "gw2", "killpop" -> GW2_KILLPOP;
            case "hit" -> HIT;
            case "metallic" -> METALLIC;
            case "nuron" -> NURON;
            case "tf2" -> TF2;
            case "use_totem_fortnite", "fortnite", "totem_fortnite" -> USE_TOTEM_FORTNITE;
            default -> null;
        };
    }
}
