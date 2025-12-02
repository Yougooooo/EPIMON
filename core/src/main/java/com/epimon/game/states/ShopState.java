package com.epimon.game.states;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.epimon.game.NPCs.NPC;
import com.epimon.game.NPCs.NPCManager;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.epimon.game.EpimonGame;
import com.epimon.game.items.Consumable;
import com.epimon.game.player.Player;
import com.epimon.game.ui.Fonts;

/**
 * État représentant la boutique où le joueur peut acheter des objets et soigner ses Pokémons.
 * Gère l'interface du shop avec menu d'achat et système de transaction.
 */
public class ShopState extends MapState{

    private boolean inShopMenu = false;
    private ShopMenuState currentMenuState = ShopMenuState.MAIN;
    private int selectedOption = 0;
    private EpimonGame game;
    private Rectangle counterZone;

    private Sound healSound;
    private Sound itemSound;
    private Sound plinkSound;

    private static final Consumable[] SHOP_ITEMS = {
        Consumable.POTION,
        Consumable.SUPER_POTION,
        Consumable.REVIVE,
        Consumable.MAX_REVIVE
    };

    private enum ShopMenuState {
        MAIN,
        BUY_ITEMS
    }

    @Override
    public void enter() {
        super.enter();
        player.setSpriteSize(52, 52);

        player.setSpeed(100);


        npcManager = new NPCManager();

        float npcSize = 52f;

        Texture shopNpcSheet = new Texture("Sprite_NPCs/infirmiere_joelle.png");
        TextureRegion shopNpcIdle = new TextureRegion(shopNpcSheet);

        npcManager.addNPC(new NPC(
            "Vendeur",
            null,
            182, 229,
            npcSize,
            npcSize,
            shopNpcSheet,
            shopNpcIdle
        ));

        counterZone = new Rectangle(128, 186, 127, 8);

        healSound = Gdx.audio.newSound(Gdx.files.internal("music/heal.mp3"));
        itemSound = Gdx.audio.newSound(Gdx.files.internal("music/item.mp3"));
        plinkSound = Gdx.audio.newSound(Gdx.files.internal("music/plink.ogg"));
    }

    @Override
    public void exit() {
        super.exit();
        if (healSound != null) {
            healSound.dispose();
        }
        if (itemSound != null) {
            itemSound.dispose();
        }
        if (plinkSound != null) {
            plinkSound.dispose();
        }
        if (game != null) {
            game.setMusicVolume(0.3f);
        }
    }

    public void setGame(EpimonGame game) {
        this.game = game;
    }

    public boolean isShopMenuOpen() {
        return inShopMenu;
    }


    @Override
    protected String getMapImagePath() {
        return "images/shop.png";
    }

