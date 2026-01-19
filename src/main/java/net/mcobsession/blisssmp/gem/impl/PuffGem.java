package net.mcobsession.blisssmp.gem.impl;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.mcobsession.blisssmp.gem.Gem;
import net.mcobsession.blisssmp.network.CooldownSyncPayload;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PuffGem implements Gem {

    // Cooldown tracking (server-side)
    private static final Map<UUID, Long> doubleJumpCooldowns = new HashMap<>();
    private static final Map<UUID, Long> dashCooldowns = new HashMap<>();
    private static final Map<UUID, Long> breezyBashCooldowns = new HashMap<>();

    // Entity tracking for Breezy Bash pull-down
    private static final Map<UUID, Entity> bashedEntities = new HashMap<>();
    private static final Map<UUID, Long> bashLaunchTimes = new HashMap<>();

    // Cooldown durations (in ticks: 20 ticks = 1 second)
    private static final int DOUBLE_JUMP_COOLDOWN = 5 * 20; // 5 seconds
    private static final int DASH_COOLDOWN = 45 * 20; // 45 seconds
    private static final int BREEZY_BASH_COOLDOWN = 45 * 20; // 45 seconds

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
            sendCooldownUpdates(serverPlayer);
        }
    }

    @Override
    public void onEquip(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity serverPlayer) {
            serverPlayer.sendMessage(Text.literal("Puff Gem equipped!")
                    .formatted(Formatting.AQUA), true);
        }
    }

    @Override
    public void onUnequip(PlayerEntity player) {
        // Clean up any ongoing effects if needed
    }

    @Override
    public void onAbilityUse(PlayerEntity player) {
        // Not used
    }

    @Override
    public boolean canUsePassives(PlayerEntity player) {
        return player.isAlive() && !player.isCreative();
    }

    @Override
    public boolean canUseAbilities(PlayerEntity player) {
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

        // Apply double jump velocity
        Vec3d velocity = player.getVelocity();
        double upwardBoost = 0.85;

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

    // ========== DASH (15 blocks + damage) ==========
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

        // Dash 15 blocks (velocity calculation: 15 blocks / time)
        double dashPower = 3.0; // Horizontal velocity multiplier for 15 blocks

        player.setVelocity(
                lookVec.x * dashPower,
                0.2, // Slight upward boost
                lookVec.z * dashPower
        );
        player.velocityModified = true;

        // Deal 2.5 hearts (5 damage) to player
        player.damage(player.getDamageSources().generic(), 5.0f);

        // Effects
        ServerWorld world = (ServerWorld) player.getWorld();
        world.spawnParticles(ParticleTypes.POOF,
                player.getX(), player.getY() + 1, player.getZ(),
                30, 0.3, 0.5, 0.3, 0.15);

        world.playSound(null, player.getBlockPos(),
                SoundEvents.ENTITY_BREEZE_SHOOT,
                SoundCategory.PLAYERS, 1.0f, 1.5f);

        // Set cooldown
        dashCooldowns.put(playerId, currentTime);

        // Schedule entity damage checks along dash path
        scheduleDashDamage(player, lookVec);
    }

    private static void scheduleDashDamage(ServerPlayerEntity player, Vec3d direction) {
        ServerWorld world = (ServerWorld) player.getWorld();
        Vec3d startPos = player.getPos();

        // Check for entities in dash path over next 15 ticks (~0.75 seconds of dash)
        for (int i = 0; i < 15; i++) {
            final int tick = i;
            world.getServer().execute(() -> {
                if (player.isRemoved() || !player.isAlive()) return;

                // Calculate position along dash path
                Vec3d checkPos = startPos.add(
                        direction.x * tick * 1.0,
                        0,
                        direction.z * tick * 1.0
                );

                // Check for entities in a small radius around the dash path
                Box checkBox = new Box(
                        checkPos.subtract(1, 1, 1),
                        checkPos.add(1, 2, 1)
                );

                List<Entity> entities = world.getOtherEntities(player, checkBox,
                        entity -> entity instanceof LivingEntity);

                for (Entity entity : entities) {
                    if (entity instanceof LivingEntity living) {
                        // Create custom damage source with player as attacker
                        DamageSource dashDamage = player.getDamageSources().playerAttack(player);
                        living.damage(dashDamage, 5.0f); // 2.5 hearts

                        // Visual feedback
                        world.spawnParticles(ParticleTypes.CRIT,
                                entity.getX(), entity.getY() + 1, entity.getZ(),
                                10, 0.3, 0.3, 0.3, 0.1);
                    }
                }
            });
        }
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
            // Launch entity 40-50 blocks up
            double upwardVelocity = 2.8;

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

    // ========== TICK HANDLER ==========
    public static void tick(ServerPlayerEntity player) {
        UUID playerId = player.getUuid();

        // Handle Breezy Bash pull-down
        if (bashedEntities.containsKey(playerId)) {
            Entity target = bashedEntities.get(playerId);
            long launchTime = bashLaunchTimes.get(playerId);
            long currentTime = player.getWorld().getTime();
            long timeSinceLaunch = currentTime - launchTime;

            // Pull down after ~2 seconds at apex
            if (timeSinceLaunch > 40 && timeSinceLaunch < 45) {
                if (target != null && !target.isRemoved()) {
                    target.setVelocity(
                            target.getVelocity().x,
                            -3.5,
                            target.getVelocity().z
                    );
                    target.velocityModified = true;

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

    // ========== COOLDOWN SYNC ==========
    private void sendCooldownUpdates(ServerPlayerEntity player) {
        UUID playerId = player.getUuid();
        long currentTime = player.getWorld().getTime();

        // Double Jump cooldown
        if (doubleJumpCooldowns.containsKey(playerId)) {
            long ticksRemaining = DOUBLE_JUMP_COOLDOWN - (currentTime - doubleJumpCooldowns.get(playerId));
            int secondsRemaining = Math.max(0, (int) Math.ceil(ticksRemaining / 20.0));
            ServerPlayNetworking.send(player, new CooldownSyncPayload("double_jump", secondsRemaining));
        } else {
            ServerPlayNetworking.send(player, new CooldownSyncPayload("double_jump", 0));
        }

        // Dash cooldown
        if (dashCooldowns.containsKey(playerId)) {
            long ticksRemaining = DASH_COOLDOWN - (currentTime - dashCooldowns.get(playerId));
            int secondsRemaining = Math.max(0, (int) Math.ceil(ticksRemaining / 20.0));
            ServerPlayNetworking.send(player, new CooldownSyncPayload("dash", secondsRemaining));
        } else {
            ServerPlayNetworking.send(player, new CooldownSyncPayload("dash", 0));
        }

        // Breezy Bash cooldown
        if (breezyBashCooldowns.containsKey(playerId)) {
            long ticksRemaining = BREEZY_BASH_COOLDOWN - (currentTime - breezyBashCooldowns.get(playerId));
            int secondsRemaining = Math.max(0, (int) Math.ceil(ticksRemaining / 20.0));
            ServerPlayNetworking.send(player, new CooldownSyncPayload("breezy_bash", secondsRemaining));
        } else {
            ServerPlayNetworking.send(player, new CooldownSyncPayload("breezy_bash", 0));
        }
    }
}