package net.mcobsession.blisssmp.gem.impl;

import net.mcobsession.blisssmp.gem.Gem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PuffGem implements Gem {

    // Cooldown tracking
    private static final Map<UUID, Long> doubleJumpCooldowns = new HashMap<>();
    private static final Map<UUID, Long> dashCooldowns = new HashMap<>();
    private static final Map<UUID, Long> breezyBashCooldowns = new HashMap<>();
    private static final Map<UUID, Long> groupBashCooldowns = new HashMap<>();

    // Entity tracking for Breezy Bash pull-down
    private static final Map<UUID, Entity> bashedEntities = new HashMap<>();
    private static final Map<UUID, Long> bashLaunchTimes = new HashMap<>();

    // Cooldown durations (in ticks: 20 ticks = 1 second)
    private static final int DOUBLE_JUMP_COOLDOWN = 5 * 20; // 5 seconds
    private static final int DASH_COOLDOWN = 45 * 20; // 45 seconds
    private static final int BREEZY_BASH_COOLDOWN = 45 * 20; // 45 seconds
    private static final int GROUP_BASH_COOLDOWN = 75 * 20; // 75 seconds (1:15 mins)

    @Override
    public String getId() {
        return "puff";
    }

    @Override
    public Text getName() {
        return Text.literal("Puff");
    }

    @Override
    public int getTier() {
        return 1;
    }

    @Override
    public void onTick(PlayerEntity player, ItemStack stack) {
        // Called every tick when player is holding the gem
        if (player instanceof ServerPlayerEntity serverPlayer) {
            tick(serverPlayer);
        }
    }

    @Override
    public void onEquip(PlayerEntity player) {
        // Called when gem is equipped
        if (player instanceof ServerPlayerEntity serverPlayer) {
            serverPlayer.sendMessage(Text.literal("Puff Gem equipped!")
                    .formatted(Formatting.AQUA), true);
        }
    }

    @Override
    public void onUnequip(PlayerEntity player) {
        // Called when gem is unequipped
        // Clean up any ongoing effects if needed
    }

    @Override
    public void onAbilityUse(PlayerEntity player) {
        // This is called when the ability key (R) is pressed
        // You can add a custom ability here, or leave it empty if abilities
        // are handled through other means (dash, bash, etc.)
    }

    @Override
    public boolean canUsePassives(PlayerEntity player) {
        // Passives: Fall damage immunity, auto-enchants, sculk silence, crop-trample immunity
        // Always allow passives unless player is dead or in creative
        return player.isAlive() && !player.isCreative();
    }

    @Override
    public boolean canUseAbilities(PlayerEntity player) {
        // Abilities: Double jump, dash, breezy bash
        // Allow abilities if player is alive and not in creative
        return player.isAlive() && !player.isCreative();
    }

    // ========== DOUBLE JUMP ==========
    public static void handleDoubleJump(ServerPlayerEntity player) {
        UUID playerId = player.getUuid();
        long currentTime = player.getWorld().getTime();

        // Check cooldown
        if (doubleJumpCooldowns.containsKey(playerId)) {
            long lastUse = doubleJumpCooldowns.get(playerId);
            long ticksRemaining = DOUBLE_JUMP_COOLDOWN - (currentTime - lastUse);

            if (ticksRemaining > 0) {
                int secondsRemaining = (int) Math.ceil(ticksRemaining / 20.0);
                player.sendMessage(Text.literal("Double Jump on cooldown: " + secondsRemaining + "s")
                        .formatted(Formatting.RED), true);
                return;
            }
        }

        // Apply double jump velocity (wind charge × 1.5)
        Vec3d velocity = player.getVelocity();
        double upwardBoost = 1.5; // Wind charge is ~0.6, × 1.5 = 0.9

        player.setVelocity(velocity.x, upwardBoost, velocity.z);
        player.velocityModified = true;

        // Effects
        ServerWorld world = (ServerWorld) player.getWorld();
        world.spawnParticles(ParticleTypes.CLOUD,
                player.getX(), player.getY(), player.getZ(),
                20, 0.3, 0.1, 0.3, 0.1);

        world.playSound(null, player.getBlockPos(),
                SoundEvents.ENTITY_WIND_CHARGE_THROW,
                SoundCategory.PLAYERS, 1.0f, 1.2f);

        // Set cooldown
        doubleJumpCooldowns.put(playerId, currentTime);
    }

    // ========== DASH ==========
    public static void handleDash(ServerPlayerEntity player) {
        UUID playerId = player.getUuid();
        long currentTime = player.getWorld().getTime();

        // Check cooldown
        if (dashCooldowns.containsKey(playerId)) {
            long lastUse = dashCooldowns.get(playerId);
            long ticksRemaining = DASH_COOLDOWN - (currentTime - lastUse);

            if (ticksRemaining > 0) {
                int secondsRemaining = (int) Math.ceil(ticksRemaining / 20.0);
                player.sendMessage(Text.literal("Dash on cooldown: " + secondsRemaining + "s")
                        .formatted(Formatting.RED), true);
                return;
            }
        }

        // Get player's look direction
        Vec3d lookVec = player.getRotationVec(1.0f);

        // Dash distance: 10-15 blocks (using 12.5 average)
        double dashPower = 2.5; // Horizontal velocity multiplier

        player.setVelocity(
                lookVec.x * dashPower,
                2, // Slight upward boost to clear small obstacles
                lookVec.z * dashPower
        );
        player.velocityModified = true;

        // Effects
  //      ServerWorld world = (ServerWorld) player.getWorld();
    //    world.spawnParticles(ParticleTypes.POOF,
    //            player.getX(), player.getY() + 1, player.getZ(),
    //            30, 0.3, 0.5, 0.3, 0.15);

 //       world.playSound(null, player.getBlockPos(),
  //              SoundEvents.ENTITY_BREEZE_SHOOT,
  //              SoundCategory.PLAYERS, 1.0f, 1.5f);
//
        // Set cooldown
        dashCooldowns.put(playerId, currentTime);
    }

    // ========== BREEZY BASH (Single Target) ==========
    public static void handleBreezyBash(ServerPlayerEntity player, Entity target) {
        UUID playerId = player.getUuid();
        long currentTime = player.getWorld().getTime();

        // Check cooldown
        if (breezyBashCooldowns.containsKey(playerId)) {
            long lastUse = breezyBashCooldowns.get(playerId);
            long ticksRemaining = BREEZY_BASH_COOLDOWN - (currentTime - lastUse);

            if (ticksRemaining > 0) {
                int secondsRemaining = (int) Math.ceil(ticksRemaining / 20.0);
                player.sendMessage(Text.literal("Breezy Bash on cooldown: " + secondsRemaining + "s")
                        .formatted(Formatting.RED), true);
                return;
            }
        }

        if (target instanceof LivingEntity) {
            // Launch entity 40-50 blocks up (using 45 average)
            double upwardVelocity = 2.8; // ~45 blocks height

            target.setVelocity(
                    target.getVelocity().x * 0.1,
                    upwardVelocity,
                    target.getVelocity().z * 0.1
            );
            target.velocityModified = true;

            // Track entity for pull-down
            bashedEntities.put(playerId, target);
            bashLaunchTimes.put(playerId, currentTime);

            // Effects
            ServerWorld world = (ServerWorld) player.getWorld();
            world.spawnParticles(ParticleTypes.GUST_EMITTER_LARGE,
                    target.getX(), target.getY(), target.getZ(),
                    15, 0.3, 0.3, 0.3, 0);

            world.playSound(null, target.getBlockPos(),
                    SoundEvents.ENTITY_BREEZE_WIND_BURST.value(),
                    SoundCategory.PLAYERS, 1.5f, 0.8f);

            player.sendMessage(Text.literal("Breezy Bash!").formatted(Formatting.AQUA), true);

            // Set cooldown
            breezyBashCooldowns.put(playerId, currentTime);
        }
    }

    // ========== BREEZY BASH (Group) ==========
    public static void handleGroupBreezyBash(ServerPlayerEntity player) {
        UUID playerId = player.getUuid();
        long currentTime = player.getWorld().getTime();

        // Check cooldown
        if (groupBashCooldowns.containsKey(playerId)) {
            long lastUse = groupBashCooldowns.get(playerId);
            long ticksRemaining = GROUP_BASH_COOLDOWN - (currentTime - lastUse);

            if (ticksRemaining > 0) {
                int secondsRemaining = (int) Math.ceil(ticksRemaining / 20.0);
                player.sendMessage(Text.literal("Group Bash on cooldown: " + secondsRemaining + "s")
                        .formatted(Formatting.RED), true);
                return;
            }
        }

        World world = player.getWorld();
        Vec3d playerPos = player.getPos();

        // Get all entities within 4 blocks
        Box searchBox = new Box(playerPos.subtract(4, 4, 4), playerPos.add(4, 4, 4));
        List<Entity> nearbyEntities = world.getOtherEntities(player, searchBox,
                entity -> entity instanceof LivingEntity && !(entity instanceof PlayerEntity && ((PlayerEntity) entity).isCreative()));

        int hitCount = 0;
        for (Entity entity : nearbyEntities) {
            // Calculate direction away from player
            Vec3d direction = entity.getPos().subtract(playerPos).normalize();

            // Launch entity ~20 blocks away (up and back)
            double horizontalPower = 1.5;
            double upwardPower = 1.2;

            entity.setVelocity(
                    direction.x * horizontalPower,
                    upwardPower,
                    direction.z * horizontalPower
            );
            entity.velocityModified = true;
            hitCount++;
        }

        if (hitCount > 0) {
            // Effects
            ServerWorld serverWorld = (ServerWorld) world;
            serverWorld.spawnParticles(ParticleTypes.GUST_EMITTER_LARGE,
                    playerPos.x, playerPos.y + 1, playerPos.z,
                    50, 4, 2, 4, 0.1);

            serverWorld.playSound(null, player.getBlockPos(),
                    SoundEvents.ENTITY_BREEZE_WIND_BURST.value(),
                    SoundCategory.PLAYERS, 2.0f, 0.6f);

            player.sendMessage(Text.literal("Group Breezy Bash! Hit " + hitCount + " entities!")
                    .formatted(Formatting.AQUA), true);

            // Set cooldown
            groupBashCooldowns.put(playerId, currentTime);
        } else {
            player.sendMessage(Text.literal("No entities nearby!").formatted(Formatting.GRAY), true);
        }
    }

    // ========== TICK HANDLER (for pull-down mechanic) ==========
    public static void tick(ServerPlayerEntity player) {
        UUID playerId = player.getUuid();

        // Handle Breezy Bash pull-down
        if (bashedEntities.containsKey(playerId)) {
            Entity target = bashedEntities.get(playerId);
            long launchTime = bashLaunchTimes.get(playerId);
            long currentTime = player.getWorld().getTime();
            long timeSinceLaunch = currentTime - launchTime;

            // Pull down after ~2 seconds (40 ticks) at apex
            if (timeSinceLaunch > 40 && timeSinceLaunch < 45) {
                if (target != null && !target.isRemoved()) {
                    // Strong downward pull
                    target.setVelocity(
                            target.getVelocity().x,
                            -3.5, // Strong downward velocity
                            target.getVelocity().z
                    );
                    target.velocityModified = true;

                    // Effect
                    ServerWorld world = (ServerWorld) player.getWorld();
                    world.spawnParticles(ParticleTypes.GUST_EMITTER_SMALL,
                            target.getX(), target.getY(), target.getZ(),
                            10, 0.2, 0.2, 0.2, 0);
                }
            }

            // Clean up after 5 seconds
            if (timeSinceLaunch > 100) {
                bashedEntities.remove(playerId);
                bashLaunchTimes.remove(playerId);
            }
        }
    }
}