package com.epimon.game.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Rectangle;
import com.epimon.game.EpimonGame;
import com.epimon.game.player.Player;
import com.epimon.game.enums.Direction;
import com.epimon.game.map.CollisionLayer;
import com.epimon.game.map.TransitionZone;
import java.util.ArrayList;
import java.util.List;
import com.epimon.game.NPCs.NPC;
import com.epimon.game.NPCs.NPCManager;
import com.epimon.game.ui.Fonts;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

/**
 * Classe abstraite pour tous les états représentant une carte explorable (Village, Forêt, etc.).
 * Gère le déplacement du joueur, les collisions, les transitions entre maps et les interactions avec les NPCs.
 */
public abstract class MapState extends GameState {

    protected Texture mapImage;
    protected Texture playerSprite;
    protected SpriteBatch batch;
    protected com.badlogic.gdx.graphics.g2d.BitmapFont font;
    protected OrthographicCamera camera;
    protected Player player;
    protected com.epimon.game.player.Player gamePlayer;
    protected float scale = 1f;
    protected CollisionLayer collisionLayer;
    protected TiledMap tiledMap;
    protected ShapeRenderer shapeRenderer;
    protected boolean debugMode = false;
    protected List<TransitionZone> transitionZones;
    protected StateChangeListener stateChangeListener;
    protected float overrideSpawnX = -999;
    protected float overrideSpawnY = -999;
    protected float transitionCooldown = 0f;
    protected static final float TRANSITION_COOLDOWN_TIME = 0.5f;
    protected NPCManager npcManager;
    protected boolean dialogOpen = false;
    protected String currentDialogText = null;
    protected NPC currentDialogNpc = null;
    protected BitmapFont dialogFont = new BitmapFont();
    protected EpimonGame game;




    public interface StateChangeListener {
        void onStateChange(String targetStateClass, float spawnX, float spawnY);
    }

    public void setSpawnOverride(float x, float y) {
        this.overrideSpawnX = x;
        this.overrideSpawnY = y;
    }

    public float getPlayerX() {
        return player != null ? player.getX() : 0;
    }

    public float getPlayerY() {
        return player != null ? player.getY() : 0;
    }

    protected abstract String getMapImagePath();
    protected abstract String getMapTiledPath();
    protected abstract float getPlayerSpawnX();
    protected abstract float getPlayerSpawnY();

    protected void setupTransitions() {
    }

    @Override
    public void enter() {
        mapImage = new Texture(getMapImagePath());

        playerSprite = new Texture("Dims/l0_sprite_Dims_le_pims_de_face2-1.png");

        tiledMap = new TmxMapLoader().load(getMapTiledPath());

        int mapWidth = tiledMap.getProperties().get("width", Integer.class);
        int mapHeight = tiledMap.getProperties().get("height", Integer.class);
        int tileWidth = tiledMap.getProperties().get("tilewidth", Integer.class);
        int tileHeight = tiledMap.getProperties().get("tileheight", Integer.class);

        int tiledMapPixelWidth = mapWidth * tileWidth;
        int tiledMapPixelHeight = mapHeight * tileHeight;

        int imageWidth = mapImage.getWidth();
        int imageHeight = mapImage.getHeight();

        float scaleX = (float) imageWidth / tiledMapPixelWidth;
        float scaleY = (float) imageHeight / tiledMapPixelHeight;

        collisionLayer = new CollisionLayer(tiledMap, scaleX, scaleY);

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = Fonts.DEFAULT;

        float scaledWidth = imageWidth * scale;
        float scaledHeight = imageHeight * scale;

        camera = new OrthographicCamera();
        camera.setToOrtho(false, scaledWidth, scaledHeight);
        camera.position.set(scaledWidth / 2, scaledHeight / 2, 0);
        camera.update();

        float spawnX, spawnY;

        if (overrideSpawnX != -999 && overrideSpawnY != -999) {
            spawnX = overrideSpawnX;
            spawnY = overrideSpawnY;
        } else {
            spawnX = getPlayerSpawnX();
            spawnY = getPlayerSpawnY();

            if (spawnX < 0) {
                spawnX = scaledWidth / 2;
            }
            if (spawnY < 0) {
                spawnY = scaledHeight / 2;
            }
        }

        player = new Player(spawnX, spawnY);
        player.loadAnimations(playerSprite);

        transitionZones = new ArrayList<>();
        setupTransitions();
        npcManager = null;


        System.out.println(getClass().getSimpleName() + " : Entrée dans la map");
        System.out.println("Map image : " + imageWidth + "x" + imageHeight + " pixels");
        System.out.println("Tiled map : " + tiledMapPixelWidth + "x" + tiledMapPixelHeight + " pixels");
        System.out.println("Scale : scaleX=" + scaleX + ", scaleY=" + scaleY);
        System.out.println("Player spawn : (" + player.getX() + ", " + player.getY() + ")");
        System.out.println("Transitions : " + transitionZones.size() + " zone(s) configurée(s)");
    }

