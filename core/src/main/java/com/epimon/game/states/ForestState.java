package com.epimon.game.states;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.epimon.game.NPCs.NPC;
import com.epimon.game.NPCs.NPCManager;
import com.epimon.game.map.BattleZone;
import com.epimon.game.progression.ProgressionManager;

import java.util.ArrayList;
import java.util.List;

/**
 * État représentant la carte de la forêt avec 3 zones de combat progressives.
 * Gère les NPCs adversaires et les zones de déclenchement des combats 1, 2 et 2.5.
 */
public class ForestState extends MapState {

    private List<BattleZone> battleZones;
    private BattleListener battleListener;

    public interface BattleListener {
        void onBattleTrigger(int battleNumber);
    }

    public void setBattleListener(BattleListener listener) {
        this.battleListener = listener;
    }

    @Override
    public void enter() {
        super.enter();

        player.setSpeed(70);

        player.setSpriteSize(32, 32);

        npcManager = new NPCManager();
        float npcSize = 32f;

        String starterName = null;
        try {
            if (player != null
                && player.getPokemon() != null
                && player.getPokemon().getSpecies() != null
                && player.getPokemon().getSpecies().getName() != null) {

                starterName = player.getPokemon().getSpecies().getName().trim().toLowerCase();
            }
        } catch (Exception e) {
            starterName = null;
        }

        System.out.println("[ForestState] Starter détecté = " + starterName);

        if (starterName == null || !starterName.equals("simon")) {
            Texture simonSheet = new Texture("Sprite_NPCs/animation_simon.png");
            TextureRegion[][] simonFrames = TextureRegion.split(simonSheet, 32, 32);
            TextureRegion simonIdle = simonFrames[1][0];

            npcManager.addNPC(new NPC(
                "Simon",
                "Yo ! C'est le moment ou je te froisse ?",
                145, 250,
                npcSize,
                npcSize,
                simonSheet,
                simonIdle
            ));
        }

        if (starterName == null || !starterName.equals("ugo")) {
            Texture ugoSheet = new Texture("Sprite_NPCs/animation_ugo.png");
            TextureRegion[][] ugoFrames = TextureRegion.split(ugoSheet, 32, 32);
            TextureRegion ugoIdle = ugoFrames[1][0];

            npcManager.addNPC(new NPC(
                "Ugo",
                "T'es chaud pour un combat ?",
                390, 390,
                npcSize,
                npcSize,
                ugoSheet,
                ugoIdle
            ));
        }

        if (starterName == null || !starterName.equals("brice")) {
            Texture briceSheet = new Texture("Sprite_NPCs/animation_brice.png");
            TextureRegion[][] briceFrames = TextureRegion.split(briceSheet, 32, 32);
            TextureRegion briceIdle = briceFrames[1][0];

            npcManager.addNPC(new NPC(
                "Brice",
                "Si je gagne tu me prend en apprenti !",
                200, 510,
                npcSize,
                npcSize,
                briceSheet,
                briceIdle
            ));
        }

        battleZones = new ArrayList<>();

        if (!ProgressionManager.getInstance().isBattle1Completed()) {
            battleZones.add(new BattleZone(173, 183, 10, 100, 1));
        }

        if (ProgressionManager.getInstance().isBattle1Completed() &&
            !ProgressionManager.getInstance().isBattle2Completed()) {
            battleZones.add(new BattleZone(388, 343, 10, 60, 2));
        }

        if (ProgressionManager.getInstance().isBattle2Completed() &&
            !ProgressionManager.getInstance().isBattle2_5Completed()) {
            battleZones.add(new BattleZone(230, 430, 10, 110, 3));
        }
    }

    @Override
    protected String getMapImagePath() {
        return "images/Foret.png";
    }

    @Override
    protected String getMapTiledPath() {
        return "maps/Foret.tmx";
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
            150, 1,
            114, 5,
            "VillageState",
            185, 555
        );

        addTransition(
            280, 572,
            111, 10,
            "FinalState",
            10, 80
        );
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        checkBattleZones();
    }

    private void checkBattleZones() {
        if (battleListener == null || battleZones.isEmpty()) {
            return;
        }

        Rectangle playerRect = new Rectangle(
            player.getX(), player.getY(),
            player.getWidth(), player.getHeight()
        );

        for (BattleZone zone : battleZones) {
            if (zone.overlaps(playerRect)) {
                battleListener.onBattleTrigger(zone.getBattleNumber());
                break;
            }
        }
    }

    @Override
    public void render() {
        super.render();

        if (debugMode && shapeRenderer != null) {
            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(1, 1, 0, 1);

            for (BattleZone zone : battleZones) {
                Rectangle zoneRect = zone.getZone();
                shapeRenderer.rect(zoneRect.x, zoneRect.y, zoneRect.width, zoneRect.height);
            }

            shapeRenderer.end();
        }
    }
}
