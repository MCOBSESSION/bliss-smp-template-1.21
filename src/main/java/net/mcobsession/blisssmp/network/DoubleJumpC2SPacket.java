package net.mcobsession.blisssmp.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.mcobsession.blisssmp.gem.GemAbilityManager;

public class DoubleJumpC2SPacket {

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(
                DoubleJumpPayload.ID,
                (payload, context) -> {
                    context.player().getServer().execute(() ->
                            GemAbilityManager.onDoubleJump(context.player())
                    );
                }
        );
    }

    public static void send() {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
                new DoubleJumpPayload()
        );
    }
}