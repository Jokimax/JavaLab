/**
 * @author Jonas Žilys Inf grp 2 pogrp 2
 */
package net.jokimax.platformer;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import net.jokimax.platformer.Scenes.EditorScene;
import net.jokimax.platformer.Scenes.LevelScene;
import net.jokimax.platformer.Scenes.MenuScene;

public class Main extends Game {

    private String currentLevelName;

    @Override
    public void create() {
        loadMenu();
    }

    @Override
    public void render() {
        super.render();

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }

    public void loadLevel(String levelName) {
        Main game = this;
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                cleanupScreen();

                currentLevelName = levelName;

                setScreen(new LevelScene(game, levelName));
            }
        });
    }

    public void loadEditor(String levelName) {
        Main game = this;
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                cleanupScreen();

                currentLevelName = levelName;

                setScreen(new EditorScene(game, levelName));
            }
        });
    }

    public void loadMenu() {
        Main game = this;
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                cleanupScreen();

                setScreen(new MenuScene(game));
            }
        });
    }

    private void cleanupScreen() {
        Screen oldScreen = getScreen();
        if (oldScreen != null) {
            oldScreen.dispose();
        }
    }

    public void reloadLevel() {
        loadLevel(currentLevelName);
    }
}
