package org.jokimax.mortgage.UI;

import org.jokimax.mortgage.model.*;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Programos įėjimo taškas.
 * Leidžia vartotojui suvesti paskolos duomenis ir atidaryti mokėjimų ekraną.
 *
 * @author
 *   Jonas Žilys INF 2 grupė
 */
public class MainApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainApp::createAndShowGUI);
    }

    /** Sukuria pagrindinį paskolos įvedimo langą. */
    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Loan Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 400);
        frame.setLayout(new GridLayout(6, 2, 5, 5));

        JTextField loanAmountField = new JTextField();
        JTextField interestRateField = new JTextField();
        JTextField maturityField = new JTextField("yyyy-mm-dd");
        JComboBox<String> loanTypeCombo = new JComboBox<>(new String[]{"Annuity loan", "Linear loan"});

        frame.add(new JLabel("Loan amount:"));
        frame.add(loanAmountField);
        frame.add(new JLabel("Interest rate (yearly) %:"));
        frame.add(interestRateField);
        frame.add(new JLabel("Maturity date:"));
        frame.add(maturityField);
        frame.add(new JLabel("Loan type:"));
        frame.add(loanTypeCombo);

        JButton calculateButton = new JButton("Submit");
        frame.add(calculateButton);

        calculateButton.addActionListener(e -> {
            try {
                BigDecimal loanAmount = new BigDecimal(loanAmountField.getText());
                BigDecimal interestRate = new BigDecimal(interestRateField.getText());
                LocalDate maturity = LocalDate.parse(maturityField.getText());

                Loan loan;
                if (Objects.equals(loanTypeCombo.getSelectedItem(), "Annuity loan")) {
                    loan = new AnnuityLoan(loanAmount, interestRate, maturity);
                } else {
                    loan = new LinearLoan(loanAmount, interestRate, maturity);
                }

                frame.dispose();
                new PaymentScreen(loan);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage(), "Input error", JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.setVisible(true);
    }
}
