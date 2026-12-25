package dev.visuals.ui;

import net.minecraft.client.gui.GuiGraphics;

public final class UiRender2D {
    private UiRender2D() {}

    public static void roundedRect(GuiGraphics g, int x, int y, int width, int height, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        for (int row = 0; row < height; row++) {
            int inset = 0;
            if (r > 0 && row < r) {
                double dy = r - row - 0.5;
                inset = r - (int) Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            } else if (r > 0 && row >= height - r) {
                double dy = row - (height - r) + 0.5;
                inset = r - (int) Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            }
            if (width - inset * 2 > 0) g.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }

    public static void verticalGradient(GuiGraphics g, int x, int y, int width, int height,
                                        int radius, int top, int bottom) {
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        for (int row = 0; row < height; row++) {
            int inset = 0;
            if (r > 0 && row < r) {
                double dy = r - row - 0.5;
                inset = r - (int) Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            } else if (r > 0 && row >= height - r) {
                double dy = row - (height - r) + 0.5;
                inset = r - (int) Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            }
            if (width - inset * 2 > 0) {
                float t = height <= 1 ? 0 : row / (float) (height - 1);
                g.fill(x + inset, y + row, x + width - inset, y + row + 1, mix(top, bottom, t));
            }
        }
    }

    public static void horizontalGradient(GuiGraphics g, int x, int y, int width, int height,
                                           int left, int right) {
        for (int col = 0; col < width; col += 2) {
            float t = width <= 1 ? 0 : col / (float) (width - 1);
            g.fill(x + col, y, Math.min(x + width, x + col + 2), y + height, mix(left, right, t));
        }
    }

    public static void glow(GuiGraphics g, int x, int y, int width, int height, int radius, int color) {
        for (int layer = 4; layer >= 1; layer--) {
            int alpha = Math.max(2, 15 - layer * 3);
            int glowColor = (alpha << 24) | (color & 0x00FFFFFF);
            roundedRect(g, x - layer * 2, y - layer * 2,
                    width + layer * 4, height + layer * 4, radius + layer * 2, glowColor);
        }
    }

    private static int mix(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int aa = (a >>> 24) & 255, ar = (a >>> 16) & 255, ag = (a >>> 8) & 255, ab = a & 255;
        int ba = (b >>> 24) & 255, br = (b >>> 16) & 255, bg = (b >>> 8) & 255, bb = b & 255;
        int alpha = Math.round(aa + (ba - aa) * t);
        int red = Math.round(ar + (br - ar) * t);
        int green = Math.round(ag + (bg - ag) * t);
        int blue = Math.round(ab + (bb - ab) * t);
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }
}
