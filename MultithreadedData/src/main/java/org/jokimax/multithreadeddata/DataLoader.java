package org.jokimax.multithreadeddata;

import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.text.Text;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Atsakinga už CSV duomenų įkėlimą į TableView
 * atskiroje gijoje (thread-safe su Platform.runLater).
 */
public class DataLoader implements Runnable {

    /** CSV failo pavadinimas */
    private final String filename;

    /** Lentelė duomenų atvaizdavimui */
    private final TableView<DataEntry> table;

    /** Pradžios datos filtras */
    private final DatePicker startDatePicker;

    /** Pabaigos datos filtras */
    private final DatePicker endDatePicker;

    /** Progreso juosta */
    private final ProgressBar progress;

    /** Tekstas su būsenos žinute */
    private final Text loadingMessage;

    private final TextArea name;

    /** Visi įkelti duomenys */
    private final ObservableList<DataEntry> list = FXCollections.observableArrayList();

    /** Filtruoti ir surikiuoti duomenys vaizdavimui */
    private final ObservableList<DataEntry> viewList = FXCollections.observableArrayList();

    /** Numatytoji rikiavimo kolona */
    private TableColumn<DataEntry, ?> defaultSortColumn;

    /**
     * Konstruktorius.
     */
    public DataLoader(String filename, TableView<DataEntry> table,
                      DatePicker startDatePicker, DatePicker endDatePicker,
                      ProgressBar progress, Text loadingMessage, TextArea name) {
        this.filename = filename;
        this.table = table;
        this.startDatePicker = startDatePicker;
        this.endDatePicker = endDatePicker;
        this.progress = progress;
        this.loadingMessage = loadingMessage;
        this.name = name;
    }

    /**
     * Paleidžiamas gijoje - pradeda duomenų įkėlimą.
     */
    @Override
    public void run() {
        loadData();
    }

    /**
     * Nuskaito CSV failą, sukuria DataEntry objektus
     * ir prideda juos į TableView.
     */
    public void loadData() {
        try {
            FileReader fileReader = new FileReader(filename);
            long totalBytes = Files.size(Paths.get(filename));
            long progressBytes = 0;

            BufferedReader bufferedReader = new BufferedReader(fileReader);

            String line = bufferedReader.readLine();
            totalBytes -= line.getBytes(StandardCharsets.UTF_8).length;

            Platform.runLater(this::setupColumns);
            Platform.runLater(() -> loadingMessage.setText("Data loading!"));

            int i = 0;

            while ((line = bufferedReader.readLine()) != null) {
                progressBytes += line.getBytes(StandardCharsets.UTF_8).length;

                String[] parts = line.split(",");

                DataEntry entry;
                try {
                    entry = new DataEntry(
                            Integer.parseInt(parts[0]),
                            parts[1],
                            parts[2],
                            parts[3],
                            parts[4],
                            parts[5],
                            parts[6],
                            LocalDate.parse(parts[7])
                    );
                } catch (Exception e) {
                    Platform.runLater(() ->
                            loadingMessage.setText("Data parsing failed: " + e.getMessage()));
                    return;
                }

                Platform.runLater(() -> addAndRefresh(entry));

                if (i % 50 == 0) {
                    long finalTotalBytes = totalBytes;
                    long finalProgressBytes = progressBytes;
                    Platform.runLater(() ->
                            progress.setProgress((double) finalProgressBytes / finalTotalBytes));
                }
                i++;

                Thread.sleep(50);
            }

            Platform.runLater(() -> {
                progress.setProgress(1);
                loadingMessage.setText("Data loaded successfully!");
            });

        } catch (IOException | InterruptedException e) {
            Platform.runLater(() ->
                    loadingMessage.setText("Data loading failed: " + e.getMessage()));
        }
    }

    /**
     * Saugo informaciją apie stulpelį ir jo rikiavimo kryptį.
     */
    public static class ColumnInfo<T extends Comparable<T>> {
        /** Duomenų gavimo funkcija */
        Function<DataEntry, T> extractor;

