package com.absolute.client.ui.terminal;

import com.absolute.client.command.CommandManager;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.client.TerminalModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class TerminalScreen extends Screen {

    private String currentInput = "";
    private final List<String> history = new ArrayList<>();
    // Keep track of command history for up/down navigation (future feature)
    
    public TerminalScreen() {
        super(Text.of("Terminal"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Dark background overlay
        this.renderBackground(context, mouseX, mouseY, delta);
        
        // Draw history (bottom-up)
        int y = this.height - 30;
        int lineHeight = this.textRenderer.fontHeight + 2;
        
        for (int i = history.size() - 1; i >= 0; i--) {
            String msg = history.get(i);
            context.drawTextWithShadow(this.textRenderer, msg, 5, y, 0xFFFFFF);
            y -= lineHeight;
            if (y < 20) break; // Stop rendering if off screen
        }

        // Draw input line
        int inputY = this.height - 15;
        // Background for input
        context.fill(0, inputY - 2, this.width, this.height, 0x80000000);
        
        String prompt = "> " + currentInput;
        // Blinking cursor
        if ((System.currentTimeMillis() / 500) % 2 == 0) {
            prompt += "_";
        }
        
        context.drawTextWithShadow(this.textRenderer, prompt, 5, inputY, 0x00FF00); // Green terminal text
        
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        currentInput += chr;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            if (!currentInput.trim().isEmpty()) {
                String cmd = currentInput.trim();
                // Add to history
                history.add("> " + cmd);
                
                // Process command
                // Note: CommandManager expects command with prefix usually, or we can handle it directly.
                // If input starts with prefix, use it. If not, prepend it.
                String fullCmd = cmd;
                if (!fullCmd.startsWith(CommandManager.INSTANCE.PREFIX)) {
                    fullCmd = CommandManager.INSTANCE.PREFIX + fullCmd;
                }
                
                // Capture output? CommandManager currently prints to chat?
                // We should redirect output to this history if possible.
                // For now, we assume standard behavior.
                // Ideally CommandManager should have a 'print' interface.
                
                boolean found = CommandManager.INSTANCE.processCommand(fullCmd);
                if (!found) {
                     history.add("Unknown command: " + cmd);
                } else {
                    history.add("Command executed.");
                }
                
                currentInput = "";
            }
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (!currentInput.isEmpty()) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
            }
            return true;
        }
        // Handle CTRL+V logic here if desired (using Clipboard)
        
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        // Toggle module off
        Module m = ModuleManager.INSTANCE.getModule(TerminalModule.class);
        if (m != null && m.isEnabled()) m.toggle();
        super.close();
    }
}
