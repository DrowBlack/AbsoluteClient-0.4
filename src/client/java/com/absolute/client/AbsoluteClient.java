package com.absolute.client;

import com.absolute.client.hud.HudManager;
import com.absolute.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AbsoluteClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("absolute-client");

    @Override
    public void onInitializeClient() {
        // ── Anti-Tamper: must be the VERY FIRST call ──
        // com.absolute.client.util.AntiTamper.init();
        
        LOGGER.info("Initializing Absolute Client...");
        
        // Initialize custom sounds
        com.absolute.client.sound.CustomSounds.initialize();
        
        // Force initialization of Managers
        ModuleManager.INSTANCE.getClass();
        com.absolute.client.command.CommandManager.INSTANCE.registerModuleCommands();
        
        // Initialize HUD Manager
        HudManager.getInstance();
        
        // Initialize custom font renderer (Disabled as per user request: "düz olsun")
        // fontRenderer = new com.absolute.client.util.FontRenderer(
        //     "/assets/absolute-client/fonts/comfortaa.ttf", 18f
        // );
        // LOGGER.info("Custom FontRenderer initialised.");
        
        // Register HUD rendering callback
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null && !(mc.currentScreen instanceof com.absolute.client.hud.core.HudEditorScreen)) {
                // Render HUD modules
                for (com.absolute.client.module.Module module : ModuleManager.INSTANCE.getModulesByCategory(com.absolute.client.module.Category.HUD)) {
                    if (module.isEnabled()) {
                        if (module instanceof com.absolute.client.module.HudElement) {
                            ((com.absolute.client.module.HudElement) module).onRender2D(drawContext);
                            continue;
                        }

                        if (module instanceof com.absolute.client.module.impl.hud.PositionHudModule) {
                            ((com.absolute.client.module.impl.hud.PositionHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.FpsHudModule) {
                            ((com.absolute.client.module.impl.hud.FpsHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.WatermarkHudModule) {
                            ((com.absolute.client.module.impl.hud.WatermarkHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.ArrayListHudModule) {
                            ((com.absolute.client.module.impl.hud.ArrayListHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.InventoryViewerHudModule) {
                            ((com.absolute.client.module.impl.hud.InventoryViewerHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.KeyStrokesHudModule) {
                            ((com.absolute.client.module.impl.hud.KeyStrokesHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.CpsCounterHudModule) {
                            ((com.absolute.client.module.impl.hud.CpsCounterHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.LagNotifierHudModule) {
                            ((com.absolute.client.module.impl.hud.LagNotifierHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.HotkeysHudModule) {
                            ((com.absolute.client.module.impl.hud.HotkeysHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.CpsCounterHudModule) {
                            ((com.absolute.client.module.impl.hud.CpsCounterHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.ArmorHudModule) {
                            ((com.absolute.client.module.impl.hud.ArmorHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.PingHudModule) {
                            ((com.absolute.client.module.impl.hud.PingHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.EntityListHudModule) {
                            ((com.absolute.client.module.impl.hud.EntityListHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.ServerBrandHudModule) {
                            ((com.absolute.client.module.impl.hud.ServerBrandHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.TotemCounterHudModule) {
                            ((com.absolute.client.module.impl.hud.TotemCounterHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.SessionInfoHudModule) {
                            ((com.absolute.client.module.impl.hud.SessionInfoHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.NowPlayingHudModule) {
                            ((com.absolute.client.module.impl.hud.NowPlayingHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.SpeedHudModule) {
                            ((com.absolute.client.module.impl.hud.SpeedHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.BiomeHudModule) {
                            ((com.absolute.client.module.impl.hud.BiomeHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.DirectionHudModule) {
                            ((com.absolute.client.module.impl.hud.DirectionHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.ComboCounterHudModule) {
                            ((com.absolute.client.module.impl.hud.ComboCounterHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.PotionEffectsHudModule) {
                            ((com.absolute.client.module.impl.hud.PotionEffectsHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.TpsHudModule) {
                            ((com.absolute.client.module.impl.hud.TpsHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.ReachDisplayHudModule) {
                            ((com.absolute.client.module.impl.hud.ReachDisplayHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.CoordinatesHudModule) {
                            ((com.absolute.client.module.impl.hud.CoordinatesHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        } else if (module instanceof com.absolute.client.module.impl.hud.TargetHudModule) {
                            ((com.absolute.client.module.impl.hud.TargetHudModule) module).render(
                                drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()
                            );
                        }
                    }
                }
                
                // Render notifications
                com.absolute.client.module.impl.client.NotificationsModule notifModule = 
                    (com.absolute.client.module.impl.client.NotificationsModule) ModuleManager.INSTANCE.getModule(com.absolute.client.module.impl.client.NotificationsModule.class);
                if (notifModule != null) {
                    notifModule.render(drawContext, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight(), 0.016f);
                }
            }
        });
        
        LOGGER.info("Absolute Client Initialized!");
        
        // Initialize Discord RPC
        com.absolute.client.discord.DiscordRPCManager.start();
        
        // Update RPC on Server Join
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.getCurrentServerEntry() != null) {
                com.absolute.client.discord.DiscordRPCManager.update("Playing on " + client.getCurrentServerEntry().address, "In Game");
            } else {
                com.absolute.client.discord.DiscordRPCManager.update("Playing Singleplayer", "In Game");
            }
        });

        // Update RPC on Disconnect
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            com.absolute.client.discord.DiscordRPCManager.update("In Main Menu", "Idle");
        });

        // Shutdown RPC on close
        Runtime.getRuntime().addShutdownHook(new Thread(com.absolute.client.discord.DiscordRPCManager::stop));
    }
}
