package com.absolute.client.event.Player;

import net.minecraft.client.input.Input;
import net.minecraft.util.PlayerInput;
import com.absolute.client.event.Callables.EventCancellable;

public class EventMoveInput extends EventCancellable {
    
    private PlayerInput input;
    private float forward;
    private float strafe;

    public EventMoveInput(PlayerInput input, float forward, float strafe) {
        this.input = input;
        this.forward = forward;
        this.strafe = strafe;
    }

    public PlayerInput getInput() {
        return input;
    }

    public void setInput(PlayerInput input) {
        this.input = input;
    }

    public float getForward() {
        return forward;
    }

    public void setForward(float forward) {
        this.forward = forward;
    }

    public float getStrafe() {
        return strafe;
    }

    public void setStrafe(float strafe) {
        this.strafe = strafe;
    }
}