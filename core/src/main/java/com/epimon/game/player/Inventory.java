package com.epimon.game.player;

import com.epimon.game.items.Consumable;
import com.epimon.game.model.Pokemon;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gère l'inventaire du joueur avec les objets consommables (Potions, Revives).
 */
public class Inventory {
    private final Map<Consumable, Integer> consumables = new LinkedHashMap<>();

    public void addItem(Consumable item, int amount) {
        if (amount <= 0) {
            return;
        }
        int current = consumables.getOrDefault(item, 0);
        consumables.put(item, current + amount);
    }

    public int getQuantity(Consumable item) {
        return consumables.getOrDefault(item, 0);
    }

    public boolean hasItem(Consumable item) {
        return getQuantity(item) > 0;
    }

    public boolean useItem(Consumable item, Pokemon target) {
        int quantity = getQuantity(item);
        if (quantity <= 0) {
            return false;
        }

        quantity--;
        if (quantity <= 0) {
            consumables.remove(item);
        } else {
            consumables.put(item, quantity);
        }

        return true;
    }

    public Map<Consumable, Integer> getConsumables() {
        return Map.copyOf(consumables);
    }
}
