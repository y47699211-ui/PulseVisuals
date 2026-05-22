package dev.pulse.visuals.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public final class RenderUtil {
    private RenderUtil() {}

    public static TextRenderer font() {
        return MinecraftClient.getInstance().textRenderer;
    }

    /** Filled rectangle (RGB, with explicit alpha argument). */
    public static void rect(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + h, color);
    }

    /** 1-pixel thick outline. */
    public static void outline(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);             // top
        ctx.fill(x, y + h - 1, x + w, y + h, color);     // bottom
        ctx.fill(x, y, x + 1, y + h, color);             // left
        ctx.fill(x + w - 1, y, x + w, y + h, color);     // right
    }

    /** Rectangle with outline; useful for HUD blocks / GUI panels. */
    public static void rectOutlined(DrawContext ctx, int x, int y, int w, int h, int fill, int outlineColor) {
        rect(ctx, x, y, w, h, fill);
        outline(ctx, x, y, w, h, outlineColor);
    }

    /** Two-stop vertical gradient. */
    public static void gradientV(DrawContext ctx, int x, int y, int w, int h, int top, int bot) {
        ctx.fillGradient(x, y, x + w, y + h, top, bot);
    }

    public static int textWidth(String text) {
        return font().getWidth(text);
    }

    public static int textHeight() {
        return font().fontHeight;
    }

    public static void drawText(DrawContext ctx, String text, int x, int y, int color, boolean shadow) {
        ctx.drawText(font(), text, x, y, color, shadow);
    }

    public static void drawCenteredText(DrawContext ctx, String text, int cx, int y, int color, boolean shadow) {
        int w = textWidth(text);
        drawText(ctx, text, cx - w / 2, y, color, shadow);
    }

    /** Right-anchored text. */
    public static void drawRightText(DrawContext ctx, String text, int rightX, int y, int color, boolean shadow) {
        int w = textWidth(text);
        drawText(ctx, text, rightX - w, y, color, shadow);
    }
}
