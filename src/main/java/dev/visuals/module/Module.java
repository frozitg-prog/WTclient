package dev.visuals.module;

import net.minecraft.client.Minecraft;

public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;
    // -1 = no bind; >= 0 = GLFW keyboard key; <= -100 = encoded mouse button.
    private int keybind = -1;
    private boolean wasDown;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public final String name() { return name; }
    public final String description() { return description; }
    public final Category category() { return category; }
    public final boolean enabled() { return enabled; }
    public final int keybind() { return keybind; }

    public final void setKeybind(int keybind) {
        this.keybind = keybind;
        this.wasDown = false;
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable();
        else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(Minecraft client) {}

    public final void tick(Minecraft client, boolean bindDown) {
        if (keybind != -1) {
            if (bindDown && !wasDown) toggle();
            wasDown = bindDown;
        } else {
            wasDown = false;
        }
        if (enabled) onTick(client);
    }
}
