package org.jokimax.Shop.singleton;

import org.jokimax.Shop.model.Item;
import org.jokimax.Shop.observer.ItemObserver;

import java.util.ArrayList;
import java.util.List;

/**
 * Krepšelio Singleton klasė.
 * Saugo pasirinktų prekių sąrašą ir apskaičiuoja bendrą sumą.
 */
public class Basket {
    private static Basket instance;
    private List<Item> items;
    private List<ItemObserver> observers = new ArrayList<>();

    private Basket() {
        items = new ArrayList<>();
    }

    /**
     * Gražina vienintelį krepšelio egzempliorių.
     */
    public static Basket getInstance() {
        if (instance == null) {
            instance = new Basket();
        }
        return instance;
    }

    /**
     * Prideda item observerį
     */
    public void addItemObserver(ItemObserver observer) {
        observers.add(observer);
    }

    /**
     * Prideda prekę į krepšelį.
     */
    public void addItem(Item item) {
        items.add(item);
        for (ItemObserver observer : observers) observer.onItemAdded(item);
    }

    /**
     * Pašalina prekę iš krepšelio.
     */
    public void removeItem(Item item) {
        items.remove(item);
        for (ItemObserver observer : observers) observer.onItemRemoved(item);
    }

    /**
     * Gražina prekių sąrašą kopijuotą.
     */
    public List<Item> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Ištuština krepšelį.
     */
    public void clear() {
        items.clear();
    }

    /**
     * Apskaičiuoja visų prekių kainų sumą.
     */
    public double getTotal() {
        return items.stream().mapToDouble(Item::getPrice).sum();
    }

    /**
     * Gražina prekių skaičių krepšelyje.
     */
    public int getItemCount() {
        return items.size();
    }
}
