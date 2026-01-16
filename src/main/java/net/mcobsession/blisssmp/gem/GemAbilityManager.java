package net.mcobsession.blisssmp.gem;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class GemAbilityManager {

    private static Gem equippedGem;

    public static void tick(PlayerEntity player) {
        ItemStack stack = player.getMainHandStack();
        if (!(stack.getItem() instanceof GemItem gemItem)) {
            equippedGem = null;
            return;
        }

        Gem gem = gemItem.getGem();
        if (equippedGem != gem) {
            if (equippedGem != null) equippedGem.onUnequip(player);
            equippedGem = gem;
            gem.onEquip(player);
        }

        gem.onTick(player, stack);
    }

    public static void useAbility(PlayerEntity player) {
        if (equippedGem != null) {
            equippedGem.onAbilityUse(player);
        }
    }

    public static void onDoubleJump(PlayerEntity player) {
        if (equippedGem instanceof SupportsDoubleJump dj) {
            dj.onDoubleJump(player);
        }
    }
}
