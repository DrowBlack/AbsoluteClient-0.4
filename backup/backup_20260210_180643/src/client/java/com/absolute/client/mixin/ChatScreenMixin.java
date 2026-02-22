package com.absolute.client.mixin;

import com.absolute.client.command.Command;
import com.absolute.client.command.CommandManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {

    @Shadow protected TextFieldWidget chatField;

    protected ChatScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void renderSuggestions(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (chatField == null) return;
        
        String text = chatField.getText();
        if (!text.startsWith(CommandManager.INSTANCE.PREFIX)) return;
        
        String input = text.substring(CommandManager.INSTANCE.PREFIX.length());
        String currentWord = input.split(" ")[0];
        
        List<Command> matchingCommands = CommandManager.INSTANCE.getCommands().stream()
                .filter(c -> c.getName().toLowerCase().startsWith(currentWord.toLowerCase()))
                .sorted(Comparator.comparing(Command::getName))
                .collect(Collectors.toList());
        
        if (matchingCommands.isEmpty()) return;
        
        int lineHeight = 12;
        int totalHeight = matchingCommands.size() * lineHeight;
        int x = 2;
        int y = this.height - 14 - totalHeight - 2; // Position above chat box
        int width = 200;
        
        // Background
        context.fill(x, y, x + width, y + totalHeight + 2, 0xAA000000);
        
        int offset = 2;
        for (Command c : matchingCommands) {
            context.drawText(this.textRenderer, 
                CommandManager.INSTANCE.PREFIX + c.getName() + " §7- " + c.getDescription(), 
                x + 4, y + offset, 0xFFFFFFFF, false);
            offset += lineHeight;
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void onKeyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (keyCode == GLFW.GLFW_KEY_TAB) {
            String text = chatField.getText();
            if (text.startsWith(CommandManager.INSTANCE.PREFIX)) {
                String input = text.substring(CommandManager.INSTANCE.PREFIX.length());
                String[] parts = input.split(" ");
                String currentWord = parts.length > 0 ? parts[0] : "";
                
                Command match = CommandManager.INSTANCE.getCommands().stream()
                    .filter(c -> c.getName().toLowerCase().startsWith(currentWord.toLowerCase()))
                    .min(Comparator.comparing(Command::getName))
                    .orElse(null);
                 
                 if (match != null) {
                     chatField.setText(CommandManager.INSTANCE.PREFIX + match.getName() + " ");
                     // Move cursor to end
                     chatField.setCursor(chatField.getText().length(), false);
                     cir.setReturnValue(true);
                 }
            }
        }
    }
}
