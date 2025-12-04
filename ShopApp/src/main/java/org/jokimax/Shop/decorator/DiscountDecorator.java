package org.jokimax.Shop.decorator;

import org.jokimax.Shop.singleton.Basket;

/**
 * Bazinis dekoratorius nuolaidoms.
 */
public abstract class DiscountDecorator {
    protected Basket basket;

    public DiscountDecorator(Basket basket) {
        this.basket = basket;
    }

    /** Gražina galutinę krepšelio kainą po nuolaidos. */
    public abstract double getPrice();
}
