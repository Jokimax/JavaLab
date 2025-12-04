package org.jokimax.Shop.strategy;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Mokėjimas sąskaita.
 * Atveria dialogą su sąskaitos numerio ir PIN laukeliais.
 */
public class AccountPayment implements PaymentStrategy {
    private boolean paymentSuccessful = false;

    @Override
    public boolean pay(double amount) {
        Stage paymentStage = new Stage();
        paymentStage.initModality(Modality.APPLICATION_MODAL);
        paymentStage.setTitle("Account Payment");

        VBox layout = new VBox(10);

        Label amountLabel = new Label("Amount to pay: " + String.format("%.2f", amount));

        Label accountLabel = new Label("Account Number:");
        TextField accountField = new TextField();
        accountField.setPromptText("Enter account number");

        Label pinLabel = new Label("PIN:");
        TextField pinField = new TextField();
        pinField.setPromptText("Enter PIN");

        Button payButton = new Button("Pay from Account");
        Label statusLabel = new Label();

        payButton.setOnAction(e -> {
            if (!accountField.getText().isEmpty() && !pinField.getText().isEmpty()) {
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

        layout.getChildren().addAll(amountLabel, accountLabel, accountField, pinLabel, pinField, payButton, statusLabel);

        Scene scene = new Scene(layout, 300, 250);
        paymentStage.setScene(scene);
        paymentStage.showAndWait();

        return paymentSuccessful;
    }
}
