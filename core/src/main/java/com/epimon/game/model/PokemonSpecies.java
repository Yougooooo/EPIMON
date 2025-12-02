package com.epimon.game.model;

import com.epimon.game.enums.EvolutionStage;
import com.epimon.game.enums.PokemonType;

import java.util.List;
import java.util.Map;

/**
 * Définit une espèce de Pokémon avec son nom, ses types, ses stats et ses attaques pour chaque stade d'évolution.
 */
public class PokemonSpecies {
    private String name;
    private List<PokemonType> types;

    private Map<EvolutionStage, Stats> statsByStage;

    private Map<EvolutionStage, List<Move>> movesByStage;

    public PokemonSpecies(String name, List<PokemonType> types,
                           Map<EvolutionStage, Stats> statsByStage,
                           Map<EvolutionStage, List<Move>> movesByStage){
        this.name = name;
        this.types = types;
        this.statsByStage = statsByStage;
        this.movesByStage = movesByStage;
    }

    public String getName(){ return name; }
    public List<PokemonType> getTypes() { return types; }

    public Stats getStats(EvolutionStage evolutionStage){
        return statsByStage.get(evolutionStage);

    }

    public List<Move> getMoves(EvolutionStage evolutionStage){
        return movesByStage.get(evolutionStage);
    }
}
