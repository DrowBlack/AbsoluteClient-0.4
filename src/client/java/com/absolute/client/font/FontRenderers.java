package com.absolute.client.font;

import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

public class FontRenderers {
    public static FontRenderer settings;
    public static FontRenderer modules;
    public static FontRenderer categories;
    public static FontRenderer icons;
    public static FontRenderer mid_icons;
    public static FontRenderer big_icons;
    public static FontRenderer thglitch;
    public static FontRenderer thglitchBig;
    public static FontRenderer monsterrat;
    public static FontRenderer sf_bold;
    public static FontRenderer sf_bold_mini;
    public static FontRenderer sf_bold_micro;
    public static FontRenderer sf_medium;
    public static FontRenderer sf_medium_mini;
    public static FontRenderer sf_medium_modules;
    public static FontRenderer nursultan;
    public static FontRenderer penus;
    public static FontRenderer sora;
    public static FontRenderer woveline;
    public static FontRenderer glyphter;
    public static FontRenderer regular;
    public static FontRenderer gilroy;
    public static FontRenderer mc;
    public static FontRenderer minecraft;
    public static FontRenderer profont;

    public static FontRenderer getModulesRenderer() {
        return modules;
    }

    public static @NotNull FontRenderer create(float size, String name) throws IOException, FontFormatException {
        InputStream stream = FontRenderers.class.getClassLoader().getResourceAsStream("assets/fonts/" + name + ".ttf");
        if (stream == null) {
            throw new IOException("Font " + name + " not found!");
        }
        return new FontRenderer(Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(Font.PLAIN, size / 2f),
                size / 2f);
    }
}
