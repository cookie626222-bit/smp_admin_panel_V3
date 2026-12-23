package com.example.smpadmin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Shared look and helpers for every panel screen. */
public abstract class PanelScreen extends Screen {
    protected static final int BLUE = 0xFF3B82F6;
    protected static final int GREEN = 0xFF22C55E;
    protected static final int RED = 0xFFEF4444;
    protected static final int GOLD = 0xFFF59E0B;
    protected static final int PURPLE = 0xFFA855F7;
    protected static final int GREY = 0xFF94A3B8;
    protected static final int W = 260, H = 236;

    protected final Screen parent;
    protected int left, top;
    protected String status = "";
    private String pending = "";

    protected PanelScreen(String title, Screen parent) {
        super(Component.literal(title));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = width / 2 - W / 2;
        top = height / 2 - H / 2;
        button("X", W - 20, 3, 16, 14, RED, this::onClose);
        layout();
    }

    protected abstract void layout();

    protected void button(String label, int x, int y, int w, int color, Runnable action) {
        button(label, x, y, w, 20, color, action);
    }

    protected void button(String label, int x, int y, int w, int h, int color, Runnable action) {
        addRenderableWidget(new FancyButton(left + x, top + y, w, h, label, color, false, action));
    }

    protected void tab(String label, int x, int y, int w, boolean selected, Runnable action) {
        addRenderableWidget(new FancyButton(left + x, top + y, w, 20, label, PURPLE, selected, action));
    }

    protected EditBox box(EditBox old, String hint, String start, int x, int y, int w, int max) {
        EditBox box = new EditBox(font, left + x, top + y, w, 20, Component.literal(hint));
        box.setMaxLength(max);
        box.setValue(old == null ? start : old.getValue());
        box.setHint(Component.literal(hint));
        return addRenderableWidget(box);
    }

    protected void run(String command) {
        ServerCommands.send(command);
        status = "Sent /" + command;
    }

    /** Runs the command only after the same button is pressed twice. */
    protected void confirm(String command) {
        if (!command.equals(pending)) {
            pending = command;
            status = "Press again to confirm";
            return;
        }
        pending = "";
        run(command);
    }

    protected static boolean validName(String name) {
        return name.matches("[.]?[A-Za-z0-9_]{1,16}");
    }

    protected void label(GuiGraphics g, String text, int x, int y) {
        g.drawString(font, text, left + x, top + y, GREY);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        g.fill(left - 3, top - 3, left + W + 3, top + H + 3, 0x503B82F6);
        g.fill(left - 1, top - 1, left + W + 1, top + H + 1, PURPLE);
        g.fillGradient(left, top, left + W, top + H, 0xFA171A2B, 0xFA0B0C14);
        g.fillGradient(left, top, left + W, top + 19, 0xFF5B3FD6, 0xFF2A2F7A);
        g.fill(left, top + 19, left + W, top + 20, BLUE);
        g.fill(left + 6, top + H - 17, left + W - 6, top + H - 16, 0x40FFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, top + 6, 0xFFFFFFFF);
        g.drawCenteredString(font, font.plainSubstrByWidth(status, W - 10), width / 2, top + H - 12, GREY);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
