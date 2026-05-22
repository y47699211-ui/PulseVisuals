package dev.pulse.visuals.module.impl.misc;

import dev.pulse.visuals.module.Module;
import dev.pulse.visuals.module.ModuleCategory;
import dev.pulse.visuals.module.setting.BooleanSetting;

public class CustomTitle extends Module {
    public final BooleanSetting splash = register(new BooleanSetting("Splash", true));
    public final BooleanSetting animatedLogo = register(new BooleanSetting("Animated Logo", true));
    public final BooleanSetting hideRealmsButton = register(new BooleanSetting("Hide Realms", true));

    public CustomTitle() {
        super("Custom Title", "Replaces the title screen with a Pulse-styled menu.", ModuleCategory.MISC);
        setEnabled(true);
    }
}
