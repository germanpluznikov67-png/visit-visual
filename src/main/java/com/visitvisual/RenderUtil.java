package com.visitvisual;

import net.minecraft.client.gui.DrawContext;

/** Скруглённые фигуры и эффект «жидкого стекла» без текстур. */
public final class RenderUtil {
    private RenderUtil() {}

    public static final int ACCENT = 0xFF8F7BFF;
    public static final int WHITE = 0xFFFFFFFF;

    private static int inset(int row, int h, int r) {
        if (r <= 0) return 0;
        int rr;
        if (row < r) rr = row;
        else if (row >= h - r) rr = h - 1 - row;
        else return 0;
        double dy = r - rr - 0.5;
        return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
    }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (int) ((a >>> 24) + ((b >>> 24) - (a >>> 24)) * t);
        int ar = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int ag = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int ab = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return (aa << 24) | (ar << 16) | (ag << 8) | ab;
    }

    public static void rect(DrawContext c, int x, int y, int w, int h, int r, int color) {
        rect(c, x, y, w, h, r, color, color);
    }

    /** Скруглённый прямоугольник с вертикальным градиентом. */
    public static void rect(DrawContext c, int x, int y, int w, int h, int r, int top, int bottom) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < h; i++) {
            int in = inset(i, h, r);
            int col = lerp(top, bottom, h <= 1 ? 0f : i / (float) (h - 1));
            c.fill(x + in, y + i, x + w - in, y + i + 1, col);
        }
    }

    /** Скруглённая рамка толщиной 1 px. */
    public static void outline(DrawContext c, int x, int y, int w, int h, int r, int color) {
        if (w < 3 || h < 3) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < h; i++) {
            int out = inset(i, h, r);
            if (i == 0 || i == h - 1) {
                c.fill(x + out, y + i, x + w - out, y + i + 1, color);
                continue;
            }
            int inner = inset(i - 1, h - 2, Math.max(0, r - 1)) + 1;
            int le = Math.max(inner, out + 1);
            c.fill(x + out, y + i, x + le, y + i + 1, color);
            c.fill(x + w - le, y + i, x + w - out, y + i + 1, color);
        }
    }

    /** Панель «жидкое стекло»: полупрозрачный градиент + блик сверху + светлая рамка. */
    public static void glass(DrawContext c, int x, int y, int w, int h, int r) {
        rect(c, x, y, w, h, r, 0x8C2A3358, 0x80121628);
        rect(c, x + 1, y + 1, w - 2, Math.max(2, h / 2), Math.max(0, r - 1), 0x24FFFFFF, 0x05FFFFFF);
        outline(c, x, y, w, h, r, 0x58FFFFFF);
    }
}