    public void setStateChangeListener(StateChangeListener listener) {
        this.stateChangeListener = listener;
    }

    public void setGamePlayer(com.epimon.game.player.Player gamePlayer) {
        this.gamePlayer = gamePlayer;
    }

    public void setGame(EpimonGame game) {
        this.game = game;
    }

    protected void addTransition(float x, float y, float width, float height, String targetStateClass, float spawnX, float spawnY) {
        transitionZones.add(new TransitionZone(x, y, width, height, targetStateClass, spawnX, spawnY));
    }

    @Override
    public void update(float deltaTime) {
        if (transitionCooldown > 0) {
            transitionCooldown -= deltaTime;
        }

        handleInput(deltaTime);
        player.update(deltaTime);
    }

    protected void handleInput(float deltaTime) {

        if (dialogOpen) {

            if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {

                if (currentDialogNpc != null
                    && "Professeur".equals(currentDialogNpc.getName())
                    && game != null
                    && this instanceof VillageState) {

                    dialogOpen = false;
                    currentDialogText = null;
                    currentDialogNpc = null;

                    if (!game.hasStarterChosen()) {
                        game.openStarterSelection();
                    }

                    return;
                }

                dialogOpen = false;
                currentDialogNpc = null;
                currentDialogText = null;
            }
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            NPC npc = getNpcInFrontOfPlayer();
            if (npc != null) {
                dialogOpen = true;
                currentDialogNpc = npc;

                if ("Professeur".equals(npc.getName()) && game != null && this instanceof VillageState) {
                    if (!game.hasStarterChosen()) {
                        currentDialogText = "Ah te voilà ! Comme promis, choisis maintenant l'Epimon qui \n t'accompagnera pour toute ton aventure.";
                    } else {
                        currentDialogText = "Bon choix ! Prends bien soin de ton Epimon, il te menera loin.  \n Tu peux maintenant aller t’entraîner contre d’autres dresseurs dans la forêt !";
                    }
                } else {
                    currentDialogText = npc.getDialog();
                }

                return;
            }
        }

        float oldX = player.getX();
        float oldY = player.getY();

        boolean moved = false;

        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            player.move(Direction.UP, deltaTime);
            moved = true;
        }
        else if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            player.move(Direction.DOWN, deltaTime);
            moved = true;
        }
        else if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            player.move(Direction.LEFT, deltaTime);
            moved = true;
        }
        else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            player.move(Direction.RIGHT, deltaTime);
            moved = true;
        }

        if (!moved) {
            player.stopMoving();
        }

        boolean wallCollision = collisionLayer.isColliding(
            player.getX(),
            player.getY(),
            player.getWidth(),
            player.getHeight()
        );

        boolean npcCollision = isCollidingWithNPCs(
            player.getX(),
            player.getY()
        );

        if (wallCollision || npcCollision) {
            player.setPosition(oldX, oldY);
        }


        checkTransitions();
    }

    private boolean isCollidingWithNPCs(float nextX, float nextY) {
        if (npcManager == null) return false;

        Rectangle futureHitbox = new Rectangle(
            nextX,
            nextY,
            player.getWidth(),
            player.getHeight()
        );

        for (NPC npc : npcManager.getNPCs()) {
            if (futureHitbox.overlaps(npc.getHitbox())) {
                return true;
            }
        }
        return false;
    }

    private NPC getNpcInFrontOfPlayer() {
        if (npcManager == null) return null;

        float range = 8f;
        float px = player.getX();
        float py = player.getY();
        float pw = player.getWidth();
        float ph = player.getHeight();

        Rectangle interactZone = switch (player.getCurrentDirection()) {
            case UP -> new Rectangle(px, py + ph, pw, range);
            case DOWN -> new Rectangle(px, py - range, pw, range);
            case LEFT -> new Rectangle(px - range, py, range, ph);
            case RIGHT -> new Rectangle(px + pw, py, range, ph);
        };

        for (NPC npc : npcManager.getNPCs()) {
            if (interactZone.overlaps(npc.getHitbox())) {
                return npc;
            }
        }
        return null;
    }




    private void checkTransitions() {
        if (transitionCooldown > 0) {
            return;
        }

        Rectangle playerRect = new Rectangle(player.getX(), player.getY(), player.getWidth(), player.getHeight());

        for (TransitionZone zone : transitionZones) {
            if (zone.overlaps(playerRect)) {
                if (stateChangeListener != null) {
                    System.out.println("Transition détectée vers : " + zone.getTargetStateClass());
                    transitionCooldown = TRANSITION_COOLDOWN_TIME;
                    stateChangeListener.onStateChange(zone.getTargetStateClass(), zone.getSpawnX(), zone.getSpawnY());
                }
                break;
            }
        }
    }

    @Override
    public void render() {
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        batch.draw(mapImage, 0, 0, mapImage.getWidth() * scale, mapImage.getHeight() * scale);

        if (npcManager != null) {
            for (NPC npc : npcManager.getNPCs()) {
                npc.render(batch);
            }
        }

        TextureRegion currentFrame = player.getCurrentFrame();
        if (currentFrame != null) {
            float offsetX = (player.getSpriteWidth() - player.getWidth()) / 2;
            float offsetY = (player.getSpriteHeight() - player.getHeight()) / 2;
            batch.draw(currentFrame,
                player.getX() - offsetX,
                player.getY() - offsetY,
                player.getSpriteWidth(),
                player.getSpriteHeight());
        }

        if (gamePlayer != null && font != null) {
            font.getData().setScale(0.3f);
            font.setColor(1f, 1f, 1f, 1f);
            String moneyText = gamePlayer.getMoney() + " pieces";
            com.badlogic.gdx.graphics.g2d.GlyphLayout layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout(font, moneyText);
            float textX = camera.position.x - (camera.viewportWidth / 2) + 10;
            float textY = camera.position.y - (camera.viewportHeight / 2) + layout.height + 10;
            font.draw(batch, moneyText, textX, textY);
        }

        batch.end();

        if (dialogOpen && currentDialogText != null) {
            float margin = 10f;
            float boxHeight = 80f;

            float boxX = camera.position.x - camera.viewportWidth / 2 + margin;
            float boxY = camera.position.y - camera.viewportHeight / 2 + margin;
            float boxWidth = camera.viewportWidth - 2 * margin;

            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(1, 1, 1, 1f);
            shapeRenderer.rect(boxX, boxY, boxWidth, boxHeight);
            shapeRenderer.end();

            batch.begin();
            String text = (currentDialogNpc != null
                ? currentDialogNpc.getName() + " : " + currentDialogText
                : currentDialogText);

            dialogFont.setColor(0, 0, 0, 1f);
            dialogFont.draw(
                batch,
                text,
                boxX + 15,
                boxY + boxHeight - 20
            );
            batch.end();
        }


            if (debugMode) {
            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

            shapeRenderer.setColor(1, 0, 0, 1);
            shapeRenderer.rect(player.getX(), player.getY(), player.getWidth(), player.getHeight());

            shapeRenderer.setColor(0, 1, 0, 1);
            for (Rectangle collisionRect : collisionLayer.getCollisionRects()) {
                shapeRenderer.rect(collisionRect.x, collisionRect.y, collisionRect.width, collisionRect.height);
            }

            shapeRenderer.setColor(0, 0, 1, 1);
            for (TransitionZone zone : transitionZones) {
                Rectangle zoneRect = zone.getZone();
                shapeRenderer.rect(zoneRect.x, zoneRect.y, zoneRect.width, zoneRect.height);
            }

            shapeRenderer.end();
        }
    }

    @Override
    public void exit() {
        mapImage.dispose();
        playerSprite.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        tiledMap.dispose();
        if (npcManager != null) {
            npcManager.dispose();
        }


        System.out.println(getClass().getSimpleName() + " : Sortie de la map");
    }
}
