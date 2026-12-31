package net.iceapi.registry;

import net.fabricmc.loader.api.FabricLoader;
import net.iceapi.IceAPI;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class IceModuleRegistry {
    private final Map<String, IceModule> modules = new ConcurrentHashMap<>();

    public void register(IceModule m) {
        Objects.requireNonNull(m, "module");
        if (modules.putIfAbsent(m.id(), m) != null)
            throw new IllegalStateException("Duplicate ice module: " + m.id());
        try { m.init(); IceAPI.LOG.info("[IceAPI] module up: {}", m.id()); }
        catch (Throwable t) { modules.remove(m.id()); throw new RuntimeException("Module init failed: " + m.id(), t); }
    }

    public Optional<IceModule> get(String id) { return Optional.ofNullable(modules.get(id)); }
    public int size() { return modules.size(); }

    public void loadFromFabricMetadata() {
        FabricLoader.getInstance().getEntrypointContainers("ice-api:module", IceModule.class)
            .forEach(c -> register(c.getEntrypoint()));
    }
}
