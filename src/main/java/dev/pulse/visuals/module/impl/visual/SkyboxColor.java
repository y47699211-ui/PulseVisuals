package dev.pulse.visuals.module.impl.visual;

import dev.pulse.visuals.module.Module;
import dev.pulse.visuals.module.ModuleCategory;
import dev.pulse.visuals.module.setting.ColorSetting;
import dev.pulse.visuals.util.ColorUtil;

/**
 * Re-tints the sky / fog using a user-chosen colour. Consumed inside
 * {@link dev.pulse.visuals.mixin.BackgroundRendererMixin}.
 */
public class SkyboxColor extends Module {
    public final ColorSetting color = register(new ColorSetting("Color", ColorUtil.argb(255, 30, 30, 60)));

    public SkyboxColor() {
        super("Skybox Color", "Tints the sky / fog with a custom color.", ModuleCategory.VISUAL);
    }
}
