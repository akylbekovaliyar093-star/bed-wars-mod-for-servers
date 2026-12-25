# BedWars Mod

Minecraft Forge 1.21.11 mod project.

## Build

The project is built by GitHub Actions on every push to `main`. The build uses Java 21 and publishes the mod JAR as a workflow artifact.

## Planned gameplay

- BedWars modes: 1x1, 2x2, 1x1x1, 1x1x1x1, 2x2x2x2, 3x3, 3x3x3, 3x3x3x3, 4x4, 4x4x4, 4x4x4x4.
- A separate prebuilt arena for each mode.
- Bot difficulties: Auto, Easy, Normal, Hard, Harder, Insane, Extrene.
- Multiplayer and solo matches with bots.
- Resource currency: iron +16, gold +50, diamond +250, emerald +1000; displayed in the experience-level HUD.
- Shop with 30–50 vanilla-based weapon choices and custom prices.
- Lobby, team selection, PvP cooldown toggle, match result countdown and player statistics.
- Registration/login for server accounts and admin tools.

Gameplay systems will be added in small buildable stages. Passwords must never be stored or displayed in plaintext.
