package com.absolute.client.settings;

public class StringSetting extends Setting<String> {
    private String value;
    private final String defaultValue;
    
    public StringSetting(String name, String defaultValue) {
        super(name, defaultValue);
        this.value = defaultValue;
        this.defaultValue = defaultValue;
    }
    
    @Override
    public String getValue() {
        return value;
    }
    
    public void setValue(String value) {
        this.value = value;
    }
    
    public String getDefaultValue() {
        return defaultValue;
    }
    
    public void reset() {
        this.value = defaultValue;
    }
}
