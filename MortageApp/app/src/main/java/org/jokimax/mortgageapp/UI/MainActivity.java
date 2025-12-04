package org.jokimax.mortgageapp.UI;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.jokimax.mortgageapp.R;
import org.jokimax.mortgageapp.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Pagrindinis aktyvumas skirtas paskolos duomenų įvedimui ir tipo pasirinkimui.
 *
 *  @author
 *    Jonas Žilys INF 2 grupė
 */
public class MainActivity extends AppCompatActivity {

    /**
     * Inicijuoja pagrindinį veiklą, nustato UI elementus ir apdorojimo logiką.
     * @param savedInstanceState ankstesnės veiklos būsena
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText etAmount = findViewById(R.id.etLoanAmount);
        EditText etRate = findViewById(R.id.etInterestRate);
        EditText etDate = findViewById(R.id.etMaturityDate);
        Spinner spType = findViewById(R.id.spLoanType);
        Button btnSubmit = findViewById(R.id.btnCalculate);

        String[] types = {"AnnuityLoan", "LinearLoan"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types);
        spType.setAdapter(adapter);

        btnSubmit.setOnClickListener(v -> {
            try {
                BigDecimal amount = new BigDecimal(etAmount.getText().toString());
                BigDecimal rate = new BigDecimal(etRate.getText().toString());
                LocalDate maturity = LocalDate.parse(etDate.getText().toString());
                String selectedType = spType.getSelectedItem().toString();

                Loan loan;
                if (selectedType.equals("AnnuityLoan")) {
                    loan = new AnnuityLoan(amount, rate, maturity);
                } else {
                    loan = new LinearLoan(amount, rate, maturity);
                }

                Intent intent = new Intent(MainActivity.this, PaymentActivity.class);
                intent.putExtra("LOAN_DATA", loan);
                startActivity(intent);

            } catch (Exception e) {
                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}