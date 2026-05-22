package dev.pulse.visuals.module;

import dev.pulse.visuals.PulseVisuals;
import dev.pulse.visuals.module.impl.hud.ArmorHud;
import dev.pulse.visuals.module.impl.hud.BpsHud;
import dev.pulse.visuals.module.impl.hud.ClockHud;
import dev.pulse.visuals.module.impl.hud.CoordsHud;
import dev.pulse.visuals.module.impl.hud.FpsHud;
import dev.pulse.visuals.module.impl.hud.PingHud;
import dev.pulse.visuals.module.impl.hud.PotionHud;
import dev.pulse.visuals.module.impl.hud.WatermarkHud;
import dev.pulse.visuals.module.impl.visual.Animations;
import dev.pulse.visuals.module.impl.visual.FullBright;
import dev.pulse.visuals.module.impl.visual.HitEffects;
import dev.pulse.visuals.module.impl.visual.NoFog;
import dev.pulse.visuals.module.impl.visual.NoHurtCam;
import dev.pulse.visuals.module.impl.visual.SkyboxColor;
import dev.pulse.visuals.module.impl.visual.ViewModel;
import dev.pulse.visuals.module.impl.visual.Zoom;
import dev.pulse.visuals.module.impl.misc.CustomMenu;
import dev.pulse.visuals.module.impl.misc.CustomTitle;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public static final ModuleManager INSTANCE = new ModuleManager();

    private final List<Module> modules = new ArrayList<>();
    private boolean initialized = false;

    public void init() {
        if (initialized) return;
        initialized = true;

        // Visual / Render
        register(new Zoom());
        register(new FullBright());
        register(new NoFog());
        register(new NoHurtCam());
        register(new Animations());
        register(new SkyboxColor());
        register(new ViewModel());
        register(new HitEffects());

        // HUD
        register(new WatermarkHud());
        register(new FpsHud());
        register(new CoordsHud());
        register(new ClockHud());
        register(new BpsHud());
        register(new PingHud());
        register(new ArmorHud());
        register(new PotionHud());

        // Misc
        register(new CustomTitle());
        register(new CustomMenu());

        PulseVisuals.LOGGER.info("[PulseVisuals] registered {} modules", modules.size());
    }

    public void register(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getByCategory(ModuleCategory category) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.getCategory() == category) out.add(m);
        return out;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> clazz) {
        for (Module m : modules) if (m.getClass() == clazz) return (T) m;
        return null;
    }

    public boolean isEnabled(Class<? extends Module> clazz) {
        Module m = get(clazz);
        return m != null && m.isEnabled();
    }

    public void onTick() {
        for (Module m : modules) {
            int k = m.getKeyCode();
            if (k > 0 && KeyBindingHelperLite.isPressed(k)) {
                m.toggle();
            }
            if (m.isEnabled()) m.onTick();
        }
    }

    public void onRenderHud(DrawContext ctx, float tickDelta) {
        for (Module m : modules) {
            if (m.isEnabled()) m.onRenderHud(ctx, tickDelta);
        }
    }

    public List<KeyBinding> dummy() {
        return List.of();
    }
}
