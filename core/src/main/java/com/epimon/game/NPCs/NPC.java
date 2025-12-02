package com.epimon.game.NPCs;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

/**
 * Représente un personnage non-joueur (NPC) avec un nom, un dialogue, une position et des sprites animés.
 */
public class NPC {

    private final String name;
    private final String dialog;
    private final float x;
    private final float y;
    private final float width;
    private final float height;
    private final Rectangle hitbox;


    private final Texture spriteSheet;
    private final TextureRegion region;

    public NPC(String name,
               String dialog,
               float x,
               float y,
               float width,
               float height,
               Texture spriteSheet,
               TextureRegion region) {
        this.name = name;
        this.dialog = dialog;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.spriteSheet = spriteSheet;
        this.region = region;

        float hbWidth = width * 0.6f;
        float hbHeight = height * 0.70f;

        float offsetY = height * 0.20f;
        float hbX = x + (width - hbWidth) / 2;
        float hbY = y + offsetY;

        this.hitbox = new Rectangle(hbX, hbY, hbWidth, hbHeight);
    }

    public void render(SpriteBatch batch) {
        batch.draw(region, x, y, width, height);
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public String getName() { return name; }
    public String getDialog() { return dialog; }
    public float getX() { return x; }
    public float getY() { return y; }

    public Texture getSpriteSheet() {
        return spriteSheet;
    }
}
