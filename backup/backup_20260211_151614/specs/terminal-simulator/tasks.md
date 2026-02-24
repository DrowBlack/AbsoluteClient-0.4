# Implementation Plan: Terminal Simulator

## Overview

This implementation plan breaks down the Terminal Simulator feature into discrete coding tasks. The approach follows the existing ClickGUI patterns (similar to HudEditorButton and TetrisPanel) and builds incrementally from the button to the panel to the core simulator logic. Each task builds on previous work, with testing integrated throughout.

## Tasks

- [x] 1. Create TerminalButton inner class in ClickGUI
  - Add TerminalButton as a private inner class in ClickGUI.java
  - Implement constructor with position and size parameters (x, y, width, height)
  - Implement render() method with background, border, and text rendering
  - Implement hover detection and hover effect (increased opacity)
  - Implement mouseClicked() method to detect button clicks
  - Use ThemeManager.getCurrentThemeColor() for border and text color
  - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6_

- [ ]* 1.1 Write unit tests for TerminalButton
  - Test button positioning (10px from right, 30px from bottom)
  - Test button dimensions (100x20)
  - Test hover state changes
  - _Requirements: 1.1, 1.2, 1.3, 1.4_

- [x] 2. Integrate TerminalButton into ClickGUI
  - Add TerminalButton field to ClickGUI class
  - Initialize TerminalButton in constructor and init() method
  - Call terminalButton.render() in ClickGUI render() method
  - Handle terminalButton.mouseClicked() in ClickGUI mouseClicked() method
  - Position button at (width - 120, height - 30) for bottom-right placement
  - _Requirements: 1.1, 1.2_

- [ ]* 2.1 Write integration test for TerminalButton in ClickGUI
  - Test button renders in correct position
  - Test button click is handled by ClickGUI
  - _Requirements: 1.1, 2.1_

- [x] 3. Create TerminalPanel inner class skeleton
  - Add TerminalPanel as a private inner class in ClickGUI.java
  - Implement constructor with initial position (100, 100) and size (600x400)
  - Add fields: x, y, width, height, dragX, dragY, dragging, visible
  - Add constant TITLE_BAR_HEIGHT = 20
  - Implement basic render() method with background and border
  - Implement toggle() method to show/hide panel
  - Implement isVisible() method
  - _Requirements: 2.2, 2.3, 2.4, 2.5_

- [ ]* 3.1 Write unit tests for TerminalPanel basic functionality
  - Test initial position and size
  - Test toggle() changes visibility
  - Test isVisible() returns correct state
  - _Requirements: 2.2, 2.3, 2.7_

- [x] 4. Implement TerminalPanel title bar and close button
  - Render title bar with "Terminal" text in theme color
  - Implement drawCloseButton() method (12x12 pixels, top-right corner)
  - Implement isHoveredTitleBar() method
  - Implement isHoveredCloseButton() method
  - Handle close button click in mouseClicked() method
  - Handle Escape key press in keyPressed() method to close panel
  - _Requirements: 2.6, 8.1, 8.2, 8.3, 8.4_

- [ ]* 4.1 Write property test for close behavior
  - **Property 14: Close behavior**
  - **Validates: Requirements 8.3, 8.4**
  - Generate random panel states
  - Test close button click closes panel
  - Test Escape key closes panel

- [x] 5. Implement TerminalPanel dragging functionality
  - Implement mouseClicked() to detect title bar clicks (not close button)
  - Set dragging = true and store drag offsets when title bar clicked
  - Implement mouseDragged() to update panel position while dragging
  - Implement mouseReleased() to stop dragging
  - Constrain panel position to screen boundaries
  - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5_

- [ ]* 5.1 Write property test for drag behavior
  - **Property 11: Drag behavior**
  - **Validates: Requirements 7.1, 7.2, 7.3**
  - Generate random mouse positions
  - Simulate drag operations
  - Verify panel follows mouse with correct offset

- [ ]* 5.2 Write property test for boundary constraints
  - **Property 13: Panel boundary constraints**
  - **Validates: Requirements 7.5**
  - Generate random drag positions (including out-of-bounds)
  - Verify panel stays within screen boundaries

- [ ]* 5.3 Write property test for content area non-draggable
  - **Property 12: Content area non-draggable**
  - **Validates: Requirements 7.4**
  - Generate random clicks on content area
  - Verify dragging is not initiated

- [x] 6. Connect TerminalButton to TerminalPanel
  - Add TerminalPanel field to ClickGUI class
  - Initialize TerminalPanel in constructor and init() method
  - In terminalButton.mouseClicked(), call terminalPanel.toggle()
  - Render terminalPanel only when visible in ClickGUI render() method
  - Forward mouse and key events to terminalPanel when visible
  - _Requirements: 2.1, 2.7_

