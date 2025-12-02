package com.epimon.game.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.epimon.game.battle.Battle;
import com.epimon.game.battle.Combatant;
import com.epimon.game.battle.ai.BattleAI;
import com.epimon.game.enums.BattleNumber;
import com.epimon.game.model.Move;
import com.epimon.game.model.Pokemon;
import com.epimon.game.progression.ProgressionManager;
import com.epimon.game.ui.Fonts;

/**
 * Gère l'état de combat au tour par tour entre le joueur et un adversaire.
 * Affiche l'interface de combat, gère la sélection d'attaques, l'utilisation d'objets et calcule les résultats des tours.
 */
public class BattleState extends GameState {

    private SpriteBatch batch;
    private BitmapFont font;

    private Battle battle;
    private Pokemon playerPokemon;
    private Pokemon enemyPokemon;
    private com.epimon.game.player.Player player;
    private BattleAI enemyAI;
    private com.epimon.game.EpimonGame game;

    private Texture playerSprite;
    private Texture enemySprite;
    private Texture background;

    private float worldWidth;
    private float worldHeight;

    private Sound battleSound;
    private Sound evolveSound;
    private Sound plinkSound;

    // Menu & sélection
    private enum MenuState { ROOT, MOVES, ITEMS }
    private MenuState menuState = MenuState.ROOT;

    private int selectedMove = 0;
    private int selectedRootOption = 0;
    private int selectedItem = 0;

    // Fin de combat
    private boolean battleEnded = false;
    private boolean playerWon = false;
    private int moneyGained = 0;
    private BattleEndListener listener;

    private String battleMessage = "";

    public interface BattleEndListener {
        void onBattleEnd(boolean playerWon, int moneyGained);
    }

    public BattleState(Combatant playerCombatant, Combatant enemy, BattleAI enemyAI, BattleNumber battleNumber, com.epimon.game.player.Player player, com.epimon.game.EpimonGame game) {
        this.battle = new Battle(playerCombatant, enemy, enemyAI, battleNumber);
        this.playerPokemon = playerCombatant.getPokemon();
        this.enemyPokemon = enemy.getPokemon();
        this.player = player;
        this.enemyAI = enemyAI;
        this.game = game;
    }

    public void setBattleEndListener(BattleEndListener listener) {
        this.listener = listener;
    }

    @Override
    public void enter() {
        batch = new SpriteBatch();

        font = Fonts.DEFAULT;
        font.getData().setScale(1.4f);
        font.setColor(1f, 1f, 1f, 1f);

        worldWidth = Gdx.graphics.getWidth();
        worldHeight = Gdx.graphics.getHeight();

        background = new Texture("images/battle-background.png");

        loadSprites();

        battleSound = Gdx.audio.newSound(Gdx.files.internal("music/battle.mp3"));
        evolveSound = Gdx.audio.newSound(Gdx.files.internal("music/evolve.mp3"));
        plinkSound = Gdx.audio.newSound(Gdx.files.internal("music/plink.ogg"));

        if (game != null) {
            game.pauseMusic();
        }

        battleSound.loop(0.3f);

        battleMessage = "Un combat commence !";
    }

    private void loadSprites() {
        String playerName = playerPokemon.getSpecies().getName();
        String playerStage = getStageName(playerPokemon.getStage());
        String enemyName = enemyPokemon.getSpecies().getName();
        String enemyStage = getStageName(enemyPokemon.getStage());

        playerSprite = loadSprite("Pokemon/" + playerName + "/" + playerStage + "_de_dos.png");
        enemySprite = loadSprite("Pokemon/" + enemyName + "/" + enemyStage + ".png");
    }

    private Texture loadSprite(String path) {
        try {
            return new Texture(path);
        } catch (Exception e) {
            return null;
        }
    }

    private String getStageName(com.epimon.game.enums.EvolutionStage stage) {
        switch (stage) {
            case STARTER: return "Starter";
            case EVOLUTION_1: return "1ère_evo";
            case EVOLUTION_2: return "2ème_evo";
            default: return "Starter";
        }
    }

