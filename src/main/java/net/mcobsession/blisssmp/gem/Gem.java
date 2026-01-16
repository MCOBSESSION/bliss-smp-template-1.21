package net.mcobsession.blisssmp.gem;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/**
 * Core interface for all Gems.
 * Handles identity, display, tiers, passives, and active abilities.
 */
public interface Gem {

    /* ------------------------------------------------------------------------
     * Identity / Display
     * --------------------------------------------------------------------- */

    /** Unique ID used for configs, NBT, commands, etc. */
    String getId();

    /** Display name shown in UI, tooltips, chat */
    Text getName();

    /** Tier / level of the gem */
    int getTier();

    /** Convenience helper when a String is needed */
    default String getPlainName() {
        return getName().getString();
    }

    /* ------------------------------------------------------------------------
     * Lifecycle
     * --------------------------------------------------------------------- */

    /** Called every tick while equipped */
    void onTick(PlayerEntity player, ItemStack stack);

    /** Called once when the gem is equipped */
    void onEquip(PlayerEntity player);

    /** Called once when the gem is unequipped */
    void onUnequip(PlayerEntity player);

    /* ------------------------------------------------------------------------
     * Abilities
     * --------------------------------------------------------------------- */

    /** Called when the player manually activates the gem ability */
    void onAbilityUse(PlayerEntity player);

    /** Whether passive effects should run */
    boolean canUsePassives(PlayerEntity player);

    /** Whether active abilities can be used */
    boolean canUseAbilities(PlayerEntity player);
}
