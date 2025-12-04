package net.jokimax.platformer.UI;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import net.jokimax.platformer.IO.FileManager;
import net.jokimax.platformer.LevelManager;
import net.jokimax.platformer.Main;
import net.jokimax.platformer.StyleLoader;

import java.util.ArrayList;

import static net.jokimax.platformer.Constants.Constants.*;
import static net.jokimax.platformer.Constants.Constants.EDITING_BAR_SIZE;
import static net.jokimax.platformer.Constants.Constants.UI_BUTTON_PADDING_BOTTOM;
import static net.jokimax.platformer.Constants.Constants.UI_BUTTON_PADDING_SIDE;
import static net.jokimax.platformer.Constants.Constants.UI_BUTTON_SIZE;
import static net.jokimax.platformer.Constants.Constants.VIRTUAL_WIDTH;

public class EditorUI {
    private final Main game;

    private final Stage stage;
    private final ShapeRenderer shapeRenderer;
    private final LevelManager levelManager;
    private final StyleLoader styleLoader;
    private final String levelName;
    private Skin styles;

    private int selectedTile = 0;

    private TextButton plusButton;
    private TextButton minusButton;

    private float plusHoldTimer = 0;
    private float minusHoldTimer = 0;

    public EditorUI(Main game, String levelName, Stage stage, ShapeRenderer shapeRenderer, LevelManager levelManager) {
        this.game = game;
        this.levelName = levelName;
        this.stage = stage;
        this.shapeRenderer = shapeRenderer;
        this.levelManager = levelManager;

        styles = new Skin();
        styleLoader = new StyleLoader(styles);
    }

    public void process(float delta) {
        if (minusButton.isPressed()) {
            minusHoldTimer -= delta;
            if (minusHoldTimer <= 0f) {
                levelManager.decreaseLevelTilemapWidth();
                minusHoldTimer = HOLD_REPEAT_DELAY;
            }
        }

        if (plusButton.isPressed()) {
            plusHoldTimer -= delta;
            if (plusHoldTimer <= 0f) {
                levelManager.increaseLevelTilemapWidth();
                plusHoldTimer = HOLD_REPEAT_DELAY;
            }
        }
    }

    public void renderGrid() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(1, 1, 1, 0.3f);

        int totalWidth = levelManager.getTilemapWidth() * TILE_SIZE;
        int totalHeight = levelManager.getTilemapHeight() * TILE_SIZE;

        for (int y = 0; y <= levelManager.getTilemapHeight(); y++) {
            shapeRenderer.line(0, y * TILE_SIZE, totalWidth, y * TILE_SIZE);
        }

