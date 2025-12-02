package com.epimon.game.model;

import com.epimon.game.battle.TypeEffectiveness;
import com.epimon.game.enums.PokemonType;

/**
 * Représente une attaque avec un nom, un type et une puissance.
 * Calcule les dégâts en fonction des types et de l'efficacité.
 */
public class Move {
    private String name;
    private PokemonType type;
    private int power;

    public Move(String name, PokemonType type, int power){
        this.name = name;
        this.type = type;
        this.power = power;
    }

    public int use(Pokemon attacker, Pokemon target) {
        int baseDamage = this.power;

        float typeMultiplier = 1.0f;
        for (PokemonType defenseType : target.getSpecies().getTypes()) {
            typeMultiplier *= TypeEffectiveness.getMultiplier(this.type, defenseType);
        }

        return (int)(baseDamage * typeMultiplier);
    }

    public int getPower() { return power; }
    public PokemonType getType() { return type; }
    public String getName() { return name; }
}
