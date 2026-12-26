package ru.tablo;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Меню в стиле liquid glass: размытие игры и полупрозрачное «стекло» с бликами. */
public class TabloScreen extends Screen {
    private static final Style INTER = Style.EMPTY.withFont(
        new FontDescription.Resource(Identifier.fromNamespaceAndPath("tablo", "inter")));
    private static final int W = 230, H = 202;

    private record Hit(int x, int y, int w, int h, Runnable action) {}
    private final List<Hit> hits = new ArrayList<>();

    public TabloScreen() {
        super(Component.literal("Табло"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        hits.clear();
        Config c = TabloMod.config;
        // Панель слева от центра, чтобы было видно табло справа
        int left = Math.max(8, width / 2 - W / 2 - 40);
        int top = Math.max(4, (height - H) / 2);

        glass(g, left, top, W, H, 14, 0x38FFFFFF);
        label(g, "Настройка табло", left + 14, top + 12, 0xFFFFFFFF);

        int y = top + 30;
        stepper(g, left, y, "Размер", c.size + "%", mouseX, mouseY,
            () -> c.size = Math.max(30, c.size - 5), () -> c.size = Math.min(200, c.size + 5));
        stepper(g, left, y += 23, "Фон", c.background + "%", mouseX, mouseY,
            () -> c.background = Math.max(0, c.background - 10), () -> c.background = Math.min(100, c.background + 10));
        stepper(g, left, y += 23, "Влево / вправо", String.valueOf(c.x), mouseX, mouseY,
            () -> c.x -= 5, () -> c.x += 5);
        stepper(g, left, y += 23, "Вверх / вниз", String.valueOf(c.y), mouseX, mouseY,
            () -> c.y -= 5, () -> c.y += 5);
        toggle(g, left, y += 23, "Цифры", c.numbers, () -> c.numbers = !c.numbers);
        toggle(g, left, y += 23, "Показывать табло", c.visible, () -> c.visible = !c.visible);
        button(g, left + 14, y + 25, W - 28, "Сбросить", mouseX, mouseY, () -> TabloMod.config = new Config());
    }

    private void stepper(GuiGraphicsExtractor g, int left, int y, String name, String value,
                         int mouseX, int mouseY, Runnable minus, Runnable plus) {
        label(g, name, left + 14, y + 5, 0xFFFFFFFF);
        button(g, left + W - 98, y, 20, "−", mouseX, mouseY, minus);
        centered(g, value, left + W - 56, y + 5);
        button(g, left + W - 34, y, 20, "+", mouseX, mouseY, plus);
    }

    private void toggle(GuiGraphicsExtractor g, int left, int y, String name, boolean on, Runnable action) {
        label(g, name, left + 14, y + 5, 0xFFFFFFFF);
        int x = left + W - 48;
        glass(g, x, y + 1, 34, 18, 9, on ? 0xE634C759 : 0x55787880);
        glass(g, on ? x + 18 : x + 2, y + 3, 14, 14, 7, 0xFFFFFFFF);
        hits.add(new Hit(x, y + 1, 34, 18, action));
    }

    private void button(GuiGraphicsExtractor g, int x, int y, int w, String text,
                        int mouseX, int mouseY, Runnable action) {
        boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 18;
        glass(g, x, y, w, 18, 9, hover ? 0x70FFFFFF : 0x38FFFFFF);
        centered(g, text, x + w / 2, y + 5);
        hits.add(new Hit(x, y, w, 18, action));
    }

    /** Прямоугольник со скруглёнными углами, верхним бликом и светлой кромкой. */
    private static void glass(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        for (int row = 0; row < h; row++) {
            int d = Math.min(row, h - 1 - row);
            int inset = 0;
            if (d < r) {
                double dy = r - d - 0.5;
                inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            }
            int x0 = x + inset, x1 = x + w - inset;
            g.fill(x0, y + row, x1, y + row + 1, color);
            if (row < h / 3) g.fill(x0, y + row, x1, y + row + 1, 0x0CFFFFFF);
            if (row == 0 || row == h - 1) {
                g.fill(x0, y + row, x1, y + row + 1, 0x80FFFFFF);
            } else {
                g.fill(x0, y + row, x0 + 1, y + row + 1, 0x60FFFFFF);
                g.fill(x1 - 1, y + row, x1, y + row + 1, 0x40FFFFFF);
            }
        }
    }

    private static Component text(String s) {
        return Component.literal(s).withStyle(INTER);
    }

    private void label(GuiGraphicsExtractor g, String s, int x, int y, int color) {
        g.text(font, text(s), x, y, color, false);
    }

    private void centered(GuiGraphicsExtractor g, String s, int cx, int y) {
        Component t = text(s);
        g.text(font, t, cx - font.width(t) / 2, y, 0xFFFFFFFF, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) {
            for (Hit hit : hits) {
                if (event.x() >= hit.x() && event.x() < hit.x() + hit.w()
                        && event.y() >= hit.y() && event.y() < hit.y() + hit.h()) {
                    hit.action().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void removed() {
        TabloMod.config.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
