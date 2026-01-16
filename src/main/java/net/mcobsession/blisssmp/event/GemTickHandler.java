package net.mcobsession.blisssmp.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.mcobsession.blisssmp.gem.Gem;
import net.mcobsession.blisssmp.gem.GemRegistry;
import net.mcobsession.blisssmp.registry.ModItems;

public class GemTickHandler {

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (PlayerEntity player : server.getPlayerManager().getPlayerList()) {

                ItemStack stack = player.getMainHandStack();

                if (stack.getItem() == ModItems.PUFF_GEM) {
                    // Try different method names based on your GemRegistry implementation
                    Gem gem = GemRegistry.getGem("puff");  // Option 1
                    // OR
                    // Gem gem = GemRegistry.getItem("puff");  // Option 2 (if it returns Gem)
                    // OR
                    // Gem gem = GemRegistry.getGemById("puff");  // Option 3

                    if (gem != null) {
                        gem.onTick(player, stack);
                    }
                }
            }
        });
    }
}
