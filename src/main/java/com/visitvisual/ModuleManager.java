package com.visitvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<>();

    public static Module WATERMARK, MODULE_LIST, INFO, TARGET_HUD, FULLBRIGHT, ZOOM;

    public static void init() {
        WATERMARK   = add(new Module("Watermark", "Visit Visual logo + FPS", true));
        MODULE_LIST = add(new Module("Module List", "List of enabled modules", true));
        INFO        = add(new Module("Info", "Coordinates panel", true));
        TARGET_HUD  = add(new Module("Target HUD", "Health of the entity you look at", true));

        FULLBRIGHT = add(new Module("Fullbright", "See clearly in the dark", false) {
            @Override public void onTick(MinecraftClient mc) {
                if (mc.player == null) return;
                StatusEffectInstance cur = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
                if (cur == null || cur.getDuration() < 300) {
                    mc.player.addStatusEffect(new StatusEffectInstance(
                            StatusEffects.NIGHT_VISION, 1200, 0, false, false, false));
                }
            }
            @Override public void onDisable() {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
        });

        ZOOM = add(new Module("Zoom", "Narrow FOV (toggle)", false) {
            private int saved = 70;
            @Override public void onEnable() {
                MinecraftClient mc = MinecraftClient.getInstance();
                saved = mc.options.getFov().getValue();
                mc.options.getFov().setValue(30);
            }
            @Override public void onDisable() {
                MinecraftClient.getInstance().options.getFov().setValue(saved);
            }
        });
    }

    private static Module add(Module m) {
        MODULES.add(m);
        return m;
    }
}
