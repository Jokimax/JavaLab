package org.jokimax.mortgageapp.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Linijinė paskola – kiekvieną mėnesį grąžinama vienoda pagrindinė suma,
 * o palūkanos mažėja, nes jos skaičiuojamos nuo likusios sumos.
 */
public class LinearLoan extends Loan {
    protected BigDecimal interestRate;

    /**
     * Sukuria naują linijinę paskolą.
     *
     * @param loanAmount   paskolos suma
     * @param interestRate metinė palūkanų norma (%)
     * @param maturity     termino data
     */
    public LinearLoan(BigDecimal loanAmount, BigDecimal interestRate, LocalDate maturity) {
        super(loanAmount, interestRate, maturity);
        this.interestRate = interestRate
                .divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        calculatePaymentRate();
    }

    /**
     * Apskaičiuoja palūkanų ir pagrindinės sumos dalį pagal likusias įmokas.
     */
    protected void calculatePaymentRate() {
        if (paymentsLeft <= 0) {
            interestAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            principalAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            return;
        }

        principalAmount = unpaidAmount.divide(BigDecimal.valueOf(paymentsLeft), 2, RoundingMode.HALF_UP);
        interestAmount = unpaidAmount.multiply(interestRate).setScale(2, RoundingMode.HALF_UP);
    }
}