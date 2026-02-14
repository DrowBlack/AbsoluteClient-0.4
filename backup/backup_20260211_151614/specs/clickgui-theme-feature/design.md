# Design Document: ClickGUI Theme Feature

## Overview

The ClickGUI Theme Feature provides a flexible, extensible system for managing visual themes in the ClickGUI interface. The design separates theme definitions from UI rendering logic, allowing new themes to be added without modifying core rendering code. The system maintains theme persistence across sessions and dynamically updates the ClickGUI title to reflect the active theme.

## Architecture

The theme system consists of three main components:

1. **Theme Definition Layer**: Defines available themes with their color schemes
2. **Theme Manager**: Applies theme colors to UI elements and manages theme persistence
3. **UI Integration**: Updates ClickGUI title and applies theme colors during rendering

### Component Interaction Flow

```
User selects theme via ModeSetting
    ↓
Theme_Manager.applyTheme(themeName)
    ↓
Updates Active_Color
    ↓
ClickGUI re-renders with new colors
    ↓
Title updates to "[Theme_Name] ClickGUI"
    ↓
Settings persisted to disk
```

## Components and Interfaces

### 1. Theme Class

A simple data class representing a theme with its properties.

```java
public class Theme {
    private final String name;
    private final int primaryColor;
    
    public Theme(String name, int primaryColor) {
        this.name = name;
        this.primaryColor = primaryColor;
    }
    
    public String getName() { return name; }
    public int getPrimaryColor() { return primaryColor; }
}
```

### 2. ThemeManager Class

Manages theme registration, application, and persistence.

```java
public class ThemeManager {
    private static final Map<String, Theme> themes = new HashMap<>();
    private static String currentTheme;
    
    // Register a theme
    public static void registerTheme(Theme theme) { }
    
    // Apply theme and update Active_Color
    public static void applyTheme(String themeName) { }
    
    // Get current theme
    public static Theme getCurrentTheme() { }
    
    // Get all theme names
    public static List<String> getThemeNames() { }
    
    // Load persisted theme preference
    public static void loadThemePreference() { }
    
    // Save theme preference
    public static void saveThemePreference() { }
}
```

### 3. ClickGUI Modifications

The ClickGUI class will be modified to:
- Initialize themes on construction
- Update title based on current theme
- Use theme colors from ThemeManager instead of hardcoded values

```java
public class ClickGUI extends Screen {
    public ClickGUI() {
        super(Text.of(getThemeTitle()));
        // Initialize themes
        ThemeManager.loadThemePreference();
        // ... rest of initialization
    }
    
    private static String getThemeTitle() {
        Theme current = ThemeManager.getCurrentTheme();
        return current.getName() + " ClickGUI";
    }
}
```

### 4. ClickGuiModule Modifications

The ClickGuiModule will be modified to:
- Initialize ThemeManager with default themes
- Update theme when ModeSetting changes
- Ensure theme colors are applied to Active_Color

```java
public class ClickGuiModule extends Module {
    public ClickGuiModule() {
        // Initialize themes
        ThemeManager.registerTheme(new Theme("Dark", 0xFF800080));
        ThemeManager.registerTheme(new Theme("Light", 0xFFFFD700));
        ThemeManager.registerTheme(new Theme("Rainbow", 0xFFFF00FF));
        
        theme = new ModeSetting("Theme", "Dark", 
            ThemeManager.getThemeNames().toArray(new String[0]));
        // ... rest of initialization
    }
}
```

## Data Models

### Theme Data Structure

```
Theme {
    name: String (e.g., "Dark", "Light", "Rainbow")
    primaryColor: int (ARGB format, e.g., 0xFF800080)
}
```

### Persistence Format

Theme preference is stored in the module's settings file as a string value in the ModeSetting.

## Correctness Properties

A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.

### Property 1: Theme Cycling

*For any* list of available themes, when a user cycles through themes, the next theme in the list should be selected, and when reaching the last theme, cycling should return to the first theme.

**Validates: Requirements 1.2**

### Property 2: Theme Persistence Round Trip

*For any* theme selection, when a theme is selected, the ClickGUI is closed, and then reopened, the same theme should be restored.

**Validates: Requirements 1.3, 5.2**

### Property 3: New Theme Registration

*For any* new theme added to the system, that theme should automatically appear in the Theme_Setting options without requiring code changes to the UI rendering logic.

**Validates: Requirements 1.4, 4.1**

### Property 4: Title Format Consistency

*For any* theme, the ClickGUI title should follow the format "[Theme_Name] ClickGUI" where Theme_Name is the name of the currently selected theme.

**Validates: Requirements 2.1, 2.2**

### Property 5: Title Persistence

*For any* theme selection, when a theme is selected, the ClickGUI is closed, and then reopened, the title should display the previously selected theme name.

**Validates: Requirements 2.3**

### Property 6: Color Application Consistency

*For any* theme, when that theme is applied, the Active_Color should be set to the theme's primary color, and all UI elements should use this color for borders, highlights, and interactive elements.

**Validates: Requirements 3.1, 3.2, 3.3**

### Property 7: Custom Color Override

*For any* theme with a custom color definition, that custom color should be used instead of any default color value.

**Validates: Requirements 3.4**

### Property 8: Theme Extensibility

*For any* new theme added to the system, the theme should render correctly without requiring modifications to the UI rendering logic, and its color scheme should be applied consistently across all UI elements.

**Validates: Requirements 4.2, 4.3**

### Property 9: Theme Fallback

*For any* currently selected theme that is removed from the system, the system should fall back to the default theme ("Dark") and restore functionality.

**Validates: Requirements 4.4**

### Property 10: Settings Persistence

*For any* theme change, the new theme selection should be persisted to the module's settings and remain available after the client is restarted.

**Validates: Requirements 5.1, 5.3**

## Error Handling

1. **Invalid Theme Name**: If a user attempts to select a non-existent theme, the system should log a warning and fall back to the default theme.

2. **Missing Theme File**: If the persisted theme preference cannot be loaded, the system should use the default theme ("Dark").

3. **Corrupted Settings**: If the settings file is corrupted, the system should reset to default theme and continue operation.

## Testing Strategy

### Unit Testing

Unit tests will verify specific examples and edge cases:

- Test that theme cycling works correctly for all themes
- Test that the title format is correct for each theme
- Test that custom colors override defaults
- Test fallback behavior when a theme is removed
- Test that invalid theme names are handled gracefully

### Property-Based Testing

Property-based tests will verify universal properties across all inputs:

- **Property 1**: Theme cycling works for any list of themes
- **Property 2**: Theme persistence round trip works for any theme
- **Property 3**: New themes are automatically registered
- **Property 4**: Title format is consistent for all themes
- **Property 5**: Title persists across ClickGUI reopens
- **Property 6**: Color application is consistent for all themes
- **Property 7**: Custom colors override defaults
- **Property 8**: New themes render without code changes
- **Property 9**: Theme fallback works when themes are removed
- **Property 10**: Settings persistence works for all themes

Each property-based test will run a minimum of 100 iterations with randomly generated theme data to ensure comprehensive coverage.

