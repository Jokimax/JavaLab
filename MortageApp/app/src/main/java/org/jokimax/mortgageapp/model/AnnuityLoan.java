package org.jokimax.mortgageapp.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Anuiteto paskola – kas mėnesį mokama ta pati bendra suma,
 * kurioje kinta palūkanų ir pagrindinės dalies santykis.
 */
public class AnnuityLoan extends Loan {
    protected BigDecimal interestRate; // vietinis kintamasis, kad nepakeistų tėvinės reikšmės

    /**
     * Sukuria naują anuiteto paskolą.
     *
     * @param loanAmount   paskolos suma
     * @param interestRate metinė palūkanų norma (%)
     * @param maturity     termino data
     */
    public AnnuityLoan(BigDecimal loanAmount, BigDecimal interestRate, LocalDate maturity) {
        super(loanAmount, interestRate, maturity);
        this.interestRate = interestRate
                .divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        calculatePaymentRate();
    }

    /**
     * Apskaičiuoja mėnesio įmokos dydį ir paskirsto jį tarp palūkanų ir pagrindinės sumos.
     */
    protected void calculatePaymentRate() {
        if (paymentsLeft <= 0) {
            interestAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            principalAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            return;
        }

        MathContext mc = new MathContext(10, RoundingMode.HALF_UP);

        BigDecimal onePlusRate = BigDecimal.ONE.add(interestRate, mc);
        BigDecimal denominator = BigDecimal.ONE.subtract(
                BigDecimal.ONE.divide(onePlusRate.pow(paymentsLeft, mc), mc),
                mc
        );

        BigDecimal paymentRate = unpaidAmount.multiply(interestRate, mc)
                .divide(denominator, mc);

        interestAmount = unpaidAmount.multiply(interestRate, mc).setScale(2, RoundingMode.HALF_UP);
        principalAmount = paymentRate.subtract(interestAmount, mc).setScale(2, RoundingMode.HALF_UP);
    }
}
