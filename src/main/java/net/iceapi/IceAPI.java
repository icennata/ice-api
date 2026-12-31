package net.iceapi;

import net.fabricmc.api.ModInitializer;
import net.iceapi.event.IceEventBus;
import net.iceapi.registry.IceModuleRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class IceAPI implements ModInitializer {
    public static final String MODID = "ice-api";
    public static final Logger LOG = LoggerFactory.getLogger("IceAPI");
    public static final IceEventBus EVENTS = new IceEventBus();
    public static final IceModuleRegistry MODULES = new IceModuleRegistry();

    @Override
    public void onInitialize() {
        LOG.info("[IceAPI] boot - modules={} listeners={}", MODULES.size(), EVENTS.listenerCount());
        MODULES.loadFromFabricMetadata();
    }
}
