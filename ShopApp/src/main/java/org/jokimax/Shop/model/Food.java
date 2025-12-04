package org.jokimax.Shop.model;

public class Food extends Item {
    public Food(String name, double price, String description) {
        super(name, price, description);
    }

    @Override
    public String getCategory() {
        return "Maistas";
    }
}