- [ ]* 6.1 Write property test for toggle behavior
  - **Property 1: Terminal button toggle behavior**
  - **Validates: Requirements 2.1, 2.7**
  - Generate random initial panel states
  - Click button
  - Verify state toggles to opposite

- [x] 7. Create TerminalSimulator inner class skeleton
  - Add TerminalSimulator as a private inner class in ClickGUI.java
  - Add fields: outputLines (List<String>), commandHistory (List<String>), currentInput (String)
  - Add fields: historyIndex (int), scrollOffset (int), maxVisibleLines (int)
  - Add fields: lastCursorBlink (long), cursorVisible (boolean)
  - Add constants: LINE_HEIGHT = 12, CURSOR_BLINK_PERIOD = 1000, CYAN = 0xFF00FFFF, WHITE = 0xFFFFFFFF
  - Implement constructor to initialize collections and state
  - _Requirements: 4.1, 5.5, 6.1_

- [x] 8. Implement system information display
  - Define ASCII_ART string array with Arch Linux logo
  - Define SYSTEM_INFO string array with OS, kernel, packages, shell, DE, theme, font, uptime, memory, resolution
  - Implement initializeSystemInfo() method to add ASCII art and system info to outputLines
  - Call initializeSystemInfo() in constructor
  - Implement basic render() method to display outputLines with proper colors (cyan for labels, white for values)
  - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6, 3.7, 3.8, 3.9, 3.10, 3.11, 3.12, 3.13_

- [ ]* 8.1 Write unit tests for system information display
  - Test ASCII art is present in output
  - Test all system info lines are present
  - Test correct number of output lines
  - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6, 3.7, 3.8, 3.9, 3.10, 3.11_

- [x] 9. Implement command prompt rendering
  - Implement getCurrentPrompt() method to return "user@arch ~ HH:MM $" format
  - Use current system time for HH:MM
  - Render prompt in theme color at bottom of visible area
  - Render currentInput after prompt in white color
  - _Requirements: 4.1, 4.2_

- [ ]* 9.1 Write unit test for command prompt format
  - Test prompt contains username, hostname, and time
  - Test prompt ends with "$"
  - _Requirements: 4.1_

- [x] 10. Implement cursor blinking
  - Implement updateCursorBlink() method to toggle cursorVisible based on time
  - Call updateCursorBlink() in render() method
  - Render cursor ("|" character) after currentInput when cursorVisible is true
  - Use CURSOR_BLINK_PERIOD for blink timing
  - _Requirements: 4.4, 4.5_

- [ ]* 10.1 Write property test for cursor visibility toggle
  - **Property 3: Cursor visibility toggle**
  - **Validates: Requirements 4.4**
  - Test cursor visibility toggles over time intervals

- [x] 11. Implement character input handling
  - Implement handleCharTyped(char chr) method
  - Append printable characters to currentInput
  - Filter out non-printable characters
  - _Requirements: 4.3_

- [ ]* 11.1 Write property test for character input display
  - **Property 2: Character input display**
  - **Validates: Requirements 4.3**
  - Generate random printable characters
  - Type each character
  - Verify it appears in currentInput

- [x] 12. Implement backspace and enter key handling
  - Implement handleKeyPress(int keyCode) method
  - Handle GLFW.GLFW_KEY_BACKSPACE: remove last character from currentInput if not empty
  - Handle GLFW.GLFW_KEY_ENTER: process command, add to history, clear input
  - _Requirements: 4.6, 4.7, 4.8_

- [ ]* 12.1 Write property test for backspace behavior
  - **Property 4: Backspace removes last character**
  - **Validates: Requirements 4.6**
  - Generate random non-empty strings
  - Press Backspace
  - Verify last character removed

- [ ]* 12.2 Write property test for enter key behavior
  - **Property 5: Enter processes command**
  - **Validates: Requirements 4.7, 4.8**
  - Generate random input strings
  - Press Enter
  - Verify command added to history, input cleared, new prompt displayed

- [x] 13. Implement command processing
  - Implement processCommand(String command) method
  - Implement executeCommand(String command) method with switch/if-else for commands
  - Handle "help" command: display list of available commands
  - Handle "clear" command: clear outputLines and re-initialize system info
  - Handle "echo [text]" command: display text to output
  - Handle "neofetch" command: display system info again
  - Handle unknown commands: display "Command not found: [command]"
  - Implement addOutput(String line) method to add lines to outputLines
  - _Requirements: 10.1, 10.2, 10.3, 10.4, 10.5, 10.6_

