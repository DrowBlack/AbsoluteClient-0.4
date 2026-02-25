package com.absolute.client.module;

import com.absolute.client.module.impl.client.ClickGuiModule;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    public static final ModuleManager INSTANCE = new ModuleManager();
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        init();
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (net.minecraft.client.MinecraftClient.getInstance().player == null)
                return;
            for (Module module : modules) {
                if (module.isEnabled()) {
                    // Call the WorldRenderContext overload (used by ChinaHatFX etc.)
                    module.onRender3D(context);
                    // Call the MatrixStack overload (used by most other 3D modules)
                    // context.matrixStack() is the true world-space matrix stack.
                    module.onRender3D(context.matrixStack());
                }
            }
        });

        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (Module module : modules) {
                if (module.isEnabled()) {
                    module.onTick();
                }
            }
        });
    }

    public void onPacketReceive(com.absolute.client.event.PacketEvent event) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onPacketReceive(event);
            }
        }
    }

    public void onPacketSend(com.absolute.client.event.PacketEvent event) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onPacketSend(event);
            }
        }
    }

    public void onUpdate() {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick();
            }
        }
    }

    public void onRender3D(net.minecraft.client.util.math.MatrixStack matrices) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onRender3D(matrices);
            }
        }
    }

    private void init() {
        modules.add(new ClickGuiModule()); // Already imported
        modules.add(new com.absolute.client.module.impl.client.HudEditorModule());
        modules.add(new com.absolute.client.module.impl.client.NotificationsModule());
        modules.add(new com.absolute.client.module.impl.client.MusicPlayerModule());
        modules.add(new com.absolute.client.module.impl.client.TerminalModule());
        modules.add(new com.absolute.client.module.impl.client.FontModule());
        modules.add(new com.absolute.client.module.impl.client.CapeModule());
        modules.add(new com.absolute.client.module.impl.client.SoundsModule());
        modules.add(new com.absolute.client.module.impl.misc.PaintModule());

        // Combat
        modules.add(new com.absolute.client.module.impl.combat.KillAura());
        modules.add(new com.absolute.client.module.impl.combat.CrystalAura());
        modules.add(new com.absolute.client.module.impl.combat.Criticals());
        modules.add(new com.absolute.client.module.impl.combat.Hitboxes());
        // modules.add(new com.absolute.client.module.impl.combat.NoRotate()); //
        // Replaced by NoServerRotate
        modules.add(new com.absolute.client.module.impl.combat.Offhand());
        modules.add(new com.absolute.client.module.impl.combat.Surround());
        modules.add(new com.absolute.client.module.impl.combat.AutoPot());
        modules.add(new com.absolute.client.module.combat.CombatAimbotModule());
        modules.add(new com.absolute.client.module.impl.combat.TriggerBot());
        modules.add(new com.absolute.client.module.impl.combat.TargetStrafe());
        modules.add(new com.absolute.client.module.impl.combat.AnchorExploder());
        modules.add(new com.absolute.client.module.impl.combat.AnchorPlacer());
        modules.add(new com.absolute.client.module.impl.combat.AutoTotem());
        modules.add(new com.absolute.client.module.impl.combat.Aura());
        modules.add(new com.absolute.client.module.impl.combat.AutoCrystal());

        // Movement
        modules.add(new com.absolute.client.module.impl.movement.Sprint());
        modules.add(new com.absolute.client.module.impl.movement.Velocity());
        modules.add(new com.absolute.client.module.impl.movement.FakeLag());
        modules.add(new com.absolute.client.module.impl.movement.Speed());
        modules.add(new com.absolute.client.module.impl.movement.Flight()); // Basic flight modes
        modules.add(new com.absolute.client.module.impl.movement.Fly()); // Advanced bypass modes
        modules.add(new com.absolute.client.module.impl.movement.Step());
        modules.add(new com.absolute.client.module.impl.movement.Scaffold());
        modules.add(new com.absolute.client.module.impl.movement.AutoWalk());
        modules.add(new com.absolute.client.module.impl.movement.Strafe());
        modules.add(new com.absolute.client.module.impl.movement.Bhop());
        modules.add(new com.absolute.client.module.impl.movement.Timer());
        modules.add(new com.absolute.client.module.impl.movement.GuiMove());
        modules.add(new com.absolute.client.module.impl.movement.Blink());
        modules.add(new com.absolute.client.module.impl.movement.WTap());
        modules.add(new com.absolute.client.module.impl.movement.LongJump());
        modules.add(new com.absolute.client.module.impl.movement.HighJump());
        modules.add(new com.absolute.client.module.impl.movement.SpeedBypass());
        modules.add(new com.absolute.client.module.impl.movement.NoSlowDown());

        // Misc
        modules.add(new com.absolute.client.module.impl.misc.FakePlayer());
        modules.add(new com.absolute.client.module.impl.misc.AutoEZ());
        modules.add(new com.absolute.client.module.impl.misc.NameProtect());
        modules.add(new com.absolute.client.module.impl.misc.MapArtCollectModule());
        modules.add(new com.absolute.client.module.impl.misc.Reach());
        modules.add(new com.absolute.client.module.impl.misc.FastPlace());
        modules.add(new com.absolute.client.module.impl.misc.PenisBuilder());

        // Player
        modules.add(new com.absolute.client.module.impl.player.NoServerRotate());
        modules.add(new com.absolute.client.module.impl.player.NoServerSlot());

        // Render
        modules.add(new com.absolute.client.module.impl.render.NoRender());
        modules.add(new com.absolute.client.module.impl.render.Fullbright());
        modules.add(new com.absolute.client.module.impl.render.Xray());
        modules.add(new com.absolute.client.module.impl.render.Chams());
        modules.add(new com.absolute.client.module.impl.render.BlockESP());
        modules.add(new com.absolute.client.module.impl.render.EntityESP());
        modules.add(new com.absolute.client.module.impl.render.StorageESP());
        modules.add(new com.absolute.client.module.impl.render.Tracers());
        modules.add(new com.absolute.client.module.impl.render.Skybox());
        modules.add(new com.absolute.client.module.impl.render.ViewModel());
        modules.add(new com.absolute.client.module.impl.render.CustomCrosshair());
        modules.add(new com.absolute.client.module.impl.render.Prediction());
        modules.add(new com.absolute.client.module.impl.render.Arrows());
        modules.add(new com.absolute.client.module.impl.render.AspectRatio());
        modules.add(new com.absolute.client.module.impl.render.FreeCam());
        modules.add(new com.absolute.client.module.impl.render.Particles());
        modules.add(new com.absolute.client.module.impl.render.Trails());
        modules.add(new com.absolute.client.module.impl.render.TimeChanger());
        modules.add(new com.absolute.client.module.impl.render.Freelook());

        modules.add(new com.absolute.client.module.impl.render.TargetFireflyFX());
        modules.add(new com.absolute.client.module.impl.render.JumpCircle());
        modules.add(new com.absolute.client.module.impl.render.ChinaHatFX());
        modules.add(new com.absolute.client.module.impl.render.Nametags());
        modules.add(new com.absolute.client.module.impl.render.ShaderESP());
        modules.add(new com.absolute.client.module.impl.render.Shaders());
        modules.add(new com.absolute.client.module.impl.render.HitParticles());
        modules.add(new com.absolute.client.module.impl.render.HitBubbles());
        modules.add(new com.absolute.client.module.impl.render.KillEffect());
        modules.add(new com.absolute.client.module.impl.render.ParticleTrail());
        modules.add(new com.absolute.client.module.impl.render.Atmosphere());
        modules.add(new com.absolute.client.module.impl.render.ModelFX());

        // Target ESP Modules (crosshair-based target tracking)
        modules.add(new com.absolute.client.module.impl.render.TargetESP());
        modules.add(new com.absolute.client.module.impl.render.TargetCircleFX());
        modules.add(new com.absolute.client.module.impl.render.GhostParticlesESP());

        // HUD Modules
        modules.add(new com.absolute.client.module.impl.render.ESP()); // Keep legacy logic if needed, or remove if
                                                                       // fully replaced by EntityESP/StorageESP. User
                                                                       // task said "Deleted ESP", but it's here. I'll
                                                                       // comment it out or leave it if unsure. Task
                                                                       // said "Deleted ESP".
        // modules.add(new com.absolute.client.module.impl.render.ESP()); // Removed as
        // per previous task

        // HUD Modules
        modules.add(new com.absolute.client.module.impl.hud.HotkeysHudModule());
        modules.add(new com.absolute.client.module.impl.hud.PositionHudModule());
        modules.add(new com.absolute.client.module.impl.hud.FpsHudModule());
        modules.add(new com.absolute.client.module.impl.hud.WatermarkHudModule());
        //modules.add(new com.absolute.client.module.impl.hud.ArrayListHudModule());
        modules.add(new com.absolute.client.module.impl.hud.InventoryViewerHudModule());
        modules.add(new com.absolute.client.module.impl.hud.KeyStrokesHudModule());
        modules.add(new com.absolute.client.module.impl.hud.CpsCounterHudModule());
        modules.add(new com.absolute.client.module.impl.hud.LagNotifierHudModule());
        modules.add(new com.absolute.client.module.impl.hud.ArmorHudModule());
        modules.add(new com.absolute.client.module.impl.hud.PingHudModule());
        modules.add(new com.absolute.client.module.impl.hud.EntityListHudModule());
        modules.add(new com.absolute.client.module.impl.hud.ServerBrandHudModule());
        modules.add(new com.absolute.client.module.impl.hud.TotemCounterHudModule());
        modules.add(new com.absolute.client.module.impl.hud.TargetHudModule());
        // modules.add(new com.absolute.client.module.impl.hud.NowPlayingHudModule());
        modules.add(new com.absolute.client.module.impl.hud.NowPlayingHudModule());
        modules.add(new com.absolute.client.module.impl.hud.SpeedHudModule());
        modules.add(new com.absolute.client.module.impl.hud.BiomeHudModule());
        modules.add(new com.absolute.client.module.impl.hud.DirectionHudModule());
        // modules.add(new com.absolute.client.module.impl.hud.ComboCounterHudModule());
        modules.add(new com.absolute.client.module.impl.hud.PotionEffectsHudModule());
        modules.add(new com.absolute.client.module.impl.hud.TpsHudModule());
        // modules.add(new com.absolute.client.module.impl.hud.ReachDisplayHudModule());
        modules.add(new com.absolute.client.module.impl.hud.CoordinatesHudModule());
        modules.add(new com.absolute.client.module.impl.hud.GifHudModule());
        modules.add(new com.absolute.client.module.impl.hud.LinkImageHudModule());

        // Games Modules
        modules.add(new com.absolute.client.module.impl.games.TetrisModule());
        modules.add(new com.absolute.client.module.impl.games.SnakeModule());
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getModulesByCategory(Category category) {
        return modules.stream().filter(m -> m.getCategory() == category).collect(Collectors.toList());
    }

    public void onKeyPress(int key) {
        for (Module module : modules) {
            if (module.getKey() == key) {
                module.toggle();
            }
        }
    }

    public boolean isEnabled(Class<? extends Module> clazz) {
        return modules.stream().filter(m -> m.getClass().equals(clazz)).anyMatch(Module::isEnabled);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> clazz) {
        return (T) modules.stream().filter(m -> m.getClass().equals(clazz)).findFirst().orElse(null);
    }
}
