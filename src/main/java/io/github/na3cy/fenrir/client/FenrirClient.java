package io.github.na3cy.fenrir.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class FenrirClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping mechanism = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fenrir.mechanism", GLFW.GLFW_KEY_K, KeyMapping.Category.GAMEPLAY));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (mechanism.consumeClick()) {
                if (client.player != null && client.screen == null) {
                    client.setScreen(new MechanismScreen());
                }
            }
        });
    }
}
