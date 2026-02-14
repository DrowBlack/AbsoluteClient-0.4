package com.absolute.client.command;

import com.absolute.client.config.ConfigManager;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestions;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientCommandSource; // Vanilla import
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

import java.util.concurrent.CompletableFuture;

public class ClientCommandManager {
    public static final ClientCommandManager INSTANCE = new ClientCommandManager();
    private final CommandDispatcher<CommandSource> dispatcher;
    private ClientCommandSource commandSource;

    private ClientCommandManager() {
        this.dispatcher = new CommandDispatcher<>();
    }

    private void registerCommands() {
        // Preset / Config Command
        dispatcher.register(LiteralArgumentBuilder.<CommandSource>literal("preset")
            .executes(context -> {
                sendFeedback(context.getSource(), Text.of("Usage: >preset <save|load|list> <name>"));
                return 1;
            })
            .then(LiteralArgumentBuilder.<CommandSource>literal("save")
                .then(com.mojang.brigadier.builder.RequiredArgumentBuilder.<CommandSource, String>argument("name", StringArgumentType.word())
                    .executes(context -> {
                        String name = StringArgumentType.getString(context, "name");
                        if (ConfigManager.INSTANCE.saveConfig(name)) {
                            sendFeedback(context.getSource(), Text.of("§aSaved preset: " + name));
                        } else {
                            sendError(context.getSource(), Text.of("Failed to save preset."));
                        }
                        return 1;
                    })
                )
            )
            .then(LiteralArgumentBuilder.<CommandSource>literal("load")
                .then(com.mojang.brigadier.builder.RequiredArgumentBuilder.<CommandSource, String>argument("name", StringArgumentType.word())
                    .suggests((context, builder) -> {
                        for (String config : ConfigManager.INSTANCE.listConfigs()) {
                            builder.suggest(config);
                        }
                        return builder.buildFuture();
                    })
                    .executes(context -> {
                        String name = StringArgumentType.getString(context, "name");
                        if (ConfigManager.INSTANCE.loadConfig(name)) {
                            sendFeedback(context.getSource(), Text.of("§aLoaded preset: " + name));
                        } else {
                            sendError(context.getSource(), Text.of("Failed to load preset."));
                        }
                        return 1;
                    })
                )
            )
            .then(LiteralArgumentBuilder.<CommandSource>literal("list")
                .executes(context -> {
                    sendFeedback(context.getSource(), Text.of("§eAvailable presets: " + String.join(", ", ConfigManager.INSTANCE.listConfigs())));
                    return 1;
                })
            )
        );

        // Toggle Command
        dispatcher.register(LiteralArgumentBuilder.<CommandSource>literal("toggle")
            .executes(context -> {
                sendFeedback(context.getSource(), Text.of("Usage: >toggle <module>"));
                return 1;
            })
            .then(com.mojang.brigadier.builder.RequiredArgumentBuilder.<CommandSource, String>argument("module", StringArgumentType.word())
                .suggests((context, builder) -> {
                    for (Module module : ModuleManager.INSTANCE.getModules()) {
                        builder.suggest(module.getName().replaceAll(" ", ""));
                    }
                    return builder.buildFuture();
                })
                .executes(context -> {
                    String moduleName = StringArgumentType.getString(context, "module");
                    Module module = ModuleManager.INSTANCE.getModules().stream()
                        .filter(m -> m.getName().replaceAll(" ", "").equalsIgnoreCase(moduleName))
                        .findFirst()
                        .orElse(null);
                    
                    if (module != null) {
                        module.toggle();
                        sendFeedback(context.getSource(), Text.of("§7" + module.getName() + " toggled " + (module.isEnabled() ? "§aON" : "§cOFF")));
                        return 1;
                    } else {
                        sendError(context.getSource(), Text.of("Module not found."));
                        return 0;
                    }
                })
            )
        );
        
        // Folder Command
        dispatcher.register(LiteralArgumentBuilder.<CommandSource>literal("folder")
            .executes(context -> {
                java.io.File folder = ConfigManager.INSTANCE.getConfigDir();
                if (!folder.exists()) {
                    folder.mkdirs();
                }

                try {
                    // Try Minecraft's native Util (Best compatibility)
                    net.minecraft.util.Util.getOperatingSystem().open(folder);
                    sendFeedback(context.getSource(), Text.of("Opened configuration folder."));
                } catch (Exception e) {
                    // Fallback for diverse environments
                    try {
                         String os = System.getProperty("os.name").toLowerCase();
                         String path = folder.getAbsolutePath();
                         if (os.contains("win")) {
                             Runtime.getRuntime().exec("explorer.exe \"" + path + "\"");
                         } else if (os.contains("mac")) {
                             Runtime.getRuntime().exec("open \"" + path + "\"");
                         } else {
                             // Linux / Unix
                             Runtime.getRuntime().exec("xdg-open \"" + path + "\"");
                         }
                         sendFeedback(context.getSource(), Text.of("Opened configuration folder (via fallback)."));
                    } catch (Exception ex) {
                        sendError(context.getSource(), Text.of("Failed to open folder: " + e.getMessage()));
                        e.printStackTrace();
                    }
                }
                return 1;
            })
        );
    }
    
    private void sendFeedback(CommandSource source, Text text) {
        if (source instanceof ClientCommandSource) {
             if (MinecraftClient.getInstance().player != null) {
                MinecraftClient.getInstance().player.sendMessage(text, false);
            }
        } else {
             if (MinecraftClient.getInstance().player != null) {
                MinecraftClient.getInstance().player.sendMessage(text, false);
            }
        }
    }

    private void sendError(CommandSource source, Text text) {
        Text errorText = text.copy().formatted(net.minecraft.util.Formatting.RED);
         if (MinecraftClient.getInstance().player != null) {
            MinecraftClient.getInstance().player.sendMessage(errorText, false);
        }
    }

    public CommandDispatcher<CommandSource> getDispatcher() {
        return dispatcher;
    }

    public CommandSource getSource() {
        if (commandSource == null && MinecraftClient.getInstance().player != null) {
            CommandSource src = MinecraftClient.getInstance().player.networkHandler.getCommandSource();
            if (src instanceof ClientCommandSource) {
                commandSource = (ClientCommandSource) src;
            } else {
                 // Fallback or reflection if needed, but for now we just rely on Mixin/Cast working 
                 // actually ClientPlayNetworkHandler.getCommandSource() returns ClientCommandSource in recent versions.
                 // We will cast blindly or handle
                 try {
                     commandSource = (ClientCommandSource) src;
                 } catch (ClassCastException e) {
                     // Should not happen
                 }
            }
            registerCommands(); 
        }
        return commandSource; 
    }

    public CompletableFuture<Suggestions> getSuggestions(String command, int cursor) {
         if (getSource() == null) return CompletableFuture.completedFuture(Suggestions.empty().join());
         com.mojang.brigadier.ParseResults<CommandSource> parseResults = dispatcher.parse(command, getSource());
         return dispatcher.getCompletionSuggestions(parseResults, cursor);
    }

    public boolean execute(String command) {
        if (getSource() == null) return false;
        
        // Check if it's one of our commands
        String[] parts = command.split(" ");
        String rootCommand = parts[0];
        if (dispatcher.getRoot().getChild(rootCommand) == null) {
            return false; // Not a client command, let it pass to server
        }

        try {
            dispatcher.execute(command, getSource());
            return true;
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            sendError(getSource(), Text.of(e.getMessage()));
            return true; // We handled it (by failing), do not send to server
        } catch (Exception e) {
            sendError(getSource(), Text.of("Error executing command: " + e.getMessage()));
            return true; 
        }
    }
}
