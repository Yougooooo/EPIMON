package com.epimon.game.model;

/**
 * Contient les statistiques de base d'un Pokémon (PV et vitesse).
 */
public class Stats {
    private int hp;
    private int speed;

    public Stats(int hp, int speed){
        this.hp = hp;
        this.speed = speed;
    }

    public int getHp() { return hp; }
    public int getSpeed() { return speed; }
}

