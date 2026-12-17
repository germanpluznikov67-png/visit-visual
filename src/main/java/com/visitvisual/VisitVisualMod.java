package com.visitvisual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class VisitVisualMod implements ClientModInitializer {
    public static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visitvisual.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.visitvisual"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new VisualScreen());
            }
            for (Module m : ModuleManager.MODULES) {
                if (m.enabled) m.onTick(mc);
            }
        });

        HudRenderCallback.EVENT.register(HudRenderer::render);

        // Вернуть настройки (FOV и т.п.) при выходе из игры
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            for (Module m : ModuleManager.MODULES) {
                if (m.enabled) m.onDisable();
            }
        });
    }
}
