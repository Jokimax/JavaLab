package org.jokimax.Shop.decorator;

import org.jokimax.Shop.singleton.Basket;

/**
 * Procentinė nuolaida krepšeliui.
 */
public class PercentageDiscount extends DiscountDecorator {
    private double percentage;

    public PercentageDiscount(Basket basket, double percentage) {
        super(basket);
        this.percentage = percentage;
    }

    @Override
    public double getPrice() {
        return basket.getTotal() * (1 - percentage / 100);
    }
}
