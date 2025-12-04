package org.jokimax.Shop;

import org.jokimax.Shop.decorator.DiscountDecorator;
import org.jokimax.Shop.decorator.FixedDiscount;
import org.jokimax.Shop.decorator.PercentageDiscount;
import org.jokimax.Shop.model.Item;
import org.jokimax.Shop.observer.ItemObserver;
import org.jokimax.Shop.singleton.Basket;
import org.jokimax.Shop.singleton.Storefront;
import org.jokimax.Shop.strategy.AccountPayment;
import org.jokimax.Shop.strategy.CardPayment;
import org.jokimax.Shop.strategy.PaymentStrategy;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Pagrindinė parduotuvės vartotojo sąsaja.
 * Leidžia peržiūrėti prekes, pridėti jas į krepšelį,
 * taikyti nuolaidas ir atlikti mokėjimus.
 * Naudoja Observer, Strategy, Decorator ir Singleton dizaino šablonus.
 *
 * @author
 *   Jonas Žilys INF 2 grupė
 */
public class Shop extends Application implements ItemObserver {
    private Storefront storefront;
    private Basket basket;
    private ListView<Item> basketListView;
    private Label totalLabel;
    private Label basketCountLabel;
    private ComboBox<String> discountComboBox;

    public static void main(String[] args) {
        launch(args);
    }

    /** Inicializuoja ir parodo pagrindinį parduotuvės langą. */
    @Override
    public void start(Stage primaryStage) {
        storefront = Storefront.getInstance();
        basket = Basket.getInstance();
        basket.addItemObserver(this);

        primaryStage.setTitle("Shop");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Viršutinė juosta su krepšelio skaičiumi
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(10));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        basketCountLabel = new Label("Basket: 0 items");
        topBar.getChildren().addAll(spacer, basketCountLabel);
        root.setTop(topBar);

        // Prekių gridas
        GridPane itemsGrid = new GridPane();
        itemsGrid.setPadding(new Insets(20));
        itemsGrid.setHgap(15);
        itemsGrid.setVgap(15);

        int col = 0, row = 0;
        for (Item item : storefront.getItems()) {
            VBox itemCard = createItemCard(item);
            itemsGrid.add(itemCard, col, row);
            col++;
            if (col == 3) { col = 0; row++; }
        }

        ScrollPane itemsPane = new ScrollPane(itemsGrid);
        itemsPane.setFitToWidth(true);
        root.setCenter(itemsPane);

        // Krepšelio panelė
        VBox basketPane = new VBox(10);
        basketPane.setPadding(new Insets(20));
        basketPane.setPrefWidth(300);

        Label basketTitle = new Label("Shopping Basket");

        basketListView = new ListView<>();
        basketListView.setPrefHeight(300);
        basketListView.setCellFactory(param -> new ListCell<Item>() {
            private Button removeButton = new Button("Remove");
            @Override
            protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox container = new HBox(10);
                    container.setAlignment(Pos.CENTER_LEFT);
                    Label itemLabel = new Label(item.getName() + " - " + String.format("%.2f", item.getPrice()));
                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);
                    removeButton.setOnAction(e -> {
                        basket.removeItem(item);
                    });
                    container.getChildren().addAll(itemLabel, spacer, removeButton);
                    setGraphic(container);
                }
            }
        });

        Label discountLabel = new Label("Apply Discount:");
        discountComboBox = new ComboBox<>();
        discountComboBox.getItems().addAll("None", "15%", "30%", "10€", "50€");
        discountComboBox.setValue("None");
        discountComboBox.setMaxWidth(Double.MAX_VALUE);
        discountComboBox.setOnAction(e -> updateTotal());

        totalLabel = new Label("Total: 0.00");

        HBox paymentButtons = new HBox(10);
        Button cardButton = new Button("Pay with Card");
        cardButton.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(cardButton, Priority.ALWAYS);
        cardButton.setOnAction(e -> processPayment(new CardPayment()));

        Button accountButton = new Button("Pay with Account");
        accountButton.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(accountButton, Priority.ALWAYS);
        accountButton.setOnAction(e -> processPayment(new AccountPayment()));

        paymentButtons.getChildren().addAll(cardButton, accountButton);

        Region spacerBasket = new Region();
        VBox.setVgrow(spacerBasket, Priority.ALWAYS);

        basketPane.getChildren().addAll(basketTitle, basketListView, discountLabel, discountComboBox, spacerBasket, totalLabel, paymentButtons);
        root.setRight(basketPane);

        Scene scene = new Scene(root, 1000, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /** Sukuria prekių kortelę su informacija ir mygtuku pridėti į krepšelį. */
    private VBox createItemCard(Item item) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setPrefWidth(200);
        card.setAlignment(Pos.TOP_LEFT);

        Label nameLabel = new Label(item.getName());
        Label categoryLabel = new Label(item.getCategory());
        Label descLabel = new Label(item.getDescription());
        descLabel.setWrapText(true);
        Label priceLabel = new Label(String.format("%.2f", item.getPrice()));

        Button addButton = new Button("Add to Basket");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(e -> {
            basket.addItem(item);
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(nameLabel, categoryLabel, descLabel, spacer, priceLabel, addButton);
        return card;
    }

    /** Atlieka mokėjimą pagal pasirinktą strategiją (kortelė arba sąskaita). */
    private void processPayment(PaymentStrategy paymentStrategy) {
        if (basket.getItemCount() == 0) {
            showAlert("Empty Basket", "Please add items to the basket before checkout.");
            return;
        }

        double finalPrice = calculateFinalPrice();
        boolean success = paymentStrategy.pay(finalPrice);

        if (success) {
            showAlert("Payment Successful", "Your payment of " + String.format("%.2f", finalPrice) + " was successful!");
            basket.clear();
            updateBasketView();
        }
    }

    /** Apskaičiuoja galutinę sumą su pasirinkta nuolaida. */
    private double calculateFinalPrice() {
        String selectedDiscount = discountComboBox.getValue();
        DiscountDecorator discount;
        switch (selectedDiscount) {
            case "15%" -> discount = new PercentageDiscount(basket, 15);
            case "30%" -> discount = new PercentageDiscount(basket, 30);
            case "10€" -> discount = new FixedDiscount(basket, 10);
            case "50€" -> discount = new FixedDiscount(basket, 50);
            default -> { return basket.getTotal(); }
        };
        return discount.getPrice();
    }

    /** Atnaujina bendrą sumą ekrane. */
    private void updateTotal() {
        double finalPrice = calculateFinalPrice();
        totalLabel.setText("Total: " + String.format("%.2f", finalPrice));
    }

    /** Atnaujina krepšelio vaizdą ir skaičių. */
    private void updateBasketView() {
        basketListView.getItems().clear();
        basketListView.getItems().addAll(basket.getItems());
        updateTotal();
        basketCountLabel.setText("Basket: " + basket.getItemCount() + " items");
    }

    /** Rodo pranešimą vartotojui. */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void onItemAdded(Item item) {
        updateBasketView();
    }

    @Override
    public void onItemRemoved(Item item) {
        updateBasketView();
    }
}
