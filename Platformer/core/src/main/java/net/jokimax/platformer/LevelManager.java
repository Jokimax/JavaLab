package net.jokimax.platformer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.ArrayList;

import static net.jokimax.platformer.Constants.Constants.*;
import static net.jokimax.platformer.Constants.Constants.VIRTUAL_HEIGHT;
import static net.jokimax.platformer.Constants.Constants.VIRTUAL_WIDTH;

public class LevelManager {
    private final TextureRegion[] tiles;
    private Texture finish = new Texture("finish.png");

    private ArrayList<ArrayList<Integer>> tilemap;


    private int tilemapWidth;
    private final int tilemapHeight;


    public LevelManager(ArrayList<ArrayList<Integer>> tilemap, int tilemapWidth, int tilemapHeight) {
        this.tilemap = tilemap;
        this.tilemapWidth = tilemapWidth;
        this.tilemapHeight = tilemapHeight;

        Texture tileset = new Texture("tilemap.png");

        TextureRegion[][] tmp = TextureRegion.split(tileset, TILE_SIZE, TILE_SIZE);

        int rows = tmp.length;
        int cols = tmp[0].length;

        tiles = new TextureRegion[rows * cols];
        int index = 0;

        for (TextureRegion[] textureRegions : tmp) {
            for (int x = 0; x < cols; x++) {
                tiles[index] = textureRegions[x];
                index++;
            }
        }
    }

    public void render(SpriteBatch batch) {
        for (int y = 0; y < tilemapHeight; ++y) {
            for (int x = 0; x < tilemapWidth; ++x) {
                TextureRegion tile = tiles[tilemap.get(y).get(x)];
                batch.draw(tile, x * TILE_SIZE, y * TILE_SIZE);
            }
        }

        batch.draw(finish, (tilemapWidth - 1) * TILE_SIZE, TILE_SIZE);
    }

    public void placeTile(int selectedTile, int screenX, int screenY, int camX, int camY) {
        int worldX = screenX * VIRTUAL_WIDTH / Gdx.graphics.getWidth() + camX - VIRTUAL_WIDTH / 2;
        int worldY = (Gdx.graphics.getHeight() - screenY) * VIRTUAL_HEIGHT / Gdx.graphics.getHeight() + camY - VIRTUAL_HEIGHT / 2;

        int gridX = worldX / TILE_SIZE;
        int gridY = worldY / TILE_SIZE;

        if(gridY == 1) {
            if(gridX == 0 || gridX == tilemapWidth - 1) return;
        }

        if (gridX < 0 || gridX >= tilemapWidth) return;
        if (gridY < 0 || gridY >= tilemapHeight) return;

        tilemap.get(gridY).set(gridX, selectedTile);
    }

    public void decreaseLevelTilemapWidth() {
        if (tilemapWidth == TILEMAP_MIN_WIDTH) return;
        for (int y = 0; y < tilemapHeight; ++y) {
            tilemap.get(y).remove(tilemapWidth - 1);
        }
        tilemapWidth--;
        tilemap.get(1).set(tilemapWidth - 1, 0);
    }

    public void increaseLevelTilemapWidth() {
        for (int y = 0; y < tilemapHeight; ++y) {
            tilemap.get(y).add(0);
        }
        tilemapWidth++;
    }

    public TextureRegion[] getTiles() {
        return tiles;
    }

    public int getTile(int x, int y) {
        if (y < 0 || x < 0 || x >= tilemapWidth) {
            return -1;
        }
        if(y >= tilemapHeight) return -2;

        return tilemap.get(y).get(x);
    }

    public ArrayList<ArrayList<Integer>> getTilemap() {
        return tilemap;
    }

    public int getTilemapWidth() {
        return tilemapWidth;
    }

    public int getLevelWidth() {
        return tilemapWidth * TILE_SIZE;
    }

    public int getTilemapHeight() {
        return tilemapHeight;
    }

    public int getLevelHeight() {
        return tilemapHeight * TILE_SIZE;
    }
}
