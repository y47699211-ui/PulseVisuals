package dev.pulse.visuals.module.impl.visual;

import dev.pulse.visuals.module.Module;
import dev.pulse.visuals.module.ModuleCategory;
import dev.pulse.visuals.module.setting.BooleanSetting;

/**
 * Marker module — actual fog cancellation is performed in
 * {@link dev.pulse.visuals.mixin.BackgroundRendererMixin}.
 */
public class NoFog extends Module {
    public final BooleanSetting world = register(new BooleanSetting("World Fog", true));
    public final BooleanSetting blindness = register(new BooleanSetting("Blindness", true));
    public final BooleanSetting darkness = register(new BooleanSetting("Darkness", true));
    public final BooleanSetting waterFog = register(new BooleanSetting("Water Fog", false));
    public final BooleanSetting lavaFog = register(new BooleanSetting("Lava Fog", false));

    public NoFog() {
        super("No Fog", "Removes the world fog distance haze.", ModuleCategory.VISUAL);
    }
}
