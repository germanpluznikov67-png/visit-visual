package com.visitvisual;

import net.minecraft.client.MinecraftClient;

public class Module {
    public final String name;
    public final String description;
    public boolean enabled;
    /** Для плавной анимации переключателя (0..1). */
    public float anim;

    public Module(String name, String description, boolean enabledByDefault) {
        this.name = name;
        this.description = description;
        this.enabled = enabledByDefault;
        this.anim = enabledByDefault ? 1f : 0f;
    }

    public void toggle() {
        enabled = !enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient mc) {}
}
