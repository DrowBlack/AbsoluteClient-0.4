package com.absolute.client.event.Callables;

import com.absolute.client.event.Cancellable;
import com.absolute.client.event.Event2;

/**
 * Abstract example implementation of the Cancellable interface.
 *
 * @author DarkMagician6
 * @since August 27, 2013
 */
public abstract class EventCancellable implements Event2, Cancellable {

    private boolean cancelled;

    protected EventCancellable() {
    }

    /**
     * @see Cancellable
     */
    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    /**
     * @see Cancellable
     */
    @Override
    public void setCancelled(boolean state) {
        cancelled = state;
    }
    public void cancel() {
        cancelled = true;
    }

}
