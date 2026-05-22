package dev.pulse.visuals.ui;

import dev.pulse.visuals.PulseVisuals;
import dev.pulse.visuals.util.ColorUtil;
import dev.pulse.visuals.util.RenderUtil;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class PulseTitleScreen extends Screen {

    private long openedAt;

    public PulseTitleScreen() {
        super(Text.literal(PulseVisuals.NAME));
    }

    @Override
    protected void init() {
        super.init();
        openedAt = System.currentTimeMillis();

        int btnW = 200;
        int btnH = 20;
        int cx = this.width / 2 - btnW / 2;
        int cy = this.height / 2 - 20;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Singleplayer"),
                b -> this.client.setScreen(new SelectWorldScreen(this))
        ).dimensions(cx, cy, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Multiplayer"),
                b -> this.client.setScreen(new MultiplayerScreen(this))
        ).dimensions(cx, cy + 24, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Options"),
                b -> this.client.setScreen(new OptionsScreen(this, this.client.options))
        ).dimensions(cx, cy + 48, btnW / 2 - 2, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Quit"),
                b -> this.client.scheduleStop()
        ).dimensions(cx + btnW / 2 + 2, cy + 48, btnW / 2 - 2, btnH).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // dark gradient backdrop
        ctx.fillGradient(0, 0, this.width, this.height,
                ColorUtil.argb(255, 12, 12, 22),
                ColorUtil.argb(255, 4, 4, 10));

        // animated grid lines
        long elapsed = System.currentTimeMillis() - openedAt;
        int spacing = 24;
        int offset = (int) ((elapsed / 60L) % spacing);
        int gridColor = ColorUtil.argb(40, 80, 80, 130);
        for (int x = offset; x < this.width; x += spacing) {
            ctx.fill(x, 0, x + 1, this.height, gridColor);
        }
        for (int y = offset; y < this.height; y += spacing) {
            ctx.fill(0, y, this.width, y + 1, gridColor);
        }

        // pulse glow
        float pulse = (float) (0.5 + 0.5 * Math.sin(elapsed / 700.0));
        int glow = ColorUtil.argb((int) (90 + 40 * pulse), 90, 50, 200);
        RenderUtil.rect(ctx, this.width / 2 - 200, this.height / 2 - 110, 400, 80, glow);

        // logo
        int accent = ColorUtil.rainbow(0, 0.5F, 1.0F);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(this.width / 2.0, this.height / 2.0 - 80, 0);
        ctx.getMatrices().scale(3.5F, 3.5F, 1.0F);
        RenderUtil.drawCenteredText(ctx, "PULSE", 0, -8, accent, true);
        ctx.getMatrices().pop();

        ctx.getMatrices().push();
        ctx.getMatrices().translate(this.width / 2.0, this.height / 2.0 - 58, 0);
        ctx.getMatrices().scale(1.4F, 1.4F, 1.0F);
        RenderUtil.drawCenteredText(ctx, "VISUALS", 0, 0, 0xFFEFEFFF, true);
        ctx.getMatrices().pop();

        super.render(ctx, mouseX, mouseY, delta);

        // footer
        String version = "Minecraft " + SharedConstants.getGameVersion().getName();
        RenderUtil.drawText(ctx, version, 4, this.height - 12, 0xFF888888, true);
        RenderUtil.drawRightText(ctx, "Pulse Visuals v" + PulseVisuals.VERSION,
                this.width - 4, this.height - 12, 0xFF888888, true);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
