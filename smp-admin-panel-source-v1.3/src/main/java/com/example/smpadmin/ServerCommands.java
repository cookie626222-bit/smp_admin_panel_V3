package com.example.smpadmin;

import net.minecraft.client.Minecraft;

/** Sends commands and checks which ones the server offers this player. */
public final class ServerCommands {
    private ServerCommands() {}

    public static boolean has(String name) {
        var connection = Minecraft.getInstance().player.connection;
        return connection.getCommands().getRoot().getChild(name) != null;
    }

    public static void send(String command) {
        Minecraft.getInstance().player.connection.sendCommand(command);
    }
}
