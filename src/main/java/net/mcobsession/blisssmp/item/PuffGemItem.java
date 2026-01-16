package net.mcobsession.blisssmp.item;

import net.mcobsession.blisssmp.energy.EnergyHelper;
import net.mcobsession.blisssmp.gem.Gem;
import net.mcobsession.blisssmp.gem.SupportsDoubleJump;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class PuffGemItem extends Item implements Gem, SupportsDoubleJump {

    public PuffGemItem(Item.Settings settings) {
        super(settings);
    }

    /* =====================
       Basic Gem Info
       ===================== */

    @Override
    public String getId() {
        return "puff";
    }

    @Override
    public Text getName() {
        return Text.literal("Puff Gem Lv.2");
    }

    @Override
    public int getTier() {
        return 2; // Level 2
    }

    /* =====================
       Passive Logic
       ===================== */

    @Override
    public void onTick(PlayerEntity player, ItemStack stack) {
        if (!canUsePassives(player)) return;

        // No fall damage
        player.fallDistance = 0.0f;

        // Auto-enchants: apply effects if not already active
        if (!player.hasStatusEffect(StatusEffects.SPEED)) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 10, 1, false, false));
        }

        if (!player.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 10, 1, false, false));
        }

        if (!player.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 10, 0, false, false));
        }
    }

    @Override
    public boolean canUsePassives(PlayerEntity player) {
        // Shattered or higher energy
        return EnergyHelper.getEnergy(player) >= 2;
    }

    /* =====================
       Active Abilities
       ===================== */

    @Override
    public boolean canUseAbilities(PlayerEntity player) {
        // Cracked or higher energy
        return EnergyHelper.getEnergy(player) >= 3;
    }


    @Override
    public void onDoubleJump(PlayerEntity player) {
        if (!canUseAbilities(player)) return;

        Vec3d velocity = player.getVelocity();
        player.setVelocity(velocity.x, 0.85, velocity.z);
        player.velocityModified = true;
    }

    /* =====================
       Equip / Unequip
       ===================== */

    @Override
    public void onEquip(PlayerEntity player) {
        // Optionally play sound or effect
    }

    @Override
    public void onUnequip(PlayerEntity player) {
        // Optionally remove effects
    }

    @Override
    public void onAbilityUse(PlayerEntity player) {
        // Handled by SupportsDoubleJump
    }
}
