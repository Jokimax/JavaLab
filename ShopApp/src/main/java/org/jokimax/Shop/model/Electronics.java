package org.jokimax.Shop.model;

public class Electronics extends Item {
    public Electronics(String name, double price, String description) {
        super(name, price, description);
    }

    @Override
    public String getCategory() {
        return "Elektronika";
    }
}
