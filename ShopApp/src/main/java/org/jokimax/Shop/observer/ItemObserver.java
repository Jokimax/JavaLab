package org.jokimax.Shop.observer;

import org.jokimax.Shop.model.Item;

/**
 * Stebėtojo sąsaja prekių krepšelyje.
 */
public interface ItemObserver {
    void onItemAdded(Item item);
    void onItemRemoved(Item item);
}
