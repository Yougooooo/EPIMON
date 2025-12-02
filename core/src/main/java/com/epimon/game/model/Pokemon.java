package com.epimon.game.model;

import com.epimon.game.enums.EvolutionStage;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente un Pokémon avec ses caractéristiques (espèce, niveau, PV, attaques, stade d'évolution).
 * Gère les dégâts, les soins, les évolutions et les statistiques de combat.
 */
public class Pokemon {
    private PokemonSpecies species;
    private int level;
    private EvolutionStage stage;
    private int currentHp;
    private int maxHp;
    private List<Move> moves;

    public Pokemon(PokemonSpecies species, EvolutionStage stage){
        this.species = species;
        this.stage = stage;
        this.level = 1;

        Stats stats = species.getStats(stage);
        this.maxHp = stats.getHp();
        this.currentHp = this.maxHp;

        this.moves = new ArrayList<>(species.getMoves(stage));
    }

    public void useMove(Move move, Pokemon target) {
        int damage = move.use(this, target);
        target.takeDamage(damage);
    }

    public void takeDamage(int damage){
        this.currentHp = this.currentHp - damage;
        if (this.currentHp < 0) {
            this.currentHp = 0;
        }
    }

    public void heal(int amount) {
        this.currentHp = this.currentHp + amount;
        if (this.currentHp > this.maxHp) {
            this.currentHp = this.maxHp;
        }
    }

    public void reviveHalf() {
        if (!isFainted()) return;

        this.currentHp = this.maxHp / 2;
        if (this.currentHp <= 0 && this.maxHp > 0) {
            this.currentHp = 1;
        }
    }

    public void reviveFull() {
        if (!isFainted()) return;

        this.currentHp = this.maxHp;
    }

    public void evolve() {
        if (!canEvolve()) return;

        this.stage = switch (this.stage){
            case STARTER -> EvolutionStage.EVOLUTION_1;
            case EVOLUTION_1 -> EvolutionStage.EVOLUTION_2;
            case EVOLUTION_2 -> this.stage;
        };

        Stats newStats = species.getStats(stage);
        this.maxHp = newStats.getHp();
        this.currentHp = this.maxHp;
        this.moves = new ArrayList<>(species.getMoves(stage));
    }

    public boolean canEvolve() {
        return this.stage != EvolutionStage.EVOLUTION_2;
    }

    public int getCurrentHp() { return currentHp; }
    public int getMaxHp() { return maxHp; }
    public boolean isFainted() { return currentHp <= 0; }
    public int getSpeed() { return species.getStats(stage).getSpeed(); }
    public List<Move> getMoves() { return moves; }
    public EvolutionStage getStage() { return stage; }
    public PokemonSpecies getSpecies() { return species; }
}
