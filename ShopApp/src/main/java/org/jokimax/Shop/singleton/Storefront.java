package org.jokimax.Shop.singleton;

import org.jokimax.Shop.factory.ItemFactory;
import org.jokimax.Shop.model.Item;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Parduotuvės Singleton klasė.
 * Laiko visas parduodamas prekes ir užkrauna jas iš JSON failo.
 */
public class Storefront {
    private static Storefront instance;
    private List<Item> items;

    private Storefront() {
        items = new ArrayList<>();
        loadItemsFromJson();
    }

    /** Gražina vienintelį Storefront egzempliorių. */
    public static Storefront getInstance() {
        if (instance == null) {
            instance = new Storefront();
        }
        return instance;
    }

    /** Užkrauna prekes iš JSON failo. */
    private void loadItemsFromJson() {
        try {
            InputStream is = getClass().getClassLoader().getResourceAsStream("items.json");

            String jsonText = new String(is.readAllBytes());
            JSONArray jsonArray = new JSONArray(jsonText);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);

                String name = obj.getString("name");
                String type = obj.getString("type");
                double price = obj.getDouble("price");
                String description = obj.getString("description");

                Item item = ItemFactory.createItem(type, name, price, description);
                items.add(item);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /** Gražina prekių sąrašą kopijuotą. */
    public List<Item> getItems() {
        return new ArrayList<>(items);
    }
}
