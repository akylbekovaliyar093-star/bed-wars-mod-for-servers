package com.akylbekovaliyar.bedwars.game;

import com.akylbekovaliyar.bedwars.BedWarsMod;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = BedWarsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BedWarsCommands {
    private static final Map<UUID, BedWarsMode> SELECTED_MODES = new ConcurrentHashMap<>();

    private BedWarsCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("bw")
                .requires(source -> source.getEntity() instanceof ServerPlayer)
                .then(Commands.literal("modes")
                        .executes(context -> showModes(context.getSource())))
                .then(Commands.literal("select")
                        .then(Commands.argument("mode", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                        BedWarsMode.allModes().stream().map(BedWarsMode::displayName),
                                        builder))
                                .executes(context -> selectMode(
                                        context.getSource(),
                                        StringArgumentType.getString(context, "mode")))))
                .then(Commands.literal("selected")
                        .executes(context -> showSelectedMode(context.getSource()))));
    }

    private static int showModes(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("BedWars modes:"), false);
        for (BedWarsMode mode : BedWarsMode.allModes()) {
            source.sendSuccess(() -> Component.literal(
                    mode.displayName() + " — " + mode.teamCount() + " teams, "
                            + mode.playersPerTeam() + " players per team ("
                            + mode.maxPlayers() + " total)"), false);
        }
        return BedWarsMode.allModes().size();
    }

    private static int selectMode(CommandSourceStack source, String requestedName) {
        BedWarsMode selected = BedWarsMode.allModes().stream()
                .filter(mode -> mode.displayName().equalsIgnoreCase(requestedName))
                .findFirst()
                .orElse(null);

        if (selected == null) {
            source.sendFailure(Component.literal(
                    "Unknown BedWars mode. Use /bw modes to see available modes."));
            return 0;
        }

        ServerPlayer player = source.getPlayer();
        SELECTED_MODES.put(player.getUUID(), selected);
        source.sendSuccess(() -> Component.literal(
                "Selected BedWars mode: " + selected.displayName()), false);
        return 1;
    }

    private static int showSelectedMode(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        BedWarsMode selected = SELECTED_MODES.get(player.getUUID());

        if (selected == null) {
            source.sendSuccess(() -> Component.literal(
                    "You have not selected a BedWars mode. Use /bw select <mode>."), false);
            return 0;
        }

        source.sendSuccess(() -> Component.literal(
                "Your selected BedWars mode: " + selected.displayName()), false);
        return 1;
    }
}
