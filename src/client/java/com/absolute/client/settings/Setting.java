package com.absolute.client.settings;

import java.util.function.Supplier;

public abstract class Setting<T> {
    protected final String name;
    protected T value;
    protected Supplier<Boolean> visible;

    public Setting(String name, T value) {
        this.name = name;
        this.value = value;
        this.visible = () -> true;
    }

    public String getName() { return name; }
    public T getValue() { return value; }
    public void setValue(T value) { this.value = value; }
    public boolean isVisible() { return visible.get(); }
    public Setting<T> setVisible(Supplier<Boolean> visible) { this.visible = visible; return this; }
}
