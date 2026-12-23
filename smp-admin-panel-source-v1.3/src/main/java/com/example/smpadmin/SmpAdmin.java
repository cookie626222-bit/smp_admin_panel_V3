package com.example.smpadmin;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class SmpAdmin implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("smpadmin", "main"));
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.smpadmin.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) SusTracker.onMessage(message.getString());
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SusTracker.clear());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            SusTracker.tick(client);
            while (open.consumeClick()) {
                if (client.player != null) client.setScreen(new AdminScreen());
            }
        });
    }
}
