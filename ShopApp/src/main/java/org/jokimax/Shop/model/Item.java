package org.jokimax.Shop.model;

/**
 * Bazinė prekės klasė.
 */
public abstract class Item {
    protected String name;
    protected double price;
    protected String description;

    public Item(String name, double price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
    }

    /** Gražina kategoriją (pvz. Maistas, Gerimas, Elektronika). */
    public abstract String getCategory();

    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }
}
