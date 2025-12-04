package net.jokimax.platformer.Scenes;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import net.jokimax.platformer.UI.EditorUI;
import net.jokimax.platformer.IO.FileManager;
import net.jokimax.platformer.LevelManager;
import net.jokimax.platformer.Main;

import static net.jokimax.platformer.Constants.Constants.*;

public class EditorScene implements Screen {
    private final Main game;

    private final String levelName;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private LevelManager levelManager;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Viewport UiViewport;
    private Stage stage;
    private EditorUI editorUI;

    private Texture playerSprite = new Texture("player_static.png");

    private boolean isLeftPressed = false;

    private int camX;
    private int camY;

    public EditorScene(Main game, String levelName) {
        this.game = game;
        this.levelName = levelName;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        levelManager = FileManager.loadLevel(levelName);

        camera = new OrthographicCamera();
        viewport = new StretchViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT, camera);
        viewport.apply();
        UiViewport = new StretchViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        camX = VIRTUAL_WIDTH / 2;
        camY = VIRTUAL_HEIGHT / 2 - EDITING_BAR_SIZE;

        camera.position.set(camX, camY, 0);
        camera.update();

        stage = new Stage(UiViewport);

        editorUI = new EditorUI(game, levelName, stage, shapeRenderer, levelManager);
        editorUI.editorToolbar();

        InputMultiplexer multiplexer = new InputMultiplexer();

        multiplexer.addProcessor(stage);

        multiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (button == Input.Buttons.LEFT) {
                    isLeftPressed = true;
                    levelManager.placeTile(editorUI.getSelectedTile(), screenX, screenY, camX, camY);
                }
                return true;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                if (isLeftPressed) {
                    levelManager.placeTile(editorUI.getSelectedTile(), screenX, screenY, camX, camY);
                }
                return true;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                if (button == Input.Buttons.LEFT) {
                    isLeftPressed = false;
                }
                return true;
            }
        });

        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void render(float delta) {
        handleCameraMovement(delta);

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        levelManager.render(batch);
        batch.draw(playerSprite, 0, TILE_SIZE);
        batch.end();

        shapeRenderer.setProjectionMatrix(camera.combined);
        editorUI.renderGrid();
        editorUI.process(delta);
        shapeRenderer.end();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        camera.update();
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
    }

    private void handleCameraMovement(float delta) {
        float speed = 300f * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) camX -= speed;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) camX += speed;
        if (Gdx.input.isKeyPressed(Input.Keys.W)) camY += speed;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) camY -= speed;

        int halfWidth = VIRTUAL_WIDTH / 2;
        int halfHeight = VIRTUAL_HEIGHT / 2;

        camX = Math.max(halfWidth, camX);
        camX = Math.min(levelManager.getLevelWidth() - halfWidth, camX);

        camY = Math.max(halfHeight - EDITING_BAR_SIZE, camY);
        camY = Math.min(levelManager.getLevelHeight() - halfHeight, camY);

        camera.position.set(camX, camY, 0);
        camera.update();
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
