package com.epimon.game.factory;

import com.epimon.game.battle.Combatant;
import com.epimon.game.battle.ai.BattleAI;
import com.epimon.game.battle.ai.RandomAI;
import com.epimon.game.battle.ai.SmartAi;
import com.epimon.game.enums.EvolutionStage;
import com.epimon.game.model.Move;
import com.epimon.game.model.Pokemon;

/**
 * Factory créant les ennemis et leurs IA pour les différents combats du jeu.
 * Sélectionne l'ennemi approprié en fonction du starter du joueur.
 */
public class EnemyFactory {

    public static BattleAI getBattle1AI() {
        return new RandomAI();
    }

    public static BattleAI getBattle2AI() {
        return new SmartAi();
    }

    public static Combatant createBattle1Enemy(String playerPokemonName){
        String enemyName;

        switch (playerPokemonName.toLowerCase()) {
            case "ugo":
                enemyName = "Simon";
                break;
            case "simon":
                enemyName = "Brice";
                break;
            case "brice":
                enemyName = "Ugo";
                break;
            default:
                enemyName = "Simon";
        }

        Pokemon enemyPokemon = PokemonFactory.getInstance().createPokemon(enemyName, EvolutionStage.STARTER);
        return new EnemyCombatant(enemyPokemon, new RandomAI());
    }

    public static Combatant createBattle2Enemy(String playerPokemonName) {
        String enemyName;

        switch (playerPokemonName.toLowerCase()) {
            case "ugo":
                enemyName = "Brice";
                break;
            case "simon":
                enemyName = "Ugo";
                break;
            case "brice":
                enemyName = "Simon";
                break;
            default:
                enemyName = "Brice";
        }

        Pokemon enemyPokemon = PokemonFactory.getInstance().createPokemon(enemyName, EvolutionStage.EVOLUTION_1);
        return new EnemyCombatant(enemyPokemon, new SmartAi());
    }

    public static Combatant createBattle2_5Enemy(String playerPokemonName) {
        String[] otherStarters = getOtherStarters(playerPokemonName);
        String enemyName = otherStarters[(int) (Math.random() * otherStarters.length)];

        Pokemon enemyPokemon = PokemonFactory.getInstance().createPokemon(enemyName, EvolutionStage.EVOLUTION_2);
        return new EnemyCombatant(enemyPokemon, new SmartAi());
    }

    public static BattleAI getBattle2_5AI() {
        return new SmartAi();
    }

    private static String[] getOtherStarters(String playerPokemonName) {
        switch (playerPokemonName.toLowerCase()) {
            case "ugo":
                return new String[]{"Simon"};
            case "simon":
                return new String[]{"Brice"};
            case "brice":
                return new String[]{"Ugo"};
            default:
                return new String[]{"Simon"};
        }
    }

    public static Combatant createBattle3Enemy() {
        Pokemon jonthaen = PokemonFactory.getInstance().createPokemon("Jonthaen", EvolutionStage.EVOLUTION_2);
        return new EnemyCombatant(jonthaen, new SmartAi());
    }

    public static BattleAI getBattle3AI() {
        return new SmartAi();
    }

    private static class EnemyCombatant implements Combatant{
        private final Pokemon pokemon;
        private final BattleAI ai;

        public EnemyCombatant(Pokemon pokemon, BattleAI ai){
            this.ai = ai;
            this.pokemon = pokemon;
        }

        @Override
        public Pokemon getPokemon(){
            return pokemon;
        }

        @Override
        public Move chooseMove() {
            return ai.chooseMove(pokemon, null);
        }
    }
}
