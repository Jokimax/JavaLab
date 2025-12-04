package org.jokimax.Shop.strategy;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Mokėjimas banko kortele.
 * Atveria dialogą su kortelės informacijos laukeliais.
 */
public class CardPayment implements PaymentStrategy {
    private boolean paymentSuccessful = false;

    @Override
    public boolean pay(double amount) {
        Stage paymentStage = new Stage();
        paymentStage.initModality(Modality.APPLICATION_MODAL);
        paymentStage.setTitle("Bank Card Payment");

        VBox layout = new VBox(10);

        Label amountLabel = new Label("Amount to pay: " + String.format("%.2f", amount));

        Label cardLabel = new Label("Card Number:");
        TextField cardField = new TextField();
        cardField.setPromptText("Enter card number");

        Label cvvLabel = new Label("CVV:");
        TextField cvvField = new TextField();
        cvvField.setPromptText("Enter CVV");

        Label dateLabel = new Label("Expiration date:");
        TextField dateField = new TextField();
        dateField.setPromptText("Enter Expiration Date");

        Button payButton = new Button("Pay Now");
        Label statusLabel = new Label();

        payButton.setOnAction(e -> {
            if (!cardField.getText().isEmpty() && !cvvField.getText().isEmpty() && !dateField.getText().isEmpty()) {
                paymentSuccessful = true;
                statusLabel.setText("Payment Successful!");
                new Thread(() -> {
                    try {
                        Thread.sleep(1000);
                        javafx.application.Platform.runLater(paymentStage::close);
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                    }
                }).start();
            } else {
                statusLabel.setText("Please fill all fields");
            }
        });

        layout.getChildren().addAll(amountLabel, cardLabel, cardField, cvvLabel, cvvField, dateLabel, dateField, payButton, statusLabel);

        Scene scene = new Scene(layout, 300, 250);
        paymentStage.setScene(scene);
        paymentStage.showAndWait();

        return paymentSuccessful;
    }
}
