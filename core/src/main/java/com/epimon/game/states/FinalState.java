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
 * État représentant la carte finale où se déroule le combat contre le boss Jonathan.
 * Accessible uniquement après avoir terminé les 3 premiers combats.
 */
public class FinalState extends MapState {

    private List<BattleZone> battleZones;
    private BattleListener battleListener;
    private boolean bossDialogShown = false;
    private boolean bossBattleStarted = false;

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

        battleZones = new ArrayList<>();

        if (ProgressionManager.getInstance().isBattle2_5Completed() &&
            !ProgressionManager.getInstance().isAllBattlesCompleted()) {
            battleZones.add(new BattleZone(189, 46, 5, 72, 4));
        }
        npcManager = new NPCManager();

        float npcSize = 32f;


        Texture jonathanSheet = new Texture("Sprite_NPCs/animation_jonathan.png");

        TextureRegion[][] jonathanFrames = TextureRegion.split(jonathanSheet, 32, 32);

        TextureRegion jonathanIdle = jonathanFrames[0][1];

        npcManager.addNPC(new NPC(
            "Jonathan",
            "Bien joué, t'auras été un exemple pour tout le monde !",
            305, 70,
            npcSize ,
            npcSize ,
            jonathanSheet,
            jonathanIdle
        ));

    }

    @Override
    protected String getMapImagePath() {
        return "images/endmap.png";
    }

    @Override
    protected String getMapTiledPath() {
        return "maps/endmap.tmx";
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
            0, 46,
            2, 72,
            "ForestState",
            330, 555
        );
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        checkBattleZones();
    }

    private void checkBattleZones() {
        if (battleZones == null || battleZones.isEmpty()) {
            return;
        }

        Rectangle playerRect = new Rectangle(
            player.getX(),
            player.getY(),
            player.getWidth(),
            player.getHeight()
        );

        for (BattleZone zone : battleZones) {
            if (zone.overlaps(playerRect)) {

                if (!bossDialogShown && !dialogOpen) {
                    dialogOpen = true;
                    currentDialogNpc = null;
                    currentDialogText = "Jonathan : C'est fini Dims... laisse moi la relève et va de l'avant !";

                    bossDialogShown = true;
                    return;
                }
                if (bossDialogShown && !dialogOpen && !bossBattleStarted) {
                    bossBattleStarted = true;

                    if (battleListener != null) {
                        battleListener.onBattleTrigger(zone.getBattleNumber());
                    }
                    return;
                }
                return;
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
