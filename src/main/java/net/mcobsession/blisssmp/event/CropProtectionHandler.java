package net.mcobsession.blisssmp.event;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.util.ActionResult;

public class CropProtectionHandler {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.getBlockState(hit.getBlockPos()).getBlock() instanceof FarmlandBlock) {
                return ActionResult.FAIL;
            }
            return ActionResult.PASS;
        });
    }
}
