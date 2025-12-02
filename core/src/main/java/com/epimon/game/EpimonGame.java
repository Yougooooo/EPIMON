package com.epimon.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.ScreenUtils;
import com.epimon.game.battle.Combatant;
import com.epimon.game.enums.BattleNumber;
import com.epimon.game.enums.EvolutionStage;
import com.epimon.game.factory.EnemyFactory;
import com.epimon.game.factory.PokemonFactory;
import com.epimon.game.model.Move;
import com.epimon.game.model.Pokemon;
import com.epimon.game.states.*;
import com.epimon.game.ui.Fonts;
import com.epimon.game.states.IntroState;
import com.epimon.game.player.Player;

/**
 * Classe principale du jeu Epimon qui gère le cycle de vie de l'application,
 * les transitions d'états (menus, combats, exploration), la gestion de la musique
 * d'ambiance et la coordination entre les différents composants du jeu.
 */
public class EpimonGame extends ApplicationAdapter implements MapState.StateChangeListener, ForestState.BattleListener, FinalState.BattleListener, BattleState.BattleEndListener {
    private GameState currentState;
    private Pokemon playerPokemon;
    private Player player;
    private GameState previousMapState;
    private float playerPositionBeforeBattleX = -1;
    private float playerPositionBeforeBattleY = -1;
    private float starterReturnX = -1;
    private float starterReturnY = -1;
    private boolean starterChosen = false;


    private GameState pausedState = null;

    private Music currentMusic;
    private String currentMusicKey;

    @Override
    public void create() {
        playerPokemon = PokemonFactory.getInstance().createPokemon("Ugo", EvolutionStage.STARTER);

        player = new Player(0, 0);
        player.setPokemon(playerPokemon);

        Fonts.init();
        currentState = new MainMenuState(this);
        setupStateListeners(currentState);
        currentState.enter();

        System.out.println("=== Epimon Game démarré ===");
        System.out.println("Pokemon: " + playerPokemon.getSpecies().getName());
        System.out.println("Argent de départ: " + player.getMoney() + " pieces");
        System.out.println("Utilisez les flèches (↑↓←→) ou ZQSD pour vous déplacer");
    }

    @Override
    public void onStateChange(String targetStateClass, float spawnX, float spawnY) {
        GameState newState = createStateByName(targetStateClass);

        if (newState != null) {
            if (newState instanceof MapState) {
                ((MapState) newState).setSpawnOverride(spawnX, spawnY);
                ((MapState) newState).setGamePlayer(player);
            }
            setupStateListeners(newState);
            changeState(newState);
        } else {
            System.err.println("Erreur : State inconnu - " + targetStateClass);
        }
    }

    @Override
    public void onBattleTrigger(int battleNumber) {
        previousMapState = currentState;

        if (currentState instanceof MapState) {
            MapState mapState = (MapState) currentState;
            playerPositionBeforeBattleX = mapState.getPlayerX();
            playerPositionBeforeBattleY = mapState.getPlayerY();
        }

        Combatant enemy;
        com.epimon.game.battle.ai.BattleAI enemyAI;
        BattleNumber battleEnum;

        if (battleNumber == 1) {
            enemy = EnemyFactory.createBattle1Enemy(playerPokemon.getSpecies().getName());
            enemyAI = EnemyFactory.getBattle1AI();
            battleEnum = BattleNumber.COMBAT_1_WILD;
        } else if (battleNumber == 2) {
            enemy = EnemyFactory.createBattle2Enemy(playerPokemon.getSpecies().getName());
            enemyAI = EnemyFactory.getBattle2AI();
            battleEnum = BattleNumber.COMBAT_2_WILD;
        } else if (battleNumber == 3) {
            enemy = EnemyFactory.createBattle2_5Enemy(playerPokemon.getSpecies().getName());
            enemyAI = EnemyFactory.getBattle2_5AI();
            battleEnum = BattleNumber.COMBAT_2_5_TRAINER;
        } else {
            enemy = EnemyFactory.createBattle3Enemy();
            enemyAI = EnemyFactory.getBattle3AI();
            battleEnum = BattleNumber.COMBAT_3_JONATHAN;
        }

        Combatant playerCombatant = new PlayerCombatant(playerPokemon);

        BattleState battleState = new BattleState(playerCombatant, enemy, enemyAI, battleEnum, player, this);
        battleState.setBattleEndListener(this);

        changeState(battleState);
    }

