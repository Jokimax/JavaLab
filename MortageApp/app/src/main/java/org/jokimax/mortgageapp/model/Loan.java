package org.jokimax.mortgageapp.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Abstrakti paskolos klasė, apibrėžianti bendrą paskolos logiką:
 * mokėjimų valdymą, palūkanų skaičiavimą ir termino kontrolę.
 * Konkrečios paskolų rūšys turi įgyvendinti {@link #calculatePaymentRate()} metodą.
 */
public abstract class Loan implements Serializable {

    private BigDecimal loanAmount;
    protected BigDecimal unpaidAmount;
    protected BigDecimal interestRate;
    protected BigDecimal principalAmount;
    protected BigDecimal interestAmount;
    private int totalPayments;
    protected int paymentsLeft;
    private boolean loanPaidOff = false;
    private LocalDate originalMaturity;
    private LocalDate maturity;
    private ArrayList<Payment> paymentRecords = new ArrayList<>();

    /**
     * Sukuria naują paskolą.
     *
     * @param loanAmount   paskolos suma
     * @param interestRate metinė palūkanų norma (%)
     * @param maturity     paskolos pabaigos data
     * @throws IllegalArgumentException jei terminas jau praėjęs
     */
    Loan(BigDecimal loanAmount, BigDecimal interestRate, LocalDate maturity) {
        this.loanAmount = loanAmount;
        this.unpaidAmount = loanAmount;
        this.interestRate = interestRate
                .divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        this.originalMaturity = maturity;
        this.maturity = maturity;

        LocalDate today = LocalDate.now();
        if (today.isAfter(maturity)) {
            throw new IllegalArgumentException("Netinkama paskolos termino data");
        }

        totalPayments = (maturity.getYear() - today.getYear()) * 12;
        totalPayments += maturity.getMonthValue() - today.getMonthValue();
        totalPayments++;
        paymentsLeft = totalPayments;
    }

    /** Skaičiuoja mokėjimo normą (įgyvendinama konkrečioje paskolos klasėje). */
    protected abstract void calculatePaymentRate();

    private void createRecord(BigDecimal interestAmount, BigDecimal principalAmount, LocalDate date, String type) {
        paymentRecords.add(new Payment(interestAmount, principalAmount, unpaidAmount, date, type));
    }

    /**
     * Atlieka įprastinį mėnesio mokėjimą.
     *
     * @param date mokėjimo data
     */
    public void pay(LocalDate date) {
        unpaidAmount = unpaidAmount.subtract(principalAmount);
        paymentsLeft--;
        createRecord(interestAmount, principalAmount, date, "Payment");
        calculatePaymentRate();
        if (paymentsLeft == 0) loanPaidOff = true;
    }

    /**
     * Atideda mokėjimą vienam mėnesiui, pritaikant papildomas palūkanas.
     *
     * @param date             atidėjimo data
     * @param deferralInterest atidėjimo palūkanų norma (%)
     */
    public void deferralPayment(LocalDate date, BigDecimal deferralInterest) {
        deferralInterest = deferralInterest.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
        BigDecimal deferralPaymentAmount = unpaidAmount.multiply(deferralInterest)
                .setScale(2, RoundingMode.HALF_UP);
        maturity = maturity.plusMonths(1);
        createRecord(deferralPaymentAmount, BigDecimal.ZERO, date, "Deferral");
    }

    /** Atstato paskolos būseną į pradinę (nuo nulio). */
    public void resetPayments() {
        paymentsLeft = totalPayments;
        unpaidAmount = loanAmount;
        maturity = originalMaturity;
        loanPaidOff = false;
        paymentRecords = new ArrayList<>();
        calculatePaymentRate();
    }

    public BigDecimal getLoanAmount() { return loanAmount; }
    public BigDecimal getInterestRateMonthly() { return interestRate.multiply(BigDecimal.valueOf(100)); }
    public int getTotalPayments() { return totalPayments; }
    public int getPaymentsLeft() { return paymentsLeft; }
    public LocalDate getMaturity() { return maturity; }
    public ArrayList<Payment> getPaymentRecords() { return paymentRecords; }
}