package org.jokimax.multithreadeddata;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.text.Text;

public class MainController {
    @FXML
    private TextArea name1;
    @FXML
    private TableView<DataEntry> table1;
    @FXML
    private DatePicker startDate1;
    @FXML
    private DatePicker endDate1;
    @FXML
    private ProgressBar progress1;
    @FXML
    private Text loadingMessage1;

    @FXML
    private TextArea name2;
    @FXML
    private TableView<DataEntry> table2;
    @FXML
    private DatePicker startDate2;
    @FXML
    private DatePicker endDate2;
    @FXML
    private ProgressBar progress2;
    @FXML
    private Text loadingMessage2;

    @FXML
    private TextArea name3;
    @FXML
    private TableView<DataEntry> table3;
    @FXML
    private DatePicker startDate3;
    @FXML
    private DatePicker endDate3;
    @FXML
    private ProgressBar progress3;
    @FXML
    private Text loadingMessage3;

    /**
     * FXML valdiklis, kuris paleidžia duomenų įkėlimą į tris lenteles.
     */
    @FXML
    protected void initialize() {
        DataLoader dataLoader1 = new DataLoader("MOCK_DATA1.csv", table1, startDate1, endDate1, progress1, loadingMessage1, name1);
        new Thread(dataLoader1).start();
        DataLoader dataLoader2 = new DataLoader("MOCK_DATA2.csv", table2, startDate2, endDate2, progress2, loadingMessage2, name2);
        new Thread(dataLoader2).start();
        DataLoader dataLoader3 = new DataLoader("MOCK_DATA3.csv", table3, startDate3, endDate3, progress3, loadingMessage3, name3);
        new Thread(dataLoader3).start();
    }
}