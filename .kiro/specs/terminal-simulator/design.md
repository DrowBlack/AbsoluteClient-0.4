# Design Document: Terminal Simulator

## Overview

The Terminal Simulator feature adds an authentic Linux terminal emulator to the ClickGUI interface. The design follows the existing pattern established by the HUD Editor button and Tetris panel, integrating seamlessly with the current UI architecture. The terminal will simulate a Linux environment (Arch Linux theme) with system information display, command input capabilities, command history navigation, and scrollable output.

The implementation consists of three main components:
1. **TerminalButton**: A clickable button in the bottom-right corner of ClickGUI
2. **TerminalPanel**: A draggable panel containing the terminal interface
3. **TerminalSimulator**: The core logic for terminal functionality (command processing, history, output management)

## Architecture

### Component Hierarchy

```
ClickGUI
├── HudEditorButton (existing)
├── TetrisPanel (existing)
└── TerminalButton (new)
    └── TerminalPanel (new)
        └── TerminalSimulator (new)
```

### Integration Points

- **ClickGUI.java**: Add TerminalButton instance, render it, handle clicks
- **ThemeManager**: Use for dynamic theme colors on borders and text
- **Minecraft TextRenderer**: Use for all text rendering with monospace simulation

### Data Flow

```
User Input → TerminalPanel → TerminalSimulator → Command Processing → Output Update → Render
```

## Components and Interfaces

### 1. TerminalButton (Inner Class in ClickGUI)

**Purpose**: Provides a clickable button to toggle the terminal panel.

**Fields**:
```java
private final int x, y, width, height;
```

**Methods**:
```java
public TerminalButton(int x, int y, int width, int height)
public void render(DrawContext context, int mouseX, int mouseY, float delta)
public boolean mouseClicked(double mouseX, double mouseY, int button)
private boolean isHovered(double mouseX, double mouseY)
private void drawBorder(DrawContext context, int x, int y, int width, int height, int color)
```

**Rendering Logic**:
- Background: `0x99111111` (default), `0xBB111111` (hovered)
- Border: Current theme color from `ThemeManager.getCurrentThemeColor()`
- Text: "Terminal" in theme color with shadow

### 2. TerminalPanel (Inner Class in ClickGUI)

**Purpose**: Manages the draggable terminal window and delegates to TerminalSimulator.

**Fields**:
```java
private int x, y, width, height;
private int dragX, dragY;
private boolean dragging;
private boolean visible;
private TerminalSimulator simulator;
private static final int TITLE_BAR_HEIGHT = 20;
```

**Methods**:
```java
public TerminalPanel(int x, int y, int width, int height)
public void render(DrawContext context, int mouseX, int mouseY, float delta)
public boolean mouseClicked(double mouseX, double mouseY, int button)
public boolean mouseReleased(double mouseX, double mouseY, int button)
public boolean mouseScrolled(double mouseX, double mouseY, double amount)
public boolean keyPressed(int keyCode, int scanCode, int modifiers)
public boolean charTyped(char chr, int modifiers)
public void toggle()
public boolean isVisible()
private void drawBorder(DrawContext context, int x, int y, int width, int height, int color)
private void drawCloseButton(DrawContext context, int x, int y, int size, int color)
private boolean isHoveredTitleBar(double mouseX, double mouseY)
private boolean isHoveredCloseButton(double mouseX, double mouseY)
```

**Rendering Logic**:
- Panel background: `0xDD000000` (dark terminal background)
- Title bar: Height of 20 pixels, theme color border
- Title text: "Terminal" in theme color at (x + 5, y + 5)
- Close button: 12x12 pixels in top-right corner (x + width - 17, y + 4)
- Content area: Delegates to TerminalSimulator for rendering

**Dragging Logic**:
- Only title bar is draggable (not close button area)
- Constrain panel to screen boundaries
- Update position on mouse drag

### 3. TerminalSimulator (Inner Class in ClickGUI)

**Purpose**: Core terminal logic including command processing, history, and output management.

**Fields**:
```java
private final List<String> outputLines;
private final List<String> commandHistory;
private String currentInput;
private int historyIndex;
private int scrollOffset;
private long lastCursorBlink;
private boolean cursorVisible;
private int maxVisibleLines;
private static final int LINE_HEIGHT = 12;
private static final int CURSOR_BLINK_PERIOD = 1000; // milliseconds
private static final int CYAN = 0xFF00FFFF;
private static final int WHITE = 0xFFFFFFFF;
private static final int GREEN = 0xFF00FF00;
```

