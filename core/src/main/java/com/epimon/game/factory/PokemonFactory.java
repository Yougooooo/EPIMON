package com.epimon.game.factory;

import com.epimon.game.enums.EvolutionStage;
import com.epimon.game.enums.PokemonType;
import com.epimon.game.model.Move;
import com.epimon.game.model.Pokemon;
import com.epimon.game.model.PokemonSpecies;
import com.epimon.game.model.Stats;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Singleton gérant la création de Pokémons avec leurs statistiques, types et attaques par stade d'évolution.
 * Contient la base de données de toutes les espèces disponibles (Ugo, Simon, Brice, Jonthaen).
 */
public class PokemonFactory {
    private static PokemonFactory instance;
    private Map<String, PokemonSpecies> database;

    private PokemonFactory(){
        database = new HashMap<>();
        initializeUgo();
        initializeSimon();
        initializeBrice();
        initializeJonthaen();
    }

    public static PokemonFactory getInstance() {
        if (instance == null) {
            instance = new PokemonFactory();
        }
        return instance;
    }

    public Pokemon createPokemon(String name, EvolutionStage evolutionStage){
        PokemonSpecies species = database.get(name);
        if (species == null) {
            throw new IllegalArgumentException("Espèce inconnue: " + name);
        }

        if (species.getStats(evolutionStage) == null) {
            throw new IllegalArgumentException(name + " n'existe pas au stade " + evolutionStage);
        }

        return new Pokemon(species, evolutionStage);
    }

    public PokemonSpecies getSpecies(String name){
        return database.get(name);
    }

    private void initializeUgo(){
        Move Hydrocanon = new Move("Hydrocanon", PokemonType.WATER, 15);
        Move BallOmbre = new Move("Ball'Ombre", PokemonType.GHOST, 25);
        Move LaserGlace = new Move("Laser Glace", PokemonType.ICE, 20);
        Move Morsure = new Move("Morsure", PokemonType.DARK, 40);

        Map<EvolutionStage, Stats> stats = Map.of(
            EvolutionStage.STARTER, new Stats(80, 55),
            EvolutionStage.EVOLUTION_1, new Stats(100, 55),
            EvolutionStage.EVOLUTION_2, new Stats(150, 55)
        );

        Map<EvolutionStage, List<Move>> movesByStage = Map.of(
            EvolutionStage.STARTER, List.of(Hydrocanon, BallOmbre),
            EvolutionStage.EVOLUTION_1, List.of(Hydrocanon, BallOmbre, LaserGlace),
            EvolutionStage.EVOLUTION_2, List.of(Hydrocanon, BallOmbre, LaserGlace, Morsure)
        );

        PokemonSpecies ugo = new PokemonSpecies(
            "Ugo",
            List.of(PokemonType.WATER),
            stats,
            movesByStage
        );

        database.put("Ugo", ugo);
    }

    private void initializeSimon(){
        Move LanceFlammes = new Move("Lance-Flammes", PokemonType.FIRE, 10);
        Move CruAile = new Move("Cru-Aile", PokemonType.FLYING, 15);
        Move DanseFlammes = new Move("Danse flammes", PokemonType.FIRE, 40);
        Move Lamedair = new Move("Lame d’air", PokemonType.FLYING, 20);

        Map<EvolutionStage, Stats> stats = Map.of(
            EvolutionStage.STARTER, new Stats(80, 70),
            EvolutionStage.EVOLUTION_1, new Stats(100, 70),
            EvolutionStage.EVOLUTION_2, new Stats(150, 70)
        );

        Map<EvolutionStage, List<Move>> movesByStage = Map.of(
            EvolutionStage.STARTER, List.of(LanceFlammes, CruAile),
            EvolutionStage.EVOLUTION_1, List.of(LanceFlammes, CruAile, Lamedair),
            EvolutionStage.EVOLUTION_2, List.of(LanceFlammes, CruAile, Lamedair, DanseFlammes)
        );

        PokemonSpecies simon = new PokemonSpecies(
            "Simon",
            List.of(PokemonType.FIRE),
            stats,
            movesByStage
        );

        database.put("Simon", simon);
    }

    private void initializeBrice(){
        Move FouetLianes = new Move("Fouet Lianes", PokemonType.GRASS, 15);
        Move TranchHerbe = new Move("Tranch'herbe", PokemonType.GRASS, 20);
        Move CloseCombat = new Move("Close Combat ", PokemonType.FIGHTING, 40);
        Move Ultimawashi = new Move("Ultimawashi", PokemonType.FIGHTING, 50);

        Map<EvolutionStage, Stats> stats = Map.of(
            EvolutionStage.STARTER, new Stats(80, 35),
            EvolutionStage.EVOLUTION_1, new Stats(100, 35),
            EvolutionStage.EVOLUTION_2, new Stats(150, 35)
        );

        Map<EvolutionStage, List<Move>> movesByStage = Map.of(
            EvolutionStage.STARTER, List.of(FouetLianes, TranchHerbe),
            EvolutionStage.EVOLUTION_1, List.of(FouetLianes, TranchHerbe, CloseCombat),
            EvolutionStage.EVOLUTION_2, List.of(FouetLianes, TranchHerbe, CloseCombat, Ultimawashi)
        );

        PokemonSpecies brice = new PokemonSpecies(
            "Brice",
            List.of(PokemonType.GRASS),
            stats,
            movesByStage
        );

        database.put("Brice", brice);
    }

    private void initializeJonthaen(){
        Move PulseObscur  = new Move("Pulse Obscur ", PokemonType.DARK, 25);
        Move GriffeSpectrale = new Move("Griffe Spectrale", PokemonType.GHOST, 30);
        Move MalédictionNoire = new Move("Malédiction Noire", PokemonType.DARK, 35);

        Map<EvolutionStage, Stats> stats = Map.of(
            EvolutionStage.EVOLUTION_2, new Stats(150, 75)
        );

        Map<EvolutionStage, List<Move>> movesByStage = Map.of(
            EvolutionStage.EVOLUTION_2, List.of(PulseObscur, GriffeSpectrale, MalédictionNoire)
        );

        PokemonSpecies jonthaen = new PokemonSpecies(
            "Jonthaen",
            List.of(PokemonType.GHOST),
            stats,
            movesByStage
        );

        database.put("Jonthaen", jonthaen);
    }
}
