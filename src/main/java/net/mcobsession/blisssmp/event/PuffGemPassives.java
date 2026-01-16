package net.mcobsession.blisssmp.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public class PuffGemPassives {

    public static void register() {
        // Fall damage immunity
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player) {
                if (source.getType().msgId().equals("fall")) {
                    if (hasActivePuffGem(player)) {
                        return false; // Cancel fall damage
                    }
                }
            }
            return true; // Allow damage
        });
    }

    /**
     * Check if player has Puff Gem in either hand
     */
    private static boolean hasActivePuffGem(ServerPlayerEntity player) {
        String mainHand = player.getMainHandStack().getItem().toString();
        String offHand = player.getOffHandStack().getItem().toString();
        return mainHand.contains("puff_gem") || offHand.contains("puff_gem");
    }
}