**Methods**:
```java
public TerminalSimulator()
public void render(DrawContext context, int x, int y, int width, int height, TextRenderer textRenderer)
public void processCommand(String command)
public void addOutput(String line)
public void handleKeyPress(int keyCode)
public void handleCharTyped(char chr)
public void handleScroll(double amount)
private void initializeSystemInfo()
private String getCurrentPrompt()
private void updateCursorBlink()
private int getMaxVisibleLines(int height)
private void executeCommand(String command)
```

**System Information**:
```java
private static final String[][] ASCII_LOGOS = {
    // Logo 1: Arch Linux
    {
        "      /\\      ",
        "     /  \\     ",
        "    /\\   \\    ",
        "   /      \\   ",
        "  /   ,,   \\  ",
        " /   |  |  -\\ ",
        "/_-''    ''-_\\"
    },
    // Logo 2: Saturn
    {
        "       ___     ",
        "   ---'   '--- ",
        "  /           \\",
        " |    ( )      |",
        "  \\___________/",
        "   ---.___.--- ",
        "              "
    },
    // Logo 3: Tux (Linux Penguin)
    {
        "    .--.    ",
        "   |o_o |   ",
        "   |:_/ |   ",
        "  //   \\ \\  ",
        " (|     | ) ",
        "/'\\_   _/`\\",
        "\\___)=(___/"
    },
    // Logo 4: Debian
    {
        "  _____   ",
        " /  __ \\  ",
        "|  /    | ",
        "|  \\___-  ",
        "-_        ",
        "  --_     ",
        "          "
    },
    // Logo 5: Ubuntu
    {
        "         _     ",
        "     ---(_)    ",
        " _/  ---  \\_   ",
        "(_) |   |  (_) ",
        "  \\  --- _/    ",
        "     ---(_)    ",
        "               "
    },
    // Logo 6: Fedora
    {
        "      _____    ",
        "     /   __)\\  ",
        "     |  /  \\ \\ ",
        "  ___|  |__/ / ",
        " / (_    _)_/  ",
        "/ /  |  |      ",
        "\\ \\__/  |      "
    },
    // Logo 7: Gentoo
    {
        "  _-----_   ",
        " (       \\  ",
        " \\    0   \\ ",
        "  \\        )",
        "  /      _/ ",
        " (     _-   ",
        " \\____-     "
    },
    // Logo 8: Manjaro
    {
        " ||||||||| ||",
        " ||||||||| ||",
        " ||||      ||",
        " |||| |||| ||",
        " |||| |||| ||",
        " |||| |||| ||",
        " |||| |||| ||"
    },
    // Logo 9: Kali Linux
    {
        "      __      ",
        "  ,.  \\  \\    ",
        " (\\ \\  \\ /    ",
        "  \\ \\  /      ",
        "   \\ \\/       ",
        "    \\/        ",
        "              "
    },
    // Logo 10: OpenSUSE
    {
        "  _______   ",
        " /  ___  \\  ",
        "|  /   \\  | ",
        "|  \\___/  | ",
        " \\_______/  ",
        "   _____    ",
        "            "
    }
};

private int currentLogoIndex = 0;

