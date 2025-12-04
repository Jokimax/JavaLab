package org.jokimax.Shop.strategy;

/**
 * Strategijos sąsaja mokėjimams.
 * Skirtingos klasės gali implementuoti mokėjimą kortele, sąskaita ir pan.
 */
public interface PaymentStrategy {
    /**
     * Atlieka mokėjimą nurodyta suma.
     * @param amount suma mokėjimui
     * @return true jei mokėjimas sėkmingas
     */
    boolean pay(double amount);
}
