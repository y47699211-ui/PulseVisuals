package dev.pulse.visuals;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PulseVisuals implements ModInitializer {
    public static final String MOD_ID = "pulsevisuals";
    public static final String NAME = "Pulse Visuals";
    public static final String VERSION = "0.1.0";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    @Override
    public void onInitialize() {
        LOGGER.info("[{}] common init", NAME);
    }
}