    @Override
    public void onBattleEnd(boolean playerWon, int moneyGained) {
        if (playerWon && moneyGained > 0) {
            player.addMoney(moneyGained);
            System.out.println("Le joueur gagne " + moneyGained + " pieces ! Total: " + player.getMoney());
        }

        if (previousMapState != null) {
            if (previousMapState instanceof MapState && playerPositionBeforeBattleX != -1 && playerPositionBeforeBattleY != -1) {
                if (playerWon) {
                    ((MapState) previousMapState).setSpawnOverride(playerPositionBeforeBattleX, playerPositionBeforeBattleY);
                } else {
                    if (previousMapState instanceof ForestState) {
                        ((MapState) previousMapState).setSpawnOverride(250, 40);
                    } else if (previousMapState instanceof FinalState) {
                        ((MapState) previousMapState).setSpawnOverride(10, 80);
                    } else {
                        ((MapState) previousMapState).setSpawnOverride(playerPositionBeforeBattleX, playerPositionBeforeBattleY);
                    }
                }
            }

            setupStateListeners(previousMapState);
            changeState(previousMapState);
            previousMapState = null;
            playerPositionBeforeBattleX = -1;
            playerPositionBeforeBattleY = -1;
        }
    }

    private void setupStateListeners(GameState state) {
        if (state instanceof MapState) {
            ((MapState) state).setStateChangeListener(this);
        }
        if (state instanceof ForestState) {
            ((ForestState) state).setBattleListener(this);
        }
        if (state instanceof FinalState) {
            ((FinalState) state).setBattleListener(this);
        }
    }

    private GameState createStateByName(String className) {
        switch (className) {
            case "BedroomSpawn":
                return new BedroomSpawn();
            case "HomeState":
                return new HomeState();
            case "VillageState":
                return new VillageState();
            case "ForestState":
                return new ForestState();
            case "FinalState":
                return new FinalState();
            case "ShopState":
                ShopState shopState = new ShopState();
                shopState.setGame(this);
                return shopState;
            default:
                return null;
        }
    }

    private static class PlayerCombatant implements Combatant {
        private final Pokemon pokemon;

        public PlayerCombatant(Pokemon pokemon) {
            this.pokemon = pokemon;
        }

        @Override
        public Pokemon getPokemon() {
            return pokemon;
        }

        @Override
        public Move chooseMove() {
            return null;
        }
    }

    @Override
    public void render() {
        ScreenUtils.clear(0, 0, 0, 1);

        float deltaTime = Gdx.graphics.getDeltaTime();

        if (currentState instanceof MapState
            && pausedState == null
            && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {

            if (currentState instanceof ShopState && ((ShopState) currentState).isShopMenuOpen()) {
            } else {
                openPauseMenu();
                return;
            }
        }

        currentState.update(deltaTime);
        currentState.render();
    }

    @Override
    public void dispose() {
        if (currentState != null) {
            currentState.exit();
        }
        Fonts.dispose();

        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic.dispose();
        }
    }

    public void changeState(GameState newState) {
        if (currentState != null) {
            currentState.exit();
        }

        currentState = newState;

        if (currentState instanceof MapState) {
            MapState map = (MapState) currentState;
            map.setStateChangeListener(this);
            map.setGame(this);
        }

        currentState.enter();

        updateMusicForState(currentState);
    }

