package com.epimon.game.items;

import com.epimon.game.model.Pokemon;

/**
 * Représente un objet consommable (Potion, Super Potion, Revive, Max Revive).
 * Définit les prix, les effets de soin et de réanimation.
 */
public class Consumable {

    private final String name;
    private final int price;
    private final int healAmount;
    private final boolean revive;
    private final boolean fullHealOnRevive;

    public Consumable(String name, int price, int healAmount,
                      boolean revive, boolean fullHealOnRevive) {
        this.name = name;
        this.price = price;
        this.healAmount = healAmount;
        this.revive = revive;
        this.fullHealOnRevive = fullHealOnRevive;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getHealAmount() {
        return healAmount;
    }

    public boolean isReviveItem() {
        return revive;
    }

    public boolean isFullHealOnRevive() {
        return fullHealOnRevive;
    }

    @Override
    public String toString() {
        return "Consumable{" +
            "name='" + name + '\'' +
            ", price=" + price +
            ", healAmount=" + healAmount +
            ", revive=" + revive +
            ", fullHealOnRevive=" + fullHealOnRevive +
            '}';
    }

    public void applyTo(Pokemon target) {
        if (revive) {
            if (!target.isFainted()) {
                return;
            }
            if (fullHealOnRevive) {
                target.reviveFull();
            } else {
                target.reviveHalf();
            }
        } else {
            if (target.isFainted()) {
                return;
            }
            target.heal(healAmount);
        }
    }

    public static final Consumable POTION =
        new Consumable("Potion", 50, 20, false, false);

    public static final Consumable SUPER_POTION =
        new Consumable("Super Potion", 100, 50, false, false);

    public static final Consumable REVIVE =
        new Consumable("Rappel", 500, 0, true, false);

    public static final Consumable MAX_REVIVE =
        new Consumable("Super Rappel", 750, 0, true, true);
}
