package com.absolute.client.command;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public abstract class Command {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    private final String name;
    private final String description;

    public Command(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public abstract void execute(String[] args);

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    protected void print(String message) {
        if (mc.player != null) {
            mc.player.sendMessage(Text.of("§8[§5Absolute§8] §7" + message), false);
        }
    }
}
