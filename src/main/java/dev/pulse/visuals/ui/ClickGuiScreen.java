package dev.pulse.visuals.ui;

import dev.pulse.visuals.module.Module;
import dev.pulse.visuals.module.ModuleCategory;
import dev.pulse.visuals.module.ModuleManager;
import dev.pulse.visuals.module.setting.BooleanSetting;
import dev.pulse.visuals.module.setting.ColorSetting;
import dev.pulse.visuals.module.setting.ModeSetting;
import dev.pulse.visuals.module.setting.NumberSetting;
import dev.pulse.visuals.module.setting.Setting;
import dev.pulse.visuals.util.ColorUtil;
import dev.pulse.visuals.util.MathUtil;
import dev.pulse.visuals.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClickGuiScreen extends Screen {

    private static final int CATEGORY_W = 110;
    private static final int MODULE_W = 180;
    private static final int SETTING_W = 220;
    private static final int ROW_H = 18;
    private static final int HEADER_H = 24;

    private static final int BG = ColorUtil.argb(220, 12, 12, 18);
    private static final int PANEL = ColorUtil.argb(245, 22, 22, 32);
    private static final int PANEL_LIGHT = ColorUtil.argb(245, 32, 32, 46);
    private static final int OUTLINE = ColorUtil.argb(255, 60, 60, 90);
    private static final int TEXT = 0xFFEFEFFF;
    private static final int TEXT_DIM = 0xFF9090A8;

    private ModuleCategory selectedCategory = ModuleCategory.VISUAL;
    private Module selectedModule = null;
    private final Map<Module, Boolean> expanded = new HashMap<>();
    private Setting<?> draggingSetting = null;

    public ClickGuiScreen() {
        super(Text.literal("Pulse Visuals"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        int totalW = CATEGORY_W + MODULE_W + SETTING_W + 6;
        int totalH = 280;
        int rootX = (this.width - totalW) / 2;
        int rootY = (this.height - totalH) / 2;

        // backdrop
        RenderUtil.rect(ctx, 0, 0, this.width, this.height, ColorUtil.argb(160, 0, 0, 0));

        // root frame
        RenderUtil.rect(ctx, rootX, rootY, totalW, totalH, BG);
        RenderUtil.outline(ctx, rootX, rootY, totalW, totalH, OUTLINE);

        // header
        int accent = ColorUtil.rainbow(0, 0.7F, 1.0F);
        RenderUtil.gradientV(ctx, rootX, rootY, totalW, HEADER_H, PANEL_LIGHT, PANEL);
        RenderUtil.drawText(ctx, "Pulse Visuals", rootX + 8, rootY + 9, accent, true);
        RenderUtil.drawRightText(ctx, "[RShift to close]", rootX + totalW - 8, rootY + 9, TEXT_DIM, true);

        int contentY = rootY + HEADER_H + 2;
        int contentH = totalH - HEADER_H - 4;

        // categories
        int catX = rootX + 2;
        RenderUtil.rect(ctx, catX, contentY, CATEGORY_W, contentH, PANEL);
        ModuleCategory[] cats = ModuleCategory.values();
        for (int i = 0; i < cats.length; i++) {
            int y = contentY + i * ROW_H;
            boolean sel = cats[i] == selectedCategory;
            boolean hover = isHover(mouseX, mouseY, catX, y, CATEGORY_W, ROW_H);
            if (sel) {
                RenderUtil.rect(ctx, catX, y, CATEGORY_W, ROW_H, ColorUtil.argb(255, 40, 40, 70));
                RenderUtil.rect(ctx, catX, y, 2, ROW_H, accent);
            } else if (hover) {
                RenderUtil.rect(ctx, catX, y, CATEGORY_W, ROW_H, ColorUtil.argb(120, 50, 50, 80));
            }
            RenderUtil.drawText(ctx, cats[i].getDisplayName(),
                    catX + 8, y + (ROW_H - RenderUtil.textHeight()) / 2 + 1,
                    sel ? TEXT : TEXT_DIM, true);
        }

        // modules
        int modX = catX + CATEGORY_W + 2;
        RenderUtil.rect(ctx, modX, contentY, MODULE_W, contentH, PANEL);
        List<Module> mods = ModuleManager.INSTANCE.getByCategory(selectedCategory);
        int yCursor = contentY + 2;
        for (Module m : mods) {
            boolean hover = isHover(mouseX, mouseY, modX, yCursor, MODULE_W, ROW_H);
            boolean exp = expanded.getOrDefault(m, false);
            int bg = m.isEnabled() ? ColorUtil.argb(120, 70, 50, 150) : ColorUtil.argb(80, 40, 40, 60);
            if (hover) bg = ColorUtil.argb(180, 80, 60, 160);
            RenderUtil.rect(ctx, modX + 4, yCursor, MODULE_W - 8, ROW_H, bg);
            if (m.isEnabled()) {
                RenderUtil.rect(ctx, modX + 4, yCursor, 2, ROW_H, accent);
            }
            RenderUtil.drawText(ctx, m.getName(),
                    modX + 10, yCursor + (ROW_H - RenderUtil.textHeight()) / 2 + 1,
                    m.isEnabled() ? TEXT : 0xFFCCCCDD, true);
            if (!m.getSettings().isEmpty()) {
                RenderUtil.drawRightText(ctx, exp ? "-" : "+",
                        modX + MODULE_W - 8, yCursor + (ROW_H - RenderUtil.textHeight()) / 2 + 1,
                        TEXT_DIM, true);
            }
            yCursor += ROW_H + 1;
        }

        // settings
        int setX = modX + MODULE_W + 2;
        RenderUtil.rect(ctx, setX, contentY, SETTING_W, contentH, PANEL);
        if (selectedModule != null) {
            RenderUtil.drawText(ctx, selectedModule.getName(),
                    setX + 8, contentY + 6, accent, true);
            RenderUtil.drawText(ctx, selectedModule.getDescription(),
                    setX + 8, contentY + 6 + RenderUtil.textHeight() + 2, TEXT_DIM, true);
            int sy = contentY + 6 + RenderUtil.textHeight() * 2 + 8;
            for (Setting<?> s : selectedModule.getSettings()) {
                drawSetting(ctx, s, setX + 6, sy, SETTING_W - 12, mouseX, mouseY);
                sy += ROW_H + 4;
            }
        } else {
            RenderUtil.drawText(ctx, "Hover a module to view settings",
                    setX + 8, contentY + 8, TEXT_DIM, true);
        }
    }

    private void drawSetting(DrawContext ctx, Setting<?> s, int x, int y, int w, int mx, int my) {
        RenderUtil.drawText(ctx, s.getName(), x, y, TEXT, true);
        if (s instanceof BooleanSetting bs) {
            int bx = x + w - 24;
            int by = y - 2;
            int color = bs.getValue() ? ColorUtil.argb(255, 100, 200, 130) : ColorUtil.argb(255, 80, 30, 30);
            RenderUtil.rect(ctx, bx, by, 24, 12, color);
            int knobX = bs.getValue() ? bx + 13 : bx + 1;
            RenderUtil.rect(ctx, knobX, by + 1, 10, 10, 0xFFFFFFFF);
        } else if (s instanceof NumberSetting ns) {
            int barX = x;
            int barY = y + RenderUtil.textHeight() + 2;
            int barW = w;
            int barH = 4;
            RenderUtil.rect(ctx, barX, barY, barW, barH, ColorUtil.argb(180, 50, 50, 80));
            float frac = (float) ((ns.getValue() - ns.getMin()) / (ns.getMax() - ns.getMin()));
            int fillW = (int) (frac * barW);
            int accent = ColorUtil.rainbow(0, 0.6F, 1.0F);
            RenderUtil.rect(ctx, barX, barY, fillW, barH, accent);
            RenderUtil.drawRightText(ctx, String.format("%.2f", ns.getValue()), x + w, y, TEXT_DIM, true);
        } else if (s instanceof ModeSetting ms) {
            String val = "[ " + ms.getValue() + " ]";
            RenderUtil.drawRightText(ctx, val, x + w, y, ColorUtil.rainbow(0, 0.4F, 1.0F), true);
        } else if (s instanceof ColorSetting cs) {
            int cw = 24, ch = 10;
            RenderUtil.rect(ctx, x + w - cw, y, cw, ch, cs.getValue());
            RenderUtil.outline(ctx, x + w - cw, y, cw, ch, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int totalW = CATEGORY_W + MODULE_W + SETTING_W + 6;
        int totalH = 280;
        int rootX = (this.width - totalW) / 2;
        int rootY = (this.height - totalH) / 2;
        int contentY = rootY + HEADER_H + 2;
        int contentH = totalH - HEADER_H - 4;

        int catX = rootX + 2;
        if (mouseX >= catX && mouseX <= catX + CATEGORY_W && mouseY >= contentY && mouseY <= contentY + contentH) {
            int idx = (int) ((mouseY - contentY) / ROW_H);
            ModuleCategory[] cats = ModuleCategory.values();
            if (idx >= 0 && idx < cats.length) {
                selectedCategory = cats[idx];
                selectedModule = null;
                return true;
            }
        }

        int modX = catX + CATEGORY_W + 2;
        if (mouseX >= modX && mouseX <= modX + MODULE_W && mouseY >= contentY && mouseY <= contentY + contentH) {
            List<Module> mods = ModuleManager.INSTANCE.getByCategory(selectedCategory);
            int yCursor = contentY + 2;
            for (Module m : mods) {
                if (mouseY >= yCursor && mouseY <= yCursor + ROW_H) {
                    if (button == 0) {
                        m.toggle();
                    } else if (button == 1) {
                        expanded.put(m, !expanded.getOrDefault(m, false));
                        selectedModule = m;
                    }
                    selectedModule = m;
                    return true;
                }
                yCursor += ROW_H + 1;
            }
        }

        int setX = modX + MODULE_W + 2;
        if (selectedModule != null && mouseX >= setX && mouseX <= setX + 220) {
            int sy = contentY + 6 + RenderUtil.textHeight() * 2 + 8;
            for (Setting<?> s : selectedModule.getSettings()) {
                if (mouseY >= sy - 2 && mouseY <= sy + ROW_H) {
                    handleSettingClick(s, button, mouseX, sy, setX + 6, 220 - 12);
                    return true;
                }
                sy += ROW_H + 4;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (draggingSetting instanceof NumberSetting ns) {
            int totalW = CATEGORY_W + MODULE_W + SETTING_W + 6;
            int rootX = (this.width - totalW) / 2;
            int setX = rootX + 2 + CATEGORY_W + 2 + MODULE_W + 2;
            int barX = setX + 6;
            int barW = 220 - 12;
            float frac = MathUtil.clamp((float) ((mouseX - barX) / barW), 0F, 1F);
            double val = ns.getMin() + (ns.getMax() - ns.getMin()) * frac;
            // snap to step
            double step = ns.getStep();
            val = Math.round(val / step) * step;
            ns.setValue(val);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingSetting = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void handleSettingClick(Setting<?> s, int button, double mouseX, int y, int x, int w) {
        if (s instanceof BooleanSetting bs) {
            bs.toggle();
        } else if (s instanceof ModeSetting ms) {
            if (button == 0) ms.cycle();
        } else if (s instanceof NumberSetting ns) {
            draggingSetting = ns;
        } else if (s instanceof ColorSetting cs) {
            // Cycle some preset colors
            int[] presets = {
                    ColorUtil.argb(255, 255, 255, 255),
                    ColorUtil.argb(255, 255, 80, 80),
                    ColorUtil.argb(255, 80, 220, 120),
                    ColorUtil.argb(255, 80, 130, 255),
                    ColorUtil.argb(255, 230, 200, 60),
                    ColorUtil.argb(255, 200, 80, 230),
            };
            int cur = cs.getValue();
            int idx = 0;
            for (int i = 0; i < presets.length; i++) if (presets[i] == cur) { idx = i + 1; break; }
            cs.setValue(presets[idx % presets.length]);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private boolean isHover(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
