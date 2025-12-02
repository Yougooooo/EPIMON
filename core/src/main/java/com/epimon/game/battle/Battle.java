package com.epimon.game.battle;

import com.epimon.game.battle.ai.BattleAI;
import com.epimon.game.enums.BattleNumber;
import com.epimon.game.model.Move;

/**
 * Gère la logique d'un combat au tour par tour entre le joueur et un adversaire.
 * Calcule les dégâts, détermine le vainqueur et attribue les récompenses.
 */
public class Battle {
    private Combatant player;
    private Combatant opponent;
    private BattleAI opponentAI;
    private BattleNumber battleNumber;

    public Battle(Combatant player, Combatant opponent, BattleAI opponentAI, BattleNumber battleNumber){
        this.player = player;
        this.opponent = opponent;
        this.opponentAI = opponentAI;
        this.battleNumber = battleNumber;
    }

    public boolean checkWinner(){
        return player.getPokemon().isFainted() || opponent.getPokemon().isFainted();
    }

    public int getReward(){
        return switch (battleNumber){
            case COMBAT_1_WILD -> 50;
            case COMBAT_2_WILD -> 100;
            case COMBAT_2_5_TRAINER -> 250;
            case COMBAT_3_JONATHAN -> 500;
        };
    }

    public void executeTurn(Move playerMove) {
        boolean playerFirst = player.getPokemon().getSpeed() >= opponent.getPokemon().getSpeed();

        if (playerFirst) {
            player.getPokemon().useMove(playerMove, opponent.getPokemon());

            if (checkWinner()) return;

            Move opponentMove = opponentAI.chooseMove(opponent.getPokemon(), player.getPokemon());
            opponent.getPokemon().useMove(opponentMove, player.getPokemon());

        } else {
            Move opponentMove = opponentAI.chooseMove(opponent.getPokemon(), player.getPokemon());
            opponent.getPokemon().useMove(opponentMove, player.getPokemon());

            if (checkWinner()) return;

            player.getPokemon().useMove(playerMove, opponent.getPokemon());
        }
    }

    public boolean isPlayerWinner() {
        return opponent.getPokemon().isFainted();
    }

    public BattleNumber getBattleNumber() { return battleNumber; }
}
