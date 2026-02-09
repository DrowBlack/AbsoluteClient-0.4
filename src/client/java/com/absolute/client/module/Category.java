package com.absolute.client.module;

public enum Category {
    COMBAT("Combat"),
    RENDER("Render"),
    MOVEMENT("Movement"),
    MISC("Misc"),
    CLIENT("Client"),
    HUD("HUD");

    public final String name;

    Category(String name) {
        this.name = name;
    }
}
