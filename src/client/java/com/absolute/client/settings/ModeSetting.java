package com.absolute.client.settings;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {
    private final List<String> modes;
    private int index;

    public ModeSetting(String name, String defaultMode, String... modes) {
        super(name, defaultMode);
        this.modes = Arrays.asList(modes);
        this.index = this.modes.indexOf(defaultMode);
    }

    public void cycle() {
        if (index < modes.size() - 1) index++; else index = 0;
        this.value = modes.get(index);
        onChange.run();
    }

    public List<String> getModes() { 
        return modes; 
    }
    public boolean is(String mode) {
        return value.equalsIgnoreCase(mode);
    }

    @Override
    public ModeSetting setVisible(java.util.function.Supplier<Boolean> visible) {
        super.setVisible(visible);
        return this;
    }
}
