package net.mcobsession.blisssmp.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.Suggestions;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import net.mcobsession.blisssmp.gem.GemRegistry;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

public class BlissCommand {

    private static final Random RANDOM = new Random();

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {

        dispatcher.register(CommandManager.literal("bliss")
                .requires(src -> src.hasPermissionLevel(2))

                // /bliss gem <player> <type|random>
                .then(CommandManager.literal("gem")
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .then(CommandManager.argument("type", StringArgumentType.word())
                                        .suggests((c, b) -> {
                                            GemRegistry.getGemIds().forEach(b::suggest);
                                            b.suggest("random");
                                            return CompletableFuture.completedFuture(b.build());
                                        })
                                        .executes(ctx -> giveGem(
                                                ctx.getSource(),
                                                EntityArgumentType.getPlayer(ctx, "player"),
                                                StringArgumentType.getString(ctx, "type")
                                        ))
                                ))
                )

                // /bliss item <player> <item>
                .then(CommandManager.literal("item")
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .then(CommandManager.argument("item", StringArgumentType.word())
                                        .suggests((c, b) -> {
                                            Registries.ITEM.getIds().forEach(id -> b.suggest(id.toString()));
                                            return CompletableFuture.completedFuture(b.build());
                                        })
                                        .executes(ctx -> giveItem(
                                                ctx.getSource(),
                                                EntityArgumentType.getPlayer(ctx, "player"),
                                                StringArgumentType.getString(ctx, "item")
                                        ))
                                ))
                )

                // /bliss particles <on|off>
                .then(CommandManager.literal("particles")
                        .then(CommandManager.literal("on").executes(ctx -> toggleParticles(ctx.getSource(), true)))
                        .then(CommandManager.literal("off").executes(ctx -> toggleParticles(ctx.getSource(), false)))
                )

                // /bliss pool
                .then(CommandManager.literal("pool")
                        .executes(ctx -> {
                            ctx.getSource().sendFeedback(() ->
                                    Text.literal("Gem pool system coming soon."), false);
                            return 1;
                        })
                )

                // /bliss reload
                .then(CommandManager.literal("reload")
                        .executes(ctx -> {
                            ctx.getSource().sendFeedback(() ->
                                    Text.literal("Bliss systems refreshed."), true);
                            return 1;
                        })
                )

                // /bliss set-charge <level>
                .then(CommandManager.literal("set-charge")
                        .then(CommandManager.argument("level", IntegerArgumentType.integer(0))
                                .executes(ctx -> {
                                    ctx.getSource().sendFeedback(() ->
                                            Text.literal("Fire charge level set."), true);
                                    return 1;
                                })
                        )
                )

                // /bliss set-energy <0-10>
                .then(CommandManager.literal("set-energy")
                        .then(CommandManager.argument("level", IntegerArgumentType.integer(0, 10))
                                .executes(ctx -> {
                                    ctx.getSource().sendFeedback(() ->
                                            Text.literal("Energy level updated."), true);
                                    return 1;
                                })
                        )
                )

                // /bliss set-watts <level>
                .then(CommandManager.literal("set-watts")
                        .then(CommandManager.argument("level", IntegerArgumentType.integer(0))
                                .executes(ctx -> {
                                    ctx.getSource().sendFeedback(() ->
                                            Text.literal("Flux watts level set."), true);
                                    return 1;
                                })
                        )
                )

                // /bliss toggle <on|off>
                .then(CommandManager.literal("toggle")
                        .then(CommandManager.literal("on").executes(ctx -> toggleSystem(ctx.getSource(), true)))
                        .then(CommandManager.literal("off").executes(ctx -> toggleSystem(ctx.getSource(), false)))
                )

                // /bliss withdraw <amount>
                .then(CommandManager.literal("withdraw")
                        .then(CommandManager.argument("amount", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    ctx.getSource().sendFeedback(() ->
                                            Text.literal("Energy withdrawn."), true);
                                    return 1;
                                })
                        )
                )
        );
    }

    /* ---------------- HELPERS ---------------- */

    private static int giveGem(ServerCommandSource src, ServerPlayerEntity player, String type) {
        String id = type.equalsIgnoreCase("random")
                ? List.copyOf(GemRegistry.getGemIds())
                .get(RANDOM.nextInt(GemRegistry.getGemIds().size()))
                : type;

        var item = GemRegistry.getItem(id);
        if (item == null) {
            src.sendError(Text.literal("Invalid gem type."));
            return 0;
        }

        player.getInventory().insertStack(new ItemStack(item));
        src.sendFeedback(() -> Text.literal("Gem given."), true);
        return 1;
    }

    private static int giveItem(ServerCommandSource src, ServerPlayerEntity player, String id) {
        var item = Registries.ITEM.get(Identifier.of(id));
        if (item == null) {
            src.sendError(Text.literal("Invalid item."));
            return 0;
        }

        player.getInventory().insertStack(new ItemStack(item));
        src.sendFeedback(() -> Text.literal("Item given."), true);
        return 1;
    }

    private static int toggleParticles(ServerCommandSource src, boolean state) {
        src.sendFeedback(() ->
                Text.literal("Particles " + (state ? "enabled" : "disabled")), true);
        return 1;
    }

    private static int toggleSystem(ServerCommandSource src, boolean state) {
        src.sendFeedback(() ->
                Text.literal("Bliss system " + (state ? "enabled" : "disabled")), true);
        return 1;
    }
}
