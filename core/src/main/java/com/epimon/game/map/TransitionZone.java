package com.epimon.game.map;

import com.badlogic.gdx.math.Rectangle;

/**
 * Représente une zone de transition permettant de passer d'une map à une autre avec position de spawn.
 */
public class TransitionZone {
    private Rectangle zone;
    private String targetStateClass;
    private float spawnX;
    private float spawnY;

    public TransitionZone(float x, float y, float width, float height, String targetStateClass, float spawnX, float spawnY) {
        this.zone = new Rectangle(x, y, width, height);
        this.targetStateClass = targetStateClass;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
    }

    public boolean contains(float x, float y) {
        return zone.contains(x, y);
    }

    public boolean overlaps(Rectangle other) {
        return zone.overlaps(other);
    }

    public String getTargetStateClass() {
        return targetStateClass;
    }

    public float getSpawnX() {
        return spawnX;
    }

    public float getSpawnY() {
        return spawnY;
    }

    public Rectangle getZone() {
        return zone;
    }
}
