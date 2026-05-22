package dev.pulse.visuals.ui;

import dev.pulse.visuals.module.Module;
import dev.pulse.visuals.module.ModuleCategory;
import dev.pulse.visuals.module.ModuleManager;
import dev.pulse.visuals.module.impl.hud.ArmorHud;
import dev.pulse.visuals.module.impl.hud.HudElement;
import dev.pulse.visuals.module.impl.hud.PotionHud;
import dev.pulse.visuals.module.setting.NumberSetting;
import dev.pulse.visuals.util.ColorUtil;
import dev.pulse.visuals.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {

    private static class Drag {
        Module module;
        NumberSetting xSet, ySet;
        int gw, gh;
        double offX, offY;
    }

    private Drag drag = null;

    public HudEditorScreen() {
        super(Text.literal("Pulse HUD Editor"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        RenderUtil.rect(ctx, 0, 0, this.width, this.height, ColorUtil.argb(110, 0, 0, 0));
        super.render(ctx, mouseX, mouseY, delta);

        RenderUtil.drawCenteredText(ctx, "HUD Editor — drag elements; right-click to toggle. ESC / F4 to close.",
                this.width / 2, 6, 0xFFEFEFFF, true);

        int accent = ColorUtil.rainbow(0, 0.6F, 1.0F);

        for (Module m : ModuleManager.INSTANCE.getByCategory(ModuleCategory.HUD)) {
            int x, y, w, h;
            if (m instanceof HudElement he) {
                x = he.x.getInt();
                y = he.y.getInt();
                w = he.width();
                h = he.height();
                he.onRenderHud(ctx, delta);
            } else if (m instanceof ArmorHud ah) {
                x = ah.x.getInt();
                y = ah.y.getInt();
                w = ah.width();
                h = ah.height();
                ah.onRenderHud(ctx, delta);
            } else if (m instanceof PotionHud ph) {
                x = ph.x.getInt();
                y = ph.y.getInt();
                w = 80;
                h = 24;
                ph.onRenderHud(ctx, delta);
            } else continue;

            int outline = m.isEnabled() ? accent : ColorUtil.argb(200, 100, 100, 120);
            RenderUtil.outline(ctx, x - 1, y - 1, w + 2, h + 2, outline);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (Module m : ModuleManager.INSTANCE.getByCategory(ModuleCategory.HUD)) {
            NumberSetting xs, ys;
            int x, y, w, h;
            if (m instanceof HudElement he) {
                xs = he.x; ys = he.y;
                x = he.x.getInt(); y = he.y.getInt();
                w = he.width(); h = he.height();
            } else if (m instanceof ArmorHud ah) {
                xs = ah.x; ys = ah.y;
                x = ah.x.getInt(); y = ah.y.getInt();
                w = ah.width(); h = ah.height();
            } else if (m instanceof PotionHud ph) {
                xs = ph.x; ys = ph.y;
                x = ph.x.getInt(); y = ph.y.getInt();
                w = 80; h = 24;
            } else continue;

            if (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h) {
                if (button == 1) {
                    m.toggle();
                    return true;
                }
                drag = new Drag();
                drag.module = m;
                drag.xSet = xs;
                drag.ySet = ys;
                drag.gw = w;
                drag.gh = h;
                drag.offX = mouseX - x;
                drag.offY = mouseY - y;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (drag != null) {
            double newX = mouseX - drag.offX;
            double newY = mouseY - drag.offY;
            newX = Math.max(0, Math.min(this.width - drag.gw, newX));
            newY = Math.max(0, Math.min(this.height - drag.gh, newY));
            drag.xSet.setValue(newX);
            drag.ySet.setValue(newY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (drag != null) {
            drag = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_F4 || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