    @Override
    protected String getMapTiledPath() {
        return "maps/shop.tmx";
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
            166, 24,
            51, 32,
            "VillageState",
            322, 315
        );
    }

    @Override
    public void update(float deltaTime) {
        if (inShopMenu) {
            handleShopInput();
        } else {
            super.update(deltaTime);

            if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                if (isPlayerNearCounter()) {
                    openShopMenu();
                }
            }
        }
    }

    private boolean isPlayerNearCounter() {
        if (counterZone == null) return false;

        Rectangle playerRect = new Rectangle(
            player.getX(),
            player.getY(),
            player.getWidth(),
            player.getHeight()
        );

        return counterZone.overlaps(playerRect);
    }

    private void openShopMenu() {
        inShopMenu = true;
        currentMenuState = ShopMenuState.MAIN;
        selectedOption = 0;
        if (game != null) {
            game.setMusicVolume(0.05f);
        }
        System.out.println("Shop : Menu principal ouvert");
    }

    private void closeShopMenu() {
        inShopMenu = false;
        currentMenuState = ShopMenuState.MAIN;
        selectedOption = 0;
        if (game != null) {
            game.setMusicVolume(0.2f);
        }
        System.out.println("Shop : Menu fermé");
    }

    private void handleShopInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (currentMenuState == ShopMenuState.BUY_ITEMS) {
                currentMenuState = ShopMenuState.MAIN;
                selectedOption = 0;
            } else {
                closeShopMenu();
            }
            return;
        }

        if (currentMenuState == ShopMenuState.MAIN) {
            handleMainMenuInput();
        } else if (currentMenuState == ShopMenuState.BUY_ITEMS) {
            handleBuyMenuInput();
        }
    }

    private void handleMainMenuInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selectedOption = (selectedOption - 1 + 2) % 2;
            plinkSound.play(0.4f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selectedOption = (selectedOption + 1) % 2;
            plinkSound.play(0.4f);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            if (selectedOption == 0) {
                healPokemon();
            } else {
                openBuyMenu();
            }
        }
    }

    private void handleBuyMenuInput() {
        Player gamePlayer = game.getPlayer();

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            int newOption = selectedOption;
            do {
                newOption = (newOption - 1 + SHOP_ITEMS.length) % SHOP_ITEMS.length;
            } while (gamePlayer.getMoney() < SHOP_ITEMS[newOption].getPrice() && newOption != selectedOption);
            selectedOption = newOption;
            plinkSound.play(0.4f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            int newOption = selectedOption;
            do {
                newOption = (newOption + 1) % SHOP_ITEMS.length;
            } while (gamePlayer.getMoney() < SHOP_ITEMS[newOption].getPrice() && newOption != selectedOption);
            selectedOption = newOption;
            plinkSound.play(0.4f);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            // Vérifier qu'on a assez d'argent avant d'acheter
            if (gamePlayer.getMoney() >= SHOP_ITEMS[selectedOption].getPrice()) {
                buyItem(SHOP_ITEMS[selectedOption]);
            }
        }
    }

    private void healPokemon() {
        Player gamePlayer = game.getPlayer();
        if (gamePlayer.getPokemon() != null) {
            gamePlayer.getPokemon().heal(gamePlayer.getPokemon().getMaxHp());
            healSound.play(0.4f);
            System.out.println("Shop : Pokemon soigné entièrement !");
        }
    }

    private void openBuyMenu() {
        currentMenuState = ShopMenuState.BUY_ITEMS;
        selectedOption = 0;
        System.out.println("Shop : Menu d'achat ouvert");
    }

    private void buyItem(Consumable item) {
        Player gamePlayer = game.getPlayer();

        if (gamePlayer.spendMoney(item.getPrice())) {
            gamePlayer.getInventory().addItem(item, 1);
            itemSound.play(0.35f);
            System.out.println("Shop : Acheté " + item.getName() + " pour " + item.getPrice() + " pieces");
            System.out.println("Shop : Argent restant : " + gamePlayer.getMoney() + " pieces");
        } else {
            System.out.println("Shop : Pas assez d'argent ! (Coût: " + item.getPrice() + ", Vous avez: " + gamePlayer.getMoney() + ")");
        }
    }

    @Override
    public void render() {
        super.render();

        if (inShopMenu) {
            batch.begin();

            if (currentMenuState == ShopMenuState.MAIN) {
                drawMainMenu();
            } else if (currentMenuState == ShopMenuState.BUY_ITEMS) {
                drawBuyMenu();
            }

            batch.end();
        } else if (isPlayerNearCounter()) {
            batch.begin();
            Fonts.REGULAR.setColor(Color.WHITE);

            String message = "[E] Ouvrir le shop";
            com.badlogic.gdx.graphics.g2d.GlyphLayout layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout(Fonts.SMALL, message);

            float textX = camera.position.x + (camera.viewportWidth / 2) - layout.width - 57;
            float textY = camera.position.y - (camera.viewportHeight / 2) + layout.height + 10;

            Fonts.REGULAR.draw(batch, message, textX, textY);
            batch.end();
        }

        if (debugMode && counterZone != null) {
            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(0, 0, 1, 1);
            shapeRenderer.rect(counterZone.x, counterZone.y, counterZone.width, counterZone.height);
            shapeRenderer.end();
        }
    }

    private void drawMainMenu() {
        if (game == null) return;

        float margin = 20f;
        float boxHeight = 135f;
        float boxX = camera.position.x - camera.viewportWidth / 2 + margin;
        float boxY = camera.position.y - camera.viewportHeight / 2 + margin;
        float boxWidth = camera.viewportWidth - 2 * margin;

        batch.end();

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.95f, 0.95f, 0.95f, 1f);
        shapeRenderer.rect(boxX, boxY, boxWidth, boxHeight);
        shapeRenderer.end();

        shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 1f);
        com.badlogic.gdx.Gdx.gl.glLineWidth(3);
        shapeRenderer.rect(boxX, boxY, boxWidth, boxHeight);
        shapeRenderer.end();

        batch.begin();

        Fonts.MEDIUM.setColor(0f, 0f, 0f, 1f);
        Fonts.MEDIUM.draw(batch, "Vendeur : Que puis-je faire pour vous ?", boxX + 7.5f, boxY + boxHeight - 15);

        String option1 = (selectedOption == 0 ? "> " : "  ") + "Soigner Pokemon (Gratuit)";
        String option2 = (selectedOption == 1 ? "> " : "  ") + "Acheter Items";

        Fonts.REGULAR.setColor(selectedOption == 0 ? new Color(0.2f, 0.6f, 0.2f, 1f) : new Color(0f, 0f, 0f, 1f));
        Fonts.REGULAR.draw(batch, option1, boxX + 7.5f, boxY + boxHeight - 50);

        Fonts.REGULAR.setColor(selectedOption == 1 ? new Color(0.2f, 0.6f, 0.2f, 1f) : new Color(0f, 0f, 0f, 1f));
        Fonts.REGULAR.draw(batch, option2, boxX + 7.5f, boxY + boxHeight - 73);

        Fonts.REGULAR.setColor(0f, 0f, 0f, 1f);
        Fonts.REGULAR.draw(batch, "ENTER: Confirmer | ESC: Fermer", boxX + 7.5f, boxY + 20);
    }

    private void drawBuyMenu() {
        if (game == null) return;

        Player gamePlayer = game.getPlayer();

        float margin = 20f;
        float boxHeight = 170f;
        float boxX = camera.position.x - camera.viewportWidth / 2 + margin;
        float boxY = camera.position.y - camera.viewportHeight / 2 + margin;
        float boxWidth = camera.viewportWidth - 2 * margin;

        batch.end();

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.95f, 0.95f, 0.95f, 1f); // Gris très clair
        shapeRenderer.rect(boxX, boxY, boxWidth, boxHeight);
        shapeRenderer.end();

        shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 1f); // Gris foncé
        com.badlogic.gdx.Gdx.gl.glLineWidth(3);
        shapeRenderer.rect(boxX, boxY, boxWidth, boxHeight);
        shapeRenderer.end();

        batch.begin();

        Fonts.MEDIUM.setColor(0f, 0f, 0f, 1f);
        Fonts.MEDIUM.draw(batch, "Vendeur : Que voulez-vous acheter ?", boxX + 7.5f, boxY + boxHeight - 15);

        float yOffset = boxY + boxHeight - 48;

        for (int i = 0; i < SHOP_ITEMS.length; i++) {
            Consumable item = SHOP_ITEMS[i];
            String itemText = (selectedOption == i ? "> " : "  ")
                + item.getName() + " - " + item.getPrice() + " pieces";

            if (selectedOption == i) {
                Fonts.REGULAR.setColor(0.2f, 0.6f, 0.2f, 1f);
            } else if (gamePlayer.getMoney() < item.getPrice()) {
                Fonts.REGULAR.setColor(0.8f, 0f, 0f, 1f);
            } else {
                Fonts.REGULAR.setColor(0f, 0f, 0f, 1f);
            }

            Fonts.REGULAR.draw(batch, itemText, boxX + 7.5f, yOffset);
            yOffset -= 24;
        }

        Fonts.REGULAR.setColor(0f, 0f, 0f, 1f);
        Fonts.REGULAR.draw(batch, "ENTER: Acheter | ESC: Retour", boxX + 7.5f, boxY + 20);
    }

}
