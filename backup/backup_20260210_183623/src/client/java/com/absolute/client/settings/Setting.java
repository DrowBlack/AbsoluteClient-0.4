package com.absolute.client.settings;

import java.util.function.Supplier;

public abstract class Setting<T> {
    protected final String name;
    protected T value;
    protected Supplier<Boolean> visible;
    protected Runnable onChange;

    public Setting(String name, T value) {
        this.name = name;
        this.value = value;
        this.visible = () -> true;
        this.onChange = () -> {};
    }

    public String getName() { return name; }
    public T getValue() { return value; }
    public void setValue(T value) { this.value = value; onChange.run(); }
    public boolean isVisible() { return visible.get(); }
    public Setting<T> setVisible(Supplier<Boolean> visible) { this.visible = visible; return this; }
    public Setting<T> setOnChange(Runnable onChange) { this.onChange = onChange; return this; }
}
