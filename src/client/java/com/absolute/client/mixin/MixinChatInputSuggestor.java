package com.absolute.client.mixin;

import com.absolute.client.command.ClientCommandManager;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestions;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.command.CommandSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.CompletableFuture;

@Mixin(ChatInputSuggestor.class)
public abstract class MixinChatInputSuggestor {

    @Shadow private TextFieldWidget textField;
    @Shadow private ParseResults<CommandSource> parse;
    @Shadow private CompletableFuture<Suggestions> pendingSuggestions;
    @Shadow protected abstract void show(boolean narrative);

    @Inject(method = "refresh", at = @At("HEAD"), cancellable = true)
    private void onRefresh(CallbackInfo ci) {
        String text = this.textField.getText();
        if (text.startsWith(">")) {
            // It's a client command

            
            // Invoke our client command manager
            if (ClientCommandManager.INSTANCE.getSource() != null) {
                // Use StringReader with offset so ParseResults have correct ranges relative to full text
                com.mojang.brigadier.StringReader reader = new com.mojang.brigadier.StringReader(text);
                reader.setCursor(1); // Skip '>'
                
                this.parse = ClientCommandManager.INSTANCE.getDispatcher().parse(reader, ClientCommandManager.INSTANCE.getSource());
                
                // Suggestions use full cursor position now, since parse results are relative to full text
                int cursor = this.textField.getCursor();
                this.pendingSuggestions = ClientCommandManager.INSTANCE.getDispatcher().getCompletionSuggestions(this.parse, cursor);
                this.pendingSuggestions.thenRun(() -> {
                    if (this.pendingSuggestions.isDone()) {
                        this.show(true); 
                    }
                });
                
                ci.cancel();
            }
        }
    }
}
