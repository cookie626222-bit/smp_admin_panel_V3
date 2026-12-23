package com.example.smpadmin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** Actions for one player: spectate, ban, temp ban, kick and warn. */
public class PlayerScreen extends PanelScreen {
    private final String name;
    private EditBox reason, duration;

    public PlayerScreen(Screen parent, String name) {
        super("Player: " + name, parent);
        this.name = name;
        status = "Type a reason (optional)";
    }

    @Override
    protected void layout() {
        reason = box(reason, "Reason", "", 10, 38, 180, 100);
        duration = box(duration, "Time", "1d", 196, 38, 54, 10);

        button("TP + Spectate", 10, 68, 240, PURPLE, this::spectate);
        button("Ban", 10, 94, 117, RED, () -> confirm("ban " + name + suffix()));
        button("Temp ban", 133, 94, 117, RED, this::tempBan);
        button("Kick", 10, 120, 117, GOLD, () -> confirm("kick " + name + suffix()));
        button("Warn", 133, 120, 117, GOLD, this::warn);
        button("Give items", 10, 146, 117, GREEN, () -> minecraft.setScreen(new GiveScreen(this, name)));
        button("Remove from sus", 133, 146, 117, BLUE, () -> {
            SusTracker.FLAGS.remove(name);
            onClose();
        });
        button("Back", 92, 184, 76, GREY, this::onClose);
    }

    private String suffix() {
        String text = reason.getValue().trim();
        return text.isEmpty() ? "" : " " + text;
    }

    private void spectate() {
        boolean online = minecraft.player.connection.getOnlinePlayers().stream()
                .anyMatch(p -> p.getProfile().name().equals(name));
        if (!online) {
            status = name + " is not online";
            return;
        }
        ServerCommands.send("gamemode spectator");
        ServerCommands.send("tp @s " + name);
        minecraft.setScreen(null);
    }

    private void tempBan() {
        String time = duration.getValue().trim();
        if (!ServerCommands.has("tempban")) status = "No /tempban: needs a punishment plugin";
        else if (!time.matches("\\d+(s|m|h|d|w|mo|y)")) status = "Time looks like 30m, 12h or 7d";
        else confirm("tempban " + name + " " + time + suffix());
    }

    private void warn() {
        String text = reason.getValue().trim();
        if (text.isEmpty()) text = "Please follow the server rules";
        if (ServerCommands.has("warn")) run("warn " + name + " " + text);
        else run("msg " + name + " WARNING: " + text);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        label(g, "Reason", 10, 27);
        label(g, "Temp time", 196, 27);
    }
}
