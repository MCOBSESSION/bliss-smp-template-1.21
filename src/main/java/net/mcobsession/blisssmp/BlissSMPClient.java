package net.mcobsession.blisssmp;

import net.fabricmc.api.ClientModInitializer;
import net.mcobsession.blisssmp.client.ClientKeybinds;

public class BlissSMPClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Register all keybinds and their handlers
        ClientKeybinds.register();
    }
}