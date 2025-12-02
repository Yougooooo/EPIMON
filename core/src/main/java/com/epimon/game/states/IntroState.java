package com.epimon.game.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.epimon.game.EpimonGame;
import com.epimon.game.ui.Fonts;

/**
 * État affichant l'introduction du jeu avec le professeur avant la sélection du starter.
 */
public class IntroState extends GameState {

    private final EpimonGame game;

    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Texture background;

    private float worldWidth;
    private float worldHeight;

    private final String[] storyLines = new String[]{
        "Bonjour ! Bienvenue dans le monde d'Epimon.",
        "Ici, les humains et les Epimon vivent cote a cote,",
        "et certains deviennent des dresseurs pour partir a l'aventure.",
        "Toi aussi, ton voyage va enfin commencer.",
        "Rejoins-moi devant l'ecole, j'ai quelque chose a te dire..."
    };

    private int storyIndex = 0;
    private String currentLine;
    private String displayedText = "";
    private int charIndex = 0;

    private float charTimer = 0f;
    private static final float CHAR_DELAY = 0.03f;

    public IntroState(EpimonGame game) {
        this.game = game;
    }

    @Override
    public void enter() {
        batch = new SpriteBatch();

        worldWidth = Gdx.graphics.getWidth();
        worldHeight = Gdx.graphics.getHeight();

        camera = new OrthographicCamera();
        camera.setToOrtho(false, worldWidth, worldHeight);
        camera.position.set(worldWidth / 2f, worldHeight / 2f, 0);
        camera.update();

        background = new Texture("images/prof_intro.png");

        currentLine = storyLines[0];
        displayedText = "";
        charIndex = 0;
        charTimer = 0f;
    }

    @Override
    public void update(float deltaTime) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {

            if (charIndex < currentLine.length()) {
                charIndex = currentLine.length();
                displayedText = currentLine;
            } else {
                nextLine();
            }
        }

        if (charIndex < currentLine.length()) {
            charTimer += deltaTime;
            while (charTimer >= CHAR_DELAY && charIndex < currentLine.length()) {
                displayedText += currentLine.charAt(charIndex);
                charIndex++;
                charTimer -= CHAR_DELAY;
            }
        }
    }

    private void nextLine() {
        storyIndex++;
        if (storyIndex >= storyLines.length) {
            game.startGameAfterIntro();
            return;
        }

        currentLine = storyLines[storyIndex];
        displayedText = "";
        charIndex = 0;
        charTimer = 0f;
    }

    @Override
    public void render() {
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        batch.draw(background, 0, 0, worldWidth, worldHeight);

        float boxMarginX = worldWidth * 0.06f;
        float textWidth  = worldWidth * 0.88f;
        float textY      = worldHeight * 0.16f;

        Fonts.DEFAULT.setColor(0f, 0f, 0f, 1f);

        Fonts.DEFAULT.draw(batch,
            displayedText,
            boxMarginX,
            textY,
            textWidth,
            Align.left,
            true
        );

        batch.end();
    }

    @Override
    public void exit() {
        if (batch != null) batch.dispose();
        if (background != null) background.dispose();
    }
}
