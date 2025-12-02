package com.epimon.game.map;

import com.badlogic.gdx.math.Rectangle;

/**
 * Représente une zone déclenchant un combat lorsque le joueur la traverse.
 */
public class BattleZone {
    private Rectangle zone;
    private int battleNumber;

    public BattleZone(float x, float y, float width, float height, int battleNumber) {
        this.zone = new Rectangle(x, y, width, height);
        this.battleNumber = battleNumber;
    }

    public boolean overlaps(Rectangle other) {
        return zone.overlaps(other);
    }

    public int getBattleNumber() {
        return battleNumber;
    }

    public Rectangle getZone() {
        return zone;
    }
}
