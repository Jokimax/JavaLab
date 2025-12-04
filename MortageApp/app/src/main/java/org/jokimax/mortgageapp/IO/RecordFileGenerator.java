package org.jokimax.mortgageapp.IO;

import android.content.Context;
import android.os.Environment;
import android.widget.Toast;
import org.jokimax.mortgageapp.model.Loan;
import org.jokimax.mortgageapp.model.Payment;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileWriter;
import java.math.BigDecimal;
import java.util.List;
/**
 * Generuoja JSON failą su paskolos mokėjimų įrašais.
 * Naudojamas mokėjimų istorijai išsaugoti („paymentsRecord.json“).
 */
public class RecordFileGenerator {
    private List<Payment> paymentRecords;

    /** @param paymentRecords mokėjimų sąrašas, kuris bus eksportuojamas */
    public RecordFileGenerator(List<Payment> paymentRecords) {
        this.paymentRecords = paymentRecords;
    }

    /** Sukuria JSON failą su visais mokėjimais ir bendra suma. */
    public void generateRecordFile(Context context) {
        try {
            JSONObject paymentsJson = new JSONObject();
            BigDecimal totalPaidOverall = paymentRecords.stream()
                    .map(p -> p.getInterestAmount().add(p.getPrincipalAmount()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            paymentsJson.put("Payments sum", totalPaidOverall);

            JSONArray paymentsArray = new JSONArray();
            for (Payment p : paymentRecords) {
                JSONObject paymentJson = new JSONObject();
                paymentJson.put("Principal payment", p.getPrincipalAmount());
                paymentJson.put("Interest payment", p.getInterestAmount());
                paymentJson.put("Total payment", p.getPrincipalAmount().add(p.getInterestAmount()));
                paymentJson.put("Unpaid amount left", p.getUnpaidAmountLeft());
                paymentJson.put("Date", p.getDate());
                paymentJson.put("Type", p.getType());
                paymentsArray.put(paymentJson);
            }
            paymentsJson.put("Payments", paymentsArray);

            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
            File file = new File(downloadsDir, "paymentsRecord.json");
            FileWriter writer = new FileWriter(file);

            writer.write(paymentsJson.toString(4));
            writer.flush();
            writer.close();

            Toast.makeText(context, "Saved to " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}