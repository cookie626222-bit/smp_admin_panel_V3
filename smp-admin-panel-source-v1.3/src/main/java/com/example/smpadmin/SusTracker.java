package com.example.smpadmin;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/**
 * Collects suspected hackers from two sources:
 * 1. Anticheat alerts shown to staff in chat (any distance).
 * 2. A simple hover/fly check on players near you (only a hint).
 */
public final class SusTracker {
    public record Flag(String reason, int count) {}

    public static final Map<String, Flag> FLAGS = new LinkedHashMap<>();

    // Edit the list of names if your anticheat uses a different prefix.
    private static final Pattern ALERT = Pattern.compile(
            "^[\\[(\\s!]{0,3}(?:GrimAC|Grim|Vulcan|Matrix|NoCheatPlus|NCP|Polar|Intave|Spartan|AntiCheat|AC)\\b"
                    + "\\W{0,6}([.]?[A-Za-z0-9_]{1,16}) (?:has )?(?:failed|flagged) (.+)$",
            Pattern.CASE_INSENSITIVE);

    private static final int HOVER_TICKS = 60; // 3 seconds
    private static final Map<UUID, Double> lastY = new HashMap<>();
    private static final Map<UUID, Integer> airTicks = new HashMap<>();

    private SusTracker() {}

    public static void onMessage(String raw) {
        Matcher m = ALERT.matcher(ChatFormatting.stripFormatting(raw));
        Minecraft client = Minecraft.getInstance();
        if (!m.find() || client.player == null) return;
        String name = m.group(1);
        if (name.equalsIgnoreCase(client.player.getGameProfile().name())) return;
        if (client.player.connection.getOnlinePlayers().stream()
                .anyMatch(p -> p.getProfile().name().equals(name))) {
            add(name, m.group(2));
        }
    }

    public static void tick(Minecraft client) {
        if (client.level == null || client.player == null) return;
        for (Player p : client.level.players()) {
            if (p == client.player) continue;
            UUID id = p.getUUID();
            PlayerInfo info = client.player.connection.getPlayerInfo(id);
            if (info == null) continue; // NPCs
            Double previous = lastY.put(id, p.getY());
            boolean survival = info.getGameMode() == GameType.SURVIVAL || info.getGameMode() == GameType.ADVENTURE;
            boolean hovering = survival && previous != null
                    && Math.abs(p.getY() - previous) < 0.01
                    && !p.onGround() && !p.isFallFlying() && !p.isPassenger()
                    && !p.isInWater() && !p.isInLava() && !p.onClimbable()
                    && !client.level.getBlockState(p.blockPosition()).is(Blocks.COBWEB)
                    && client.level.noCollision(p, p.getBoundingBox().move(0, -0.6, 0));
            int ticks = hovering ? airTicks.getOrDefault(id, 0) + 1 : 0;
            if (ticks == HOVER_TICKS) add(p.getGameProfile().name(), "Possible fly (guess)");
            airTicks.put(id, ticks);
        }
    }

    private static void add(String name, String reason) {
        Flag old = FLAGS.get(name);
        FLAGS.put(name, new Flag(reason, old == null ? 1 : old.count() + 1));
    }

    public static void clear() {
        FLAGS.clear();
        lastY.clear();
        airTicks.clear();
    }
}
