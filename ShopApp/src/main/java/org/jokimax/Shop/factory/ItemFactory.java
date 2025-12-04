package org.jokimax.Shop.factory;

import org.jokimax.Shop.model.*;

/**
 * Gamina konkrečias prekes pagal tipą.
 */
public class ItemFactory {
    public static Item createItem(String type, String name, double price, String description) {
        return switch (type.toLowerCase()) {
            case "electronics" -> new Electronics(name, price, description);
            case "food" -> new Food(name, price, description);
            case "drink" -> new Drink(name, price, description);
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        };
    }
}
