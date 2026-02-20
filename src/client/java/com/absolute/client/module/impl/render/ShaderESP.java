package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.render.ShaderUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import java.util.concurrent.ConcurrentLinkedQueue;

public class ShaderESP extends Module {

    public static ShaderESP INSTANCE;

    // ── Settings ─────────────────────────────────────────────────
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

    // ── Rendering state ──────────────────────────────────────────
    private SimpleFramebuffer silhouetteFBO;
    private ShaderUtil glowShader;
    private boolean shaderLoaded = false;

    // Entity queue: filled by mixin during entity render, consumed in LAST event
    public static final ConcurrentLinkedQueue<QueuedEntity> entityQueue = new ConcurrentLinkedQueue<>();

    public ShaderESP() {
        super("Shaders", "Shader ESP: Renders glowing entity outlines through walls.", Category.RENDER, 0);
        INSTANCE = this;
        addSetting(players);  addSetting(playerColor);
        addSetting(monsters); addSetting(monsterColor);
        addSetting(creatures);addSetting(creatureColor);
        addSetting(crystals); addSetting(crystalColor);
        addSetting(items);    addSetting(itemColor);
        addSetting(radius);
        addSetting(divider);
    }

    // ── Called by mixin ──────────────────────────────────────────
    public static void queueEntity(Entity entity, int argbColor) {
        entityQueue.add(new QueuedEntity(entity, argbColor));
    }

    /** Returns ARGB color if entity should be ESP'd, 0 otherwise */
    public int getEntityColor(Entity entity) {
        if (entity instanceof PlayerEntity  && players.getValue())   return playerColor.getValue();
        if (entity instanceof EndCrystalEntity && crystals.getValue()) return crystalColor.getValue();
        if (entity instanceof HostileEntity && monsters.getValue())  return monsterColor.getValue();
        if (entity instanceof PassiveEntity && creatures.getValue()) return creatureColor.getValue();
        if (entity instanceof ItemEntity    && items.getValue())     return itemColor.getValue();
        return 0;
    }

    // ── Shader + FBO lifecycle ───────────────────────────────────
    @Override
    public void onEnable() {
        // Shader loading deferred to first render frame (resource manager needs to be ready)
        shaderLoaded = false;
    }

    @Override
    public void onDisable() {
        entityQueue.clear();
        if (silhouetteFBO != null) {
            silhouetteFBO.delete();
            silhouetteFBO = null;
        }
        glowShader = null;
        shaderLoaded = false;
    }

    private void ensureResources() {
        if (!shaderLoaded) {
            try {
                glowShader = new ShaderUtil("core.vert", "entity_glow.frag");
                shaderLoaded = true;
                System.out.println("[ShaderESP] Glow shader loaded successfully");
            } catch (Exception e) {
                System.err.println("[ShaderESP] Failed to load glow shader: " + e.getMessage());
                shaderLoaded = false;
                return;
            }
        }

        int w = mc.getWindow().getFramebufferWidth();
        int h = mc.getWindow().getFramebufferHeight();

        if (silhouetteFBO == null || silhouetteFBO.textureWidth != w || silhouetteFBO.textureHeight != h) {
            if (silhouetteFBO != null) silhouetteFBO.delete();
            silhouetteFBO = new SimpleFramebuffer(w, h, true);
            silhouetteFBO.setClearColor(0, 0, 0, 0);
        }
    }

    // ── Called from WorldRenderEvents.LAST in ModuleManager ──────
    public void onRenderLast(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext context) {
        if (mc.world == null || mc.player == null) return;
        if (entityQueue.isEmpty()) return;

        ensureResources();
        if (!shaderLoaded || silhouetteFBO == null || glowShader == null) {
            entityQueue.clear();
            return;
        }

        // ── Pass 1: Render entity silhouettes into FBO ───────────
        renderSilhouettes(context);

        // ── Pass 2: Apply glow shader and blit to main FB ────────
        blitGlow();

        // ── Cleanup ──────────────────────────────────────────────
        entityQueue.clear();
    }

    // ──────────────────────────────────────────────────────────────
    //  PASS 1: Silhouette rendering
    // ──────────────────────────────────────────────────────────────
    private void renderSilhouettes(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext context) {
        Framebuffer mainFB = mc.getFramebuffer();

        // Bind our FBO
        silhouetteFBO.clear();
        silhouetteFBO.beginWrite(false);

        // Disable depth test → render through walls
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);

        Vec3d cam = mc.gameRenderer.getCamera().getPos();
        float tickDelta = context.tickCounter().getTickDelta(true);

        // Use POSITION_COLOR shader for solid-colored quads
        RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Tessellator tess = Tessellator.getInstance();

        for (QueuedEntity qe : entityQueue) {
            Entity entity = qe.entity;
            if (entity.isRemoved()) continue;

            float r = ((qe.color >> 16) & 0xFF) / 255f;
            float g = ((qe.color >> 8)  & 0xFF) / 255f;
            float b = ( qe.color        & 0xFF) / 255f;

            double ix = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
            double iy = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
            double iz = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());

