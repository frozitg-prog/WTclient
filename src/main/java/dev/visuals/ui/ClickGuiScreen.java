package dev.visuals.ui;

import dev.visuals.module.Category;
import dev.visuals.module.Module;
import dev.visuals.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ClickGuiScreen extends Screen {
    private static final int BG = 0xE90A1020;
    private static final int PANEL = 0xF0111B31;
    private static final int PANEL_2 = 0xF0162440;
    private static final int TEXT = 0xFFF2F6FF;
    private static final int MUTED = 0xFF8998B7;
    private static final int BLUE = 0xFF4D83FF;
    private static final int CYAN = 0xFF67D5FF;

    private Category selected = Category.MISC;
    private String search = "";
    private int scroll;
    private Module settingsModule;
    private Module bindingModule;
    private int listX, listY, listW, listH;
    private int searchY;
    private float animationTime;

    public ClickGuiScreen() {
        super(Component.literal("Visuals Client"));
    }

    @Override
    protected void init() {
        listX = Math.max(150, width / 2 - 110);
        listY = Math.max(72, height / 2 - 105);
        listW = Math.min(390, width - listX - 28);
        listH = Math.min(250, height - listY - 75);
        searchY = listY + listH + 12;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        animationTime += delta;
        g.fill(0, 0, width, height, 0x99030A16);

        int panelW = Math.min(620, width - 36);
        int panelH = Math.min(390, height - 32);
        int x = (width - panelW) / 2;
        int y = (height - panelH) / 2;

        int pulse = (int) (Math.sin(animationTime * 0.045f) * 18);
        int accent = 0xFF000000 | ((77 + pulse) << 16) | ((131 - pulse / 2) << 8) | 255;
        UiRender2D.glow(g, x, y, panelW, panelH, 14, 0xFF376DFF);
        UiRender2D.verticalGradient(g, x, y, panelW, panelH, 12, 0xF014203B, 0xF0081021);
        UiRender2D.roundedRect(g, x, y, 150, panelH, 12, 0xF0111B31);
        UiRender2D.horizontalGradient(g, x + 12, y, panelW - 24, 3, accent, 0xFF9A63FF);
        g.fill(x + 150, y + 3, x + panelW - 12, y + 4, 0xFF24446F);

        g.drawString(font, "VISUALS", x + 18, y + 17, TEXT, false);
        g.drawString(font, "CLIENT", x + 18, y + 30, CYAN, false);
        g.fill(x + 16, y + 49, x + 132, y + 50, 0xFF2A3A59);

        int tabY = y + 65;
        for (Category category : Category.values()) {
            boolean active = selected == category;
            int ty = tabY + category.ordinal() * 38;
            if (active) {
                UiRender2D.glow(g, x + 10, ty - 7, 130, 29, 7, 0xFF4D83FF);
                UiRender2D.verticalGradient(g, x + 10, ty - 7, 130, 29, 7,
                        0xFF294A80, 0xFF182D51);
                UiRender2D.roundedRect(g, x + 10, ty - 7, 3, 29, 2, BLUE);
            }
            g.drawString(font, category.title(), x + 23, ty, active ? TEXT : MUTED, false);
            g.drawString(font, category == Category.MISC ? "✦" : "•",
                    x + 120, ty, active ? CYAN : 0xFF52617E, false);
        }

        int contentX = x + 170;
        int contentY = y + 22;
        g.drawString(font, selected.title(), contentX, contentY, TEXT, false);
        g.drawString(font, "Modules", contentX, contentY + 16, MUTED, false);

        listX = contentX;
        listY = contentY + 38;
        listW = panelW - 190;
        listH = panelH - 112;
        searchY = listY + listH + 12;

        List<Module> visible = filteredModules();
        int rowH = 38;
        int maxScroll = Math.max(0, visible.size() * rowH - listH);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        UiRender2D.roundedRect(g, listX, listY, listW, listH, 9, 0xAA081326);
        g.enableScissor(listX, listY, listX + listW, listY + listH);
        for (int i = 0; i < visible.size(); i++) {
            Module module = visible.get(i);
            int ry = listY + i * rowH - scroll;
            if (ry + rowH < listY || ry > listY + listH) continue;

            boolean hovered = mouseX >= listX + 5 && mouseX <= listX + listW - 5
                    && mouseY >= ry + 3 && mouseY <= ry + 33;
            int cardTop = module.enabled() ? 0xFF254D82 : (hovered ? 0xFF233653 : 0xFF17243B);
            int cardBottom = module.enabled() ? 0xFF172D50 : 0xFF111D31;
            if (module.enabled()) UiRender2D.glow(g, listX + 5, ry + 3, listW - 10, 30, 7, 0xFF3D79FF);
            UiRender2D.verticalGradient(g, listX + 5, ry + 3, listW - 10, 30, 7, cardTop, cardBottom);
            g.drawString(font, module.name(), listX + 14, ry + 8,
                    module.enabled() ? TEXT : 0xFFD6DFF0, false);
            g.drawString(font, ModuleManager.bindName(module.keybind()),
                    listX + 14, ry + 20, MUTED, false);

            int sx = listX + listW - 48;
            int sy = ry + 12;
            UiRender2D.roundedRect(g, sx, sy, 31, 12, 6,
                    module.enabled() ? 0xFF5B91FF : 0xFF3A4964);
            UiRender2D.roundedRect(g, sx + (module.enabled() ? 19 : 2), sy + 2,
                    10, 8, 4, 0xFFF5F8FF);
        }
        g.disableScissor();

        UiRender2D.verticalGradient(g, listX, searchY, listW, 27, 7,
                0xFF1A2B48, 0xFF101A2D);
        UiRender2D.horizontalGradient(g, listX + 8, searchY, listW - 16, 1,
                0xFF4D83FF, 0xFF8A61E8);
        String shownSearch = search.isEmpty() ? "Search modules..." : search;
        g.drawString(font, shownSearch, listX + 10, searchY + 9,
                search.isEmpty() ? MUTED : TEXT, false);

        if (bindingModule != null) {
            drawModal(g, "BINDING", "Press a keyboard key or mouse button", "ESC to cancel");
        } else if (settingsModule != null) {
            drawModal(g, settingsModule.name(), "No settings available yet.", "Right-click another module to close");
        }

        g.drawString(font, "RSHIFT  •  CLOSE", x + panelW - 112, y + panelH - 19, MUTED, false);
    }

    private void drawModal(GuiGraphics g, String title, String line, String hint) {
        int w = 260, h = 88;
        int x = (width - w) / 2, y = (height - h) / 2;
        UiRender2D.glow(g, x, y, w, h, 10, 0xFF4D83FF);
        UiRender2D.verticalGradient(g, x, y, w, h, 10, 0xFF1C3154, 0xFF0D1729);
        UiRender2D.horizontalGradient(g, x + 10, y, w - 20, 2,
                0xFF4D83FF, 0xFF9A63FF);
        g.drawCenteredString(font, title, width / 2, y + 13, TEXT);
        g.drawCenteredString(font, line, width / 2, y + 36, MUTED);
        g.drawCenteredString(font, hint, width / 2, y + 58, CYAN);
    }

    private List<Module> filteredModules() {
        List<Module> result = new ArrayList<>();
        String query = search.toLowerCase(Locale.ROOT);
        for (Module module : ModuleManager.in(selected)) {
            if (module.name().toLowerCase(Locale.ROOT).contains(query)
                    || module.description().toLowerCase(Locale.ROOT).contains(query)) {
                result.add(module);
            }
        }
        return result;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();

        if (bindingModule != null) {
            bindingModule.setKeybind(-100 - button);
            bindingModule = null;
            return true;
        }

        int panelW = Math.min(620, width - 36);
        int x = (width - panelW) / 2;
        int y = (height - Math.min(390, height - 32)) / 2;

        if (mouseX >= x && mouseX <= x + 150 && mouseY >= y + 58 && mouseY <= y + 58 + 5 * 38) {
            int index = (int) ((mouseY - (y + 58)) / 38);
            if (index >= 0 && index < Category.values().length) {
                selected = Category.values()[index];
                scroll = 0;
                settingsModule = null;
                return true;
            }
        }

        if (mouseX >= listX && mouseX <= listX + listW && mouseY >= listY && mouseY <= listY + listH) {
            int index = (int) ((mouseY - listY + scroll) / 38);
            List<Module> modules = filteredModules();
            if (index >= 0 && index < modules.size()) {
                Module module = modules.get(index);
                if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) module.toggle();
                else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) settingsModule = module;
                else if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) bindingModule = module;
                return true;
            }
        }

        if (mouseX >= listX && mouseX <= listX + listW && mouseY >= searchY && mouseY <= searchY + 27) {
            return true;
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= listX && mouseX <= listX + listW && mouseY >= listY && mouseY <= listY + listH) {
            scroll -= (int) (verticalAmount * 24);
            int max = Math.max(0, filteredModules().size() * 38 - listH);
            scroll = Math.max(0, Math.min(scroll, max));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (bindingModule != null) return true;
        int codePoint = event.codepoint();
        if (!Character.isISOControl(codePoint)) {
            search += new String(Character.toChars(codePoint));
            scroll = 0;
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) bindingModule.setKeybind(-1);
            else bindingModule.setKeybind(keyCode);
            bindingModule = null;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            onClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
