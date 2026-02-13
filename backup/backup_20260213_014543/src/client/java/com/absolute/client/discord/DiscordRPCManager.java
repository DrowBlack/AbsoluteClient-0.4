package com.absolute.client.discord;

import de.jcm.discordgamesdk.Core;
import de.jcm.discordgamesdk.CreateParams;
import de.jcm.discordgamesdk.activity.Activity;
import java.time.Instant;

public class DiscordRPCManager {
    private static final long APP_ID = 1466495841660436655L; // ID provided by user
    private static Core core;
    private static boolean running = false;

    public static void start() {
        if (running) return;
        
        try {
            // Initialize Core
            // Note: Since we are using the pure Java version (v1.0.0+), we don't need NativeLibrary.load()
            CreateParams params = new CreateParams();
            params.setClientID(APP_ID);
            params.setFlags(CreateParams.getDefaultFlags());
            
            core = new Core(params);
            
            // Initial Activity
            update("In Main Menu", "Idle");
            
            running = true;
            
            // Callback Loop
            new Thread(() -> {
                while (running && core.isOpen()) {
                    core.runCallbacks();
                    try {
                        Thread.sleep(16); // Update loop
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }, "RPC-Callback-Handler").start();
            
            System.out.println("Discord RPC Started!");
            
        } catch (Exception e) {
            System.err.println("Failed to start Discord RPC: " + e.getMessage());
            e.printStackTrace();
            running = false;
        }
    }

    public static void update(String details, String state) {
        if (!running || core == null || !core.isOpen()) return;
        
        // Activity implements AutoCloseable, so try-with-resources ensures memory is freed
        try (Activity activity = new Activity()) {
            activity.setDetails(details);
            activity.setState(state);
            
            // Set assets
            activity.assets().setLargeImage("logo");
            activity.assets().setLargeText("Absolute Client 1.0");
            
            // Set timestamp to now for "00:00 elapsed" style if desired, 
            // but for now we verify basic presence.
            
            core.activityManager().updateActivity(activity);
        } catch (Exception e) {
            System.err.println("Failed to update RPC: " + e.getMessage());
        }
    }

    public static void stop() {
        if (running && core != null) {
            running = false;
            try {
                if (core.isOpen()) {
                    core.close();
                }
            } catch (Exception e) {
                // Ignore close errors
            }
        }
    }
}
