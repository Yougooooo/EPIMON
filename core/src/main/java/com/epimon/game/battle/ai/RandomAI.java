package com.epimon.game.battle.ai;

import com.epimon.game.model.Move;
import com.epimon.game.model.Pokemon;

import java.util.Random;
import java.util.List;

/**
 * IA qui choisit une attaque aléatoire parmi celles disponibles.
 */
public class RandomAI implements BattleAI{
    private Random random = new Random();

    @Override
    public Move chooseMove(Pokemon own, Pokemon opponent){
        List<Move> moves = own.getMoves();
        return moves.get(random.nextInt(moves.size()));
    }
}
