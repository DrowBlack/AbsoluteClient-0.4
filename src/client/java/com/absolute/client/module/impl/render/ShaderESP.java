package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.render.EntityGlowManager;
import com.absolute.client.util.render.ShaderUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * ShaderESP — "Shaders" module.
 *
 * <p>Produces a premium 3D neon outline glow around entities that is visible
 * through walls. The architecture:
 * <ul>
 *   <li><b>ShaderESPMixin</b> (EntityRenderDispatcher) — at RETURN, re-renders
 *       the entity as a flat-color silhouette into the glow FBO.</li>
 *   <li><b>EntityGlowWorldMixin</b> (WorldRenderer) — at RETURN, calls
 *       {@link #applyGlowPostProcess()} to blit the glow shader.</li>
 * </ul>
 */
public class ShaderESP extends Module {

    public static ShaderESP INSTANCE;

    // ── Settings ─────────────────────────────────────────────────────
    private final BooleanSetting players   = new BooleanSetting("Players",   true);
    private final BooleanSetting monsters  = new BooleanSetting("Monsters",  true);
    private final BooleanSetting creatures = new BooleanSetting("Creatures", false);
    private final BooleanSetting crystals  = new BooleanSetting("Crystals",  true);
    private final BooleanSetting items     = new BooleanSetting("Items",     false);

    private final ColorSetting playerColor   = new ColorSetting("Player Color",   0xFF00AAFF);
    private final ColorSetting monsterColor  = new ColorSetting("Monster Color",  0xFFFF3030);
    private final ColorSetting creatureColor = new ColorSetting("Creature Color", 0xFF30FF30);
    private final ColorSetting crystalColor  = new ColorSetting("Crystal Color",  0xFFFF00FF);
    private final ColorSetting itemColor     = new ColorSetting("Item Color",     0xFFFFFF00);

    private final NumberSetting radius  = new NumberSetting("Radius",  6.0, 1.0, 20.0, 1.0);
    private final NumberSetting divider = new NumberSetting("Divider", 4.0, 0.0, 20.0, 0.5);


    // ── Shader ───────────────────────────────────────────────────────
    private ShaderUtil glowShader;
    private boolean shaderLoaded = false;

    // ─────────────────────────────────────────────────────────────────

    public ShaderESP() {
        super("Shaders", "3D neon outline ESP with glow through walls.", Category.RENDER, 0);
        INSTANCE = this;
        addSetting(players);   addSetting(playerColor);
        addSetting(monsters);  addSetting(monsterColor);
        addSetting(creatures); addSetting(creatureColor);
        addSetting(crystals);  addSetting(crystalColor);
        addSetting(items);     addSetting(itemColor);
        addSetting(radius);
        addSetting(divider);
    }

    // ── Entity color lookup ──────────────────────────────────────────

    /** Returns ARGB color if entity should be ESP'd, 0 otherwise. */
    public int getEntityColor(Entity entity) {
        if (entity instanceof PlayerEntity  && players.getValue())   return playerColor.getValue();
        if (entity instanceof EndCrystalEntity && crystals.getValue()) return crystalColor.getValue();
        if (entity instanceof HostileEntity && monsters.getValue())  return monsterColor.getValue();
        if (entity instanceof PassiveEntity && creatures.getValue()) return creatureColor.getValue();
        if (entity instanceof ItemEntity    && items.getValue())     return itemColor.getValue();
        return 0;
    }

    // ── Lifecycle ────────────────────────────────────────────────────

    @Override
    public void onEnable() {
        shaderLoaded = false;
    }

    @Override
    public void onDisable() {
        EntityGlowManager.destroy();
        glowShader = null;
        shaderLoaded = false;
    }

    // ── Shader loading (deferred to first use) ───────────────────────

    private void ensureShader() {
        if (!shaderLoaded) {
            try {
                glowShader = new ShaderUtil("core.vert", "entity_glow.frag");
                shaderLoaded = true;
                System.out.println("[ShaderESP] Glow shader loaded successfully.");
            } catch (Exception e) {
                System.err.println("[ShaderESP] Failed to load glow shader: " + e.getMessage());
                shaderLoaded = false;
            }
        }
    }

    // ── Called every frame before entities start rendering ────────────

    /**
     * Called from the render thread before entity passes begin.
     * Ensures the FBO is cleared once per frame.
     */
    public void prepareFrame() {
        if (!isEnabled()) return;
        ensureShader();
        EntityGlowManager.clearFBO();
    }

    // ── Post-process — called from EntityGlowWorldMixin ──────────────

    /**
     * Applies the glow fragment shader to the silhouette FBO and composites
     * the result onto the main Minecraft framebuffer.
     */
    public void applyGlowPostProcess() {
        if (!shaderLoaded || glowShader == null) return;

        EntityGlowManager.blitGlow(
            glowShader,
            radius.getValue().floatValue(),
            divider.getValue().floatValue(),
            radius.getValue().floatValue()  // maxSample = radius
        );
    }
}
