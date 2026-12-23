package com.example.smpadmin;

import java.util.List;
import net.minecraft.client.gui.components.EditBox;

public class AdminScreen extends PanelScreen {
    private EditBox target, extra, money;
    private int next = 0;
    private int page = 0; // 0 main, 1 economy, 2 moderation

    public AdminScreen() {
        super("SMP Admin Panel", null);
        status = "Type a player name or press Next";
    }

    @Override
    protected void layout() {
        tab("Main", 10, 24, 76, page == 0, () -> switchTab(0));
        tab("Economy", 92, 24, 76, page == 1, () -> switchTab(1));
        tab("Moderation", 174, 24, 76, page == 2, () -> switchTab(2));
        if (page == 1) {
            initEconomy();
            return;
        }
        target = box(target, "Player name", "", 10, 48, 180, 17);
        button("Next", 196, 48, 54, BLUE, this::nextPlayer);
        if (page == 2) {
            initModeration();
            return;
        }

        row(72, BLUE, "Survival", "gamemode survival %s", "Creative", "gamemode creative %s", "Spectator", "gamemode spectator %s");
        row(96, GREEN, "TP to", "tp @s %s", "Bring", "tp %s @s", "Heal", "effect give %s minecraft:instant_health 1 10");
        button("Feed", 10, 120, 76, GREEN, () -> onPlayer("effect give %s minecraft:saturation 1 10", false));
        button("Clear FX", 92, 120, 76, GREEN, () -> onPlayer("effect clear %s", false));
        button("Give Items", 174, 120, 76, PURPLE, () ->
                minecraft.setScreen(new GiveScreen(this, target.getValue())));

        button("Day", 10, 148, 57, BLUE, () -> run("time set day"));
        button("Night", 71, 148, 57, BLUE, () -> run("time set night"));
        button("Sun", 132, 148, 57, BLUE, () -> run("weather clear"));
        button("Rain", 193, 148, 57, BLUE, () -> run("weather rain"));
        button("Announce", 10, 174, 240, GOLD, () -> minecraft.setScreen(new AnnounceScreen(this)));
    }

    private void initModeration() {
        button("Kick", 10, 72, 76, RED, () -> onPlayer("kick %s", true));
        button("Ban", 92, 72, 76, RED, () -> onPlayer("ban %s", true));
        button("Unban", 174, 72, 76, GOLD, () -> onPlayer("pardon %s", false));
        button("Op", 10, 96, 76, GOLD, () -> onPlayer("op %s", true));
        button("Deop", 92, 96, 76, GOLD, () -> onPlayer("deop %s", true));
        button("Whitelist", 174, 96, 76, GREEN, () -> onPlayer("whitelist add %s", false));
        button("Temp ban / Warn / Spectate...", 10, 120, 240, RED, () -> {
            if (checkName()) minecraft.setScreen(new PlayerScreen(this, target.getValue()));
        });
        button("Sus Menu", 10, 148, 117, RED, () -> minecraft.setScreen(new SusScreen(this)));
        button("Vanish", 133, 148, 117, PURPLE, this::vanish);
    }

    private void row(int y, int color, String a, String ca, String b, String cb, String c, String cc) {
        button(a, 10, y, 76, color, () -> onPlayer(ca, false));
        button(b, 92, y, 76, color, () -> onPlayer(cb, false));
        button(c, 174, y, 76, color, () -> onPlayer(cc, false));
    }

    private void switchTab(int to) {
        page = to;
        status = to == 1 ? "Extra text is optional" : "Type a player name or press Next";
        rebuildWidgets();
    }

    private void initEconomy() {
        target = box(target, "Player name", "", 10, 48, 180, 17);
        button("Pick", 196, 48, 54, BLUE, () -> minecraft.setScreen(new PickPlayer()));
        money = box(money, "Money amount", "", 10, 72, 140, 15);
        button("Give Money", 156, 72, 94, GOLD, this::giveMoney);
        extra = box(extra, "Extra text (optional)", "", 10, 96, 240, 100);

        String[] commands = {"ah", "balance", "shop", "sell", "homes", "orders", "spawn"};
        for (int i = 0; i < commands.length; i++) {
            String command = commands[i];
            button("/" + command, i % 2 == 0 ? 10 : 133, 124 + (i / 2) * 22, 117, GREEN,
                    () -> economyCommand(command));
        }
    }

    private void giveMoney() {
        if (!checkName()) return;
        String amount = money.getValue().trim();
        if (!amount.matches("\\d+(\\.\\d+)?[kKmMbB]?")) {
            status = "Type an amount, like 500";
        } else if (ServerCommands.has("economy")) {
            confirm("economy give " + target.getValue() + " " + amount);
        } else if (ServerCommands.has("eco")) {
            confirm("eco give " + target.getValue() + " " + amount);
        } else {
            status = "You don't have /economy permission";
        }
    }

    // Closes the panel first so the server's menu or chat reply is visible.
    private void economyCommand(String name) {
        if (!ServerCommands.has(name)) {
            status = "This server has no /" + name;
            return;
        }
        String text = extra.getValue().trim();
        minecraft.setScreen(null);
        ServerCommands.send(text.isEmpty() ? name : name + " " + text);
    }

    private void vanish() {
        if (ServerCommands.has("vanish")) run("vanish");
        else status = "No /vanish: needs a vanish plugin";
    }

    private void nextPlayer() {
        List<String> names = minecraft.player.connection.getOnlinePlayers().stream()
                .map(p -> p.getProfile().name()).sorted().toList();
        if (!names.isEmpty()) target.setValue(names.get(next++ % names.size()));
    }

    private boolean checkName() {
        boolean ok = validName(target.getValue());
        if (!ok) status = "Enter a valid player name";
        return ok;
    }

    private void onPlayer(String format, boolean needsConfirm) {
        if (!checkName()) return;
        String command = format.formatted(target.getValue());
        if (needsConfirm) confirm(command);
        else run(command);
    }

    /** List of online players; clicking one fills in the name box. */
    private class PickPlayer extends PanelScreen {
        private int page = 0;

        PickPlayer() {
            super("Pick a Player", AdminScreen.this);
        }

        @Override
        protected void layout() {
            List<String> names = minecraft.player.connection.getOnlinePlayers().stream()
                    .map(p -> p.getProfile().name()).sorted().toList();
            int pages = Math.max(1, (names.size() + 13) / 14);
            page = Math.min(page, pages - 1);
            for (int i = 0; i < 14 && page * 14 + i < names.size(); i++) {
                String name = names.get(page * 14 + i);
                button(name, i % 2 == 0 ? 10 : 133, 26 + (i / 2) * 22, 117, BLUE, () -> {
                    target.setValue(name);
                    onClose();
                });
            }
            button("<", 10, 184, 30, PURPLE, () -> { page = Math.max(0, page - 1); rebuildWidgets(); });
            button(">", 44, 184, 30, PURPLE, () -> { page++; rebuildWidgets(); });
            button("Back", 174, 184, 76, GREY, this::onClose);
            status = "Page " + (page + 1) + " of " + pages;
        }
    }
}
