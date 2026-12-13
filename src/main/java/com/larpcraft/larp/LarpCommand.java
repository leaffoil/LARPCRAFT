package com.larpcraft.larp;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class LarpCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                    Commands.literal("larp")
                            .executes(LarpCommand::listCharacters)
                            .then(Commands.argument("name", StringArgumentType.word())
                                    .suggests(LarpCommand::suggestCharacters)
                                    .executes(LarpCommand::selectCharacter))
            );
            dispatcher.register(
                    Commands.literal("unlarp")
                            .executes(LarpCommand::unlarp)
            );
            dispatcher.register(
                    Commands.literal("larpinfo")
                            .executes(LarpCommand::infoForSelf)
                            .then(Commands.argument("name", StringArgumentType.word())
                                    .suggests(LarpCommand::suggestCharacters)
                                    .executes(LarpCommand::infoForName))
            );
        });
    }

    private static int listCharacters(CommandContext<CommandSourceStack> context) {
        reply(context, "Usage: /larp <name>. Available: " + characterIds());
        return 1;
    }

    private static int selectCharacter(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String name = StringArgumentType.getString(context, "name");
        Optional<LarpCharacter> found = CharacterRegistry.get(name);

        if (found.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown character: " + name));
            return 0;
        }

        LarpCharacter character = found.get();
        ServerPlayer player = context.getSource().getPlayerOrException();

        if (TimeStop.isFrozen(player.getUUID())) {
            context.getSource().sendFailure(Component.literal("You are frozen in time."));
            return 0;
        }

        TimeStop.stopIfOwner(player);
        ComboHits.cancel(player.getUUID());
        SkillItems.removeAll(player);
        SkillBuffs.clear(player);
        PassiveAbilities.clearPassives(player);

        PlayerCharacters.set(player.getUUID(), character.id());
        PassiveAbilities.apply(player, character.id());
        SkillItems.give(player, character.id());

        reply(context, "You are now larping as " + character.displayName() + ". " + character.description());
        reply(context, ActiveAbilities.describe(character.id()));
        return 1;
    }

    private static int unlarp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();

        if (TimeStop.isFrozen(player.getUUID())) {
            context.getSource().sendFailure(Component.literal("You are frozen in time."));
            return 0;
        }

        if (PlayerCharacters.get(player.getUUID()).isEmpty()) {
            context.getSource().sendFailure(Component.literal("You are not larping as anyone."));
            return 0;
        }

        PlayerCharacters.clear(player.getUUID());
        TimeStop.stopIfOwner(player);
        ComboHits.cancel(player.getUUID());
        SkillItems.removeAll(player);
        SkillBuffs.clear(player);
        PassiveAbilities.clearPassives(player);

        reply(context, "You stopped larping.");
        return 1;
    }

    private static int infoForSelf(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Optional<String> chosen = PlayerCharacters.get(player.getUUID());

        if (chosen.isEmpty()) {
            reply(context, "Usage: /larpinfo <name>. Available: " + characterIds());
            return 1;
        }
        return showInfo(context, chosen.get());
    }

    private static int infoForName(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "name");
        return showInfo(context, name);
    }

    private static int showInfo(CommandContext<CommandSourceStack> context, String name) {
        Optional<LarpCharacter> found = CharacterRegistry.get(name);

        if (found.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown character: " + name));
            return 0;
        }

        reply(context, CharacterInfo.text(found.get()));
        return 1;
    }

    private static void reply(CommandContext<CommandSourceStack> context, String message) {
        context.getSource().sendSuccess(() -> Component.literal(message), false);
    }

    private static String characterIds() {
        List<String> ids = new ArrayList<>();
        for (LarpCharacter character : CharacterRegistry.all()) {
            ids.add(character.id());
        }
        return String.join(", ", ids);
    }

    private static CompletableFuture<Suggestions> suggestCharacters(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        String typed = builder.getRemainingLowerCase();
        for (LarpCharacter character : CharacterRegistry.all()) {
            if (character.id().startsWith(typed)) {
                builder.suggest(character.id());
            }
        }
        return builder.buildFuture();
    }
}