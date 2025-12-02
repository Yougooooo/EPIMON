package com.epimon.game.battle;

/**
 * Encapsule le résultat d'un combat avec la victoire/défaite, l'expérience et l'argent gagnés.
 */
public class BattleResult {
    private boolean playerWon;
    private int expGained;
    private int moneyGained;

    public BattleResult(boolean playerWon, int expGained, int moneyGained) {
        this.playerWon = playerWon;
        this.expGained = expGained;
        this.moneyGained = moneyGained;
    }

    public boolean isPlayerWon() { return playerWon; }
    public int getExpGained() { return expGained; }
    public int getMoneyGained() { return moneyGained; }
}
