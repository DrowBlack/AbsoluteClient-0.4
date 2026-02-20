package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class GuiMove extends Module {
    private final BooleanSetting rotateOnArrows = new BooleanSetting("RotateOnArrows", true);
    private final BooleanSetting sneak = new BooleanSetting("Sneak", false);

    public GuiMove() {
        super("GuiMove", "Allows movement in GUIs", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(rotateOnArrows);
        addSetting(sneak);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        
        if (mc.currentScreen != null && !(mc.currentScreen instanceof ChatScreen)) {
            for (KeyBinding k : new KeyBinding[]{mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey, mc.options.sprintKey}) {
                 k.setPressed(InputUtil.isKeyPressed(mc.getWindow().getHandle(), InputUtil.fromTranslationKey(k.getBoundKeyTranslationKey()).getCode()));
            }

            float deltaX = 0;
            float deltaY = 0;

            if (rotateOnArrows.getValue()) {
                if (InputUtil.isKeyPressed(mc.getWindow().getHandle(), 264)) // DOWN
                    deltaY += 5f;

                if (InputUtil.isKeyPressed(mc.getWindow().getHandle(), 265)) // UP
                    deltaY -= 5f;

                if (InputUtil.isKeyPressed(mc.getWindow().getHandle(), 262)) // RIGHT
                    deltaX += 5f;

                if (InputUtil.isKeyPressed(mc.getWindow().getHandle(), 263)) // LEFT
                    deltaX -= 5f;

                if (deltaX != 0 || deltaY != 0)
                    mc.player.changeLookDirection(deltaX, deltaY);
            }

            if (sneak.getValue())
                mc.options.sneakKey.setPressed(InputUtil.isKeyPressed(mc.getWindow().getHandle(), InputUtil.fromTranslationKey(mc.options.sneakKey.getBoundKeyTranslationKey()).getCode()));
        }
    }
}