    @Override
    public void update(float deltaTime) {
        if (battleEnded) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                if (listener != null) {
                    listener.onBattleEnd(playerWon, moneyGained);
                }
            }
            return;
        }

        switch (menuState) {
            case ROOT -> updateRootMenuInput();
            case MOVES -> updateMoveMenuInput();
            case ITEMS -> updateItemMenuInput();
        }
    }

    private void updateRootMenuInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) ||
            Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selectedRootOption--;
            if (selectedRootOption < 0) selectedRootOption = 2;
            plinkSound.play(0.4f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) ||
            Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selectedRootOption++;
            if (selectedRootOption > 2) selectedRootOption = 0;
            plinkSound.play(0.4f);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            switch (selectedRootOption) {
                case 0 -> { // Combat
                    menuState = MenuState.MOVES;
                    battleMessage = "Choisis une attaque.";
                }
                case 1 -> { // Sac
                    if (player.getInventory().getConsumables().isEmpty()) {
                        battleMessage = "Ton sac est vide !";
                    } else {
                        menuState = MenuState.ITEMS;
                        selectedItem = 0;
                        battleMessage = "Choisis un objet.";
                    }
                }
                case 2 -> { // Fuite
                    fleeBattle();
                }
            }
        }
    }

    private void updateMoveMenuInput() {
        int moveCount = playerPokemon.getMoves().size();
        if (moveCount == 0) {
            battleMessage = "Aucune attaque disponible...";
            menuState = MenuState.ROOT;
            return;
        }

        if (moveCount <= 3) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
                selectedMove--;
                if (selectedMove < 0) selectedMove = moveCount - 1;
                plinkSound.play(0.4f);
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
                selectedMove++;
                if (selectedMove >= moveCount) selectedMove = 0;
                plinkSound.play(0.4f);
            }
        } else {
            int row = selectedMove / 2; // 0 = haut, 1 = bas
            int col = selectedMove % 2; // 0 = gauche, 1 = droite

            if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
                row--;
                if (row < 0) row = 1;
                plinkSound.play(0.4f);
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
                row++;
                if (row > 1) row = 0;
                plinkSound.play(0.4f);
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
                col--;
                if (col < 0) col = 1;
                plinkSound.play(0.4f);
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
                col++;
                if (col > 1) col = 0;
                plinkSound.play(0.4f);
            }

            selectedMove = row * 2 + col;
            if (selectedMove >= moveCount) {
                selectedMove = moveCount - 1;
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE) ||
            Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            menuState = MenuState.ROOT;
            battleMessage = "Que doit faire " + playerPokemon.getSpecies().getName() + " ?";
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            executeTurn();
        }
    }

    private void updateItemMenuInput() {
        java.util.List<com.epimon.game.items.Consumable> items = new java.util.ArrayList<>(player.getInventory().getConsumables().keySet());

        if (items.isEmpty()) {
            battleMessage = "Aucun objet disponible...";
            menuState = MenuState.ROOT;
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selectedItem--;
            if (selectedItem < 0) selectedItem = items.size() - 1;
            plinkSound.play(0.4f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selectedItem++;
            if (selectedItem >= items.size()) selectedItem = 0;
            plinkSound.play(0.4f);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE) ||
            Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            menuState = MenuState.ROOT;
            battleMessage = "Que doit faire " + playerPokemon.getSpecies().getName() + " ?";
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            useItem(items.get(selectedItem));
        }
    }

    private void useItem(com.epimon.game.items.Consumable item) {
        // Vérifier si l'objet peut être utilisé sur le Pokemon
        if (item.isReviveItem() && !playerPokemon.isFainted()) {
            battleMessage = playerPokemon.getSpecies().getName() + " n'est pas KO !";
            return;
        }

        if (!item.isReviveItem() && playerPokemon.isFainted()) {
            battleMessage = playerPokemon.getSpecies().getName() + " est KO ! Utilise un Rappel.";
            return;
        }

        if (!item.isReviveItem() && playerPokemon.getCurrentHp() == playerPokemon.getMaxHp()) {
            battleMessage = playerPokemon.getSpecies().getName() + " a deja tous ses PV !";
            return;
        }

        // Utiliser l'objet
        if (player.getInventory().useItem(item, playerPokemon)) {
            item.applyTo(playerPokemon);

            int playerHpBefore = playerPokemon.getCurrentHp();

            // L'ennemi attaque après l'utilisation de l'objet
            Move enemyMove = enemyAI.chooseMove(enemyPokemon, playerPokemon);
            enemyPokemon.useMove(enemyMove, playerPokemon);

            int dmgToPlayer = Math.max(0, playerHpBefore - playerPokemon.getCurrentHp());

            StringBuilder message = new StringBuilder();
            message.append("Tu utilises ").append(item.getName()).append(" !\n");
            if (item.isReviveItem()) {
                message.append(playerPokemon.getSpecies().getName()).append(" est ranime !");
            } else {
                message.append(playerPokemon.getSpecies().getName()).append(" recupere ").append(item.getHealAmount()).append(" PV !");
            }

            if (dmgToPlayer > 0) {
                message.append("\n").append(playerPokemon.getSpecies().getName()).append(" subit ").append(dmgToPlayer).append(" degats.");
            }

            battleMessage = message.toString();

            if (battle.checkWinner()) {
                endBattle(battle.isPlayerWinner());
            } else {
                menuState = MenuState.ROOT;
            }
        } else {
            battleMessage = "Impossible d'utiliser cet objet...";
        }
    }

    private void executeTurn() {
        Move playerMove = playerPokemon.getMoves().get(selectedMove);

        int enemyHpBefore = enemyPokemon.getCurrentHp();
        int playerHpBefore = playerPokemon.getCurrentHp();

        battle.executeTurn(playerMove);

        int dmgToEnemy = Math.max(0, enemyHpBefore - enemyPokemon.getCurrentHp());
        int dmgToPlayer = Math.max(0, playerHpBefore - playerPokemon.getCurrentHp());

        StringBuilder msg = new StringBuilder();
        msg.append(playerPokemon.getSpecies().getName())
            .append(" utilise ")
            .append(playerMove.getName())
            .append(" !");

        if (dmgToEnemy > 0) {
            msg.append("\nL'ennemi subit ")
                .append(dmgToEnemy)
                .append(" degats.");
        }

        if (dmgToPlayer > 0) {
            msg.append("\n")
                .append(playerPokemon.getSpecies().getName())
                .append(" subit ")
                .append(dmgToPlayer)
                .append(" degats.");
        }

        battleMessage = msg.toString();

        if (battle.checkWinner()) {
            endBattle(battle.isPlayerWinner());
        } else {
            menuState = MenuState.ROOT;
        }
    }

    private void fleeBattle() {
        battleEnded = true;
        playerWon = false;
        moneyGained = 0;
        battleMessage = "Tu prends la fuite..." + "\nAppuie sur ENTER pour continuer";
    }

    private void endBattle(boolean playerWon) {
        this.battleEnded = true;
        this.playerWon = playerWon;

        if (playerWon) {
            moneyGained = battle.getReward();

            if ((battle.getBattleNumber() == BattleNumber.COMBAT_1_WILD
                || battle.getBattleNumber() == BattleNumber.COMBAT_2_WILD
                || battle.getBattleNumber() == BattleNumber.COMBAT_2_5_TRAINER)
                && playerPokemon.canEvolve()) {
                playerPokemon.evolve();
                evolveSound.play(0.4f);
            }

            ProgressionManager.getInstance().completeBattle();
            battleMessage = "Victoire ! Tu gagnes " + moneyGained + " pieces." + "\nAppuie sur ENTER pour continuer";
        } else {
            battleMessage = "Tu as perdu le combat...";
        }
    }

    @Override
    public void render() {
        ScreenUtils.clear(0, 0, 0, 1);

        batch.begin();

        if (background != null) {
            batch.draw(background, 0, 0, worldWidth, worldHeight);
        }

        if (enemySprite != null) {
            float enemySize = getSpriteSize(enemyPokemon.getStage());
            float enemyX = getEnemySpriteX(enemyPokemon.getStage());
            float enemyY = getEnemySpriteY(enemyPokemon.getStage());
            batch.draw(enemySprite, enemyX, enemyY, enemySize, enemySize);
        }
        if (playerSprite != null) {
            float playerSize = getSpriteSize(playerPokemon.getStage());
            float playerX = getPlayerSpriteX(playerPokemon.getStage());
            float playerY = getPlayerSpriteY(playerPokemon.getStage());
            batch.draw(playerSprite, playerX, playerY, playerSize, playerSize);
        }

        drawEnemyHPBar();
        drawPlayerHPBar();

        drawBattleMessage();

        if (!battleEnded) {
            drawMenu();
        }

        batch.end();
    }

    private float getSpriteSize(com.epimon.game.enums.EvolutionStage stage) {
        return switch (stage) {
            case STARTER -> 180f;
            case EVOLUTION_1 -> 200f;
            case EVOLUTION_2 -> 280f;
        };
    }

    private float getEnemySpriteX(com.epimon.game.enums.EvolutionStage stage) {
        return switch (stage) {
            case STARTER -> 1025f;
            case EVOLUTION_1 -> 1025f;
            case EVOLUTION_2 -> 1025f;
        };
    }

    private float getEnemySpriteY(com.epimon.game.enums.EvolutionStage stage) {
        return switch (stage) {
            case STARTER -> 430f;
            case EVOLUTION_1 -> 430f;
            case EVOLUTION_2 -> 430f;
        };
    }

    private float getPlayerSpriteX(com.epimon.game.enums.EvolutionStage stage) {
        return switch (stage) {
            case STARTER -> 280f;
            case EVOLUTION_1 -> 270f;
            case EVOLUTION_2 -> 260f;
        };
    }

    private float getPlayerSpriteY(com.epimon.game.enums.EvolutionStage stage) {
        return switch (stage) {
            case STARTER -> 160f;
            case EVOLUTION_1 -> 170f;
            case EVOLUTION_2 -> 180f;
        };
    }

    private void drawEnemyHPBar() {
        float x = worldWidth * 0.08f;
        float y = worldHeight * 0.73f;

        font.getData().setScale(0.8f);
        font.setColor(0f, 0f, 0f, 1f);
        font.draw(batch, enemyPokemon.getSpecies().getName(), x, y);

        font.getData().setScale(0.8f);
        String hpText = "HP: " + enemyPokemon.getCurrentHp() + " / " + enemyPokemon.getMaxHp();
        font.draw(batch, hpText, x, y - 22);
    }

    private void drawPlayerHPBar() {
        float x = worldWidth * 0.83f;
        float y = worldHeight * 0.32f;

        font.getData().setScale(0.8f);
        font.setColor(0f, 0f, 0f, 1f);
        font.draw(batch, playerPokemon.getSpecies().getName(), x, y);

        font.getData().setScale(0.8f);
        String hpText = "HP: " + playerPokemon.getCurrentHp() + " / " + playerPokemon.getMaxHp();
        font.draw(batch, hpText, x, y - 22);
    }

    private void drawBattleMessage() {
        float x = worldWidth * 0.05f;
        float y = worldHeight * 0.13f;

        if (battleMessage == null || battleMessage.isEmpty()) {
            battleMessage = "Que doit faire " + playerPokemon.getSpecies().getName() + " ?";
        }

        font.getData().setScale(0.6f);
        font.setColor(1f, 1f, 1f, 1f);
        font.draw(batch, battleMessage, x, y);
    }

    private void drawMenu() {
        switch (menuState) {
            case ROOT -> drawRootMenu();
            case MOVES -> drawMoveMenu();
            case ITEMS -> drawItemMenu();
        }
    }

    private void drawRootMenu() {
        float baseX = worldWidth * 0.58f;
        float baseY = worldHeight * 0.07f;
        float spacing = 28f;

        String[] options = {"Combat", "Sac", "Fuite"};

        font.getData().setScale(0.8f);

        for (int i = 0; i < options.length; i++) {
            float y = baseY + (options.length - 1 - i) * spacing;

            if (i == selectedRootOption) {
                font.setColor(0.3f, 0.6f, 1f, 1f);
                font.draw(batch, "> " + options[i], baseX, y);
            } else {
                font.setColor(0.1f, 0.2f, 0.7f, 1f);
                font.draw(batch, "  " + options[i], baseX, y);
            }
        }
    }

    private void drawMoveMenu() {
        float baseX = worldWidth * 0.58f;
        float baseY = worldHeight * 0.1f;
        float spacing = 26f;

        int moveCount = playerPokemon.getMoves().size();

        font.getData().setScale(0.5f);

        if (moveCount <= 3) {
            for (int i = 0; i < moveCount; i++) {
                Move move = playerPokemon.getMoves().get(i);
                float y = baseY + (moveCount - 1 - i) * spacing;

                String text = move.getName() + " (PWR: " + move.getPower() + ")";

                if (i == selectedMove) {
                    font.setColor(0.3f, 0.6f, 1f, 1f);
                    font.draw(batch, "> " + text, baseX, y);
                } else {
                    font.setColor(0.1f, 0.2f, 0.7f, 1f);
                    font.draw(batch, "  " + text, baseX, y);
                }
            }
        } else {
            float columnOffsetX = worldWidth * 0.16f; // distance entre les deux colonnes

            for (int i = 0; i < moveCount; i++) {
                Move move = playerPokemon.getMoves().get(i);

                int row = i / 2; // 0 = haut, 1 = bas
                int col = i % 2; // 0 = gauche, 1 = droite

                float x = (col == 0) ? baseX : baseX + columnOffsetX;
                float y = baseY + (1 - row) * spacing; // ligne du haut plus haut

                String text = move.getName() + " (PWR: " + move.getPower() + ")";

                if (i == selectedMove) {
                    font.setColor(0.3f, 0.6f, 1f, 1f);
                    font.draw(batch, "> " + text, x, y);
                } else {
                    font.setColor(0.1f, 0.2f, 0.7f, 1f);
                    font.draw(batch, "  " + text, x, y);
                }
            }
        }

        // Petite indication pour revenir au menu
        font.getData().setScale(0.6f);
        font.setColor(0f, 0f, 0f, 1f);
        font.draw(batch, "[esc] pour revenir", baseX, baseY - 22);
    }

    private void drawItemMenu() {
        float baseX = worldWidth * 0.58f;
        float baseY = worldHeight * 0.1f;
        float spacing = 26f;

        java.util.List<com.epimon.game.items.Consumable> items = new java.util.ArrayList<>(player.getInventory().getConsumables().keySet());

        if (items.isEmpty()) {
            font.getData().setScale(0.6f);
            font.setColor(1f, 1f, 1f, 1f);
            font.draw(batch, "Aucun objet disponible", baseX, baseY);
            return;
        }

        font.getData().setScale(0.5f);

        for (int i = 0; i < items.size(); i++) {
            com.epimon.game.items.Consumable item = items.get(i);
            int quantity = player.getInventory().getQuantity(item);
            float y = baseY + (items.size() - 1 - i) * spacing;

            String text = item.getName() + " x" + quantity;

            if (i == selectedItem) {
                font.setColor(0.3f, 0.6f, 1f, 1f);
                font.draw(batch, "> " + text, baseX, y);
            } else {
                font.setColor(0.1f, 0.2f, 0.7f, 1f);
                font.draw(batch, "  " + text, baseX, y);
            }
        }

        // Petite indication pour revenir au menu
        font.getData().setScale(0.6f);
        font.setColor(0f, 0f, 0f, 1f);
        font.draw(batch, "[esc] pour revenir", baseX, baseY - 22);
    }

    @Override
    public void exit() {
        batch.dispose();
        if (playerSprite != null) playerSprite.dispose();
        if (enemySprite != null) enemySprite.dispose();
        if (background != null) background.dispose();
        if (battleSound != null) battleSound.dispose();
        if (evolveSound != null) evolveSound.dispose();
        if (plinkSound != null) plinkSound.dispose();

        if (game != null) {
            game.resumeMusic();
        }
    }
}
