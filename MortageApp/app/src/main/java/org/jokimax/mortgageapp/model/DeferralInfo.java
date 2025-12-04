package org.jokimax.mortgageapp.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Atidėjimo informacija – saugo kiek mėnesių paskola atidedama
 * ir kokia palūkanų norma taikoma atidėjimo laikotarpiu.
 */
public class DeferralInfo implements Serializable {
    private int length;
    private BigDecimal interestRate;

    /**
     * Sukuria naują atidėjimo informaciją.
     *
     * @param length       atidėjimo trukmė (mėnesiais)
     * @param interestRate palūkanų norma (%)
     */
    public DeferralInfo(int length, BigDecimal interestRate) {
        this.length = length;
        this.interestRate = interestRate;
    }

    /** Sukuria atidėjimo informacijos kopiją. */
    public DeferralInfo(DeferralInfo deferralInfo) {
        this.length = deferralInfo.getLength();
        this.interestRate = deferralInfo.getInterestRate();
    }

    /** Sumažina atidėjimo laiką vienu mėnesiu. */
    public void countdown() { length--; }

    public int getLength() { return length; }
    public BigDecimal getInterestRate() { return interestRate; }
}
