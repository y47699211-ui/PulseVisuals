package dev.aris.visuals.module.impl.visual;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.module.setting.NumberSetting;

/**
 * Visual hit effects: shows a damage-flash overlay (client-side only). No
 * gameplay effect — pure cosmetics.
 */
public class HitEffects extends Module {
    public final BooleanSetting flash = register(new BooleanSetting("Flash", true));
    public final NumberSetting fade = register(new NumberSetting("Fade Ticks", 6, 1, 20, 1));

    public HitEffects() {
        super("Hit Effects", "Client-side visual flash when you take damage.", ModuleCategory.VISUAL);
    }
}
