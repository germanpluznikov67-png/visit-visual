package com.visitvisual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class VisualScreen extends Screen {
    private static final int PANEL_W = 260;
    private static final int ROW_H = 24;
    private static final int ROW_GAP = 4;

    public VisualScreen() {
        super(Text.literal("Visit Visual"));
    }

    private int panelH() {
        return 46 + ModuleManager.MODULES.size() * (ROW_H + ROW_GAP) + 8;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Размытие мира за меню — настоящий «стеклянный» фон (зависит от настройки Menu Background Blur)
        super.render(ctx, mouseX, mouseY, delta);

        int ph = panelH();
        int x = (width - PANEL_W) / 2;
        int y = (height - ph) / 2;

        RenderUtil.glass(ctx, x, y, PANEL_W, ph, 14);

        ctx.drawText(textRenderer, "Visit", x + 16, y + 14, RenderUtil.ACCENT, false);
        ctx.drawText(textRenderer, " Visual", x + 16 + textRenderer.getWidth("Visit"), y + 14, RenderUtil.WHITE, false);
        String hint = "Right Shift - close";
        ctx.drawText(textRenderer, hint, x + PANEL_W - 16 - textRenderer.getWidth(hint), y + 14, 0xFF9AA0BC, false);

        List<Module> mods = ModuleManager.MODULES;
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int rx = x + 10;
            int ry = y + 38 + i * (ROW_H + ROW_GAP);
            int rw = PANEL_W - 20;
            boolean hover = mouseX >= rx && mouseX < rx + rw && mouseY >= ry && mouseY < ry + ROW_H;

            m.anim += ((m.enabled ? 1f : 0f) - m.anim) * 0.25f;

            int base = hover ? 0x30FFFFFF : 0x18FFFFFF;
            RenderUtil.rect(ctx, rx, ry, rw, ROW_H, 9, base, base & 0x00FFFFFF | 0x0C000000);
            RenderUtil.outline(ctx, rx, ry, rw, ROW_H, 9, 0x22FFFFFF);

            ctx.drawText(textRenderer, m.name, rx + 10, ry + 4, RenderUtil.WHITE, false);
            ctx.drawText(textRenderer, m.description, rx + 10, ry + 14, 0xFF9AA0BC, false);

            // Переключатель
            int tw = 26, th = 12;
            int tx = rx + rw - tw - 10;
            int ty = ry + (ROW_H - th) / 2;
            int track = RenderUtil.lerp(0x66404660, 0xFF8F7BFF, m.anim);
            RenderUtil.rect(ctx, tx, ty, tw, th, 6, track);
            int knobX = tx + 2 + (int) ((tw - th) * m.anim);
            RenderUtil.rect(ctx, knobX, ty + 2, th - 4, th - 4, 4, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int x = (width - PANEL_W) / 2;
            int y = (height - panelH()) / 2;
            List<Module> mods = ModuleManager.MODULES;
            for (int i = 0; i < mods.size(); i++) {
                int rx = x + 10;
                int ry = y + 38 + i * (ROW_H + ROW_GAP);
                int rw = PANEL_W - 20;
                if (mouseX >= rx && mouseX < rx + rw && mouseY >= ry && mouseY < ry + ROW_H) {
                    mods.get(i).toggle();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
