package com.akylbekovaliyar.bedwars.stats;

/** Persistent-statistics data model. Server-side storage is implemented separately. */
public record PlayerStats(
        int kills,
        int deaths,
        int wins,
        int losses,
        int finalKills,
        int finalDeaths,
        int bedsDestroyed,
        int matchesPlayed,
        int bestKillStreak
) {
    public static PlayerStats empty() {
        return new PlayerStats(0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public PlayerStats withKill() {
        return new PlayerStats(kills + 1, deaths, wins, losses, finalKills, finalDeaths,
                bedsDestroyed, matchesPlayed, bestKillStreak);
    }

    public PlayerStats withDeath() {
        return new PlayerStats(kills, deaths + 1, wins, losses, finalKills, finalDeaths,
                bedsDestroyed, matchesPlayed, bestKillStreak);
    }

    public PlayerStats withWin() {
        return new PlayerStats(kills, deaths, wins + 1, losses, finalKills, finalDeaths,
                bedsDestroyed, matchesPlayed + 1, bestKillStreak);
    }

    public PlayerStats withLoss() {
        return new PlayerStats(kills, deaths, wins, losses + 1, finalKills, finalDeaths,
                bedsDestroyed, matchesPlayed + 1, bestKillStreak);
    }

    public PlayerStats withBedDestroyed() {
        return new PlayerStats(kills, deaths, wins, losses, finalKills, finalDeaths,
                bedsDestroyed + 1, matchesPlayed, bestKillStreak);
    }

    public PlayerStats withFinalKill() {
        return new PlayerStats(kills, deaths, wins, losses, finalKills + 1, finalDeaths,
                bedsDestroyed, matchesPlayed, bestKillStreak);
    }

    public PlayerStats withFinalDeath() {
        return new PlayerStats(kills, deaths, wins, losses, finalKills, finalDeaths + 1,
                bedsDestroyed, matchesPlayed, bestKillStreak);
    }

    public PlayerStats withKillStreakRecord(int streak) {
        return new PlayerStats(kills, deaths, wins, losses, finalKills, finalDeaths,
                bedsDestroyed, matchesPlayed, Math.max(bestKillStreak, streak));
    }
}
