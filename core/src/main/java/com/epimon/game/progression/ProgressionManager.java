package com.epimon.game.progression;

/**
 * Singleton gérant la progression du joueur à travers les 4 combats du jeu.
 * Suit les combats terminés et détermine quels combats sont accessibles.
 */
public class ProgressionManager {
    private static ProgressionManager instance;
    private int currentBattle = 0;

    private ProgressionManager() {}

    public static ProgressionManager getInstance() {
        if (instance == null) {
            instance = new ProgressionManager();
        }
        return instance;
    }

    public int getCurrentBattle() {
        return currentBattle;
    }

    public void completeBattle() {
        if (currentBattle < 4) {
            currentBattle++;
            System.out.println("=== Combat " + currentBattle + " terminé ===");
        }
    }

    public boolean isBattle1Completed() {
        return currentBattle >= 1;
    }

    public boolean isBattle2Completed() {
        return currentBattle >= 2;
    }

    public boolean isBattle2_5Completed() {
        return currentBattle >= 3;
    }

    public boolean isAllBattlesCompleted() {
        return currentBattle >= 4;
    }

    public void reset() {
        currentBattle = 0;
    }
}
