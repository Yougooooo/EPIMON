package com.epimon.game.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.epimon.game.EpimonGame;
import com.epimon.game.ui.Fonts;

/**
 * État permettant au joueur de choisir son Pokémon starter parmi Brice, Ugo et Simon.
 */
public class StarterSelectionState extends GameState {

    private final EpimonGame game;

    private SpriteBatch batch;
    private Texture background;
    private Texture handTexture;
    private Sound plinkSound;

    private Texture briceSprite;
    private Texture ugoSprite;
    private Texture simonSprite;

    private float worldWidth;
    private float worldHeight;

    private final String[] starterNames = {"Brice", "Ugo", "Simon"};

    private float[] ballX;
    private float[] ballY;

    private int selectedIndex = 0;

    private boolean showingDetails = false;
    private boolean askingConfirm = false;

    private float time = 0f;

    public StarterSelectionState(EpimonGame game) {
        this.game = game;
    }

    @Override
    public void enter() {
        batch = new SpriteBatch();
        background = new Texture("images/choose_pokemon.png");
        handTexture = new Texture("images/choose_hand.png");
        plinkSound = Gdx.audio.newSound(Gdx.files.internal("music/plink.ogg"));

        briceSprite = new Texture("Pokemon/Brice/starter.png");
        ugoSprite = new Texture("Pokemon/Ugo/Starter.png");
        simonSprite = new Texture("Pokemon/Simon/Starter.png");

        worldWidth = Gdx.graphics.getWidth();
        worldHeight = Gdx.graphics.getHeight();

        ballY = new float[3];
        ballY[0] = worldHeight * 0.58f;
        ballY[1] = worldHeight * 0.49f;
        ballY[2] = worldHeight * 0.57f;

        ballX = new float[3];
        ballX[0] = worldWidth * 0.36f;
        ballX[1] = worldWidth * 0.50f;
        ballX[2] = worldWidth * 0.64f;
    }

    @Override
    public void update(float deltaTime) {
        time += deltaTime;

        if (askingConfirm) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.B) ||
                Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                askingConfirm = false;
                return;
            }

            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) ||
                Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                confirmSelection();
            }
            return;
        }

        if (showingDetails &&
            (Gdx.input.isKeyJustPressed(Input.Keys.B) ||
                Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))) {
            showingDetails = false;
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            selectedIndex--;
            if (selectedIndex < 0) selectedIndex = starterNames.length - 1;
            plinkSound.play(0.4f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            selectedIndex++;
            if (selectedIndex >= starterNames.length) selectedIndex = 0;
            plinkSound.play(0.4f);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) ||
            Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {

            if (!showingDetails) {
                showingDetails = true;
            } else {
                askingConfirm = true;
            }
        }
    }

    private void confirmSelection() {
        String chosenName = starterNames[selectedIndex];

        game.setStarterPokemon(chosenName);
        game.returnToVillageAfterStarter();
    }

    @Override
    public void render() {
        batch.begin();

        batch.draw(background, 0, 0, worldWidth, worldHeight);

        float spriteScale = 0.5f;
        float spriteOffsetY = -340f;

        Texture currentSprite = switch (selectedIndex) {
            case 0 -> briceSprite;
            case 1 -> ugoSprite;
            case 2 -> simonSprite;
            default -> briceSprite;
        };

        float spriteX = ballX[selectedIndex] - (currentSprite.getWidth() * spriteScale) / 2f;
        float spriteY = ballY[selectedIndex] + spriteOffsetY;
        batch.draw(currentSprite, spriteX, spriteY,
                   currentSprite.getWidth() * spriteScale,
                   currentSprite.getHeight() * spriteScale);

        float handBaseX = ballX[selectedIndex] - handTexture.getWidth() / 2f;
        float handBaseY = ballY[selectedIndex] + 80f;

        float offsetY = MathUtils.sin(time * 5f) * 5f;

        batch.draw(handTexture, handBaseX, handBaseY + offsetY);

        drawTextUI();

        batch.end();
    }

    private void drawTextUI() {
        float textX = worldWidth * 0.08f;
        float textY = worldHeight * 0.12f;

        Fonts.DEFAULT.getData().setScale(1.1f);

        String currentName = starterNames[selectedIndex];

        if (!showingDetails && !askingConfirm) {
            Fonts.DEFAULT.draw(batch,
                "Choisis ton Epimon de départ.",
                textX, textY + 30);
            Fonts.DEFAULT.draw(batch,
                "Utilise GAUCHE/DROITE puis ENTREE pour voir les détails.",
                textX, textY);
            return;
        }

        if (showingDetails && !askingConfirm) {
            String line1 = currentName + " - un Epimon unique.";
            String line2;
            switch (currentName) {
                case "Brice" -> line2 = "Plante : robuste et équilibré.";
                case "Ugo"   -> line2 = "Eau : mystérieux et polyvalent.";
                case "Simon" -> line2 = "Feu : rapide et offensif.";
                default      -> line2 = "";
            }
            Fonts.DEFAULT.draw(batch, line1, textX, textY + 35);
            Fonts.DEFAULT.draw(batch, line2, textX, textY + 10);
            Fonts.DEFAULT.draw(batch,
                "Appuie encore sur ENTREE pour choisir, ou B pour revenir.",
                textX, textY - 15);
            return;
        }

        if (askingConfirm) {
            Fonts.DEFAULT.draw(batch,
                "Prendre " + currentName + " comme Epimon de départ ?",
                textX, textY + 25);
            Fonts.DEFAULT.draw(batch,
                "ENTREE = Oui   /   B = Non",
                textX, textY);
        }
    }

    @Override
    public void exit() {
        if (batch != null) batch.dispose();
        if (background != null) background.dispose();
        if (handTexture != null) handTexture.dispose();
        if (plinkSound != null) plinkSound.dispose();
        if (briceSprite != null) briceSprite.dispose();
        if (ugoSprite != null) ugoSprite.dispose();
        if (simonSprite != null) simonSprite.dispose();
    }
}
