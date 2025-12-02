package com.epimon.game.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.epimon.game.EpimonGame;

/**
 * État du menu principal avec options Nouvelle Partie et Quitter.
 */
public class MainMenuState extends GameState {

    private final EpimonGame game;
    private final boolean isPauseMenu;

    private SpriteBatch batch;
    private Texture background;
    private OrthographicCamera camera;


    private float worldWidth;
    private float worldHeight;

    private Rectangle startButtonBounds;
    private Rectangle quitButtonBounds;

    public MainMenuState(EpimonGame game) {
        this(game, false);
    }

    public MainMenuState(EpimonGame game, boolean isPauseMenu) {
        this.game = game;
        this.isPauseMenu = isPauseMenu;
    }

    @Override
    public void enter() {
        background = new Texture("images/menu_epimon.png");
        batch = new SpriteBatch();

        worldWidth = Gdx.graphics.getWidth();
        worldHeight = Gdx.graphics.getHeight();

        camera = new OrthographicCamera();
        camera.setToOrtho(false, worldWidth, worldHeight);
        camera.position.set(worldWidth / 2f, worldHeight / 2f, 0);
        camera.update();

        float buttonWidth = worldWidth * 0.6f;
        float buttonHeight = worldHeight * 0.15f;
        float buttonX = (worldWidth - buttonWidth) / 2f;

        float startY = worldHeight * 0.4f;
        float quitY = worldHeight * 0.2f;

        startButtonBounds = new Rectangle(buttonX, startY, buttonWidth, buttonHeight);
        quitButtonBounds = new Rectangle(buttonX, quitY, buttonWidth, buttonHeight);
    }

    @Override
    public void update(float deltaTime) {
        if (Gdx.input.justTouched()) {
            Vector3 touch = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touch);

            float x = touch.x;
            float y = touch.y;

            if (startButtonBounds.contains(x, y)) {
                startGame();
            } else if (quitButtonBounds.contains(x, y)) {
                quitGame();
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            startGame();
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (isPauseMenu) {
                game.resumeGameFromPause();
            } else {
                quitGame();
            }
        }
    }

    private void startGame() {
        if (isPauseMenu) {
            game.resumeGameFromPause();
        } else {
            game.startNewGame();
        }
    }

    private void quitGame() {
        Gdx.app.exit();
    }

    @Override
    public void render() {
        camera.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(background, 0, 0, worldWidth, worldHeight);
        batch.end();
    }

    @Override
    public void exit() {
        if (background != null) {
            background.dispose();
        }
        if (batch != null) {
            batch.dispose();
        }
    }
}
