package org.jokimax.mortgageapp.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Mokėjimo įrašas – saugo informaciją apie atliktą įmoką ar atidėjimą:
 * sumas, datą ir tipą.
 */
public class Payment implements Serializable {
    private final BigDecimal interestAmount;
    private final BigDecimal principalAmount;
    private final BigDecimal unpaidAmountLeft;
    private final LocalDate date;
    private final String type;

    /**
     * Sukuria naują mokėjimo įrašą.
     *
     * @param interestAmount     palūkanų dalis
     * @param principalAmount    pagrindinės sumos dalis
     * @param unpaidAmountLeft   likusi nesumokėta suma po mokėjimo
     * @param date               mokėjimo data
     * @param type               įrašo tipas („Payment“ arba „Deferral“)
     */
    Payment(BigDecimal interestAmount, BigDecimal principalAmount, BigDecimal unpaidAmountLeft, LocalDate date, String type) {
        this.interestAmount = interestAmount;
        this.principalAmount = principalAmount;
        this.unpaidAmountLeft = unpaidAmountLeft;
        this.date = date;
        this.type = type;
    }

    public BigDecimal getInterestAmount() { return interestAmount; }
    public BigDecimal getPrincipalAmount() { return principalAmount; }
    public BigDecimal getUnpaidAmountLeft() { return unpaidAmountLeft; }
    public LocalDate getDate() { return date; }
    public String getType() { return type; }
}
