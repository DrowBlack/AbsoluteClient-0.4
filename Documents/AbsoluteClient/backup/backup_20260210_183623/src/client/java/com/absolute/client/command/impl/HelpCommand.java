package com.absolute.client.command.impl;

import com.absolute.client.command.Command;
import com.absolute.client.command.CommandManager;

public class HelpCommand extends Command {
    public HelpCommand() {
        super("Help", "Displays a list of available commands");
    }

    @Override
    public void execute(String[] args) {
        print("§6Available Commands:");
        for (Command command : CommandManager.INSTANCE.getCommands()) {
            print("§b" + command.getName() + " §7- " + command.getDescription());
        }
    }
}
