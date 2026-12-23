package com.example.smpadmin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** Shows a message on every player's screen. */
public class AnnounceScreen extends PanelScreen {
    private static final String[] COLORS = {"gold", "red", "green", "aqua", "light_purple", "white"};
    private static final int[] SHADES = {0xFFFFAA00, 0xFFFF5555, 0xFF55FF55, 0xFF55FFFF, 0xFFFF55FF, 0xFFFFFFFF};
    private EditBox message;
    private int color = 0;

    public AnnounceScreen(Screen parent) {
        super("Announce", parent);
        status = "Everyone online will see this";
    }

    @Override
    protected void layout() {
        message = box(message, "Type your announcement", "", 10, 38, 240, 150);
        for (int i = 0; i < COLORS.length; i++) {
            int index = i;
            addRenderableWidget(new FancyButton(left + 10 + i * 41, top + 74, 35, 16, "",
                    SHADES[i], color == i, () -> { color = index; rebuildWidgets(); }));
        }
        button("Big title", 10, 150, 117, GOLD, () -> title("title"));
        button("Subtitle", 133, 150, 117, GOLD, () -> title("subtitle"));
        button("Above hotbar", 10, 176, 117, BLUE, () -> title("actionbar"));
        button("Chat", 133, 176, 117, BLUE, this::chat);
        button("Back", 92, 198, 76, GREY, this::onClose);
    }

    private String text() {
        String text = message.getValue().trim();
        if (text.isEmpty()) status = "Type a message first";
        return text;
    }

    private void title(String where) {
        String text = text();
        if (text.isEmpty()) return;
        if (!ServerCommands.has("title")) {
            status = "You don't have permission for /title";
            return;
        }
        String escaped = text.replace("\\", "\\\\").replace("\"", "\\\"");
        String json = "{\"text\":\"" + escaped + "\",\"color\":\"" + COLORS[color] + "\",\"bold\":true}";
        // A subtitle only appears together with a title, so send an empty one.
        if (where.equals("subtitle")) {
            ServerCommands.send("title @a subtitle " + json);
            ServerCommands.send("title @a title {\"text\":\"\"}");
        } else {
            ServerCommands.send("title @a " + where + " " + json);
        }
        status = "Announcement sent";
    }

    private void chat() {
        String text = text();
        if (!text.isEmpty()) run("say " + text);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        label(g, "Message", 10, 27);
        label(g, "Colour (for on-screen text)", 10, 63);
        label(g, "Preview", 10, 96);
        g.fill(left + 10, top + 108, left + 250, top + 142, 0x80000000);
        g.drawCenteredString(font, font.plainSubstrByWidth(message.getValue(), 232),
                width / 2, top + 121, SHADES[color]);
    }
}
