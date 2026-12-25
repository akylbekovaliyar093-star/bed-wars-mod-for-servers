package com.akylbekovaliyar.bedwars.economy;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;

/** Resource pickup values used by the BedWars shop economy. */
public enum CurrencyType {
    IRON(Items.IRON_INGOT, 16),
    GOLD(Items.GOLD_INGOT, 50),
    DIAMOND(Items.DIAMOND, 250),
    EMERALD(Items.EMERALD, 1000);

    private final Item item;
    private final int value;

    CurrencyType(Item item, int value) {
        this.item = item;
        this.value = value;
    }

    public Item item() {
        return item;
    }

    public int value() {
        return value;
    }
}
