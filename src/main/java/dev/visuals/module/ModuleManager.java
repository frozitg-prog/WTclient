package dev.visuals.module;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static final boolean[] LAST_KEYS = new boolean[GLFW.GLFW_KEY_LAST + 1];
    private static final boolean[] LAST_MOUSE = new boolean[8];

    private ModuleManager() {}

    public static void registerDefaults() {
        if (!MODULES.isEmpty()) return;
        MODULES.add(new AutoSprintModule());
    }

    public static List<Module> all() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<Module> in(Category category) {
        return MODULES.stream().filter(m -> m.category() == category).toList();
    }

    public static void tick(Minecraft client) {
        if (client.getWindow() == null) return;
        long window = client.getWindow().handle();

        for (Module module : MODULES) {
            int bind = module.keybind();
            boolean down = false;

            if (bind >= 0 && bind <= GLFW.GLFW_KEY_LAST) {
                down = GLFW.glfwGetKey(window, bind) == GLFW.GLFW_PRESS;
            } else if (bind <= -100) {
                int button = -100 - bind;
                if (button >= 0 && button < LAST_MOUSE.length) {
                    down = GLFW.glfwGetMouseButton(window, button) == GLFW.GLFW_PRESS;
                }
            }

            module.tick(client, down);
        }
    }

    public static String bindName(int bind) {
        if (bind == -1) return "None";
        if (bind <= -100) {
            int button = -100 - bind;
            return switch (button) {
                case GLFW.GLFW_MOUSE_BUTTON_MIDDLE -> "M3";
                case GLFW.GLFW_MOUSE_BUTTON_4 -> "M4";
                case GLFW.GLFW_MOUSE_BUTTON_5 -> "M5";
                case GLFW.GLFW_MOUSE_BUTTON_LEFT -> "Mouse 1";
                case GLFW.GLFW_MOUSE_BUTTON_RIGHT -> "Mouse 2";
                default -> "Mouse " + (button + 1);
            };
        }
        String name = GLFW.glfwGetKeyName(bind, 0);
        if (name != null) return name.toUpperCase();
        return switch (bind) {
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "L-SHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "R-SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "L-CTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "R-CTRL";
            default -> "KEY " + bind;
        };
    }
}
