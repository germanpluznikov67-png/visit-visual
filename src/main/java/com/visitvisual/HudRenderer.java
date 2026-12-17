package com.visitvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HudRenderer {
    private static float shownHealth = 0f;

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        // Не рисуем поверх нашего же меню
        if (mc.currentScreen instanceof VisualScreen) return;

        TextRenderer tr = mc.textRenderer;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();

        if (ModuleManager.WATERMARK.enabled) watermark(ctx, tr, mc);
        if (ModuleManager.MODULE_LIST.enabled) moduleList(ctx, tr, sw);
        if (ModuleManager.INFO.enabled) info(ctx, tr, mc, sw, sh);
        if (ModuleManager.TARGET_HUD.enabled) targetHud(ctx, tr, mc, sw, sh);
    }

    private static void watermark(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        String visit = "Visit";
        String visual = " Visual";
        String fps = "  |  " + mc.getCurrentFps() + " fps";
        int w = tr.getWidth(visit + visual + fps) + 16;
        int x = 6, y = 6, h = 18;
        RenderUtil.glass(ctx, x, y, w, h, 7);
        int tx = x + 8, ty = y + 5;
        ctx.drawText(tr, visit, tx, ty, RenderUtil.ACCENT, false);
        tx += tr.getWidth(visit);
        ctx.drawText(tr, visual, tx, ty, RenderUtil.WHITE, false);
        tx += tr.getWidth(visual);
        ctx.drawText(tr, fps, tx, ty, 0xFFB8BED6, false);
    }

    private static void moduleList(DrawContext ctx, TextRenderer tr, int sw) {
        List<Module> on = new ArrayList<>();
        for (Module m : ModuleManager.MODULES) {
            if (m.enabled && m != ModuleManager.WATERMARK) on.add(m);
        }
        on.sort(Comparator.comparingInt((Module m) -> tr.getWidth(m.name)).reversed());
        int y = 6;
        for (Module m : on) {
            int w = tr.getWidth(m.name) + 14;
            int x = sw - 6 - w;
            RenderUtil.glass(ctx, x, y, w, 15, 6);
            ctx.drawText(tr, m.name, x + 7, y + 4, RenderUtil.WHITE, false);
            y += 18;
        }
    }

    private static void info(DrawContext ctx, TextRenderer tr, MinecraftClient mc, int sw, int sh) {
        String l1 = "XYZ  " + mc.player.getBlockX() + "  " + mc.player.getBlockY() + "  " + mc.player.getBlockZ();
        int w = tr.getWidth(l1) + 16;
        int h = 18;
        int x = sw - w - 6, y = sh - h - 6;
        RenderUtil.glass(ctx, x, y, w, h, 7);
        ctx.drawText(tr, l1, x + 8, y + 5, RenderUtil.WHITE, false);
    }

    private static void targetHud(DrawContext ctx, TextRenderer tr, MinecraftClient mc, int sw, int sh) {
        Entity t = mc.targetedEntity;
        if (!(t instanceof LivingEntity le) || !le.isAlive()) return;

        String name = le.getName().getString();
        int w = Math.max(110, tr.getWidth(name) + 20);
        int h = 34;
        int x = sw / 2 + 24, y = sh / 2 + 16;

        float max = Math.max(1f, le.getMaxHealth());
        float ratio = Math.max(0f, Math.min(1f, le.getHealth() / max));
        shownHealth += (ratio - shownHealth) * 0.15f;

        RenderUtil.glass(ctx, x, y, w, h, 8);
        ctx.drawText(tr, name, x + 10, y + 7, RenderUtil.WHITE, false);

        int bx = x + 10, by = y + 21, bw = w - 20, bh = 6;
        RenderUtil.rect(ctx, bx, by, bw, bh, 3, 0x66000000);
        int fill = Math.max(bh, (int) (bw * shownHealth));
        int green = 0xFF55E08A, red = 0xFFFF5C7A;
        RenderUtil.rect(ctx, bx, by, fill, bh, 3,
                RenderUtil.lerp(red, green, shownHealth),
                RenderUtil.lerp(red, green, shownHealth) & 0xFFCCCCCC | 0xFF000000);
    }
}
