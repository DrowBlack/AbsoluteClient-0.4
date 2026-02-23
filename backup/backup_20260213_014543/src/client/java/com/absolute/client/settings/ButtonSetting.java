package com.absolute.client.settings;

public class ButtonSetting extends Setting<Runnable> {
    
    public ButtonSetting(String name, Runnable action) {
        super(name, action);
    }
    
    public void click() {
        if (getValue() != null) {
            getValue().run();
        }
    }
}
