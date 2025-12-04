package org.jokimax.mortgageapp.UI;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.jokimax.mortgageapp.IO.RecordFileGenerator;
import org.jokimax.mortgageapp.R;
import org.jokimax.mortgageapp.model.DeferralInfo;
import org.jokimax.mortgageapp.model.Loan;
import org.jokimax.mortgageapp.model.Payment;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Veikla, kuri tvarko paskolos mokėjimus,
 * filtravimą, atidėjimus ir mokėjimų rodymą.
 */
public class PaymentActivity extends AppCompatActivity {
    private Loan loan;
    private PaymentAdapter adapter;
    private List<Payment> currentDisplayedPayments;
    private Map<LocalDate, DeferralInfo> deferralPeriods = new HashMap<>();

    private TextView tvLoanAmount, tvInterestMonthly, tvPaymentsCount, tvPaymentsSum, tvMaturity;
    private EditText etFilterStart, etFilterEnd;
    private EditText etDeferralStart, etDeferralLength, etDeferralRate;
    private ListView listDeferrals;
    private ArrayAdapter<String> deferralListAdapter;
    private List<LocalDate> deferralKeysOrder = new ArrayList<>();

    private LocalDate lastFilterStart = null;
    private LocalDate lastFilterEnd = null;

    /**
     * Inicializuoja mokėjimų veiklą, UI elementus
     * ir nustato mygtukų veikimus.
     * @param savedInstanceState saugoti veiklos būseną
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        loan = (Loan) getIntent().getSerializableExtra("LOAN_DATA");

        tvLoanAmount = findViewById(R.id.tvLoanAmount);
        tvInterestMonthly = findViewById(R.id.tvInterestMonthly);
        tvPaymentsCount = findViewById(R.id.tvPaymentsCount);
        tvPaymentsSum = findViewById(R.id.tvPaymentsSum);
        tvMaturity = findViewById(R.id.tvMaturity);

        etFilterStart = findViewById(R.id.etFilterStart);
        etFilterEnd = findViewById(R.id.etFilterEnd);

        etDeferralStart = findViewById(R.id.etDeferralStart);
        etDeferralLength = findViewById(R.id.etDeferralLength);
        etDeferralRate = findViewById(R.id.etDeferralRate);

        listDeferrals = findViewById(R.id.listDeferrals);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        runAllPayments();

        currentDisplayedPayments = new ArrayList<>(loan.getPaymentRecords());
        adapter = new PaymentAdapter(currentDisplayedPayments);
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btnChart).setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, ChartActivity.class);
            intent.putExtra("RECORDS", (Serializable) currentDisplayedPayments);
            startActivity(intent);
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            RecordFileGenerator generator = new RecordFileGenerator(currentDisplayedPayments);
            generator.generateRecordFile(this);
            Toast.makeText(this, "Saved records", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnFilter).setOnClickListener(v -> {
            try {
                LocalDate start = etFilterStart.getText().toString().isEmpty() ?
                        LocalDate.now().withDayOfMonth(1) : LocalDate.parse(etFilterStart.getText().toString());
                LocalDate end = etFilterEnd.getText().toString().isEmpty() ?
                        loan.getMaturity() : LocalDate.parse(etFilterEnd.getText().toString());

                lastFilterStart = start;
                lastFilterEnd = end;
                filterAndDisplay(start, end);
            } catch (Exception ex) {
                Toast.makeText(this, "Filter input error: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        findViewById(R.id.btnInsertDeferral).setOnClickListener(v -> {
            try {
                LocalDate start = LocalDate.parse(etDeferralStart.getText().toString()).withDayOfMonth(1);
                int length = Integer.parseInt(etDeferralLength.getText().toString());
                BigDecimal rate = new BigDecimal(etDeferralRate.getText().toString());

                deferralPeriods.put(start, new DeferralInfo(length, rate));
                refreshAll();
            } catch (Exception ex) {
                Toast.makeText(this, "Deferral input error: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        deferralListAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, new ArrayList<>());
        listDeferrals.setAdapter(deferralListAdapter);
        listDeferrals.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        findViewById(R.id.btnRemoveDeferral).setOnClickListener(v -> {
            int pos = listDeferrals.getCheckedItemPosition();
            if (pos != ListView.INVALID_POSITION && pos < deferralKeysOrder.size()) {
                LocalDate key = deferralKeysOrder.get(pos);
                deferralPeriods.remove(key);
                refreshAll();
            } else {
                Toast.makeText(this, "Select a deferral to remove", Toast.LENGTH_SHORT).show();
            }
        });

        populateDeferralList();
        updateSummaryLabels();
    }

    /**
     * Apskaičiuoja visus mokėjimus atsižvelgiant į atidėjimus.
     */
    private void runAllPayments() {
        loan.resetPayments();
        LocalDate date = LocalDate.now().withDayOfMonth(1);
        ArrayList<LocalDate> defStartDates = new ArrayList<>(deferralPeriods.keySet());
        java.util.LinkedList<DeferralInfo> currentDeferrals = new java.util.LinkedList<>();
        java.util.LinkedList<LocalDate> activationDates = new java.util.LinkedList<>();

        while (loan.getPaymentsLeft() > 0) {
            if (deferralPeriods.containsKey(date)) {
                currentDeferrals.addFirst(new DeferralInfo(deferralPeriods.get(date)));
            }

            if (!currentDeferrals.isEmpty()) {
                DeferralInfo top = currentDeferrals.getFirst();
                loan.deferralPayment(date, top.getInterestRate());
                top.countdown();
                if (top.getLength() <= 0) currentDeferrals.removeFirst();
            } else {
                loan.pay(date);
            }
            date = date.plusMonths(1);
        }
    }

