package com.epimon.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

/**
 * Gère la génération et l'initialisation des polices du jeu à différentes tailles (TITLE, DEFAULT, SMALL, REGULAR, MEDIUM).
 */
public class Fonts {
    public static BitmapFont TITLE;
    public static BitmapFont DEFAULT;
    public static BitmapFont SMALL;
    public static BitmapFont REGULAR;
    public static BitmapFont MEDIUM;

    private static boolean initialized = false;

    public static void init() {
        if (initialized) return;

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("fonts/pokemon_font.ttf"));

        FreeTypeFontParameter paramDefault = new FreeTypeFontParameter();
        paramDefault.size = 24;
        paramDefault.color = Color.WHITE;
        DEFAULT = generator.generateFont(paramDefault);

        FreeTypeFontParameter paramTitle = new FreeTypeFontParameter();
        paramTitle.size = 48;
        paramTitle.color = Color.WHITE;
        TITLE = generator.generateFont(paramTitle);

        FreeTypeFontParameter paramSmall = new FreeTypeFontParameter();
        paramSmall.size = 2;
        paramSmall.color = Color.WHITE;
        SMALL = generator.generateFont(paramSmall);

        FreeTypeFontParameter paramRegular = new FreeTypeFontParameter();
        paramRegular.size = 6;
        paramRegular.color = Color.WHITE;
        REGULAR = generator.generateFont(paramRegular);

        FreeTypeFontParameter paramMedium = new FreeTypeFontParameter();
        paramMedium.size = 10;
        paramMedium.color = Color.WHITE;
        MEDIUM = generator.generateFont(paramMedium);

        generator.dispose();
        initialized = true;
    }

    public static void dispose() {
        if (!initialized) return;

        if (DEFAULT != null) DEFAULT.dispose();
        if (TITLE != null) TITLE.dispose();
        if (SMALL != null) SMALL.dispose();
        if (REGULAR != null) REGULAR.dispose();
        if (MEDIUM != null) MEDIUM.dispose();

        initialized = false;
    }
}
