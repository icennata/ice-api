package net.iceapi.event;

public abstract class IceEvent {
    private boolean cancelled = false;
    public final boolean isCancelled() { return cancelled; }
    public final void cancel() { cancelled = true; }
    public boolean isCancellable() { return true; }
}
