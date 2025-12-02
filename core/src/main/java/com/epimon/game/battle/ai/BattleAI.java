package com.epimon.game.battle.ai;

import com.epimon.game.model.Move;
import com.epimon.game.model.Pokemon;

/**
 * Interface pour les différentes stratégies d'IA de combat (Random, Smart).
 */
public interface BattleAI {
    Move chooseMove(Pokemon own, Pokemon opponent);
}
