package com.absolute.client.ui;

import com.absolute.client.AbsoluteClient;
import com.absolute.client.audio.AudioPlayerManager;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.client.ClickGuiModule;
import com.absolute.client.module.impl.client.MusicPlayerModule;
import com.absolute.client.util.AnimationUtil;
import com.absolute.client.util.FontRenderer;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class MusicPlayerScreen extends Screen {

    private final AudioPlayerManager audioManager;
    private final MusicPlayerModule module;
    private TextFieldWidget urlField;

    // Sliders
    private float volumePos = 0.5f;
    private float seekPos = 0f;
    private boolean draggingVolume = false;
    private boolean draggingSeek = false;

    public MusicPlayerScreen() {
        super(Text.of("Music Player"));
        this.audioManager = AudioPlayerManager.getInstance();
        this.module = (MusicPlayerModule) ModuleManager.INSTANCE.getModule(MusicPlayerModule.class);
        this.volumePos = audioManager.getVolume();
    }

    @Override
    protected void init() {
        int fieldW = 200;
        int fieldH = 20;
        int x = this.width / 2 - 150;
        int y = 140;

        urlField = new TextFieldWidget(this.textRenderer, x, y, fieldW, fieldH, Text.of("URL"));
        urlField.setMaxLength(256);
        this.addSelectableChild(urlField);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        AnimationUtil.updateDelta();
        // renderBackground causes "Can only blur once per frame" crash in 1.21+
        ctx.fill(0, 0, this.width, this.height, 0xAA000000);

        // Main Panel
        int w = 400;
        int h = 250;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        ClickGuiModule guiMod = (ClickGuiModule) ModuleManager.INSTANCE.getModule(ClickGuiModule.class);
        int accent = (guiMod != null) ? guiMod.headerColor.getRGB() : 0xFF6C63FF;
        int bodyCol = 0xEE111111;

        // Glow
        RenderUtil.drawGlow(ctx, x, y, w, h, 10, (accent & 0x00FFFFFF) | 0x33000000);
        RenderUtil.drawRoundedRect(ctx, x, y, w, h, 8, bodyCol);
        RenderUtil.drawRoundedRectOutline(ctx, x, y, w, h, 8, 1, 0x44FFFFFF);

        // Title
        ctx.drawCenteredTextWithShadow(this.textRenderer, "Music Player Control", this.width / 2, y + 10, 0xFFFFFFFF);

        // --- VOLUME ---
        int vx = x + 20;
        int vy = y + 40;
        ctx.drawText(this.textRenderer, "Volume: " + (int) (volumePos * 100) + "%", vx, vy, 0xFFAAAAAA, false);
        drawSlider(ctx, vx, vy + 12, 180, volumePos, draggingVolume, accent);

        // --- SEEK ---
        int sx = x + 20;
        int sy = y + 75;
        com.sedmelluq.discord.lavaplayer.track.AudioTrack track = audioManager.getCurrentTrack();
        String timeInfo = "Seek: 0:00 / 0:00";
        if (track != null) {
            seekPos = (float) track.getPosition() / track.getDuration();
            timeInfo = "Seek: " + formatTime(track.getPosition()) + " / " + formatTime(track.getDuration());
        }
        ctx.drawText(this.textRenderer, timeInfo, sx, sy, 0xFFAAAAAA, false);
        drawSlider(ctx, sx, sy + 12, 180, seekPos, draggingSeek, 0xFFFFCC00); // Orange for seek

        // --- URL FIELD ---
        ctx.drawText(this.textRenderer, "URL:", x + 20, y + 110, 0xFFAAAAAA, false);
        urlField.setX(x + 20);
        urlField.setY(y + 122);
        urlField.render(ctx, mouseX, mouseY, delta);

        // --- BUTTONS ---
        int btnW = 60;
        int btnH = 20;
        int gap = 5;
        int bx = x + 20;
        int by = y + 155;

        drawButton(ctx, bx, by, btnW, btnH, "Pause", mouseX, mouseY);
        drawButton(ctx, bx + (btnW + gap), by, btnW, btnH, "Play", mouseX, mouseY);
        drawButton(ctx, bx + (btnW + gap) * 2, by, btnW, btnH, "Stop", mouseX, mouseY);

        drawButton(ctx, bx, by + (btnH + gap), btnW, btnH, "Prev", mouseX, mouseY);
        drawButton(ctx, bx + (btnW + gap), by + (btnH + gap), btnW, btnH, "Next", mouseX, mouseY);
        drawButton(ctx, bx + (btnW + gap) * 2, by + (btnH + gap), btnW, btnH, "Auto", mouseX, mouseY,
                audioManager.isAutoPlay());

        // --- PLAYLIST ---
        int px = x + 230;
        int py = y + 40;
        int pw = 150;
        int ph = 140;
        ctx.drawText(this.textRenderer, "Playlist (" + audioManager.getPlaylistSize() + ")", px, py, 0xFFAAAAAA, false);
        RenderUtil.drawRoundedRect(ctx, px, py + 12, pw, ph, 4, 0x33FFFFFF);

        // Render playlist items (limited to 6)
        List<String> list = audioManager.getPlaylist();
        for (int i = 0; i < Math.min(list.size(), 6); i++) {
            String s = list.get(i);
            if (s.length() > 20)
                s = s.substring(0, 18) + "...";
            ctx.drawText(this.textRenderer, (i + 1) + ". " + s, px + 5, py + 25 + (i * 12), 0xFFDDDDDD, false);
        }

        int pbx = px;
        int pby = py + 12 + ph + 5;
        drawButton(ctx, pbx, pby, 70, 18, "Add URL", mouseX, mouseY);
        drawButton(ctx, pbx + 80, pby, 70, 18, "Clear", mouseX, mouseY);
        drawButton(ctx, px, pby + 23, pw, 18, "Play Playlist", mouseX, mouseY);

        ctx.drawCenteredTextWithShadow(this.textRenderer, "ESC: Close", this.width / 2, y + h - 15, 0xFF777777);

        // Handle dragging
        if (draggingVolume) {
            volumePos = (float) (mouseX - (vx)) / 180;
            volumePos = Math.max(0, Math.min(1, volumePos));
            audioManager.setVolume(volumePos);
        }
        if (draggingSeek && track != null) {
            float p = (float) (mouseX - (sx)) / 180;
            p = Math.max(0, Math.min(1, p));
            seekPos = p;
        }
    }

    private void drawSlider(DrawContext ctx, int x, int y, int w, float progress, boolean active, int color) {
        RenderUtil.drawRoundedRect(ctx, x, y, w, 4, 2, 0x44FFFFFF);
        RenderUtil.drawRoundedRect(ctx, x, y, (int) (w * progress), 4, 2, color);
        int knobX = x + (int) (w * progress);
        RenderUtil.drawRoundedRect(ctx, knobX - 2, y - 2, 4, 8, 1, 0xFFFFFFFF);
    }

    private void drawButton(DrawContext ctx, int x, int y, int w, int h, String text, int mouseX, int mouseY) {
        drawButton(ctx, x, y, w, h, text, mouseX, mouseY, false);
    }

    private void drawButton(DrawContext ctx, int x, int y, int w, int h, String text, int mouseX, int mouseY,
            boolean active) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        int col = active ? 0xAA00FF00 : (hover ? 0xAA666666 : 0xAA444444);
        RenderUtil.drawRoundedRect(ctx, x, y, w, h, 4, col);
        ctx.drawCenteredTextWithShadow(this.textRenderer, text, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    private String formatTime(long ms) {
        long s = ms / 1000;
        return (s / 60) + ":" + String.format("%02d", s % 60);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int w = 400;
        int h = 250;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        // Volume Slider
        if (mouseX >= x + 20 && mouseX <= x + 200 && mouseY >= y + 52 && mouseY <= y + 56) {
            draggingVolume = true;
            return true;
        }
        // Seek Slider
        if (mouseX >= x + 20 && mouseX <= x + 200 && mouseY >= y + 87 && mouseY <= y + 91) {
            draggingSeek = true;
            return true;
        }

        // Buttons
        int bx = x + 20;
        int by = y + 155;
        int btnW = 60;
        int btnH = 20;
        int gap = 5;

        if (isHovered(mouseX, mouseY, bx, by, btnW, btnH)) { // Pause
            audioManager.pause();
            return true;
        }
        if (isHovered(mouseX, mouseY, bx + (btnW + gap), by, btnW, btnH)) { // Play
            if (!urlField.getText().isEmpty())
                audioManager.loadAndPlay(urlField.getText());
            else
                audioManager.pause(); // Resume if paused
            return true;
        }
        if (isHovered(mouseX, mouseY, bx + (btnW + gap) * 2, by, btnW, btnH)) { // Stop
            audioManager.stop();
            return true;
        }
        if (isHovered(mouseX, mouseY, bx, by + (btnH + gap), btnW, btnH)) { // Prev
            audioManager.playPrevious();
            return true;
        }
        if (isHovered(mouseX, mouseY, bx + (btnW + gap), by + (btnH + gap), btnW, btnH)) { // Next
            audioManager.playNext();
            return true;
        }
        if (isHovered(mouseX, mouseY, bx + (btnW + gap) * 2, by + (btnH + gap), btnW, btnH)) { // Auto
            audioManager.setAutoPlay(!audioManager.isAutoPlay());
            return true;
        }

        // Playlist Buttons
        int px = x + 230;
        int py = y + 40;
        int ph = 140;
        int pbx = px;
        int pby = py + 12 + ph + 5;

        if (isHovered(mouseX, mouseY, pbx, pby, 70, 18)) { // Add URL
            if (!urlField.getText().isEmpty()) {
                audioManager.addToPlaylist(urlField.getText());
                urlField.setText("");
            }
            return true;
        }
        if (isHovered(mouseX, mouseY, pbx + 80, pby, 70, 18)) { // Clear
            audioManager.clearPlaylist();
            return true;
        }
        if (isHovered(mouseX, mouseY, px, pby + 23, 150, 18)) { // Play Playlist
            audioManager.playPlaylist();
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean isHovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingSeek && audioManager.getCurrentTrack() != null) {
            long pos = (long) (seekPos * audioManager.getCurrentTrack().getDuration());
            audioManager.seek(pos);
        }
        draggingVolume = false;
        draggingSeek = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers) || urlField.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        return urlField.charTyped(chr, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
