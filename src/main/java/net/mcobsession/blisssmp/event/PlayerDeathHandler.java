package net.mcobsession.blisssmp.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.mcobsession.blisssmp.energy.EnergyHelper;

public class PlayerDeathHandler {

    public static void register() {
        // Handle player death (energy loss)
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            EnergyHelper.onDeath(newPlayer);
        });

        // Handle player kill (energy gain)
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            // This handles player kills - you'll need additional logic for mob kills
        });
    }
}