    public void openPauseMenu() {
        if (!(currentState instanceof MapState)) {
            return;
        }

        pausedState = currentState;

        currentState = new MainMenuState(this, true);
        currentState.enter();

    }

    public void resumeGameFromPause() {
        if (pausedState == null) {
            return;
        }

        if (currentState != null) {
            currentState.exit();
        }

        currentState = pausedState;
        pausedState = null;

    }

    public void startNewGame() {
        pausedState = null;

        changeState(new IntroState(this));
    }

    public void startGameAfterIntro() {
        GameState firstState = new BedroomSpawn();
        if (firstState instanceof MapState) {
            ((MapState) firstState).setStateChangeListener(this);
            ((MapState) firstState).setGamePlayer(player);
        }
        changeState(firstState);
    }

    private void updateMusicForState(GameState state) {
        if (!(state instanceof MapState)) {
            return;
        }

        String desiredKey;

        if (state instanceof ForestState) {
            desiredKey = "forest";
        }
        else if (state instanceof FinalState) {
            desiredKey = "final";
        }
        else if (state instanceof ShopState) {
            desiredKey = "shop";
        }
        else {
            desiredKey = "road";
        }

        if (desiredKey.equals(currentMusicKey)) {
            return;
        }

        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic.dispose();
            currentMusic = null;
        }

        switch (desiredKey) {
            case "forest":
                currentMusic = Gdx.audio.newMusic(Gdx.files.internal("music/oaks_theme.mp3"));
                currentMusicKey = desiredKey;

                currentMusic.setLooping(true);
                currentMusic.setVolume(0.2f);
                currentMusic.play();
                break;
            case "final":
                currentMusic = Gdx.audio.newMusic(Gdx.files.internal("music/final.mp3"));
                currentMusicKey = desiredKey;

                currentMusic.setLooping(true);
                currentMusic.setVolume(0.35f);
                currentMusic.play();
                break;
            case "shop":
                currentMusic = Gdx.audio.newMusic(Gdx.files.internal("music/shop_theme.mp3"));
                currentMusicKey = desiredKey;

                currentMusic.setLooping(true);
                currentMusic.setVolume(0.15f);
                currentMusic.play();
                break;
            default:
                currentMusic = Gdx.audio.newMusic(Gdx.files.internal("music/road_to_theme.mp3"));
                currentMusicKey = desiredKey;

                currentMusic.setLooping(true);
                currentMusic.setVolume(0.2f);
                currentMusic.play();
                break;
        }
    }

    public void setStarterPokemon(String name) {
        this.playerPokemon = PokemonFactory.getInstance()
            .createPokemon(name, EvolutionStage.STARTER);

        if (player != null) {
            player.setPokemon(playerPokemon);
        }
        starterChosen = true;
        System.out.println("Starter choisi : " + name);
    }

    public void openStarterSelection() {
        starterReturnX = -1;
        starterReturnY = -1;

        if (currentState instanceof MapState) {
            MapState map = (MapState) currentState;
            starterReturnX = map.getPlayerX();
            starterReturnY = map.getPlayerY();
        }

        changeState(new StarterSelectionState(this));
    }

    public void returnToVillageAfterStarter() {
        GameState village = new VillageState();

        if (village instanceof MapState &&
            starterReturnX != -1 && starterReturnY != -1) {

            ((MapState) village).setSpawnOverride(starterReturnX, starterReturnY);
        }

        setupStateListeners(village);
        changeState(village);

        starterReturnX = -1;
        starterReturnY = -1;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean hasStarterChosen() {
        return starterChosen;
    }

    public void setMusicVolume(float volume) {
        if (currentMusic != null) {
            currentMusic.setVolume(volume);
        }
    }

    public void pauseMusic() {
        if (currentMusic != null && currentMusic.isPlaying()) {
            currentMusic.pause();
        }
    }

    public void resumeMusic() {
        if (currentMusic != null && !currentMusic.isPlaying()) {
            currentMusic.play();
        }
    }
}
