package net.iceapi;

import net.iceapi.event.IceEvent;
import net.iceapi.event.IceEventBus;
import net.iceapi.event.Subscription;

import java.util.function.Consumer;

/**
 * The one import you need: {@code import static net.iceapi.Ice.*;}
 *
 * <pre>
 *   on(BlockBreakEvent.class, e -> {
 *       if (e.state.hardness() > 50) e.cancel();
 *   });
 * </pre>
 */
public final class Ice {
    private Ice() {}

    public static IceEventBus bus() { return IceAPI.EVENTS; }

    public static <E extends IceEvent> Subscription on(Class<E> type, Consumer<E> handler) {
        return IceAPI.EVENTS.subscribe(type, handler);
    }

    public static <E extends IceEvent> E fire(E event) {
        return IceAPI.EVENTS.post(event);
    }
}
