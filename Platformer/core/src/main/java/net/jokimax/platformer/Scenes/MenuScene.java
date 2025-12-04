package net.jokimax.platformer.Scenes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import net.jokimax.platformer.Main;

import static net.jokimax.platformer.Constants.Constants.VIRTUAL_HEIGHT;
import static net.jokimax.platformer.Constants.Constants.VIRTUAL_WIDTH;

public class MenuScene implements Screen {
    private Main game;
    private Viewport viewport;
    private Stage stage;
    private OrthographicCamera camera;

    private Texture playTexture;
    private Texture editTexture;
    private BitmapFont font;

    public MenuScene(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT, camera);
        viewport.apply();


        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        playTexture = new Texture(Gdx.files.internal("play.png"));
        editTexture = new Texture(Gdx.files.internal("edit.png"));

        TextureRegionDrawable playDrawable = new TextureRegionDrawable(new TextureRegion(playTexture));
        TextureRegionDrawable editDrawable = new TextureRegionDrawable(new TextureRegion(editTexture));

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("hack.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 16;
        font = generator.generateFont(parameter);
        generator.dispose();

        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);

        Table contentTable = new Table();

        FileHandle levelsFolder = Gdx.files.local("Levels");
        FileHandle[] files = levelsFolder.list();

        for (FileHandle file : files) {
            final String levelName = file.nameWithoutExtension();

            Label levelLabel = new Label(levelName, labelStyle);

            ImageButton playButton = new ImageButton(playDrawable);
            ImageButton editButton = new ImageButton(editDrawable);

            playButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    game.loadLevel(levelName);
                }
            });

            editButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    game.loadEditor(levelName);
                }
            });

            contentTable.add(levelLabel);
            contentTable.add(playButton).size(64, 64);
            contentTable.add(editButton).size(64, 64);
            contentTable.row();
        }

        ScrollPane scrollPane = new ScrollPane(contentTable);
        scrollPane.setScrollingDisabled(false, false);
        scrollPane.setFadeScrollBars(false);


        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.add(scrollPane).expand().fill();

        stage.addActor(rootTable);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() { }

    @Override
    public void resume() { }

    @Override
    public void hide() { }

    @Override
    public void dispose() {
        stage.dispose();
        playTexture.dispose();
        editTexture.dispose();
        font.dispose();
    }
}
