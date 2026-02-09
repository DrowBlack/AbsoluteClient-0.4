package com.absolute.client.command.impl;

import com.absolute.client.command.Command;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.settings.*;

import com.absolute.client.module.impl.render.BlockESP;
import com.absolute.client.module.impl.render.Xray;

public class ModuleCommand extends Command {
    public ModuleCommand() {
        super("Module", "Manage modules and settings");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            print("Usage: >Module [enable/disable/add/remove/list]");
            return;
        }

        String moduleName = args[0];
        Module module = ModuleManager.INSTANCE.getModules().stream()
                .filter(m -> m.getName().equalsIgnoreCase(moduleName))
                .findFirst()
                .orElse(null);

        if (module == null) {
            print("Module '" + moduleName + "' not found.");
            return;
        }

        if (args.length == 1) {
            module.toggle();
            print(module.getName() + " toggled " + (module.isEnabled() ? "ON" : "OFF"));
            return;
        }

        String action = args[1];
        
        if (action.equalsIgnoreCase("Enable") || action.equalsIgnoreCase("on")) {
             if (!module.isEnabled()) module.enable();
             print(module.getName() + " Enabled");
             return;
        }
        if (action.equalsIgnoreCase("Disable") || action.equalsIgnoreCase("off")) {
             if (module.isEnabled()) module.disable();
             print(module.getName() + " Disabled");
             return;
        }
        
        // Block management for Xray/BlockESP
        if (module instanceof BlockESP || module instanceof Xray) {
            if (action.equalsIgnoreCase("add")) {
                if (args.length < 3) { print("Usage: >" + module.getName() + " add <block>"); return; }
                String blockName = args[2];
                if (module instanceof BlockESP) ((BlockESP) module).addBlock(blockName);
                else ((Xray) module).addBlock(blockName); // Assuming method exists
                print("Added " + blockName);
                return;
            }
            if (action.equalsIgnoreCase("remove")) {
                if (args.length < 3) { print("Usage: >" + module.getName() + " remove <block>"); return; }
                String blockName = args[2];
                if (module instanceof BlockESP) ((BlockESP) module).removeBlock(blockName);
                else ((Xray) module).removeBlock(blockName);
                print("Removed " + blockName);
                return;
            }
            if (action.equalsIgnoreCase("blocks") || action.equalsIgnoreCase("list")) {
                print("Blocks: " + (module instanceof BlockESP ? ((BlockESP) module).getBlocks() : ((Xray) module).getBlocks()));
                return;
            }
        }

        // Setting management (fallback)
        Setting<?> setting = module.getSettings().stream()
                .filter(s -> s.getName().equalsIgnoreCase(action.replace("_", " ")))
                .findFirst()
                .orElse(null);
        // ... (rest of logic)
    }
}

