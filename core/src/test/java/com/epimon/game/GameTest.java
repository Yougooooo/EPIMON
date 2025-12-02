package com.epimon.game;

import com.epimon.game.enums.EvolutionStage;
import com.epimon.game.factory.PokemonFactory;
import com.epimon.game.items.Consumable;
import com.epimon.game.model.Pokemon;
import com.epimon.game.player.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameTest {

    /**
     * Test 1 : Vérifie que le joueur peut dépenser de l'argent correctement
     */
    @Test
    public void testPlayerCanSpendMoney() {
        Player player = new Player(0, 0);

        assertEquals(250, player.getMoney());

        boolean success = player.spendMoney(100);
        assertTrue(success);
        assertEquals(150, player.getMoney());

        boolean failure = player.spendMoney(200);
        assertFalse(failure);
        assertEquals(150, player.getMoney());
    }

    /**
     * Test 2 : Vérifie qu'une Potion soigne correctement un Pokemon
     */
    @Test
    public void testPotionHealsPokemon() {
        Pokemon pokemon = PokemonFactory.getInstance().createPokemon("Ugo", EvolutionStage.STARTER);
        int maxHp = pokemon.getMaxHp();

        pokemon.takeDamage(50);
        int hpAfterDamage = pokemon.getCurrentHp();
        assertEquals(maxHp - 50, hpAfterDamage);

        Consumable.POTION.applyTo(pokemon);
        assertEquals(hpAfterDamage + 20, pokemon.getCurrentHp());
    }

    /**
     * Test 3 : Vérifie que l'évolution change le stage du Pokemon
     */
    @Test
    public void testPokemonEvolution() {
        Pokemon pokemon = PokemonFactory.getInstance().createPokemon("Brice", EvolutionStage.STARTER);

        assertEquals(EvolutionStage.STARTER, pokemon.getStage());
        assertTrue(pokemon.canEvolve());

        pokemon.evolve();
        assertEquals(EvolutionStage.EVOLUTION_1, pokemon.getStage());

        pokemon.evolve();
        assertEquals(EvolutionStage.EVOLUTION_2, pokemon.getStage());

        assertFalse(pokemon.canEvolve());
    }
}
