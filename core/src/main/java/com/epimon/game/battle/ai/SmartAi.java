package com.epimon.game.battle.ai;

import com.epimon.game.battle.TypeEffectiveness;
import com.epimon.game.enums.PokemonType;
import com.epimon.game.model.Move;
import com.epimon.game.model.Pokemon;

import java.util.List;

/**
 * IA intelligente qui choisit l'attaque la plus efficace en fonction des types du Pokémon adverse.
 */
public class SmartAi implements BattleAI{
    @Override
    public Move chooseMove(Pokemon own, Pokemon opponent){
        List<Move> moves = own.getMoves();

        Move bestMove = moves.get(0);
        int bestDamage = calculateDamage(bestMove, opponent);

        for (Move move : moves){
            int damage = calculateDamage(move, opponent);
            if (damage > bestDamage){
                bestMove = move;
                bestDamage = damage;
            }
        }
        return bestMove;
    }

    private int calculateDamage(Move move, Pokemon target) {
        int baseDamage = move.getPower();

        float typeMultiplier = 1.0f;
        for (PokemonType defenseType : target.getSpecies().getTypes()) {
            typeMultiplier *= TypeEffectiveness.getMultiplier(move.getType(), defenseType);
        }

        return (int)(baseDamage * typeMultiplier);
    }
}
