package net.mcobsession.blisssmp.energy;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

public class EnergyHelper {

    public static int getEnergy(PlayerEntity player) {
        if (player == null) return 5; // Default Pristine

        // Read from player's persistent data
        if (player.getDataTracker() != null) {
            // Try to get from persistent NBT data
            NbtCompound nbt = new NbtCompound();
            player.writeCustomDataToNbt(nbt);
            if (nbt.contains("BlissSMPEnergy")) {
                return nbt.getInt("BlissSMPEnergy");
            }
        }
        return 5; // Default Pristine
    }

    public static void setEnergy(PlayerEntity player, int energy) {
        if (player != null && player.getDataTracker() != null) {
            // Cap energy between 0-10
            int cappedEnergy = Math.max(0, Math.min(10, energy));

            NbtCompound nbt = new NbtCompound();
            player.writeCustomDataToNbt(nbt);
            nbt.putInt("BlissSMPEnergy", cappedEnergy);
            player.readCustomDataFromNbt(nbt);
        }
    }

    public static boolean hasPassiveEnergy(PlayerEntity player) {
        return getEnergy(player) >= 2; // Need at least Shattered tier for passives
    }

    public static void onDeath(PlayerEntity player) {
        int currentEnergy = getEnergy(player);
        setEnergy(player, currentEnergy - 1); // -1 energy on death
    }

    public static void onKill(PlayerEntity player) {
        int currentEnergy = getEnergy(player);
        if (currentEnergy < 10) { // Cap at Pristine +5 (10 energy)
            setEnergy(player, currentEnergy + 1); // +1 energy on kill
        }
    }

    public static String getTierName(int energy) {
        switch (energy) {
            case 0: return "Broken";
            case 1: return "Ruined";
            case 2: return "Shattered";
            case 3: return "Cracked";
            case 4: return "Scratched";
            case 5: return "Pristine";
            default:
                if (energy > 5) return "Pristine +" + (energy - 5);
                return "Broken";
        }
    }
}
