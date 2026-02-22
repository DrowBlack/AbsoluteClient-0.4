package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import java.awt.Color;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class KillEffect extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Orthodox", "Orthodox", "FallingLava", "LightningBolt");
    private final NumberSetting speed = new NumberSetting("Y Speed", 0, -10, 10, 1);
    private final NumberSetting volume = new NumberSetting("Volume", 100, 0, 100, 1);
    private final BooleanSetting playSound = new BooleanSetting("Play Sound", true);
    private final ColorSetting color = new ColorSetting("Color", new Color(255, 255, 0, 150).getRGB());
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);

    private final Map<Entity, Long> renderEntities = new ConcurrentHashMap<>();
    private final Map<Entity, Long> lightingEntities = new ConcurrentHashMap<>();
    
    // Hardcoded sound for Orthodox mode if custom sound unavailable
    // Using lightning thunder as placeholder or a specific sound if known
    
    public KillEffect() {
        super("KillEffect", "Renders effects when entities die.", Category.RENDER, 0);
        addSetting(mode);
        addSetting(speed);
        addSetting(volume);
        addSetting(playSound);
        addSetting(color);
        addSetting(mobs);
    }

    @Override
    public void onRender3D(MatrixStack stack) {
        if (mc.world == null) return;

        if (mode.is("Orthodox")) {
            renderEntities.forEach((entity, time) -> {
                if (System.currentTimeMillis() - time > 3000) {
                    renderEntities.remove(entity);
                } else {
                    float s = calculateSpeed();
                    Vec3d pos = entity.getPos();
                    Color c = new Color(color.getValue(), true);
                    int r = c.getRed();
                    int g = c.getGreen();
                    int b = c.getBlue();
                    int a = c.getAlpha(); // Ignore alpha for line? RenderUtil expects 0-255 int usually
                    
                    // RenderUtil.drawLine takes int r.g.b.a
                    RenderUtil2.drawLine(stack, (float)pos.x, (float)pos.y + s, (float)pos.z, 
                                        (float)pos.x, (float)pos.y + 3 + s, (float)pos.z, 
                                        r/255f, g/255f, b/255f, a/255f);
                                        
                    RenderUtil2.drawLine(stack, (float)pos.x + 1, (float)pos.y + 2.3f + s, (float)pos.z, 
                                        (float)pos.x - 1, (float)pos.y + 2.3f + s, (float)pos.z, 
                                        r/255f, g/255f, b/255f, a/255f);
                                        
                    RenderUtil2.drawLine(stack, (float)pos.x + 0.5f, (float)pos.y + 1.2f + s, (float)pos.z, 
                                        (float)pos.x - 0.5f, (float)pos.y + 0.8f + s, (float)pos.z, 
                                        r/255f, g/255f, b/255f, a/255f);
                }
            });
        }
        
        // FallingLava needs onUpdate logic mainly or separate handling?
        // ThunderHack handled FallingLava in onRender3D?
        // "case FallingLava -> renderEntities.keySet().forEach(entity -> ..."
        // It adds particles to world. This should be in onUpdate or done safely on main thread.
        // But ThunderHack did it in Render3D? AddParticle is usually safe on client thread.
    }

    @Override
    public void onTick() {
        if (mc.world == null) return;

        // "Managers.ASYNC.getAsyncEntities()" -> mc.world.getEntities()
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof PlayerEntity) && !mobs.getValue()) continue;
            if (!(entity instanceof LivingEntity liv)) continue;

            if (entity == mc.player || renderEntities.containsKey(entity) || lightingEntities.containsKey(entity))
                continue;
            
            // triggering condition: dead or health 0
            if (entity.isAlive() && liv.getHealth() > 0) continue;

            if (playSound.getValue() && mode.is("Orthodox")) {
                 // Using generic lightning sound as replacement for ORTHODOX_SOUNDEVENT
                mc.world.playSound(mc.player, entity.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.BLOCKS, volume.getValue().floatValue() / 100f, 1f);
            }

            renderEntities.put(entity, System.currentTimeMillis());
            
            // Handle one-time effects here instead of Render3D
            if (mode.is("FallingLava")) {
                 for (int i = 0; i < entity.getHeight() * 10; i++) {
                    for (int j = 0; j < entity.getWidth() * 10; j++) {
                        for (int k = 0; k < entity.getWidth() * 10; k++) {
                            mc.world.addParticle(ParticleTypes.FALLING_LAVA, entity.getX() + j * 0.1, entity.getY() + i * 0.1, entity.getZ() + k * 0.1, 0, 0, 0);
                        }
                    }
                }
                renderEntities.remove(entity); // Done immediately
            } else if (mode.is("LightningBolt")) {
                LightningEntity lightningEntity = new LightningEntity(EntityType.LIGHTNING_BOLT, mc.world);
                lightningEntity.refreshPositionAfterTeleport(entity.getX(), entity.getY(), entity.getZ());
                mc.world.addEntity(lightningEntity);
                renderEntities.remove(entity);
                lightingEntities.put(entity, System.currentTimeMillis());
            }
        }
    }
    
    private float calculateSpeed() {
        return (float) (speed.getValue() * ((System.currentTimeMillis() % 1000) / 1000f)); // Simplified animation
    }
}
