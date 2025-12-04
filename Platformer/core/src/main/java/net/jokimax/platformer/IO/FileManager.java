package net.jokimax.platformer.IO;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import net.jokimax.platformer.LevelManager;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class FileManager {
    public static void saveLevel(String levelName, ArrayList<ArrayList<Integer>> tilemap, int tilemapWidth, int tilemapHeight) {
        JSONObject levelJson = new JSONObject();

        levelJson.put("tilemapWidth", tilemapWidth);
        levelJson.put("tilemapHeight", tilemapHeight);

        JSONArray tilemapArray = new JSONArray();
        for (ArrayList<Integer> row : tilemap) {
            JSONArray rowArray = new JSONArray(row);
            tilemapArray.put(rowArray);
        }
        levelJson.put("tilemap", tilemapArray);

        try (FileWriter file = new FileWriter("Levels/" + levelName + ".json")) {
            file.write(levelJson.toString(4));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static LevelManager loadLevel(String leveMame) {
        FileHandle file = Gdx.files.internal("Levels/" + leveMame + ".json");
        String content = file.readString("UTF-8");
        JSONObject levelJson = new JSONObject(content);

        JSONArray tilemapArr = levelJson.getJSONArray("tilemap");
        int tilemapHeight = levelJson.getInt("tilemapHeight");
        int tilemapWidth = levelJson.getInt("tilemapWidth");

        ArrayList<ArrayList<Integer>> tilemap = new ArrayList<>();

        for (int y = 0; y < tilemapHeight; ++y) {
            JSONArray row = tilemapArr.getJSONArray(y);
            tilemap.add(new ArrayList<>());
            for (int x = 0; x < tilemapWidth; ++x) {
                tilemap.get(y).add(row.getInt(x));
            }
        }

        LevelManager res = new LevelManager(tilemap, tilemapWidth, tilemapHeight);

        return res;
    }
}
