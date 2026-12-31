package com.breakinblocks.kindredspirits.client.screen;

import com.breakinblocks.kindredspirits.config.KindredConfig;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

final class KindredSurface {
    static final int INK = 0xEB171528;
    static final int PANEL = 0xF228243E;
    static final int CARD = 0xF536304B;
    static final int STAGE = 0xFF24203D;
    static final int LINE = 0xFF655679;
    static final int ACCENT = 0xFFD8ABFF;
    static final int HIGHLIGHT = 0xFF9DE4DF;
    static final int TEXT = 0xFFF7EDFF;
    static final int RADIUS = 9;
    private static final int HOVER_MILLIS = 120;
    private static final int REVEAL_MILLIS = 252;

    private KindredSurface() {}

    static final class Hover {
        private float start;
        private float target;
        private long changedAt;

        float amount(boolean emphasized) {
            long now = Util.getMillis();
            float next = emphasized ? 1f : 0f;
            if (KindredConfig.CLIENT.reduceInterfaceMotion.get()) {
                start = target = next;
                return next;
            }
            float remaining = 1f - Math.clamp((now - changedAt) / (float) HOVER_MILLIS, 0f, 1f);
            float current = Mth.lerp(remaining * remaining, target, start);
            if (target != next) {
                start = current;
                target = next;
                changedAt = now;
            }
            return current;
        }
    }

    static int revealInset(long selectedAt) {
        if (KindredConfig.CLIENT.reduceInterfaceMotion.get()) return 0;
        float remaining = 1f - Math.clamp((Util.getMillis() - selectedAt) / (float) REVEAL_MILLIS, 0f, 1f);
        return Math.round(10f * remaining * remaining * (2.70158f * remaining - 1.70158f));
    }

    static Button button(int x, int y, int width, int height, Component title, Button.OnPress action, boolean primary) {
        return new Button(x, y, width, height, title, action, narration -> narration.get()) {
            private final Hover hover = new Hover();

            @Override
            protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
                float heat = hover.amount(active && (isHovered() || isFocused()));
                int base = active ? (primary ? HIGHLIGHT : CARD) : PANEL;
                int edge = active && isFocused() ? ACCENT : LINE;
                panel(
                        g,
                        getX(),
                        getY(),
                        getRight(),
                        getBottom(),
                        edge,
                        FastColor.ARGB32.lerp(heat * 0.22f, base, TEXT),
                        RADIUS,
                        false);
                var font = Minecraft.getInstance().font;
                int foreground = !active ? FastColor.ARGB32.lerp(0.58f, CARD, TEXT) : primary ? 0xFF17242A : TEXT;
                int available = Math.max(1, getWidth() - 4);
                int labelWidth = font.width(getMessage());
                if (labelWidth > available) {
                    float scale = available / (float) labelWidth;
                    g.pose().pushPose();
                    g.pose().translate(getX() + getWidth() / 2f, getY() + getHeight() / 2f, 0);
                    g.pose().scale(scale, scale, 1);
                    g.drawString(font, getMessage(), -labelWidth / 2, -font.lineHeight / 2, foreground, false);
                    g.pose().popPose();
                    return;
                }
                int labelX = getX() + (getWidth() - labelWidth) / 2;
                int labelY = getY() + (getHeight() - font.lineHeight + 1) / 2;
                g.drawString(font, getMessage(), labelX, labelY, foreground, false);
            }
        };
    }

    static void panel(
            GuiGraphics g,
            int left,
            int top,
            int right,
            int bottom,
            int border,
            int fill,
            int radius,
            boolean elevated) {
        if (right <= left || bottom <= top) return;
        int unit = Math.max(1, (int) Minecraft.getInstance().getWindow().getGuiScale());
        g.pose().pushPose();
        g.pose().scale(1f / unit, 1f / unit, 1);
        if (elevated) {
            for (int blur = 3; blur > 0; blur--) {
                roundedFill(
                        g,
                        (left - blur) * unit,
                        (top + 2 - blur) * unit,
                        (right + blur) * unit,
                        (bottom + 2 + blur) * unit,
                        (radius + blur) * unit,
                        0x0E000000,
                        0x0E000000);
            }
            roundedFill(
                    g,
                    left * unit,
                    (top + 2) * unit,
                    right * unit,
                    (bottom + 2) * unit,
                    radius * unit,
                    0x48000000,
                    0x48000000);
        }
        // Draw the translucent fill and its border separately so the world stays visible through the glass.
        int light = FastColor.ARGB32.lerp(0.13f, fill, HIGHLIGHT);
        roundedFill(g, left * unit, top * unit, right * unit, bottom * unit, radius * unit, light, fill);
        int w = (right - left) * unit, h = (bottom - top) * unit;
        int r = Math.min(radius * unit, Math.min(w, h) / 2);
        for (int row = 0; row < h; ) {
            int outer = inset(row, h, r), end = row + 1;
            if (row >= r && row < h - r) end = h - r;
            int inner = row < unit || row >= h - unit
                    ? w / 2 + w % 2
                    : unit + inset(row - unit, h - 2 * unit, Math.max(0, r - unit));
            int y = top * unit + row, yEnd = top * unit + end;
            if (inner * 2 >= w) g.fill(left * unit + outer, y, right * unit - outer, yEnd, border);
            else {
                g.fill(left * unit + outer, y, left * unit + inner, yEnd, border);
                g.fill(right * unit - inner, y, right * unit - outer, yEnd, border);
            }
            row = end;
        }
        g.pose().popPose();
    }

    private static void roundedFill(
            GuiGraphics g, int left, int top, int right, int bottom, int radius, int from, int to) {
        int h = bottom - top;
        int r = Math.min(radius, Math.min(right - left, h) / 2);
        for (int row = 0; row < h; ) {
            int edge = inset(row, h, r);
            // The flat middle is one gradient. Only the corners need individual pixel rows.
            int end = row >= r && row < h - r ? h - r : row + 1;
            g.fillGradient(
                    left + edge,
                    top + row,
                    right - edge,
                    top + end,
                    FastColor.ARGB32.lerp((float) row / h, from, to),
                    FastColor.ARGB32.lerp((float) end / h, from, to));
            row = end;
        }
    }

    private static int inset(int row, int height, int radius) {
        int fromEdge = Math.min(row, height - 1 - row);
        if (fromEdge >= radius) return 0;
        double dy = radius - fromEdge - 0.5;
        return (int) Math.round(radius - Math.sqrt(radius * (double) radius - dy * dy));
    }
}
