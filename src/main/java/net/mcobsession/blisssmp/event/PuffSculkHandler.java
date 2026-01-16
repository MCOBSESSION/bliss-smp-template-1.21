package net.mcobsession.blisssmp.event;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.ActionResult;
import net.mcobsession.blisssmp.energy.EnergyHelper;
import net.mcobsession.blisssmp.registry.ModItems;

public class PuffSculkHandler {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {

            if (!EnergyHelper.hasPassiveEnergy(player)) return ActionResult.PASS;

            if (player.getMainHandStack().getItem() == ModItems.PUFF_GEM) {
                Block block = world.getBlockState(hit.getBlockPos()).getBlock();
                if (block == Blocks.SCULK_SHRIEKER) {
                    return ActionResult.FAIL;
                }
            }
            return ActionResult.PASS;
        });
    }
}