        for (int x = 0; x <= levelManager.getTilemapWidth() + 1; x++) {
            shapeRenderer.line(x * TILE_SIZE, 0, x * TILE_SIZE, totalHeight);
        }
    }

    public void editorToolbar() {
        styleLoader.loadBasicButton();

        Pixmap barPixmap = new Pixmap(VIRTUAL_WIDTH, EDITING_BAR_SIZE, Pixmap.Format.RGBA8888);
        barPixmap.setColor(Color.BLUE);
        barPixmap.fill();
        Texture barTexture = new Texture(barPixmap);
        barTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        barPixmap.dispose();

        Image editingBar = new Image(new TextureRegionDrawable(barTexture));
        editingBar.setSize(VIRTUAL_WIDTH, EDITING_BAR_SIZE);
        editingBar.setPosition(0, 0);

        editingBar.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                event.stop();
            }
        });

        stage.addActor(editingBar);

        minusButton = new TextButton("-", styles, "basic_button");
        minusButton.setSize(UI_BUTTON_SIZE, UI_BUTTON_SIZE);
        minusButton.setPosition(VIRTUAL_WIDTH - 4 * (UI_BUTTON_PADDING_SIDE + UI_BUTTON_SIZE), UI_BUTTON_PADDING_BOTTOM);
        minusButton.setTransform(true);
        minusButton.setOrigin(Align.center);

        stage.addActor(minusButton);

        minusButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                levelManager.decreaseLevelTilemapWidth();
                minusHoldTimer = 0.5f;
            }
        });

        plusButton = new TextButton("+", styles, "basic_button");
        plusButton.setSize(UI_BUTTON_SIZE, UI_BUTTON_SIZE);
        plusButton.setPosition(VIRTUAL_WIDTH - 3 * (UI_BUTTON_PADDING_SIDE + UI_BUTTON_SIZE), UI_BUTTON_PADDING_BOTTOM);
        plusButton.setTransform(true);
        plusButton.setOrigin(Align.center);

        stage.addActor(plusButton);

        plusButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                levelManager.increaseLevelTilemapWidth();
                plusHoldTimer = 0.5f;
            }
        });

        TextButton saveButton = new TextButton("v", styles, "basic_button");
        saveButton.setSize(UI_BUTTON_SIZE, UI_BUTTON_SIZE);
        saveButton.setPosition(VIRTUAL_WIDTH - (UI_BUTTON_PADDING_SIDE + UI_BUTTON_SIZE), UI_BUTTON_PADDING_BOTTOM);
        saveButton.setTransform(true);
        saveButton.setOrigin(Align.center);

        stage.addActor(saveButton);

        saveButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                FileManager.saveLevel(levelName, levelManager.getTilemap(), levelManager.getTilemapWidth(), levelManager.getTilemapHeight());
                game.loadMenu();
            }
        });

        TextureRegion[] tiles = levelManager.getTiles();

        int BORDER_THICKNESS = 1;

        int BUTTON_SIZE_WITH_BORDER = UI_BUTTON_SIZE + BORDER_THICKNESS * 2;

        Pixmap borderPixmapSelected = new Pixmap(BUTTON_SIZE_WITH_BORDER, BUTTON_SIZE_WITH_BORDER, Pixmap.Format.RGBA8888);
        borderPixmapSelected.setColor(Color.YELLOW);
        borderPixmapSelected.drawRectangle(0, 0, BUTTON_SIZE_WITH_BORDER, BUTTON_SIZE_WITH_BORDER);
        Texture borderTextureSelected = new Texture(borderPixmapSelected);
        borderPixmapSelected.dispose();

        Pixmap borderPixmapUnselected = new Pixmap(BUTTON_SIZE_WITH_BORDER, BUTTON_SIZE_WITH_BORDER, Pixmap.Format.RGBA8888);
        borderPixmapUnselected.setColor(Color.BLACK);
        borderPixmapUnselected.drawRectangle(0, 0, BUTTON_SIZE_WITH_BORDER, BUTTON_SIZE_WITH_BORDER);
        Texture borderTextureUnselected = new Texture(borderPixmapUnselected);
        borderPixmapUnselected.dispose();

        ArrayList<Container<Image>> tileButtons = new ArrayList<>();

        for (int i = 0; i < tiles.length; i++) {
            TextureRegion tile = tiles[i];
            Image tileImage = new Image(new TextureRegionDrawable(tile));
            tileImage.setSize(UI_BUTTON_SIZE, UI_BUTTON_SIZE);

            Container<Image> container = new Container<>(tileImage);
            container.setSize(BUTTON_SIZE_WITH_BORDER, BUTTON_SIZE_WITH_BORDER);
            container.setPosition(
                UI_BUTTON_PADDING_SIDE + i * (BUTTON_SIZE_WITH_BORDER + UI_BUTTON_PADDING_SIDE),
                UI_BUTTON_PADDING_BOTTOM
            );

            if (i == selectedTile) {
                container.background(new TextureRegionDrawable(new TextureRegion(borderTextureSelected)));
            } else container.background(new TextureRegionDrawable(new TextureRegion(borderTextureUnselected)));

            container.pad(BORDER_THICKNESS);

            final int tileIndex = i;
            container.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    selectedTile = tileIndex;

                    for (int j = 0; j < tileButtons.size(); j++) {
                        if (j == selectedTile) {
                            tileButtons.get(j).background(new TextureRegionDrawable(new TextureRegion(borderTextureSelected)));
                        } else {
                            tileButtons.get(j).background(new TextureRegionDrawable(new TextureRegion(borderTextureUnselected)));
                        }
                    }
                }
            });

            stage.addActor(container);
            tileButtons.add(container);
        }
    }

    public int getSelectedTile() {
        return selectedTile;
    }
}