- [ ]* 13.1 Write unit tests for specific commands
  - Test "help" command output
  - Test "clear" command clears and reinitializes
  - Test "neofetch" command displays system info
  - _Requirements: 10.1, 10.2, 10.5_

- [ ]* 13.2 Write property test for command processing
  - **Property 16: Command processing**
  - **Validates: Requirements 10.1, 10.2, 10.3, 10.4, 10.5**
  - Generate random command strings
  - Process each command
  - Verify correct output (known commands execute, unknown show error)

- [x] 14. Implement command history navigation
  - Handle GLFW.GLFW_KEY_UP in handleKeyPress(): navigate to previous command
  - Handle GLFW.GLFW_KEY_DOWN in handleKeyPress(): navigate to next command
  - Update currentInput with command from history at historyIndex
  - Clamp historyIndex to valid range [-1, commandHistory.size() - 1]
  - Index -1 represents "new command" state (empty input)
  - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6_

- [ ]* 14.1 Write property test for history navigation
  - **Property 6: History navigation**
  - **Validates: Requirements 5.1, 5.2, 5.3, 5.4**
  - Generate random command history
  - Simulate Up/Down arrow presses
  - Verify correct command displayed

- [ ]* 14.2 Write property test for command history preservation
  - **Property 7: Command history preservation**
  - **Validates: Requirements 5.5, 5.6**
  - Generate random command sequences
  - Enter each command
  - Verify history contains all commands in chronological order

- [x] 15. Implement scrolling functionality
  - Implement getMaxVisibleLines(int height) method to calculate visible lines based on panel height
  - Implement handleScroll(double amount) method to adjust scrollOffset
  - Clamp scrollOffset to [0, max(0, totalLines - visibleLines)]
  - In render(), only display lines within visible range based on scrollOffset
  - Auto-scroll to bottom (scrollOffset = 0) when new output is added and already at bottom
  - _Requirements: 6.1, 6.2, 6.4, 6.5_

- [ ]* 15.1 Write property test for scroll availability
  - **Property 8: Scroll availability**
  - **Validates: Requirements 6.1**
  - Generate random output lines (exceeding visible area)
  - Verify scrolling is enabled

- [ ]* 15.2 Write property test for scroll behavior
  - **Property 9: Scroll behavior**
  - **Validates: Requirements 6.2**
  - Generate random scroll inputs
  - Verify scroll offset changes and visible output updates

- [ ]* 15.3 Write property test for auto-scroll on output
  - **Property 10: Auto-scroll on output**
  - **Validates: Requirements 6.4, 6.5**
  - Generate random output additions
  - Test auto-scroll when at bottom
  - Test scroll position maintained when not at bottom

- [x] 16. Integrate TerminalSimulator into TerminalPanel
  - Add TerminalSimulator field to TerminalPanel
  - Initialize TerminalSimulator in TerminalPanel constructor
  - Call simulator.render() in TerminalPanel render() method (pass content area bounds)
  - Forward keyPressed() events to simulator.handleKeyPress()
  - Forward charTyped() events to simulator.handleCharTyped()
  - Forward mouseScrolled() events to simulator.handleScroll()
  - _Requirements: All simulator requirements_

- [ ]* 16.1 Write property test for state persistence
  - **Property 15: State persistence**
  - **Validates: Requirements 8.5**
  - Generate random terminal session (commands and output)
  - Close and reopen panel
  - Verify history and output preserved

- [x] 17. Checkpoint - Ensure all tests pass
  - Run all unit tests and property tests
  - Verify terminal button appears and functions correctly
  - Verify terminal panel opens, closes, and drags correctly
  - Verify terminal simulator displays system info and processes commands
  - Verify command history and scrolling work correctly
  - Ask the user if questions arise

- [x] 18. Polish and final integration
  - Verify all colors match theme (use ThemeManager.getCurrentThemeColor())
  - Verify text rendering appears monospace-like
  - Verify cursor blinks smoothly
  - Verify panel stays within screen boundaries
  - Add any missing null checks and error handling
  - Test with different themes to ensure colors update correctly
  - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5, 9.6_

- [ ]* 18.1 Write integration tests for complete feature
  - Test button click opens panel
  - Test typing and executing commands end-to-end
  - Test history navigation with multiple commands
  - Test scrolling with long output
  - Test dragging panel around screen
  - Test closing panel with button and Escape key

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties (minimum 100 iterations each)
- Unit tests validate specific examples and edge cases
- The implementation follows the existing ClickGUI patterns (HudEditorButton, TetrisPanel)
- All text rendering uses Minecraft's TextRenderer
- All colors use ThemeManager for dynamic theme support
