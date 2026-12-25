package dev.visuals.module;

import net.minecraft.client.Minecraft;

public final class AutoSprintModule extends Module {
    public AutoSprintModule() {
        super("Auto Sprint", "Automatically keeps sprint enabled while moving.", Category.MISC);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player != null && client.player.input != null) {
            client.player.setSprinting(true);
        }
    }
}
