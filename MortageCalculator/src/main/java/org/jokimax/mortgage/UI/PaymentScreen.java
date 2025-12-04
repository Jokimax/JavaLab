package org.jokimax.mortgage.UI;

import org.jokimax.mortgage.IO.RecordFlleGenerator;
import org.jokimax.mortgage.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

/**
 * Vartotojo sąsajos langas, rodantis paskolos mokėjimų istoriją,
 * leidžiantis filtruoti duomenis, įtraukti atidėjimus ir išsaugoti įrašus faile.
 */
public class PaymentScreen {
    private final Loan loan;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private RecordFlleGenerator recordFlleGenerator;
    private HashMap<LocalDate, DeferralInfo> deferralPeriods;
    private List<Payment> filteredPayments;
    private DefaultTableModel deferralTableModel;

    private JLabel loanAmountLabel;
    private JLabel interestLabel;
    private JLabel totalPaymentsLabel;
    private JLabel totalPaidLabel;
    private JLabel maturityLabel;

    private LocalDate lastFilterStart = null;
    private LocalDate lastFilterEnd = null;

    /**
     * Sukuria ir paruošia mokėjimų peržiūros langą.
     *
     * @param loan paskolos objektas, kurio duomenys bus rodomi
     */
    public PaymentScreen(Loan loan) {
        this.loan = loan;
        this.deferralPeriods = new HashMap<>();

        runAllPayments();

        tableModel = new DefaultTableModel(
                new String[]{"Interest Payment", "Principal Payment", "Total Payment", "Unpaid Amount Left", "Date", "Type"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        recordFlleGenerator = new RecordFlleGenerator(loan.getPaymentRecords());

        createUI();
        populateTable(loan.getPaymentRecords());
    }

    /** Apskaičiuoja visus mokėjimus ir atidėjimus pagal turimus duomenis. */
    private void runAllPayments() {
        loan.resetPayments();
        LocalDate date = LocalDate.now().withDayOfMonth(1);
        LinkedList<DeferralInfo> currentDeferrals = new LinkedList<>();

        while (loan.getPaymentsLeft() > 0) {
            if (deferralPeriods.containsKey(date))
                currentDeferrals.addFirst(new DeferralInfo(deferralPeriods.get(date)));

            if (!currentDeferrals.isEmpty()) {
                currentDeferrals.getFirst().countdown();
                loan.deferralPayment(date, currentDeferrals.getFirst().getInterestRate());
                if (currentDeferrals.getFirst().getLength() == 0) {
                    currentDeferrals.removeFirst();
                }
            } else loan.pay(date);

            date = date.plusMonths(1);
        }
    }

    /** Sukuria pagrindinį grafinį langą ir jo komponentus. */
    private void createUI() {
        JFrame frame = new JFrame("Loan Payment Records");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 750);

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel topPanel = new JPanel(new BorderLayout());
        JPanel infoPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        JPanel actionPanel = new JPanel(new GridLayout(1, 2, 10, 10));

        loanAmountLabel = new JLabel();
        interestLabel = new JLabel();
        totalPaymentsLabel = new JLabel();
        totalPaidLabel = new JLabel();
        maturityLabel = new JLabel();

        infoPanel.add(loanAmountLabel);
        infoPanel.add(interestLabel);
        infoPanel.add(totalPaymentsLabel);
        infoPanel.add(totalPaidLabel);
        infoPanel.add(maturityLabel);

        updateInfoLabels(infoPanel, loan.getPaymentRecords());

        JButton chartButton = new JButton("Show Chart");
        chartButton.addActionListener(e -> {
            if (filteredPayments == null) filteredPayments = loan.getPaymentRecords();
            new PaymentChart(filteredPayments);
        });

        JButton saveToFile = new JButton("Save To File");
        saveToFile.addActionListener(e -> recordFlleGenerator.generateRecordFile());

        actionPanel.add(saveToFile);
        actionPanel.add(chartButton);

        topPanel.add(infoPanel, BorderLayout.NORTH);
        topPanel.add(actionPanel, BorderLayout.SOUTH);

        JPanel middlePanel = new JPanel(new GridLayout(3, 1, 10, 10));

        JTextField startDateField = new JTextField(10);
        JTextField endDateField = new JTextField(10);
        JButton filterButton = new JButton("Filter");
        JPanel filterPanel = new JPanel();

        filterPanel.add(new JLabel("Start date (YYYY-MM-DD):"));
        filterPanel.add(startDateField);
        filterPanel.add(new JLabel("End date (YYYY-MM-DD):"));
        filterPanel.add(endDateField);
        filterPanel.add(filterButton);

        JTextField deferralStartDateField = new JTextField(10);
        JTextField deferralLengthField = new JTextField(10);
        JTextField deferralInterestField = new JTextField(10);
        JButton deferralButton = new JButton("Insert deferral payments");
        JPanel deferralPanel = new JPanel();

        deferralPanel.add(new JLabel("Deferral start date (YYYY-MM-DD):"));
        deferralPanel.add(deferralStartDateField);
        deferralPanel.add(new JLabel("Deferral length (months):"));
        deferralPanel.add(deferralLengthField);
        deferralPanel.add(new JLabel("Deferral interest rate (monthly) %:"));
        deferralPanel.add(deferralInterestField);
        deferralPanel.add(deferralButton);

        JPanel deferralListPanel = new JPanel(new BorderLayout());
        deferralTableModel = new DefaultTableModel(
                new String[]{"Start date", "Length (months)", "Interest rate (monthly) %"}, 0
        );
        JTable deferralTable = new JTable(deferralTableModel);
        JScrollPane deferralScrollPane = new JScrollPane(deferralTable);

        JButton removeDeferralButton = new JButton("Remove selected deferral");
        removeDeferralButton.addActionListener(e -> removeSelectedDeferral(deferralTable, infoPanel));

        deferralListPanel.add(new JLabel("Active deferral periods:"), BorderLayout.NORTH);
        deferralListPanel.add(deferralScrollPane, BorderLayout.CENTER);
        deferralListPanel.add(removeDeferralButton, BorderLayout.SOUTH);

        middlePanel.add(filterPanel);
        middlePanel.add(deferralPanel);
        middlePanel.add(deferralListPanel);

        deferralButton.addActionListener(e -> {
            try {
                LocalDate startDate = LocalDate.parse(deferralStartDateField.getText()).withDayOfMonth(1);
                int length = Integer.parseInt(deferralLengthField.getText());
                BigDecimal rate = new BigDecimal(deferralInterestField.getText());

                deferralPeriods.put(startDate, new DeferralInfo(length, rate));
                refreshAll(infoPanel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage(), "Input error", JOptionPane.ERROR_MESSAGE);
            }
        });

        filterButton.addActionListener(e -> {
            try {
                LocalDate start = startDateField.getText().isEmpty() ? LocalDate.now() : LocalDate.parse(startDateField.getText());
                LocalDate end = endDateField.getText().isEmpty() ? loan.getMaturity() : LocalDate.parse(endDateField.getText());

                lastFilterStart = start;
                lastFilterEnd = end;
                filter(infoPanel, start, end);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage(), "Input error", JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.setLayout(new BorderLayout(10, 10));
        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(middlePanel, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    /** Užpildo pagrindinę lentelę mokėjimų įrašais. */
    private void populateTable(List<Payment> payments) {
        tableModel.setRowCount(0);
        for (Payment p : payments) {
            BigDecimal totalPaidThisMonth = p.getInterestAmount().add(p.getPrincipalAmount());
            tableModel.addRow(new Object[]{
                    p.getInterestAmount(),
                    p.getPrincipalAmount(),
                    totalPaidThisMonth,
                    p.getUnpaidAmountLeft(),
                    p.getDate(),
                    p.getType()
            });
        }
    }

    /** Atnaujina informaciją viršutinėje informacijos juostoje. */
    private void updateInfoLabels(JPanel infoPanel, List<Payment> payments) {
        BigDecimal totalPaidOverall = payments.stream()
                .map(p -> p.getInterestAmount().add(p.getPrincipalAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        loanAmountLabel.setText("Loan amount: " + loan.getLoanAmount());
        interestLabel.setText("Loan interest (monthly) %: " + loan.getInterestRateMonthly());
        totalPaymentsLabel.setText("Payments count: " + loan.getTotalPayments());
        totalPaidLabel.setText("Payments sum: " + totalPaidOverall);
        maturityLabel.setText("Loan maturity date: " + loan.getMaturity());

        infoPanel.revalidate();
        infoPanel.repaint();
    }

    /** Užpildo atidėjimų lentelę. */
    private void populateDeferralTable() {
        deferralTableModel.setRowCount(0);
        for (var entry : deferralPeriods.entrySet()) {
            deferralTableModel.addRow(new Object[]{
                    entry.getKey(),
                    entry.getValue().getLength(),
                    entry.getValue().getInterestRate()
            });
        }
    }

    /** Pašalina pasirinktą atidėjimą iš sąrašo. */
    private void removeSelectedDeferral(JTable deferralTable, JPanel infoPanel) {
        int selectedRow = deferralTable.getSelectedRow();
        if (selectedRow != -1) {
            LocalDate startDate = (LocalDate) deferralTableModel.getValueAt(selectedRow, 0);
            deferralPeriods.remove(startDate);
            refreshAll(infoPanel);
        } else {
            JOptionPane.showMessageDialog(null, "Select a deferral period to remove.", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Perskaičiuoja viską iš naujo (mokėjimus, atidėjimus ir filtrus). */
    private void refreshAll(JPanel infoPanel) {
        runAllPayments();
        filteredPayments = loan.getPaymentRecords();
        populateDeferralTable();

        if (lastFilterStart != null && lastFilterEnd != null)
            filter(infoPanel, lastFilterStart, lastFilterEnd);
        else {
            populateTable(filteredPayments);
            updateInfoLabels(infoPanel, filteredPayments);
        }
    }

    /** Filtruoja įrašus pagal nurodytą laikotarpį. */
    private void filter(JPanel infoPanel, LocalDate start, LocalDate end) {
        filteredPayments = loan.getPaymentRecords().stream()
                .filter(p -> !p.getDate().isBefore(start) && !p.getDate().isAfter(end))
                .toList();

        populateTable(filteredPayments);
        updateInfoLabels(infoPanel, filteredPayments);
        recordFlleGenerator.setPaymentRecords(filteredPayments);
    }
}
