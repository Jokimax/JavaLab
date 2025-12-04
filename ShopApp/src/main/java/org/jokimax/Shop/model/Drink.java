package org.jokimax.Shop.model;

public class Drink extends Item {
    public Drink(String name, double price, String description) {
        super(name, price, description);
    }

    @Override
    public String getCategory() {
        return "Gerimas";
    }
}
