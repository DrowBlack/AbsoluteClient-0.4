package com.absolute.client.command.impl;

import com.absolute.client.command.Command;
import com.absolute.client.config.ConfigManager;
import java.awt.Desktop;
import java.io.IOException;

public class FolderCommand extends Command {
    public FolderCommand() {
        super("folder", "Open the configuration folder");
    }

    @Override
    public void execute(String[] args) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(ConfigManager.INSTANCE.getConfigDir());
                print("Opened configuration folder.");
            } else {
                print("Desktop not supported.");
            }
        } catch (IOException e) {
            print("Failed to open folder: " + e.getMessage());
        }
    }
}
