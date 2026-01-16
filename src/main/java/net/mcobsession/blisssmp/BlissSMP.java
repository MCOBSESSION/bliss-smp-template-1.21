package net.mcobsession.blisssmp;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.mcobsession.blisssmp.command.BlissCommand;
import net.mcobsession.blisssmp.event.GemTickHandler;
import net.mcobsession.blisssmp.event.PuffSculkHandler;
import net.mcobsession.blisssmp.gem.GemRegistry;
import net.mcobsession.blisssmp.gem.impl.PuffGem;
import net.mcobsession.blisssmp.network.*;
import net.mcobsession.blisssmp.registry.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BlissSMP implements ModInitializer {

	public static final String MOD_ID = "blisssmpmod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// Register gem items first
		ModItems.register();

		// Register gems
		GemRegistry.registerGems();

		// Register event handlers
		GemTickHandler.register();
		PuffSculkHandler.register();

		// Register Puff Gem passives (fall damage immunity, etc.)
		net.mcobsession.blisssmp.event.PuffGemPassives.register();

		// Register commands
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			BlissCommand.register(dispatcher);
		});

		// ========== REGISTER NETWORK PAYLOADS ==========
		registerNetworkPayloads();
	}

	private void registerNetworkPayloads() {
		// Register C2S payload types
		PayloadTypeRegistry.playC2S().register(DoubleJumpPayload.ID, DoubleJumpPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(DashPayload.ID, DashPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(BreezyBashPayload.ID, BreezyBashPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(GroupBashPayload.ID, GroupBashPayload.CODEC);

		// Register handlers
		ServerPlayNetworking.registerGlobalReceiver(DoubleJumpPayload.ID, (payload, context) -> {
			context.player().getServer().execute(() -> {
				ServerPlayerEntity player = context.player();
				if (hasActivePuffGem(player)) {
					PuffGem.handleDoubleJump(player);
				}
			});
		});

		ServerPlayNetworking.registerGlobalReceiver(DashPayload.ID, (payload, context) -> {
			context.player().getServer().execute(() -> {
				ServerPlayerEntity player = context.player();
				LOGGER.info("Dash packet received from player: " + player.getName().getString());
				if (hasActivePuffGem(player)) {
					PuffGem.handleDash(player);
				} else {
					player.sendMessage(Text.literal("You need to hold a Puff Gem!")
							.formatted(net.minecraft.util.Formatting.RED), true);
				}
			});
		});

		ServerPlayNetworking.registerGlobalReceiver(BreezyBashPayload.ID, (payload, context) -> {
			context.player().getServer().execute(() -> {
				ServerPlayerEntity player = context.player();
				LOGGER.info("Breezy Bash packet received from player: " + player.getName().getString());
				if (hasActivePuffGem(player)) {
					Entity target = player.getWorld().getEntityById(payload.entityId());
					if (target != null) {
						PuffGem.handleBreezyBash(player, target);
					} else {
						player.sendMessage(Text.literal("Target not found!")
								.formatted(net.minecraft.util.Formatting.RED), true);
					}
				} else {
					player.sendMessage(Text.literal("You need to hold a Puff Gem!")
							.formatted(net.minecraft.util.Formatting.RED), true);
				}
			});
		});

		ServerPlayNetworking.registerGlobalReceiver(GroupBashPayload.ID, (payload, context) -> {
			context.player().getServer().execute(() -> {
				ServerPlayerEntity player = context.player();
				LOGGER.info("Group Bash packet received from player: " + player.getName().getString());
				if (hasActivePuffGem(player)) {
					PuffGem.handleGroupBreezyBash(player);
				} else {
					player.sendMessage(Text.literal("You need to hold a Puff Gem!")
							.formatted(net.minecraft.util.Formatting.RED), true);
				}
			});
		});
	}

	/**
	 * Check if player has Puff Gem in either hand
	 */
	private boolean hasActivePuffGem(ServerPlayerEntity player) {
		String mainHand = player.getMainHandStack().getItem().toString();
		String offHand = player.getOffHandStack().getItem().toString();
		return mainHand.contains("puff_gem") || offHand.contains("puff_gem");
	}
}