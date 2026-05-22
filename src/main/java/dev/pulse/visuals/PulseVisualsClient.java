package dev.pulse.visuals;

import dev.pulse.visuals.config.ConfigManager;
import dev.pulse.visuals.module.ModuleManager;
import dev.pulse.visuals.module.impl.misc.CustomTitle;
import dev.pulse.visuals.ui.ClickGuiScreen;
import dev.pulse.visuals.ui.HudEditorScreen;
import dev.pulse.visuals.ui.PulseTitleScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class PulseVisualsClient implements ClientModInitializer {

    public static KeyBinding openGuiKey;
    public static KeyBinding openHudEditorKey;

    @Override
    public void onInitializeClient() {
        PulseVisuals.LOGGER.info("[{}] client init", PulseVisuals.NAME);

        // Module registry must come before config load
        ModuleManager.INSTANCE.init();
        ConfigManager.INSTANCE.load();

        // Keybinds
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pulsevisuals.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.pulsevisuals"
        ));
        openHudEditorKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pulsevisuals.open_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F4,
                "category.pulsevisuals"
        ));

        // Tick
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Always run module tick (used by FullBright, Zoom etc. even on title screen)
            ModuleManager.INSTANCE.onTick();

            // Title screen swap — runs even before login
            CustomTitle ct = ModuleManager.INSTANCE.get(CustomTitle.class);
            if (ct != null && ct.isEnabled()
                    && client.currentScreen instanceof TitleScreen
                    && !(client.currentScreen instanceof PulseTitleScreen)) {
                client.setScreen(new PulseTitleScreen());
            }

            // In-game key shortcuts
            if (client.player == null) return;
            while (openGuiKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }
            while (openHudEditorKey.wasPressed()) {
                client.setScreen(new HudEditorScreen());
            }
        });

        // HUD
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options.hudHidden) return;
            ModuleManager.INSTANCE.onRenderHud(ctx, tickCounter.getTickDelta(false));
        });

        // Save on shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> ConfigManager.INSTANCE.save(), "PulseVisuals-Save"));
    }
}
