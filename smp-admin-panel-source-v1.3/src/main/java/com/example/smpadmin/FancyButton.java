package com.example.smpadmin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Flat button with a coloured accent that lights up on hover. */
public class FancyButton extends AbstractWidget {
    private final int accent;
    private final Runnable action;
    private final boolean selected;

    public FancyButton(int x, int y, int w, int h, String label, int accent, boolean selected, Runnable action) {
        super(x, y, w, h, Component.literal(label));
        this.accent = accent;
        this.selected = selected;
        this.action = action;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        boolean lit = selected || isHovered();
        int x = getX(), y = getY(), r = x + getWidth(), b = y + getHeight();
        int rgb = accent & 0xFFFFFF;
        g.fill(x, y, r, b, lit ? accent : 0x90000000 | rgb);
        g.fillGradient(x + 1, y + 1, r - 1, b - 1,
                lit ? 0xD0000000 | rgb : 0xFF22263A,
                lit ? 0x70000000 | rgb : 0xFF151826);
        g.fill(x + 1, b - 3, r - 1, b - 1, accent);
        var font = Minecraft.getInstance().font;
        String text = font.plainSubstrByWidth(getMessage().getString(), getWidth() - 4);
        g.drawCenteredString(font, text, x + getWidth() / 2, y + (getHeight() - 9) / 2, 0xFFFFFFFF);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        action.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
