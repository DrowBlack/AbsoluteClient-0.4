package com.absolute.client.util.render.shaders;

public class RectangleShader extends GlShader {
    public static RectangleShader INSTANCE;

    public RectangleShader() {
        super("standard.vsh", "rounded_rect.fsh");
        INSTANCE = this;
    }
}