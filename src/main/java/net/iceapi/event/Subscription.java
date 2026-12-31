package net.iceapi.event;

public final class Subscription {
    private final IceEventBus bus;
    private final Class<? extends IceEvent> type;
    private final Object entry;
    private volatile boolean closed = false;

    Subscription(IceEventBus bus, Class<? extends IceEvent> type, Object entry) {
        this.bus = bus; this.type = type; this.entry = entry;
    }

    public void close() {
        if (closed) return;
        closed = true;
        bus.remove(type, entry);
    }

    public boolean isClosed() { return closed; }
}