    /**
     * Atnaujina paskolos santraukos etiketes ekrane.
     */
    private void updateSummaryLabels() {
        List<Payment> payments = loan.getPaymentRecords();
        BigDecimal totalPaidOverall = payments.stream()
                .map(p -> p.getInterestAmount().add(p.getPrincipalAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        tvLoanAmount.setText("Loan amount: " + loan.getLoanAmount());
        tvInterestMonthly.setText("Loan interest (monthly) %: " + loan.getInterestRateMonthly());
        tvPaymentsCount.setText("Payments count: " + loan.getTotalPayments());
        tvPaymentsSum.setText("Payments sum: " + totalPaidOverall);
        tvMaturity.setText("Loan maturity date: " + loan.getMaturity());
    }

    /**
     * Atnaujina visus mokėjimus ir sąsają.
     */
    private void refreshAll() {
        runAllPayments();
        populateDeferralList();

        if (lastFilterStart != null && lastFilterEnd != null) {
            filterAndDisplay(lastFilterStart, lastFilterEnd);
        } else {
            currentDisplayedPayments = new ArrayList<>(loan.getPaymentRecords());
            adapter.updateList(currentDisplayedPayments);
            updateSummaryLabels();
        }
    }

    /**
     * Filtruoja mokėjimus pagal pasirinktą datų intervalą.
     * @param start pradžios data
     * @param end pabaigos data
     */
    private void filterAndDisplay(LocalDate start, LocalDate end) {
        List<Payment> filtered = new ArrayList<>();
        for (Payment p : loan.getPaymentRecords()) {
            if (!p.getDate().isBefore(start) && !p.getDate().isAfter(end)) filtered.add(p);
        }
        currentDisplayedPayments = filtered;
        adapter.updateList(currentDisplayedPayments);
        BigDecimal totalPaidOverall = filtered.stream()
                .map(p -> p.getInterestAmount().add(p.getPrincipalAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        tvPaymentsSum.setText("Payments sum: " + totalPaidOverall);
        tvPaymentsCount.setText("Payments count: " + filtered.size());
    }

    /**
     * Atnaujina atidėjimų sąrašą ekrane.
     */
    private void populateDeferralList() {
        deferralListAdapter.clear();
        deferralKeysOrder.clear();
        List<LocalDate> keys = new ArrayList<>(deferralPeriods.keySet());
        keys.sort(LocalDate::compareTo);
        for (LocalDate k : keys) {
            DeferralInfo info = deferralPeriods.get(k);
            String s = k.toString() + "  Length: " + info.getLength() + " Monthly rate: " + info.getInterestRate();
            deferralListAdapter.add(s);
            deferralKeysOrder.add(k);
        }
        deferralListAdapter.notifyDataSetChanged();
        updateSummaryLabels();
    }
}