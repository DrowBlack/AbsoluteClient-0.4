package com.absolute.client;

import com.absolute.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AbsoluteClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("absolute-client");

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing Absolute Client...");
        
        // Force initialization of Managers
        ModuleManager.INSTANCE.getClass();
        com.absolute.client.command.CommandManager.INSTANCE.registerModuleCommands();
        
        LOGGER.info("Absolute Client Initialized!");
    }
}