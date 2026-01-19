package net.mcobsession.blisssmp.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.mcobsession.blisssmp.network.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class ClientKeybinds {

    private static long lastSpacePress = 0;
    private static boolean wasPressingUse = false;
    private static boolean wasPressingAttack = false;
    private static boolean wasOnGround = true;

    private static final PuffGemHud.CooldownData cooldownData = new PuffGemHud.CooldownData();

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            // Check which hand has Puff Gem
            boolean mainHandHasPuff = isMainHandPuffGem(client);
            boolean offHandHasPuff = isOffHandPuffGem(client);
            boolean holdingPuffGem = mainHandHasPuff || offHandHasPuff;

            if (holdingPuffGem) {
                // ===== DOUBLE JUMP (Space bar double-press while in air) =====
                boolean pressingSpace = client.options.jumpKey.isPressed();
                boolean isOnGround = client.player.isOnGround();

                // Detect space press while in the air
                if (pressingSpace && !isOnGround) {
                    long now = System.currentTimeMillis();

                    // If we just left the ground, reset the timer
                    if (wasOnGround) {
                        lastSpacePress = 0;
                    }
                    // If we pressed space recently while airborne, it's a double jump
                    else if (lastSpacePress > 0 && now - lastSpacePress < 300) {
                        ClientPlayNetworking.send(new DoubleJumpPayload());
                        lastSpacePress = 0; // Reset to prevent multiple jumps
                    }
                    // First press while airborne
                    else if (lastSpacePress == 0 || now - lastSpacePress >= 300) {
                        lastSpacePress = now;
                    }
                }

                wasOnGround = isOnGround;

                // ===== RIGHT-CLICK DETECTION =====
                boolean pressingUse = client.options.useKey.isPressed();
                if (pressingUse && !wasPressingUse) {
                    // DASH (right-click in air with main hand)
                    if (mainHandHasPuff && !isLookingAtBlock(client) && !isLookingAtEntity(client)) {
                        ClientPlayNetworking.send(new DashPayload());
                    }
                }
                wasPressingUse = pressingUse;

                // ===== LEFT-CLICK DETECTION (Breezy Bash) =====
                boolean pressingAttack = client.options.attackKey.isPressed();
                if (pressingAttack && !wasPressingAttack) {
                    HitResult hit = client.crosshairTarget;
                    if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                        EntityHitResult entityHit = (EntityHitResult) hit;
                        Entity target = entityHit.getEntity();

                        if (mainHandHasPuff) {
                            ClientPlayNetworking.send(new BreezyBashPayload(target.getId()));
                        }
                    }
                }
                wasPressingAttack = pressingAttack;
            }
        });
    }

    public static PuffGemHud.CooldownData getCooldownData() {
        return cooldownData;
    }

    public static void updateCooldownFromServer(String ability, int secondsRemaining) {
        switch (ability) {
            case "double_jump":
                cooldownData.doubleJumpReady = secondsRemaining <= 0;
                cooldownData.doubleJumpCooldown = secondsRemaining;
                break;
            case "dash":
                cooldownData.dashReady = secondsRemaining <= 0;
                cooldownData.dashCooldown = secondsRemaining;
                break;
            case "breezy_bash":
                cooldownData.breezyBashReady = secondsRemaining <= 0;
                cooldownData.breezyBashCooldown = secondsRemaining;
                break;
        }
    }

    private static boolean isMainHandPuffGem(MinecraftClient client) {
        if (client.player == null) return false;
        String mainHandItem = client.player.getMainHandStack().getItem().toString();
        return mainHandItem.contains("puff_gem");
    }

    private static boolean isOffHandPuffGem(MinecraftClient client) {
        if (client.player == null) return false;
        String offHandItem = client.player.getOffHandStack().getItem().toString();
        return offHandItem.contains("puff_gem");
    }

    private static boolean isLookingAtBlock(MinecraftClient client) {
        HitResult hit = client.crosshairTarget;
        return hit != null && hit.getType() == HitResult.Type.BLOCK;
    }

    private static boolean isLookingAtEntity(MinecraftClient client) {
        HitResult hit = client.crosshairTarget;
        return hit != null && hit.getType() == HitResult.Type.ENTITY;
    }
}