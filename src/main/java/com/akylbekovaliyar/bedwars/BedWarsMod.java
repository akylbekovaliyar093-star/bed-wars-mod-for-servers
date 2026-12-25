package com.akylbekovaliyar.bedwars;

import com.akylbekovaliyar.bedwars.game.BedWarsCommands;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(BedWarsMod.MOD_ID)
public final class BedWarsMod {
    public static final String MOD_ID = "bedwars";

    public BedWarsMod() {
        MinecraftForge.EVENT_BUS.addListener(BedWarsCommands::register);
    }
}
