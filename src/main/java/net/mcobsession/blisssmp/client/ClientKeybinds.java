
package net.mcobsession.blisssmp.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.mcobsession.blisssmp.network.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class ClientKeybinds {

    private static long lastJump;
    private static boolean wasPressingUse = false;
    private static boolean wasPressingAttack = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            // ===== DOUBLE JUMP (Space bar double-tap) =====
            if (client.options.jumpKey.wasPressed()) {
                long now = System.currentTimeMillis();
                if (now - lastJump < 100) {  // Within 250ms
                    ClientPlayNetworking.send(new DoubleJumpPayload());
                    client.player.sendMessage(net.minecraft.text.Text.literal("Double Jump sent!"), true);
                }
                lastJump = now;
            }

            // Check which hand has Puff Gem
            boolean mainHandHasPuff = isMainHandPuffGem(client);
            boolean offHandHasPuff = isOffHandPuffGem(client);
            boolean holdingPuffGem = mainHandHasPuff || offHandHasPuff;

            if (holdingPuffGem) {
                // ===== RIGHT-CLICK DETECTION =====
                boolean pressingUse = client.options.useKey.isPressed();
                if (pressingUse && !wasPressingUse) { // Detect key press (not held)

                    // Check if Puff Gem is in OFF-HAND and we're right-clicking
                    if (offHandHasPuff && !isLookingAtBlock(client) && !isLookingAtEntity(client)) {
                        // GROUP BREEZY BASH (off-hand right-click)
                        ClientPlayNetworking.send(new GroupBashPayload());
                        client.player.sendMessage(net.minecraft.text.Text.literal("Group Bash sent!"), true);
                    }
                    // Check if Puff Gem is in MAIN-HAND and we're right-clicking air
                    else if (mainHandHasPuff && !isLookingAtBlock(client) && !isLookingAtEntity(client)) {
                        // DASH (main hand right-click in air)
                        ClientPlayNetworking.send(new DashPayload());
                        client.player.sendMessage(net.minecraft.text.Text.literal("Dash sent!"), true);
                    }
                }
                wasPressingUse = pressingUse;

                // ===== LEFT-CLICK DETECTION (Breezy Bash) =====
                boolean pressingAttack = client.options.attackKey.isPressed();
                if (pressingAttack && !wasPressingAttack) { // Detect key press
                    HitResult hit = client.crosshairTarget;
                    if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                        EntityHitResult entityHit = (EntityHitResult) hit;
                        Entity target = entityHit.getEntity();

                        // Only trigger if Puff Gem is in main hand (for left-click attacks)
                        if (mainHandHasPuff) {
                            ClientPlayNetworking.send(new BreezyBashPayload(target.getId()));
                            client.player.sendMessage(net.minecraft.text.Text.literal("Breezy Bash sent! Target: " + target.getId()), true);
                        }
                    }
                }
                wasPressingAttack = pressingAttack;
            }
        });
    }

    /**
     * Check if main hand has Puff Gem
     */
    private static boolean isMainHandPuffGem(MinecraftClient client) {
        if (client.player == null) return false;
        String mainHandItem = client.player.getMainHandStack().getItem().toString();
        return mainHandItem.contains("puff_gem");
    }

    /**
     * Check if off-hand has Puff Gem
     */
    private static boolean isOffHandPuffGem(MinecraftClient client) {
        if (client.player == null) return false;
        String offHandItem = client.player.getOffHandStack().getItem().toString();
        return offHandItem.contains("puff_gem");
    }

    /**
     * Check if player is looking at a block
     */
    private static boolean isLookingAtBlock(MinecraftClient client) {
        HitResult hit = client.crosshairTarget;
        return hit != null && hit.getType() == HitResult.Type.BLOCK;
    }

    /**
     * Check if player is looking at an entity
     */
    private static boolean isLookingAtEntity(MinecraftClient client) {
        HitResult hit = client.crosshairTarget;
        return hit != null && hit.getType() == HitResult.Type.ENTITY;
    }
}