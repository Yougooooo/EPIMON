package com.epimon.game.NPCs;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.ArrayList;
import java.util.List;

/**
 * Gère la liste des NPCs d'une map et vérifie les interactions avec le joueur.
 */
public class NPCManager {

    private final List<NPC> npcs = new ArrayList<>();

    public void addNPC(NPC npc) {
        npcs.add(npc);
    }

    public List<NPC> getNPCs() {
        return npcs;
    }

    public void dispose() {
        for (NPC npc : npcs) {
            if (npc.getSpriteSheet() != null) {
                npc.getSpriteSheet().dispose();
            }
        }
    }
}

