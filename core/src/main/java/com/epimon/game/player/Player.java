package com.epimon.game.player;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.epimon.game.enums.Direction;
import com.epimon.game.model.Pokemon;

import java.util.HashMap;
import java.util.Map;

/**
 * Représente le joueur avec sa position, son inventaire, son argent et son Pokémon.
 * Gère les animations de déplacement et les sprites par direction.
 */
public class Player {
    private float x, y;
    private float width, height;
    private float spriteWidth, spriteHeight;
    private float speed;
    private Direction currentDirection;
    private boolean isMoving;
    private final Inventory inventory = new Inventory();
    private Pokemon pokemon;
    private int money;

    private Map<Direction, Animation<TextureRegion>> animations;
    private float stateTime;

    public Player(float startX, float startY){
        this.x = startX;
        this.y = startY;
        this.width = 10;
        this.height = 10;
        this.spriteWidth = 36;
        this.spriteHeight = 36;
        this.speed = 50;
        this.currentDirection = Direction.DOWN;
        this.isMoving = false;
        this.animations = new HashMap<>();
        this.stateTime = 0f;
        this.money = 250;
    }

    public void loadAnimations(Texture spriteSheet) {
        int frameWidth = 32;
        int frameHeight = 32;
        int cols = 4;

        TextureRegion[][] tmp = TextureRegion.split(spriteSheet, frameWidth, frameHeight);

        TextureRegion[] downFrames = new TextureRegion[cols];
        for (int i = 0; i < cols; i++) {
            downFrames[i] = tmp[0][i];
        }
        animations.put(Direction.DOWN, new Animation<>(0.15f, downFrames));

        TextureRegion[] upFrames = new TextureRegion[cols];
        for (int i = 0; i < cols; i++) {
            upFrames[i] = tmp[1][i];
        }
        animations.put(Direction.UP, new Animation<>(0.15f, upFrames));

        TextureRegion[] rightFrames = new TextureRegion[cols];
        for (int i = 0; i < cols; i++) {
            rightFrames[i] = tmp[2][i];
        }
        animations.put(Direction.RIGHT, new Animation<>(0.15f, rightFrames));

        TextureRegion[] leftFrames = new TextureRegion[cols];
        for (int i = 0; i < cols; i++) {
            leftFrames[i] = tmp[3][i];
        }
        animations.put(Direction.LEFT, new Animation<>(0.15f, leftFrames));

        System.out.println("Player : Animations chargées pour 4 directions");
    }

    public void move(Direction direction, float deltaTime){
        float distance = speed * deltaTime;
        x += direction.dx * distance;
        y += direction.dy * distance;
        currentDirection = direction;
        isMoving = true;
    }

    public void stopMoving() {
        isMoving = false;
    }

    public void update(float deltaTime) {
        if (isMoving) {
            stateTime += deltaTime;
        } else {
            stateTime = 0;
        }
    }

    public TextureRegion getCurrentFrame() {
        Animation<TextureRegion> currentAnimation = animations.get(currentDirection);
        if (currentAnimation != null) {
            return currentAnimation.getKeyFrame(stateTime, true); // true = loop
        }
        Animation<TextureRegion> defaultAnim = animations.get(Direction.DOWN);
        if (defaultAnim != null) {
            return defaultAnim.getKeyFrame(0);
        }
        return null;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getHeight() { return height; }
    public float getWidth() { return width; }
    public float getSpriteWidth() { return spriteWidth; }
    public float getSpriteHeight() { return spriteHeight; }
    public Inventory getInventory() { return inventory; }
    public Direction getCurrentDirection() { return currentDirection; }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void setSpriteSize(float width, float height) {
        this.spriteWidth = width;
        this.spriteHeight = height;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public Pokemon getPokemon() {
        return pokemon;
    }

    public void setPokemon(Pokemon pokemon) {
        this.pokemon = pokemon;
    }

    public int getMoney() {
        return money;
    }

    public void addMoney(int amount) {
        this.money += amount;
    }

    public boolean spendMoney(int amount) {
        if (money >= amount) {
            money -= amount;
            return true;
        }
        return false;
    }
}
