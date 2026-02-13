# Implementation Plan: ClickGUI Theme Feature

## Overview

This implementation plan breaks down the ClickGUI Theme Feature into discrete coding tasks. The approach follows a layered implementation strategy: first creating the Theme and ThemeManager classes, then integrating them into ClickGUI and ClickGuiModule, and finally adding comprehensive testing.

## Tasks

- [x] 1. Create Theme class
  - Create `src/client/java/com/absolute/client/ui/Theme.java`
  - Implement Theme data class with name and primaryColor fields
  - Add getName() and getPrimaryColor() getter methods
  - _Requirements: 1.1, 3.1, 3.2, 3.3_

- [ ]* 1.1 Write unit tests for Theme class
  - Test Theme construction with various color values
  - Test getter methods return correct values
  - _Requirements: 1.1_

- [x] 2. Create ThemeManager class
  - Create `src/client/java/com/absolute/client/ui/ThemeManager.java`
  - Implement static theme registry (Map<String, Theme>)
  - Implement registerTheme() method to add themes
  - Implement applyTheme() method to set current theme and update Active_Color
  - Implement getCurrentTheme() method
  - Implement getThemeNames() method returning list of registered theme names
  - _Requirements: 1.2, 3.1, 3.2, 3.3, 4.1, 4.2, 4.3_

- [ ]* 2.1 Write property test for theme cycling
  - **Property 1: Theme Cycling**
  - **Validates: Requirements 1.2**
  - Generate list of themes, verify cycling through all themes returns to first
  - Minimum 100 iterations

- [x] 3. Add persistence to ThemeManager
  - Implement loadThemePreference() method to read saved theme from ClickGuiModule settings
  - Implement saveThemePreference() method to persist current theme selection
  - Handle missing or corrupted preference gracefully (fallback to "Dark")
  - _Requirements: 1.3, 5.1, 5.2, 5.3_

- [ ]* 3.1 Write property test for theme persistence round trip
  - **Property 2: Theme Persistence Round Trip**
  - **Validates: Requirements 1.3, 5.2**
  - Select theme, save, load, verify same theme is restored
  - Minimum 100 iterations

- [x] 4. Initialize default themes in ClickGuiModule
  - Modify `ClickGuiModule.java` constructor
  - Call ThemeManager.registerTheme() for "Dark" theme (0xFF800080)
  - Call ThemeManager.registerTheme() for "Light" theme (0xFFFFD700)
  - Call ThemeManager.registerTheme() for "Rainbow" theme (0xFFFF00FF)
  - Update ModeSetting to use ThemeManager.getThemeNames() for available options
  - _Requirements: 1.1, 1.4, 4.1_

- [ ]* 4.1 Write property test for new theme registration
  - **Property 3: New Theme Registration**
  - **Validates: Requirements 1.4, 4.1**
  - Add new theme, verify it appears in getThemeNames() without code changes
  - Minimum 100 iterations

- [x] 5. Update ClickGUI title to reflect current theme
  - Modify `ClickGUI.java` constructor
  - Create getThemeTitle() static method that returns "[Theme_Name] ClickGUI"
  - Pass result to super() constructor as window title
  - Call ThemeManager.loadThemePreference() during initialization
  - _Requirements: 2.1, 2.2, 2.3_

- [ ]* 5.1 Write property test for title format consistency
  - **Property 4: Title Format Consistency**
  - **Validates: Requirements 2.1, 2.2**
  - For each theme, verify title matches "[Theme_Name] ClickGUI" format
  - Minimum 100 iterations

- [ ]* 5.2 Write property test for title persistence
  - **Property 5: Title Persistence**
  - **Validates: Requirements 2.3**
  - Select theme, close ClickGUI, reopen, verify title shows same theme
  - Minimum 100 iterations

- [x] 6. Integrate theme colors into ClickGUI rendering
  - Modify `ClickGUI.java` Frame.render() method
  - Replace hardcoded color values with ThemeManager.getCurrentTheme().getPrimaryColor()
  - Update all border drawing calls to use theme color
  - Update all text highlight calls to use theme color
  - _Requirements: 3.1, 3.2, 3.3_

- [ ]* 6.1 Write property test for color application consistency
  - **Property 6: Color Application Consistency**
  - **Validates: Requirements 3.1, 3.2, 3.3**
  - Apply theme, verify Active_Color matches theme's primary color
  - Verify all UI elements use this color
  - Minimum 100 iterations

- [x] 7. Add theme change listener to ModeSetting
  - Modify `ClickGuiModule.java` to listen for theme setting changes
  - When theme setting changes, call ThemeManager.applyTheme(newTheme)
  - Call ThemeManager.saveThemePreference() to persist selection
  - Trigger ClickGUI re-render if screen is open
  - _Requirements: 1.2, 5.1_

- [ ]* 7.1 Write property test for settings persistence
  - **Property 10: Settings Persistence**
  - **Validates: Requirements 5.1, 5.3**
  - Change theme, verify it's persisted and survives client restart
  - Minimum 100 iterations

- [x] 8. Add support for custom theme colors
  - Modify `ThemeManager.java` to support themes with custom colors
  - Ensure custom colors override default values
  - Document how to add themes with custom colors
  - _Requirements: 3.4, 4.3_

- [ ]* 8.1 Write property test for custom color override
  - **Property 7: Custom Color Override**
  - **Validates: Requirements 3.4**
  - Create theme with custom color, verify it's used instead of default
  - Minimum 100 iterations

- [x] 9. Add theme fallback mechanism
  - Modify `ThemeManager.java` to handle removed themes
  - If current theme is removed, fall back to "Dark" theme
  - Log warning when fallback occurs
  - _Requirements: 4.4_

- [ ]* 9.1 Write property test for theme fallback
  - **Property 9: Theme Fallback**
  - **Validates: Requirements 4.4**
  - Remove currently selected theme, verify system falls back to "Dark"
  - Minimum 100 iterations

- [ ] 10. Verify theme extensibility
  - Modify `ClickGuiModule.java` to demonstrate adding a new theme
  - Add example theme (e.g., "Cyan" theme with 0xFF00FFFF color)
  - Verify new theme appears in ModeSetting without UI rendering changes
  - _Requirements: 4.2, 4.3_

- [ ]* 10.1 Write property test for theme extensibility
  - **Property 8: Theme Extensibility**
  - **Validates: Requirements 4.2, 4.3**
  - Add new theme, verify it renders correctly without code changes
  - Minimum 100 iterations

- [x] 11. Checkpoint - Ensure all tests pass
  - Run all unit tests and verify they pass
  - Run all property-based tests and verify they pass
  - Verify no compilation errors
  - Ask the user if questions arise

- [ ]* 11.1 Write integration tests
  - Test complete workflow: select theme → close ClickGUI → reopen → verify theme persisted
  - Test theme change updates title and colors immediately
  - Test multiple theme changes in sequence
  - _Requirements: 1.1, 2.1, 2.2, 2.3, 5.1, 5.2, 5.3_

- [x] 12. Final checkpoint - Ensure all tests pass
  - Run all unit tests and verify they pass
  - Run all property-based tests and verify they pass
  - Run integration tests and verify they pass
  - Verify no compilation errors
  - Ask the user if questions arise

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties across all themes
- Unit tests validate specific examples and edge cases
- All theme colors use ARGB format (0xAARRGGBB)