private static final String[] SYSTEM_INFO = {
    "OS: Arch Linux x86_64",
    "Kernel: 6.6.10-arch1-1",
    "Packages: 1337 (pacman)",
    "Shell: bash 5.2.21",
    "DE: KDE Plasma 5.27.10",
    "Theme: Breeze Dark",
    "Font: Hack Nerd Font 11",
    "Uptime: 2 hours, 34 mins",
    "Memory: 2.1 GiB / 16.0 GiB",
    "Resolution: 1920x1080"
};
```

**Command Processing**:
- `help`: Display available commands
- `clear`: Clear output and redisplay system info with current logo
- `echo [text]`: Echo text back to output
- `neofetch`: Redisplay system information with current logo
- `neofetch logo [1-10]`: Change logo and redisplay system information (e.g., "neofetch logo 2" for Saturn)
- Unknown commands: Display "Command not found: [command]"

**Logo List**:
1. Arch Linux (default)
2. Saturn
3. Tux (Linux Penguin)
4. Debian
5. Ubuntu
6. Fedora
7. Gentoo
8. Manjaro
9. Kali Linux
10. OpenSUSE

## Data Models

### OutputLine Structure

Output lines are stored as strings in a `List<String>`. Each line represents:
- System information lines (displayed on initialization)
- Command prompts with user input
- Command output/responses
- Empty lines for spacing

### Command History Structure

Command history is stored as strings in a `List<String>`:
- Commands are added in chronological order
- History navigation uses an index pointer
- Index -1 represents "new command" state

### Scroll State

Scrolling is managed by:
- `scrollOffset`: Number of lines scrolled from bottom (0 = at bottom)
- `maxVisibleLines`: Calculated based on panel height
- Auto-scroll to bottom when new output is added (if already at bottom)

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Acceptance Criteria Testing Prework

1.1 WHEN the ClickGUI is opened, THE Terminal_Button SHALL be displayed in the bottom-right corner of the screen
  Thoughts: This is testing that the button is rendered at a specific position. We can verify the button exists and is at the correct coordinates.
  Testable: yes - example

1.2 THE Terminal_Button SHALL be positioned 10 pixels from the right edge and 30 pixels from the bottom edge
  Thoughts: This is a specific positioning requirement that can be verified by checking the button's coordinates.
  Testable: yes - example

1.3 THE Terminal_Button SHALL have dimensions of 100 pixels width and 20 pixels height
  Thoughts: This is a specific size requirement that can be verified.
  Testable: yes - example

1.4 WHEN the mouse hovers over the Terminal_Button, THE Terminal_Button SHALL display a visual hover effect with increased background opacity
  Thoughts: This is a UI interaction that can be tested by simulating hover and checking the background color changes.
  Testable: yes - property

1.5 THE Terminal_Button SHALL display the text "Terminal" with the current theme color
  Thoughts: This is verifying that the button renders with specific text and color.
  Testable: yes - example

1.6 THE Terminal_Button SHALL have a border using the current theme color from ThemeManager
  Thoughts: This verifies the border is rendered with the theme color.
  Testable: yes - example

2.1 WHEN the Terminal_Button is clicked with the left mouse button, THE Terminal_Panel SHALL open and display
  Thoughts: This is testing the toggle behavior. For any initial state (open/closed), clicking should change the state.
  Testable: yes - property

2.2 THE Terminal_Panel SHALL have initial dimensions of 600 pixels width and 400 pixels height
  Thoughts: This is a specific size requirement.
  Testable: yes - example

2.3 THE Terminal_Panel SHALL be positioned at coordinates (100, 100) when first opened
  Thoughts: This is a specific positioning requirement.
  Testable: yes - example

2.4 THE Terminal_Panel SHALL have a dark background color (0xDD000000) to simulate a real terminal
  Thoughts: This is verifying a specific color value.
  Testable: yes - example

2.5 THE Terminal_Panel SHALL have a border using the current theme color from ThemeManager
  Thoughts: This verifies the border color matches the theme.
  Testable: yes - example

2.6 THE Terminal_Panel SHALL display a title bar with the text "Terminal" in the theme color
  Thoughts: This verifies the title bar renders correctly.
  Testable: yes - example

2.7 WHEN the Terminal_Panel is open and the Terminal_Button is clicked again, THE Terminal_Panel SHALL close
  Thoughts: This is testing toggle behavior - clicking when open should close.
  Testable: yes - property

3.1 WHEN the Terminal_Panel opens, THE Terminal_Simulator SHALL display an ASCII art logo at the top
  Thoughts: This verifies the ASCII art is rendered.
  Testable: yes - example

3.2 THE Terminal_Simulator SHALL display simulated OS information showing "Arch Linux"
  Thoughts: This verifies specific text is displayed.
  Testable: yes - example

3.3-3.11 [Similar system info display requirements]
  Thoughts: These all verify specific system information strings are displayed.
  Testable: yes - example (for each)

3.12 THE Terminal_Simulator SHALL use cyan/blue colors (0xFF00FFFF) for system information labels
  Thoughts: This verifies color usage for labels.
  Testable: yes - example

3.13 THE Terminal_Simulator SHALL use white color (0xFFFFFFFF) for system information values
  Thoughts: This verifies color usage for values.
  Testable: yes - example

4.1 WHEN the Terminal_Panel is open, THE Terminal_Simulator SHALL display a command prompt showing username and time
  Thoughts: This verifies the prompt format.
  Testable: yes - example

4.2 THE Command_Prompt SHALL use the current theme color from ThemeManager
  Thoughts: This verifies the prompt color.
  Testable: yes - example

4.3 WHEN a user types on the keyboard while the Terminal_Panel is focused, THE Terminal_Simulator SHALL display the typed characters after the prompt
  Thoughts: This is testing that for any character input, it appears in the terminal. This is a property across all valid characters.
  Testable: yes - property

4.4 THE Terminal_Simulator SHALL display a blinking cursor at the current input position
  Thoughts: This is testing cursor visibility toggles over time.
  Testable: yes - property

4.5 THE Cursor SHALL blink with a period of 1000 milliseconds (500ms visible, 500ms hidden)
  Thoughts: This is testing timing behavior which is difficult to test reliably in unit tests.
  Testable: no

4.6 WHEN the user presses the Backspace key, THE Terminal_Simulator SHALL remove the last character from the input
  Thoughts: This is testing that for any input string, backspace removes the last character.
  Testable: yes - property

4.7 WHEN the user presses the Enter key, THE Terminal_Simulator SHALL process the command and add it to the output history
  Thoughts: This is testing that for any command, pressing Enter adds it to history.
  Testable: yes - property

4.8 WHEN the user presses the Enter key, THE Terminal_Simulator SHALL clear the current input and display a new prompt
  Thoughts: This is testing that Enter clears input.
  Testable: yes - property

5.1 WHEN the user presses the Up Arrow key, THE Terminal_Simulator SHALL display the previous command from history in the input area
  Thoughts: This is testing history navigation. For any history state, Up should move backward.
  Testable: yes - property

5.2 WHEN the user presses the Down Arrow key, THE Terminal_Simulator SHALL display the next command from history in the input area
  Thoughts: This is testing history navigation forward.
  Testable: yes - property

5.3 WHEN the user navigates to the oldest command and presses Up Arrow, THE Terminal_Simulator SHALL remain on the oldest command
  Thoughts: This is testing boundary condition for history navigation.
  Testable: yes - edge-case

5.4 WHEN the user navigates to the newest position and presses Down Arrow, THE Terminal_Simulator SHALL clear the input area
  Thoughts: This is testing boundary condition for history navigation.
  Testable: yes - edge-case

5.5 THE Terminal_Simulator SHALL store all entered commands in chronological order
  Thoughts: This is testing that for any sequence of commands, they are stored in order.
  Testable: yes - property

5.6 THE Terminal_Simulator SHALL maintain command history for the duration of the terminal session
  Thoughts: This is testing persistence within a session.
  Testable: yes - property

6.1 WHEN the terminal output exceeds the visible area, THE Terminal_Simulator SHALL enable scrolling
  Thoughts: This is testing that scrolling becomes available when needed.
  Testable: yes - property

6.2 WHEN the user scrolls with the mouse wheel while hovering over the Terminal_Panel, THE Terminal_Simulator SHALL scroll the output up or down
  Thoughts: This is testing scroll behavior for any scroll input.
  Testable: yes - property

6.3 THE Terminal_Simulator SHALL display a scrollbar indicator when content exceeds the visible area
  Thoughts: This is a UI rendering requirement.
  Testable: no

6.4 WHEN new output is added and the user is at the bottom of the scroll, THE Terminal_Simulator SHALL automatically scroll to show the new output
  Thoughts: This is testing auto-scroll behavior.
  Testable: yes - property

6.5 WHEN new output is added and the user is not at the bottom of the scroll, THE Terminal_Simulator SHALL maintain the current scroll position
  Thoughts: This is testing scroll position preservation.
  Testable: yes - property

7.1 WHEN the user clicks and holds the left mouse button on the Terminal_Panel title bar, THE Terminal_Panel SHALL enter dragging mode
  Thoughts: This is testing drag initiation.
  Testable: yes - property

7.2 WHILE dragging, WHEN the user moves the mouse, THE Terminal_Panel SHALL follow the mouse position
  Thoughts: This is testing drag behavior.
  Testable: yes - property

7.3 WHEN the user releases the left mouse button, THE Terminal_Panel SHALL stop dragging and remain at the current position
  Thoughts: This is testing drag termination.
  Testable: yes - property

7.4 THE Terminal_Panel SHALL not be draggable by clicking on the content area (only the title bar)
  Thoughts: This is testing that content area clicks don't initiate dragging.
  Testable: yes - property

7.5 THE Terminal_Panel SHALL remain within the screen boundaries during dragging
  Thoughts: This is testing boundary constraints for any drag position.
  Testable: yes - property

8.1 THE Terminal_Panel SHALL display a close button in the top-right corner of the title bar
  Thoughts: This verifies the close button is rendered.
  Testable: yes - example

8.2 THE close button SHALL be 12 pixels by 12 pixels in size
  Thoughts: This verifies button size.
  Testable: yes - example

8.3 WHEN the user clicks the close button with the left mouse button, THE Terminal_Panel SHALL close
  Thoughts: This tests close button functionality.
  Testable: yes - property

8.4 WHEN the user presses the Escape key while the Terminal_Panel is focused, THE Terminal_Panel SHALL close
  Thoughts: This tests keyboard close functionality.
  Testable: yes - property

8.5 WHEN the Terminal_Panel closes, THE Terminal_Simulator SHALL preserve the command history and output for the next opening
  Thoughts: This tests state persistence across open/close cycles.
  Testable: yes - property

9.1-9.6 [Visual authenticity requirements]
  Thoughts: These are mostly about visual appearance and color choices, not functional behavior.
  Testable: no (mostly aesthetic)

10.1 WHEN the user enters the command "help", THE Terminal_Simulator SHALL display a list of available commands
  Thoughts: This is testing a specific command response.
  Testable: yes - example

10.2 WHEN the user enters the command "clear", THE Terminal_Simulator SHALL clear all output and display only the system information and prompt
  Thoughts: This is testing clear command behavior.
  Testable: yes - example

10.3 WHEN the user enters the command "echo [text]", THE Terminal_Simulator SHALL display the text back to the output
  Thoughts: This is testing echo command for any text input.
  Testable: yes - property

10.4 WHEN the user enters an unrecognized command, THE Terminal_Simulator SHALL display "Command not found: [command]"
  Thoughts: This is testing error handling for any invalid command.
  Testable: yes - property

10.5 WHEN the user enters the command "neofetch", THE Terminal_Simulator SHALL display the system information again
  Thoughts: This is testing a specific command response.
  Testable: yes - example

10.6 THE Terminal_Simulator SHALL display command output in white color (0xFFFFFFFF)
  Thoughts: This verifies output color.
  Testable: yes - example

### Property Reflection

After reviewing all testable properties, I've identified the following consolidations:

- Properties 2.1 and 2.7 can be combined into a single "toggle behavior" property
- Properties 5.1 and 5.2 can be combined into a single "history navigation" property
- Properties 6.4 and 6.5 can be combined into a single "scroll behavior on output" property
- Properties 7.1, 7.2, and 7.3 can be combined into a single "drag behavior" property
- Properties 8.3 and 8.4 can be combined into a single "close behavior" property
- Properties 10.3 and 10.4 can be combined into a single "command processing" property

### Correctness Properties

Property 1: Terminal button toggle behavior
*For any* initial panel state (visible or hidden), clicking the Terminal button should toggle the panel visibility to the opposite state
**Validates: Requirements 2.1, 2.7**

Property 2: Character input display
*For any* valid printable character, when typed while the terminal is focused, the character should appear in the current input after the prompt
**Validates: Requirements 4.3**

Property 3: Cursor visibility toggle
*For any* time interval, the cursor visibility should toggle between visible and hidden states periodically
**Validates: Requirements 4.4**

Property 4: Backspace removes last character
*For any* non-empty input string, pressing Backspace should result in the input string with the last character removed
**Validates: Requirements 4.6**

Property 5: Enter processes command
*For any* input string, pressing Enter should add the command to history, process it, clear the input, and display a new prompt
**Validates: Requirements 4.7, 4.8**

Property 6: History navigation
*For any* command history state, pressing Up Arrow should navigate to the previous command (or stay at oldest), and pressing Down Arrow should navigate to the next command (or clear input at newest)
**Validates: Requirements 5.1, 5.2, 5.3, 5.4**

Property 7: Command history preservation
*For any* sequence of entered commands, the commands should be stored in the history list in the same chronological order they were entered
**Validates: Requirements 5.5, 5.6**

Property 8: Scroll availability
*For any* terminal state, if the number of output lines exceeds the maximum visible lines, scrolling should be enabled
**Validates: Requirements 6.1**

Property 9: Scroll behavior
*For any* scroll input (mouse wheel), the scroll offset should change accordingly, and the visible output should update
**Validates: Requirements 6.2**

Property 10: Auto-scroll on output
*For any* terminal state, when new output is added: if scrolled to bottom, auto-scroll to show new output; if not at bottom, maintain current scroll position
**Validates: Requirements 6.4, 6.5**

Property 11: Drag behavior
*For any* mouse position, when dragging the title bar, the panel position should follow the mouse with the initial drag offset, and stop when mouse is released
**Validates: Requirements 7.1, 7.2, 7.3**

Property 12: Content area non-draggable
*For any* mouse click on the content area (not title bar), dragging should not be initiated
**Validates: Requirements 7.4**

Property 13: Panel boundary constraints
*For any* drag position, the panel should remain within screen boundaries (x >= 0, y >= 0, x + width <= screenWidth, y + height <= screenHeight)
**Validates: Requirements 7.5**

Property 14: Close behavior
*For any* panel state, clicking the close button or pressing Escape should close the panel
**Validates: Requirements 8.3, 8.4**

Property 15: State persistence
*For any* terminal session, closing and reopening the panel should preserve the command history and output
**Validates: Requirements 8.5**

Property 16: Command processing
*For any* command input: "help", "clear", "neofetch" should execute their specific behaviors; "echo [text]" should output the text; any other command should output "Command not found: [command]"
**Validates: Requirements 10.1, 10.2, 10.3, 10.4, 10.5**

## Error Handling

### Input Validation

- **Invalid characters**: Filter out non-printable characters (except Enter, Backspace, Arrow keys)
- **Empty commands**: Treat empty Enter press as no-op (don't add to history)
- **Null checks**: Verify TextRenderer and DrawContext are not null before rendering

### Boundary Conditions

- **Empty history**: Handle Up/Down arrow when history is empty (no-op)
- **History navigation bounds**: Clamp history index to valid range [-1, history.size() - 1]
- **Scroll bounds**: Clamp scroll offset to [0, max(0, totalLines - visibleLines)]
- **Panel dragging**: Constrain panel position to screen boundaries
- **Maximum output lines**: Optionally limit output history to prevent memory issues (e.g., 1000 lines)

### Edge Cases

- **Rapid key presses**: Handle multiple key events in quick succession
- **Panel resize**: Recalculate visible lines when panel size changes
- **Theme changes**: Update colors dynamically when theme changes
- **Screen resize**: Adjust panel position if it goes off-screen

## Testing Strategy

### Unit Testing

Unit tests will focus on specific examples and edge cases:

- Terminal button positioning and sizing
- Panel initial state and dimensions
- System information content and formatting
- Specific command responses (help, clear, echo, neofetch)
- Close button positioning and sizing
- Color values for different elements

### Property-Based Testing

Property tests will verify universal properties across all inputs using a property-based testing library (e.g., jqwik for Java):

**Configuration**: Each property test should run a minimum of 100 iterations to ensure comprehensive coverage through randomization.

**Test Tags**: Each property test must include a comment tag referencing the design property:
```java
// Feature: terminal-simulator, Property 1: Terminal button toggle behavior
```

**Property Test Examples**:

1. **Toggle Behavior Test**
   - Generate random initial states (visible/hidden)
   - Click button
   - Verify state toggles to opposite

2. **Character Input Test**
   - Generate random printable characters
   - Type each character
   - Verify it appears in input

3. **Backspace Test**
   - Generate random non-empty strings
   - Press Backspace
   - Verify last character removed

4. **Command History Test**
   - Generate random command sequences
   - Enter each command
   - Verify history contains all commands in order

5. **Scroll Behavior Test**
   - Generate random output lines (exceeding visible area)
   - Perform random scroll actions
   - Verify scroll offset and visible content

6. **Drag Behavior Test**
   - Generate random mouse positions
   - Simulate drag operations
   - Verify panel follows mouse with correct offset

7. **Boundary Constraints Test**
   - Generate random drag positions (including out-of-bounds)
   - Verify panel stays within screen boundaries

8. **Command Processing Test**
   - Generate random command strings
   - Process each command
   - Verify correct output (known commands execute, unknown show error)

### Integration Testing

Integration tests will verify component interactions:

- ClickGUI renders TerminalButton correctly
- Button click opens/closes TerminalPanel
- Panel delegates input to TerminalSimulator
- Simulator updates are reflected in panel rendering
- Theme changes propagate to all terminal components

### Manual Testing

Manual testing will verify visual authenticity and user experience:

- Terminal appearance matches reference image
- Colors are authentic (cyan, white, dark background)
- Text appears monospace
- Cursor blinks smoothly
- Dragging feels responsive
- Scrolling is smooth
- Commands execute as expected
