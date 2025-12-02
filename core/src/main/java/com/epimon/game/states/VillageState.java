package com.epimon.game.states;

import com.badlogic.gdx.graphics.Texture;
import com.epimon.game.EpimonGame;
import com.epimon.game.NPCs.NPC;
import com.epimon.game.NPCs.NPCManager;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * État représentant la carte du village avec des NPCs et des transitions vers d'autres zones.
 */
public class VillageState extends MapState {

    @Override
    public void enter() {
        super.enter();

        player.setSpeed(70);
        player.setSpriteSize(32, 32);


        npcManager = new NPCManager();

        float npcSize = 32f;


        Texture simonSheet = new Texture("Sprite_NPCs/animation_simon.png");

        TextureRegion[][] simonFrames = TextureRegion.split(simonSheet, 32, 32);

        TextureRegion simonIdle = simonFrames[1][0];

        npcManager.addNPC(new NPC(
            "Simon",
            "Je te froisse au ping pong oublie pas ça !",
            208, 336,
            npcSize -4f,
            npcSize -4f,
            simonSheet,
            simonIdle
        ));

        Texture briceSheet = new Texture("Sprite_NPCs/animation_brice.png");
        TextureRegion[][] briceFrames = TextureRegion.split(briceSheet, 32, 32);
        TextureRegion briceIdle = briceFrames[0][2];

        npcManager.addNPC(new NPC(
            "Brice",
            "Wesh mais t'es pas patron ? ça te dirait pas je deviens ton apprenti ?",
            375, 127,
            npcSize,
            npcSize,
            briceSheet,
            briceIdle
        ));

        Texture ugoSheet = new Texture("Sprite_NPCs/animation_ugo.png");
        TextureRegion[][] ugoFrames = TextureRegion.split(ugoSheet, 32, 32);
        TextureRegion ugoIdle = ugoFrames[1][0];

        npcManager.addNPC(new NPC(
            "Ugo",
            "Wesh le goat, ça dit quoi Ovion !",
            230, 510,
            npcSize,
            npcSize,
            ugoSheet,
            ugoIdle
        ));

        Texture profSheet = new Texture("Sprite_NPCs/Professeur_sorbier.png");


        TextureRegion profIdle = new TextureRegion(profSheet);

        npcManager.addNPC(new NPC(
            "Professeur",
            "",
            440, 250,
            32f,
            32f,
            profSheet,
            profIdle
        ));

    }



    @Override
    protected String getMapImagePath() {
        return "images/village.png";
    }

    @Override
    protected String getMapTiledPath() {
        return "maps/village.tmx";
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
            155, 228,
            25, 5,
            "HomeState",
            91, 35
        );

        addTransition(
            153, 572,
            158, 5,
            "ForestState",
            200, 40
        );

        addTransition(
            315, 325,
            26, 5,
            "ShopState",
            187, 60
        );

    }
}
