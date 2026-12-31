package net.iceapi.event;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class IceEventBus {
    private final Map<Class<? extends IceEvent>, List<Consumer<? extends IceEvent>>> listeners = new ConcurrentHashMap<>();

    public <E extends IceEvent> Subscription subscribe(Class<E> type, Consumer<E> handler) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(handler, "handler");
        listeners.computeIfAbsent(type, k -> Collections.synchronizedList(new ArrayList<>())).add(handler);
        return new Subscription(this, type, handler);
    }

    void remove(Class<? extends IceEvent> type, Object entry) {
        List<Consumer<? extends IceEvent>> list = listeners.get(type);
        if (list != null) list.remove(entry);
    }

    @SuppressWarnings("unchecked")
    public <E extends IceEvent> E post(E event) {
        Objects.requireNonNull(event, "event");
        List<Consumer<? extends IceEvent>> list = listeners.get(event.getClass());
        if (list == null || list.isEmpty()) return event;
        synchronized (list) {
            for (Consumer<? extends IceEvent> raw : list) {
                try { ((Consumer<E>) raw).accept(event); }
                catch (Throwable t) { throw new IceEventDispatchException(event.getClass(), t); }
                if (event.isCancellable() && event.isCancelled()) break;
            }
        }
        return event;
    }

    public int listenerCount() {
        int n = 0;
        for (List<?> l : listeners.values()) n += l.size();
        return n;
    }
}
