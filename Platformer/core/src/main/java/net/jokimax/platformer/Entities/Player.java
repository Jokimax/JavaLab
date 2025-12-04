package net.jokimax.platformer.Entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import net.jokimax.platformer.LevelManager;
import net.jokimax.platformer.Main;

import static net.jokimax.platformer.Constants.Constants.*;

public class Player {
    private Main game;
    private OrthographicCamera camera;
    private LevelManager levelManager;

    // Animations
    private Animation<TextureRegion> idleAnimation;
    private Animation<TextureRegion> walkAnimation;
    private Animation<TextureRegion> jumpAnimation;

    private float stateTime = 0f; // elapsed time for animations

    private float x = 0;
    private float y = TILE_SIZE;

    private float yVelocity = 0;

    public Player(Main game, OrthographicCamera camera, LevelManager levelManager) {
        this.game = game;
        this.camera = camera;
        this.levelManager = levelManager;

        idleAnimation = loadAnimation("player_idle.png", 2, 1, 1.2f);
        walkAnimation = loadAnimation("player_walk.png", 3, 1, 0.1f);
        jumpAnimation = loadAnimation("player_jump.png", 1, 1, 1);
    }

    private Animation<TextureRegion> loadAnimation(String file, int cols, int rows, float frameDuration) {
        Texture sheet = new Texture(Gdx.files.internal(file));
        TextureRegion[][] tmp = TextureRegion.split(sheet, sheet.getWidth() / cols, sheet.getHeight() / rows);

        TextureRegion[] frames = new TextureRegion[cols * rows];
        int index = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                frames[index++] = tmp[i][j];
            }
        }
        return new Animation<>(frameDuration, frames);
    }

    public void process(float delta) {
        stateTime += delta;

        float speed = 50 * delta;

        float xStartPos = x;
        int xStartTile1 = (int) Math.ceil(x/TILE_SIZE);
        int xStartTile2 = (int) Math.floor(x/TILE_SIZE);

        if (Gdx.input.isKeyPressed(Input.Keys.A)) x -= speed;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) x += speed;

        if (x < 0) x = 0;
        else if (x > levelManager.getLevelWidth() - TILE_SIZE) x = levelManager.getLevelWidth() - TILE_SIZE;
        if (y < -TILE_SIZE / 2) lose();
        else if (y > levelManager.getLevelHeight() - TILE_SIZE) y = levelManager.getLevelHeight() - TILE_SIZE;

        int yStartTile1 = (int) Math.ceil(y/TILE_SIZE);
        int yStartTile2 = (int) Math.floor(y/TILE_SIZE);

        float gravity;
        if (yVelocity > 0) gravity = -80;
        else gravity = -160;
        yVelocity += gravity * delta;
        yVelocity = Math.max(yVelocity, -200);

        if (levelManager.getTile(xStartTile1, yStartTile1 - 1) == 2 || levelManager.getTile(xStartTile2, yStartTile1 - 1) == 2) {
            yVelocity = 120;
        }
        else if (Gdx.input.isKeyPressed(Input.Keys.SPACE) &&
            yVelocity <= 0 && yStartTile1 > 0 && (yStartTile1 == yStartTile2)
            && (levelManager.getTile(xStartTile1, yStartTile1 - 1) == 1 || levelManager.getTile(xStartTile2, yStartTile1 - 1) == 1)) {
            yVelocity = 80;
        }

        if (y%TILE_SIZE < 12 && (levelManager.getTile(xStartTile1, yStartTile1) == 3 || levelManager.getTile(xStartTile1, yStartTile2) == 3
            || levelManager.getTile(xStartTile2, yStartTile1) == 3 || levelManager.getTile(xStartTile2, yStartTile2) == 3)) lose();

        if (yStartTile1 == 1 && yStartTile2 == 1 && xStartTile2 == (levelManager.getTilemapWidth() - 1)) win();

        y += yVelocity * delta;

        if (yVelocity > 0) {
            int yEndTile = (int) Math.ceil(y / TILE_SIZE);
            if (isSolid(levelManager.getTile(xStartTile1, yEndTile)) ||
                isSolid(levelManager.getTile(xStartTile2, yEndTile))) {
                y = (yEndTile - 1) * TILE_SIZE;
                yVelocity = 0;
            }
        }
        else if (yVelocity < 0) {
            int yEndTile = (int)Math.floor(y / TILE_SIZE);
            if (isSolid(levelManager.getTile(xStartTile1, yEndTile)) ||
                isSolid(levelManager.getTile(xStartTile2,yEndTile))) {
                y = (yEndTile + 1) * TILE_SIZE;
                yVelocity = 0;
            }
        }

        if (xStartPos < x) {
            int xEndTile = (int) Math.ceil(x/TILE_SIZE);
            for (int xTile = xStartTile1; xTile <= xEndTile; xTile++) {
                if(isSolid(levelManager.getTile(xTile, yStartTile1)) ||
                    isSolid(levelManager.getTile(xTile, yStartTile2))) {
                    x = (xTile - 1) * TILE_SIZE;
                    break;
                }
            }
        }
        else if (xStartPos > x) {
            int xEndTile = (int) Math.floor(x/TILE_SIZE);
            for (int xTile = xStartTile1; xTile >= xEndTile; xTile--) {
                if(isSolid(levelManager.getTile(xTile, yStartTile1)) ||
                    isSolid(levelManager.getTile(xTile, yStartTile2))) {
                    x = (xTile + 1) * TILE_SIZE;
                    break;
                }
            }
        }

        float halfWidth = VIRTUAL_WIDTH / 2;
        float halfHeight = VIRTUAL_HEIGHT / 2;

        float camX = Math.max(halfWidth, x);
        camX = Math.min(levelManager.getLevelWidth() - halfWidth, camX);

        float camY = Math.max(halfHeight, y);
        camY = Math.min(levelManager.getLevelHeight() - halfHeight, camY);

        camera.position.set(camX, camY, 0);
        camera.update();
    }

    private boolean isSolid(int tileId) {
        return !(tileId == -1 || tileId == 0 || tileId == 3);
    }

    private void win() {
        game.loadMenu();
    }

    private void lose() {
        game.reloadLevel();
    }

    public void render(Batch batch) {
        TextureRegion currentFrame;

        if (yVelocity != 0) {
            currentFrame = jumpAnimation.getKeyFrame(stateTime, true);
        } else if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            currentFrame = walkAnimation.getKeyFrame(stateTime, true);
        } else {
            currentFrame = idleAnimation.getKeyFrame(stateTime, true);
        }

        batch.draw(currentFrame, x, y);
    }
}
