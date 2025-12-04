package org.jokimax.Shop.decorator;

import org.jokimax.Shop.singleton.Basket;

/**
 * Fiksuota nuolaida krepšeliui.
 */
public class FixedDiscount extends DiscountDecorator {
    private double amount;

    public FixedDiscount(Basket basket, double amount) {
        super(basket);
        this.amount = amount;
    }

    @Override
    public double getPrice() {
        return Math.max(0, basket.getTotal() - amount);
    }
}