        /** Rikiavimo kryptis */
        boolean ascending = true;

        public ColumnInfo(Function<DataEntry, T> extractor) {
            this.extractor = extractor;
        }
    }

    /**
     * Sukuria ir sukonfigūruoja lentelės stulpelius.
     */
    private void setupColumns() {
        TableColumn<DataEntry, ?> idColumn = createColumn("ID", DataEntry::id);
        TableColumn<DataEntry, ?> nameColumn = createColumn("Name", DataEntry::name);
        TableColumn<DataEntry, ?> surnameColumn = createColumn("Surname", DataEntry::surname);
        TableColumn<DataEntry, ?> emailColumn = createColumn("Email", DataEntry::email);
        TableColumn<DataEntry, ?> genderColumn = createColumn("Gender", DataEntry::gender);
        TableColumn<DataEntry, ?> countryColumn = createColumn("Country", DataEntry::country);
        TableColumn<DataEntry, ?> domainColumn = createColumn("Domain", DataEntry::domain);
        TableColumn<DataEntry, ?> birthdayColumn = createColumn("Birthdate", DataEntry::birthdate);

        table.getColumns().setAll(
                idColumn, nameColumn, surnameColumn,
                emailColumn, genderColumn, countryColumn,
                domainColumn, birthdayColumn
        );

        double columnWidth = 1.0 / 8.0;
        for (TableColumn<DataEntry, ?> column : table.getColumns()) {
            column.prefWidthProperty().bind(table.widthProperty().multiply(columnWidth));
        }

        table.setItems(viewList);
        defaultSortColumn = idColumn;

        table.sortPolicyProperty().set(entry -> {
            if (entry.getSortOrder().isEmpty()) return true;

            TableColumn<DataEntry, ?> sortColumn = entry.getSortOrder().get(0);
            ColumnInfo info = (ColumnInfo) sortColumn.getUserData();
            info.ascending = !info.ascending;

            refreshTable();
            return true;
        });

        startDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> refreshTable());
        endDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> refreshTable());
        name.textProperty().addListener(
                new ChangeListener<String>() {
                    @Override
                    public void changed(ObservableValue<? extends String> observableValue, String s, String t1) {
                        refreshTable();
                    }
                }
        );
    }

    /**
     * Sukuria ir sukonfigūruoja lentelės stulpelį.
     */
    private <T extends Comparable<T>> TableColumn<DataEntry, T>
    createColumn(String title, Function<DataEntry, T> mapper) {

        TableColumn<DataEntry, T> column = new TableColumn<>(title);
        column.setCellValueFactory(data ->
                new SimpleObjectProperty<>(mapper.apply(data.getValue())));

        column.setSortable(true);
        column.setUserData(new ColumnInfo<>(mapper));

        return column;
    }

    /**
     * Prideda įrašą ir atnaujina lentelę.
     */
    private void addAndRefresh(DataEntry entry) {
        list.add(entry);
        refreshTable();
    }

    /**
     * Filtruoja ir rikiuoja duomenis pagal pasirinktą datą ir stulpelį.
     */
    private void refreshTable() {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        String nameFilter = name.getText().toLowerCase();

        TableColumn<DataEntry, ?> sortColumn =
                table.getSortOrder().isEmpty() ? defaultSortColumn : table.getSortOrder().get(0);

        ColumnInfo info = (ColumnInfo) sortColumn.getUserData();
        boolean ascending = info.ascending;

        List<DataEntry> filtered = list.stream()
                .filter(e -> (startDate == null || !e.birthdate().isBefore(startDate)) &&
                        (endDate == null || !e.birthdate().isAfter(endDate))
                        && (nameFilter == "" || e.name().toLowerCase().startsWith(nameFilter)))
                .sorted((o1, o2) -> {
                    Comparable val1 = (Comparable) info.extractor.apply(o1);
                    Comparable val2 = (Comparable) info.extractor.apply(o2);
                    return ascending ? val1.compareTo(val2) : val2.compareTo(val1);
                })
                .collect(Collectors.toList());

        viewList.setAll(filtered);
    }
}
