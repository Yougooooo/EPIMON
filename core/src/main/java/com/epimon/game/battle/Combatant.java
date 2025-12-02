package com.epimon.game.battle;

import com.epimon.game.model.Move;
import com.epimon.game.model.Pokemon;

/**
 * Interface représentant un combattant (joueur ou ennemi) capable de choisir une attaque.
 */
public interface Combatant {
    Pokemon getPokemon();
    Move chooseMove();
}
