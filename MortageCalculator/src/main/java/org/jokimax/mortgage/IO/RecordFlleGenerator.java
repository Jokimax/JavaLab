package org.jokimax.mortgage.IO;

import org.jokimax.mortgage.model.Payment;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Generuoja JSON failą su paskolos mokėjimų įrašais.
 * Naudojamas mokėjimų istorijai išsaugoti („paymentsRecord.json“).
 */
public class RecordFlleGenerator {
    private List<Payment> paymentRecords;

    /** @param paymentRecords mokėjimų sąrašas, kuris bus eksportuojamas */
    public RecordFlleGenerator(List<Payment> paymentRecords) {
        this.paymentRecords = paymentRecords;
    }

    /** Sukuria JSON failą su visais mokėjimais ir bendra suma. */
    public void generateRecordFile() {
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

        try (FileWriter file = new FileWriter("paymentsRecord.json")) {
            file.write(paymentsJson.toString(4));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Nustato naują mokėjimų sąrašą eksportavimui. */
    public void setPaymentRecords(List<Payment> paymentRecords) {
        this.paymentRecords = paymentRecords;
    }
}
