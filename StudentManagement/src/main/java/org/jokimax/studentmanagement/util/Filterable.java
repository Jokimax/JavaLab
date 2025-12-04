package org.jokimax.studentmanagement.util;

import org.jokimax.studentmanagement.util.filter.Filter;

/**
 * Sąsaja objektams, kuriuos galima filtruoti pagal pateiktą filtrą.
 *
 * @param <T> filtro tipas
 */
public interface Filterable<T extends Filter> {

    /**
     * Patikrina, ar objektas atitinka nurodyto filtro sąlygas.
     *
     * @param filter filtras
     * @return true, jei objektas praeina filtravimą
     */
    boolean filter(T filter);
}

