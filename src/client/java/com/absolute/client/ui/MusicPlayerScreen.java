package com.absolute.client.ui;


import com.absolute.client.audio.AudioPlayerManager;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.client.ClickGuiModule;
import com.absolute.client.module.impl.client.MusicPlayerModule;
import com.absolute.client.util.AnimationUtil;
import com.absolute.client.util.RenderUtil2;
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
    private TextFieldWidget playlistNameField;

    // Sliders
    private float volumePos = 0.5f;
    private float seekPos = 0f;
    private boolean draggingVolume = false;
    private boolean draggingSeek = false;
    
    // UI State
    private boolean isPlaying = false;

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
        
        playlistNameField = new TextFieldWidget(this.textRenderer, x, y + 30, fieldW, fieldH, Text.of("Playlist Name"));
        playlistNameField.setMaxLength(256);
        this.addSelectableChild(playlistNameField);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        AnimationUtil.updateDelta();
        ctx.fill(0, 0, this.width, this.height, 0xAA000000);

        // Main Panel
        int w = 500;
        int h = 350;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        ClickGuiModule guiMod = (ClickGuiModule) ModuleManager.INSTANCE.getModule(ClickGuiModule.class);
        int accent = (guiMod != null) ? guiMod.getThemeColor() : 0xFF6C63FF;
        int bodyCol = 0xEE111111;

        RenderUtil2.drawRoundedRect(ctx, x, y, w, h, 8, bodyCol);
        RenderUtil2.drawRoundedRectOutline(ctx, x, y, w, h, 8, 1, 0x44FFFFFF);

        // Title
        ctx.drawCenteredTextWithShadow(this.textRenderer, "Music Player", this.width / 2, y + 10, 0xFFFFFFFF);

        // --- CURRENT TRACK INFO ---
        com.sedmelluq.discord.lavaplayer.track.AudioTrack track = audioManager.getCurrentTrack();
        String trackInfo = "No track playing";
        if (track != null) {
            isPlaying = !audioManager.isPaused();
            String status = isPlaying ? "▶" : "⏸";
            trackInfo = status + " " + track.getInfo().title + " [" + formatTime(track.getPosition()) + "/" + formatTime(track.getDuration()) + "]";
        }
        ctx.drawText(this.textRenderer, trackInfo, x + 20, y + 35, 0xFFFFCC00, false);

        // --- VOLUME CONTROL ---
        int vx = x + 20;
        int vy = y + 55;
        ctx.drawText(this.textRenderer, "Volume: " + (int) (volumePos * 100) + "%", vx, vy, 0xFFAAAAAA, false);
        drawSlider(ctx, vx, vy + 12, 180, volumePos, draggingVolume, accent);

        // --- SEEK CONTROL ---
        int sx = x + 20;
        int sy = y + 90;
        String timeInfo = "Seek: 0:00 / 0:00";
        if (track != null) {
            seekPos = (float) track.getPosition() / track.getDuration();
            timeInfo = "Seek: " + formatTime(track.getPosition()) + " / " + formatTime(track.getDuration());
        }
        ctx.drawText(this.textRenderer, timeInfo, sx, sy, 0xFFAAAAAA, false);
        drawSlider(ctx, sx, sy + 12, 180, seekPos, draggingSeek, 0xFFFFCC00);

        // --- URL INPUT ---
        ctx.drawText(this.textRenderer, "Add URL:", x + 20, y + 125, 0xFFAAAAAA, false);
        urlField.setX(x + 20);
        urlField.setY(y + 137);
        urlField.render(ctx, mouseX, mouseY, delta);

        // --- CONTROL BUTTONS ---
        int btnW = 45;
        int btnH = 18;
        int gap = 3;
        int bx = x + 20;
        int by = y + 165;

        drawButton(ctx, bx, by, btnW, btnH, "Play", mouseX, mouseY);
        drawButton(ctx, bx + (btnW + gap), by, btnW, btnH, "Pause", mouseX, mouseY);
        drawButton(ctx, bx + (btnW + gap) * 2, by, btnW, btnH, "Stop", mouseX, mouseY);
        drawButton(ctx, bx + (btnW + gap) * 3, by, btnW, btnH, "Prev", mouseX, mouseY);
        drawButton(ctx, bx + (btnW + gap) * 4, by, btnW, btnH, "Next", mouseX, mouseY);

        // --- AUTO PLAYLIST TOGGLE ---
        boolean autoPlayEnabled = audioManager.isAutoPlay();
        drawButton(ctx, bx, by + (btnH + gap), btnW * 2 + gap, btnH, 
                   autoPlayEnabled ? "Auto: ON" : "Auto: OFF", mouseX, mouseY, autoPlayEnabled);

        // --- PLAYLIST SECTION ---
        int px = x + 280;
        int py = y + 35;
        int pw = 200;
        int ph = 150;
        
        ctx.drawText(this.textRenderer, "Playlist (" + audioManager.getPlaylistSize() + ")", px, py, 0xFFAAAAAA, false);
        RenderUtil2.drawRoundedRect(ctx, px, py + 12, pw, ph, 4, 0x33FFFFFF);

        // Render playlist items
        List<String> list = audioManager.getPlaylist();
        int itemsToShow = Math.min(list.size(), 8);
        for (int i = 0; i < itemsToShow; i++) {
            String s = list.get(i);
            if (s.length() > 25)
                s = s.substring(0, 23) + "...";
            int itemColor = i == audioManager.getCurrentTrackIndex() ? 0xFFFFCC00 : 0xFFDDDDDD;
            ctx.drawText(this.textRenderer, (i + 1) + ". " + s, px + 5, py + 25 + (i * 14), itemColor, false);
        }

        // --- PLAYLIST BUTTONS ---
        int pbx = px;
        int pby = py + 12 + ph + 5;
        drawButton(ctx, pbx, pby, 95, 18, "Add to Playlist", mouseX, mouseY);
        drawButton(ctx, pbx + 100, pby, 95, 18, "Clear Playlist", mouseX, mouseY);
        drawButton(ctx, px, pby + 23, pw, 18, "Play Playlist", mouseX, mouseY);

        // --- HELP TEXT ---
        ctx.drawCenteredTextWithShadow(this.textRenderer, "ESC: Close", this.width / 2, y + h - 15, 0xFF777777);

        // Handle dragging
        if (draggingVolume) {
            volumePos = (float) (mouseX - vx) / 180;
            volumePos = Math.max(0, Math.min(1, volumePos));
            audioManager.setVolume(volumePos);
        }
        if (draggingSeek && track != null) {
            float p = (float) (mouseX - sx) / 180;
            p = Math.max(0, Math.min(1, p));
            seekPos = p;
        }
    }

    private void drawSlider(DrawContext ctx, int x, int y, int w, float progress, boolean active, int color) {
        RenderUtil2.drawRoundedRect(ctx, x, y, w, 4, 2, 0x44FFFFFF);
        RenderUtil2.drawRoundedRect(ctx, x, y, (int) (w * progress), 4, 2, color);
        int knobX = x + (int) (w * progress);
        RenderUtil2.drawRoundedRect(ctx, knobX - 2, y - 2, 4, 8, 1, 0xFFFFFFFF);
    }

    private void drawButton(DrawContext ctx, int x, int y, int w, int h, String text, int mouseX, int mouseY) {
        drawButton(ctx, x, y, w, h, text, mouseX, mouseY, false);
    }

    private void drawButton(DrawContext ctx, int x, int y, int w, int h, String text, int mouseX, int mouseY,
            boolean active) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        int col = active ? 0xAA00FF00 : (hover ? 0xAA666666 : 0xAA444444);
        RenderUtil2.drawRoundedRect(ctx, x, y, w, h, 4, col);
        ctx.drawCenteredTextWithShadow(this.textRenderer, text, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    private String formatTime(long ms) {
        long s = ms / 1000;
        return (s / 60) + ":" + String.format("%02d", s % 60);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int w = 500;
        int h = 350;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        // Volume Slider
        if (mouseX >= x + 20 && mouseX <= x + 200 && mouseY >= y + 67 && mouseY <= y + 71) {
            draggingVolume = true;
            return true;
        }
        // Seek Slider
        if (mouseX >= x + 20 && mouseX <= x + 200 && mouseY >= y + 102 && mouseY <= y + 106) {
            draggingSeek = true;
            return true;
        }

        // Control Buttons
        int bx = x + 20;
        int by = y + 165;
        int btnW = 45;
        int btnH = 18;
        int gap = 3;

        if (isHovered(mouseX, mouseY, bx, by, btnW, btnH)) { // Play
            if (!urlField.getText().isEmpty()) {
                audioManager.loadAndPlay(urlField.getText());
            } else {
                audioManager.pause(); // Resume if paused
            }
            return true;
        }
        if (isHovered(mouseX, mouseY, bx + (btnW + gap), by, btnW, btnH)) { // Pause
            audioManager.pause();
            return true;
        }
        if (isHovered(mouseX, mouseY, bx + (btnW + gap) * 2, by, btnW, btnH)) { // Stop
            audioManager.stop();
            return true;
        }
        if (isHovered(mouseX, mouseY, bx + (btnW + gap) * 3, by, btnW, btnH)) { // Prev
            audioManager.playPrevious();
            return true;
        }
        if (isHovered(mouseX, mouseY, bx + (btnW + gap) * 4, by, btnW, btnH)) { // Next
            audioManager.playNext();
            return true;
        }

        // Auto Playlist Toggle
        if (isHovered(mouseX, mouseY, bx, by + (btnH + gap), btnW * 2 + gap, btnH)) {
            audioManager.setAutoPlay(!audioManager.isAutoPlay());
            return true;
        }

        // Playlist Buttons
        int px = x + 280;
        int py = y + 35;
        int ph = 150;
        int pbx = px;
        int pby = py + 12 + ph + 5;

        if (isHovered(mouseX, mouseY, pbx, pby, 95, 18)) { // Add to Playlist
            if (!urlField.getText().isEmpty()) {
                audioManager.addToPlaylist(urlField.getText());
                urlField.setText("");
            }
            return true;
        }
        if (isHovered(mouseX, mouseY, pbx + 100, pby, 95, 18)) { // Clear Playlist
            audioManager.clearPlaylist();
            return true;
        }
        if (isHovered(mouseX, mouseY, px, pby + 23, 200, 18)) { // Play Playlist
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
