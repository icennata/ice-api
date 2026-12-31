package net.iceapi.registry;

public interface IceModule {
    String id();
    void init();
    default void shutdown() {}
}
