package net.mcobsession.blisssmp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.mcobsession.blisssmp.client.ClientKeybinds;
import net.mcobsession.blisssmp.client.PuffGemHud;
import net.mcobsession.blisssmp.network.CooldownSyncPayload;

public class BlissSMPClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientKeybinds.register();

        // Register HUD renderer
        PuffGemHud.register();

        // Register cooldown sync receiver
        ClientPlayNetworking.registerGlobalReceiver(CooldownSyncPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                ClientKeybinds.updateCooldownFromServer(payload.ability(), payload.secondsRemaining());
            });
        });
    }
}