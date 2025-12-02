package com.epimon.game.states;

/**
 * Classe abstraite représentant un état du jeu.
 * Chaque état (menu, combat, exploration) hérite de cette classe et implémente son cycle de vie.
 */
public abstract class GameState {

    public abstract void enter();

    public abstract void update(float deltaTime);

    public abstract void render();

    public abstract void exit();
}
