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

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = BedWarsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BedWarsCommands {
    private static final Map<UUID, BedWarsMode> SELECTED_MODES = new HashMap<>();
    private static final Map<BedWarsMode, List<UUID>> QUEUES = new EnumMap<>(BedWarsMode.class);
    private static final Map<UUID, TeamAssignment> ASSIGNMENTS = new HashMap<>();
    private static final String[] TEAM_NAMES = {"Red", "Blue", "Green", "Yellow"};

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
                        .executes(context -> showSelectedMode(context.getSource())))
                .then(Commands.literal("join")
                        .executes(context -> joinQueue(context.getSource())))
                .then(Commands.literal("leave")
                        .executes(context -> leaveQueue(context.getSource())))
                .then(Commands.literal("teams")
                        .executes(context -> showTeams(context.getSource()))));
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
        ServerPlayer player = source.getPlayer();
        if (ASSIGNMENTS.containsKey(player.getUUID())) {
            source.sendFailure(Component.literal("Leave your current queue before changing mode."));
            return 0;
        }

        BedWarsMode selected = BedWarsMode.allModes().stream()
                .filter(mode -> mode.displayName().equalsIgnoreCase(requestedName))
                .findFirst()
                .orElse(null);

        if (selected == null) {
            source.sendFailure(Component.literal(
                    "Unknown BedWars mode. Use /bw modes to see available modes."));
            return 0;
        }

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

    private static int joinQueue(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        UUID playerId = player.getUUID();

        if (ASSIGNMENTS.containsKey(playerId)) {
            TeamAssignment current = ASSIGNMENTS.get(playerId);
            source.sendFailure(Component.literal(
                    "You are already in " + current.mode().displayName()
                            + " on the " + TEAM_NAMES[current.teamIndex()] + " team."));
            return 0;
        }

        BedWarsMode mode = SELECTED_MODES.get(playerId);
        if (mode == null) {
            source.sendFailure(Component.literal("Select a mode first: /bw select <mode>."));
            return 0;
        }

        List<UUID> queue = QUEUES.computeIfAbsent(mode, ignored -> new ArrayList<>());
        if (queue.size() >= mode.maxPlayers()) {
            source.sendFailure(Component.literal("This BedWars queue is full."));
            return 0;
        }

        int teamIndex = queue.size() % mode.teamCount();
        queue.add(playerId);
        ASSIGNMENTS.put(playerId, new TeamAssignment(mode, teamIndex));

        source.sendSuccess(() -> Component.literal(
                "Joined " + mode.displayName() + ". Your team: "
                        + TEAM_NAMES[teamIndex] + ". Players: " + queue.size()
                        + "/" + mode.maxPlayers() + "."), false);

        if (queue.size() == mode.maxPlayers()) {
            source.sendSuccess(() -> Component.literal(
                    "The " + mode.displayName() + " queue is full. Team assignment is complete."),
                    false);
        }
        return 1;
    }

    private static int leaveQueue(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        UUID playerId = player.getUUID();
        TeamAssignment assignment = ASSIGNMENTS.remove(playerId);

        if (assignment == null) {
            source.sendFailure(Component.literal("You are not in a BedWars queue."));
            return 0;
        }

        List<UUID> queue = QUEUES.get(assignment.mode());
        if (queue != null) {
            queue.remove(playerId);
            if (queue.isEmpty()) {
                QUEUES.remove(assignment.mode());
            } else {
                rebalanceQueue(assignment.mode(), queue);
            }
        }

        source.sendSuccess(() -> Component.literal(
                "You left the " + assignment.mode().displayName() + " queue."), false);
        return 1;
    }

    private static void rebalanceQueue(BedWarsMode mode, List<UUID> queue) {
        for (int i = 0; i < queue.size(); i++) {
            ASSIGNMENTS.put(queue.get(i), new TeamAssignment(mode, i % mode.teamCount()));
        }
    }

    private static int showTeams(CommandSourceStack source) {
        ServerPlayer viewer = source.getPlayer();
        TeamAssignment assignment = ASSIGNMENTS.get(viewer.getUUID());
        if (assignment == null) {
            source.sendFailure(Component.literal("Join a queue first with /bw join."));
            return 0;
        }

        List<UUID> queue = QUEUES.getOrDefault(assignment.mode(), List.of());
        source.sendSuccess(() -> Component.literal(
                "Teams for " + assignment.mode().displayName() + ":"), false);

        for (int team = 0; team < assignment.mode().teamCount(); team++) {
            final int teamIndex = team;
            String members = queue.stream()
                    .filter(id -> {
                        TeamAssignment memberAssignment = ASSIGNMENTS.get(id);
                        return memberAssignment != null && memberAssignment.teamIndex() == teamIndex;
                    })
                    .map(id -> {
                        ServerPlayer online = source.getServer().getPlayerList().getPlayer(id);
                        return online == null ? "Offline player" : online.getGameProfile().getName();
                    })
                    .reduce((first, second) -> first + ", " + second)
                    .orElse("empty");
            source.sendSuccess(() -> Component.literal(
                    TEAM_NAMES[teamIndex] + ": " + members), false);
        }
        return queue.size();
    }

    private record TeamAssignment(BedWarsMode mode, int teamIndex) {
    }
}
