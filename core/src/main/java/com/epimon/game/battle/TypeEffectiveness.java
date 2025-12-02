package com.epimon.game.battle;

import com.epimon.game.enums.PokemonType;

/**
 * Calcule les multiplicateurs de dégâts en fonction des types d'attaque et de défense.
 * Implémente le système d'efficacités (super-efficace, peu efficace, immunité).
 */
public class TypeEffectiveness {

    public static float getMultiplier(PokemonType attackType, PokemonType defenseType) {
        return switch (attackType) {
            case WATER -> switch (defenseType) {
                case WATER -> 1.0f;
                case FIRE -> 1.25f;
                case GRASS -> 0.5f;
                case FIGHTING -> 1.0f;
                case FLYING -> 1.0f;
                case GHOST -> 1.0f;
                case DARK -> 1.0f;
                case ICE -> 1.0f;
            };
            case FIRE -> switch (defenseType) {
                case WATER -> 0.5f;
                case FIRE -> 1.0f;
                case GRASS -> 1.5f;
                case FIGHTING -> 1.0f;
                case FLYING -> 1.0f;
                case GHOST -> 1.0f;
                case DARK -> 1.0f;
                case ICE -> 2.0f;
            };
            case GRASS -> switch (defenseType) {
                case WATER -> 2.0f;
                case FIRE -> 0.5f;
                case GRASS -> 1.0f;
                case FIGHTING -> 1.0f;
                case FLYING -> 0.5f;
                case GHOST -> 1.0f;
                case DARK -> 1.0f;
                case ICE -> 1.0f;
            };
            case FIGHTING -> switch (defenseType) {
                case WATER -> 1.0f;
                case FIRE -> 1.0f;
                case GRASS -> 1.0f;
                case FIGHTING -> 1.0f;
                case FLYING -> 0.5f;
                case GHOST -> 0.80f;
                case DARK -> 2.0f;
                case ICE -> 2.0f;
            };
            case FLYING -> switch (defenseType) {
                case WATER -> 1.25f;
                case FIRE -> 1.0f;
                case GRASS -> 1.5f;
                case FIGHTING -> 2.0f;
                case FLYING -> 1.0f;
                case GHOST -> 1.0f;
                case DARK -> 1.0f;
                case ICE -> 1.0f;
            };
            case GHOST -> switch (defenseType) {
                case WATER -> 1.0f;
                case FIRE -> 1.0f;
                case GRASS -> 1.0f;
                case FIGHTING -> 1.0f;
                case FLYING -> 1.0f;
                case GHOST -> 2.0f;
                case DARK -> 0.5f;
                case ICE -> 1.0f;
            };
            case DARK -> switch (defenseType) {
                case WATER -> 1.0f;
                case FIRE -> 1.0f;
                case GRASS -> 1.0f;
                case FIGHTING -> 0.5f;
                case FLYING -> 1.0f;
                case GHOST -> 2.0f;
                case DARK -> 0.5f;
                case ICE -> 1.0f;
            };
            case ICE -> switch (defenseType) {
                case WATER -> 0.5f;
                case FIRE -> 0.5f;
                case GRASS -> 2.0f;
                case FIGHTING -> 1.0f;
                case FLYING -> 2.0f;
                case GHOST -> 1.0f;
                case DARK -> 1.0f;
                case ICE -> 0.5f;
            };
        };
    }
}
