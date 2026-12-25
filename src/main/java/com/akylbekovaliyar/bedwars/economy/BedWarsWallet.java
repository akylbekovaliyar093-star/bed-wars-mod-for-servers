package com.akylbekovaliyar.bedwars.economy;

/** Match currency balance. Persistence and HUD synchronization are added by later systems. */
public final class BedWarsWallet {
    private int balance;

    public int balance() {
        return balance;
    }

    public void add(CurrencyType currency, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        balance = Math.addExact(balance, Math.multiplyExact(currency.value(), amount));
    }

    public boolean canAfford(int price) {
        return price >= 0 && balance >= price;
    }

    public boolean spend(int price) {
        if (!canAfford(price)) {
            return false;
        }
        balance -= price;
        return true;
    }

    public void reset() {
        balance = 0;
    }
}
