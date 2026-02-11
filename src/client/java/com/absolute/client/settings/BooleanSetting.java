package com.absolute.client.settings;

public class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean value) {
        super(name, value);
    }

    public void toggle() {
        this.value = !this.value;
        onChange.run();
    }
    @Override
    public BooleanSetting setVisible(java.util.function.Supplier<Boolean> visible) {
        super.setVisible(visible);
        return this;
    }
}
