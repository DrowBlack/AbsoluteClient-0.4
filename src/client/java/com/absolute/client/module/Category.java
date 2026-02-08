package com.absolute.client.module;

public enum Category {
    COMBAT("Combat"),
    RENDER("Render"),
    MOVEMENT("Movement"),
    MISC("Misc"),
    CLIENT("Client");

    public final String name;

    Category(String name) {
        this.name = name;
    }
}
