package com.epimon.game.states;

/**
 * État représentant la chambre du joueur, point de départ du jeu.
 */
public class BedroomSpawn extends MapState {

    @Override
    public void enter() {
        super.enter();

        player.setSpeed(50);
        player.setSpriteSize(32, 32);
    }

    @Override
    protected String getMapImagePath() {
        return "images/bedroom-spawn.png";
    }

    @Override
    protected String getMapTiledPath() {
        return "maps/bedroom.tmx";
    }

    @Override
    protected float getPlayerSpawnX() {
        return -1;
    }

    @Override
    protected float getPlayerSpawnY() {
        return -1;
    }

    @Override
    protected void setupTransitions() {
        addTransition(
            164, 125,
            20, 15,
            "HomeState",
            145, 130
        );
    }
}
