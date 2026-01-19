package net.mcobsession.blisssmp.damage;

import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.mcobsession.blisssmp.BlissSMP;

public class DashDamageSource {
    public static final RegistryKey<DamageType> DASH_DAMAGE_TYPE = RegistryKey.of(
            RegistryKeys.DAMAGE_TYPE,
            Identifier.of(BlissSMP.MOD_ID, "dash")
    );
}