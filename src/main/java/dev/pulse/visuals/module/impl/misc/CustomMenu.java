package dev.pulse.visuals.module.impl.misc;

import dev.pulse.visuals.module.Module;
import dev.pulse.visuals.module.ModuleCategory;
import dev.pulse.visuals.module.setting.BooleanSetting;

public class CustomMenu extends Module {
    public final BooleanSetting pauseBlur = register(new BooleanSetting("Blur Pause", true));
    public final BooleanSetting pulseAccent = register(new BooleanSetting("Pulse Accent", true));

    public CustomMenu() {
        super("Custom Pause", "Pulse-styled pause menu and ESC overlay.", ModuleCategory.MISC);
        setEnabled(true);
    }
}
