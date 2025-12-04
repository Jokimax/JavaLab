package net.jokimax.platformer.Scenes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import net.jokimax.platformer.Entities.Player;
import net.jokimax.platformer.IO.FileManager;
import net.jokimax.platformer.LevelManager;
import net.jokimax.platformer.Main;

import static net.jokimax.platformer.Constants.Constants.*;

public class LevelScene implements Screen {
    private final Main game;

    private Player player;

    private final String levelName;
    private SpriteBatch batch;
    private LevelManager levelManager;
    private OrthographicCamera camera;
    private Viewport viewport;


    public LevelScene(Main game, String levelName) {
        this.game = game;
        this.levelName = levelName;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();

        levelManager = FileManager.loadLevel(levelName);

        camera = new OrthographicCamera();
        camera.position.set(VIRTUAL_WIDTH / 2f, VIRTUAL_HEIGHT / 2f, 0);
        camera.update();

        viewport = new StretchViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT, camera);
        viewport.apply();

        player = new Player(game, camera, levelManager);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        player.process(delta);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        levelManager.render(batch);

        player.render(batch);

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        camera.position.set(VIRTUAL_WIDTH / 2f, VIRTUAL_HEIGHT / 2f, 0);
        camera.update();
    }

    @Override
    public void dispose() {
        batch.dispose();
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }
}