            // Entity bounding box relative to camera
            net.minecraft.util.math.Box box = entity.getBoundingBox()
                    .offset(-entity.getX(), -entity.getY(), -entity.getZ())
                    .offset(ix - cam.x, iy - cam.y, iz - cam.z);

            // Draw 6 faces of the bounding box as solid colored quads
            MatrixStack matrices = new MatrixStack();
            org.joml.Matrix4f mat = matrices.peek().getPositionMatrix();

            float x0 = (float) box.minX, y0 = (float) box.minY, z0 = (float) box.minZ;
            float x1 = (float) box.maxX, y1 = (float) box.maxY, z1 = (float) box.maxZ;

            BufferBuilder buf = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            // Front face (z1)
            buf.vertex(mat, x0, y0, z1).color(r, g, b, 1f);
            buf.vertex(mat, x1, y0, z1).color(r, g, b, 1f);
            buf.vertex(mat, x1, y1, z1).color(r, g, b, 1f);
            buf.vertex(mat, x0, y1, z1).color(r, g, b, 1f);
            // Back face (z0)
            buf.vertex(mat, x1, y0, z0).color(r, g, b, 1f);
            buf.vertex(mat, x0, y0, z0).color(r, g, b, 1f);
            buf.vertex(mat, x0, y1, z0).color(r, g, b, 1f);
            buf.vertex(mat, x1, y1, z0).color(r, g, b, 1f);
            // Top face (y1)
            buf.vertex(mat, x0, y1, z0).color(r, g, b, 1f);
            buf.vertex(mat, x0, y1, z1).color(r, g, b, 1f);
            buf.vertex(mat, x1, y1, z1).color(r, g, b, 1f);
            buf.vertex(mat, x1, y1, z0).color(r, g, b, 1f);
            // Bottom face (y0)
            buf.vertex(mat, x0, y0, z1).color(r, g, b, 1f);
            buf.vertex(mat, x0, y0, z0).color(r, g, b, 1f);
            buf.vertex(mat, x1, y0, z0).color(r, g, b, 1f);
            buf.vertex(mat, x1, y0, z1).color(r, g, b, 1f);
            // Right face (x1)
            buf.vertex(mat, x1, y0, z1).color(r, g, b, 1f);
            buf.vertex(mat, x1, y0, z0).color(r, g, b, 1f);
            buf.vertex(mat, x1, y1, z0).color(r, g, b, 1f);
            buf.vertex(mat, x1, y1, z1).color(r, g, b, 1f);
            // Left face (x0)
            buf.vertex(mat, x0, y0, z0).color(r, g, b, 1f);
            buf.vertex(mat, x0, y0, z1).color(r, g, b, 1f);
            buf.vertex(mat, x0, y1, z1).color(r, g, b, 1f);
            buf.vertex(mat, x0, y1, z0).color(r, g, b, 1f);
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }

        // Restore state
        RenderSystem.setShaderColor(1, 1, 1, 1);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_DEPTH_TEST);

        // Rebind main framebuffer
        mainFB.beginWrite(false);
    }

    // ──────────────────────────────────────────────────────────────
    //  PASS 2: Glow shader + fullscreen blit
    // ──────────────────────────────────────────────────────────────
    private void blitGlow() {
        int w = mc.getWindow().getFramebufferWidth();
        int h = mc.getWindow().getFramebufferHeight();

        // Save GL state manually (Core Profile — no glPushAttrib)
        boolean wasBlend = GL11.glGetBoolean(GL11.GL_BLEND);
        boolean wasDepth = GL11.glGetBoolean(GL11.GL_DEPTH_TEST);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDisable(GL11.GL_DEPTH_TEST);

        // Activate our shader
        glowShader.init();

        // Bind silhouette FBO texture to texture unit 0
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, silhouetteFBO.getColorAttachment());
        glowShader.setUniformi("u_texture", 0);

        // Set uniforms
        glowShader.setUniformf("texelSize", 1.0f / w, 1.0f / h);
        glowShader.setUniformf("radius",    radius.getValue().floatValue());
        glowShader.setUniformf("divider",   divider.getValue().floatValue());
        glowShader.setUniformf("maxSample", radius.getValue().floatValue());
        // Color uniform — white, actual colors come from FBO texture per-entity
        glowShader.setUniformf("color", 1.0f, 1.0f, 1.0f);

        // Draw fullscreen quad
        drawFullscreenQuad();

        // Deactivate shader
        glowShader.detach();

        // Restore state
        if (!wasBlend) RenderSystem.disableBlend();
        if (wasDepth) GL11.glEnable(GL11.GL_DEPTH_TEST);
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    private void drawFullscreenQuad() {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(
            VertexFormat.DrawMode.QUADS,
            VertexFormats.POSITION_TEXTURE
        );
        buffer.vertex(-1, -1, 0).texture(0, 0);
        buffer.vertex( 1, -1, 0).texture(1, 0);
        buffer.vertex( 1,  1, 0).texture(1, 1);
        buffer.vertex(-1,  1, 0).texture(0, 1);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    // ── Data class ───────────────────────────────────────────────
    public static class QueuedEntity {
        public final Entity entity;
        public final int color; // ARGB
        public QueuedEntity(Entity entity, int color) {
            this.entity = entity;
            this.color = color;
        }
    }
}
