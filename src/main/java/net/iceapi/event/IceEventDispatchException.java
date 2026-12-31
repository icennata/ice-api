package net.iceapi.event;

public final class IceEventDispatchException extends RuntimeException {
    public IceEventDispatchException(Class<? extends IceEvent> type, Throwable cause) {
        super("Dispatch failed for " + type.getName(), cause);
    }
}
