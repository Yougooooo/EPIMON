package com.epimon.game.states;

/**
 * État représentant la maison du joueur avec transition vers la chambre.
 */
public class HomeState extends MapState {

    @Override
    public void enter() {
        super.enter();

        player.setSpeed(50);
        player.setSpriteSize(32, 32);
    }

    @Override
    protected String getMapImagePath() {
        return "images/home.png";
    }

    @Override
    protected String getMapTiledPath() {
        return "maps/home.tmx";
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
            164, 130,
            20, 20,
            "BedroomSpawn",
            145, 130
        );

        addTransition(
            82, 10,
            28, 12,
            "VillageState",
            162, 215
        );
    }
}
