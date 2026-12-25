package com.akylbekovaliyar.bedwars.game;

import java.util.List;

/**
 * The supported BedWars team layouts.
 * The number in each group is the number of players on that team.
 */
public enum BedWarsMode {
    ONE_VS_ONE("1x1", 2, 1),
    TWO_VS_TWO("2x2", 2, 2),
    THREE_TEAMS_ONE("1x1x1", 3, 1),
    FOUR_TEAMS_ONE("1x1x1x1", 4, 1),
    FOUR_TEAMS_TWO("2x2x2x2", 4, 2),
    THREE_VS_THREE("3x3", 2, 3),
    THREE_TEAMS_THREE("3x3x3", 3, 3),
    FOUR_TEAMS_THREE("3x3x3x3", 4, 3),
    FOUR_VS_FOUR("4x4", 2, 4),
    THREE_TEAMS_FOUR("4x4x4", 3, 4),
    FOUR_TEAMS_FOUR("4x4x4x4", 4, 4);

    private final String displayName;
    private final int teamCount;
    private final int playersPerTeam;

    BedWarsMode(String displayName, int teamCount, int playersPerTeam) {
        this.displayName = displayName;
        this.teamCount = teamCount;
        this.playersPerTeam = playersPerTeam;
    }

    public String displayName() {
        return displayName;
    }

    public int teamCount() {
        return teamCount;
    }

    public int playersPerTeam() {
        return playersPerTeam;
    }

    public int maxPlayers() {
        return teamCount * playersPerTeam;
    }

    public static List<BedWarsMode> allModes() {
        return List.of(values());
    }
}
