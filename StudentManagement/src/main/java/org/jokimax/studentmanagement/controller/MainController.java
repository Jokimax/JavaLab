package org.jokimax.studentmanagement.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.jokimax.studentmanagement.enums.SelectedTable;
import org.jokimax.studentmanagement.factory.GroupFactory;
import org.jokimax.studentmanagement.factory.StudentFactory;
import org.jokimax.studentmanagement.model.*;
import org.jokimax.studentmanagement.util.PDFFileManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Pagrindinis programos kontroleris, atsakingas už studentų,
 * grupių ir renginių sąrašų valdymą viršutiniame lygyje.
 * Taip pat suteikia galimybę importuoti ir eksportuoti duomenis
 * į įvairius formatus (Excel, CSV, PDF).
 */
public class MainController extends Controller {
    @FXML
    public void initialize() {
        super.initialize();
        showStudents();
    }

    /**
     * Išsaugo visus programos duomenis į Excel (.xlsx) failą.
     * Kviečia pagrindinio App objekto metodą saveToExcel().
     */
    @FXML
    private void saveToExcel() {
        app.saveToExcel();
    }

    /**
     * Užkrauna duomenis iš Excel (.xlsx) failo.
     * Po duomenų įkėlimo atnaujina parodytą lentelę pagal aktyviai pasirinktą tipą.
     */
    @FXML
    private void loadFromExcel() {
        app.loadFromExcel();
        switch (selectedTable) {
            case GROUPS -> showGroups();
            case STUDENTS -> showStudents();
            default -> showEvents();
        }
    }

    /**
     * Išsaugo programos duomenis į CSV failą.
     * Kviečia pagrindinio App objekto metodą saveToCSV().
     */
    @FXML
    private void saveToCSV() {
        app.saveToCSV();
    }

    /**
     * Užkrauna duomenis iš CSV failo.
     * Po užkrovimo atnaujina matomą lentelę pagal aktyvų tipą (studentai, grupės, renginiai).
     */
    @FXML
    private void loadFromCSV() {
        app.loadFromCSV();
        switch (selectedTable) {
            case GROUPS -> showGroups();
            case STUDENTS -> showStudents();
            default -> showEvents();
        }
    }

    /**
     * Eksportuoja lankomumo PDF failą pagal pasirinktus filtravimo nustatymus.
     * Automatiškai parenka studentus, grupes ir renginius priklausomai
     * nuo aktyviai rodomos lentelės tipo.
     */
    @FXML
    private void exportAttendancePDF() {
        try {
            ArrayList<Student> students = (studentComboBox != null && studentComboBox.getValue() != null)
                    ? new ArrayList<>(List.of(studentComboBox.getValue()))
                    : studentSource();

            ArrayList<Group> groups = (groupComboBox != null && groupComboBox.getValue() != null)
                    ? new ArrayList<>(List.of(groupComboBox.getValue()))
                    : groupSource();

            switch (selectedTable) {
                case GROUPS -> PDFFileManager.exportAttendance("attendance.pdf", getFilteredGroups(), students, eventSource());
                case STUDENTS -> PDFFileManager.exportAttendance("attendance.pdf", groups, getFilteredStudents(), eventSource());
                default -> PDFFileManager.exportAttendance("attendance.pdf", groups, students, getFilteredEvents());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** {@inheritDoc} */
    @Override
    protected void renderFilterPanel() {
        filterVBox.getChildren().clear();
        Label title = new Label(selectedTable + " Filters");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
        filterVBox.getChildren().add(title);

        minIdField = new TextField(); minIdField.setPromptText("Min ID");
        maxIdField = new TextField(); maxIdField.setPromptText("Max ID");
        nameField = new TextField(); nameField.setPromptText("Name contains");

        filterVBox.getChildren().addAll(new Label("Min ID:"), minIdField, new Label("Max ID:"), maxIdField, new Label("Name contains:"), nameField);

        switch (selectedTable) {
            case STUDENTS -> {
                groupComboBox = new ComboBox<>();
                groupComboBox.getItems().add(null);
                groupComboBox.getItems().addAll(app.getGroups());
                groupComboBox.setCellFactory(cb -> new ListCell<>() {
                    @Override protected void updateItem(Group g, boolean empty) {
                        super.updateItem(g, empty);
                        setText(empty || g == null ? "All groups" : g.getName());
                    }
                });
                groupComboBox.setButtonCell(new ListCell<>() {
                    @Override protected void updateItem(Group g, boolean empty) {
                        super.updateItem(g, empty);
                        setText(empty || g == null ? "All groups" : g.getName());
                    }
                });
                groupComboBox.getSelectionModel().selectFirst();
                filterVBox.getChildren().addAll(new Label("Group:"), groupComboBox);

                Button applyButton = createApplyButton(this::filterStudents);
                filterVBox.getChildren().add(applyButton);
            }

            case GROUPS -> {
                studentComboBox = new ComboBox<>();
                studentComboBox.getItems().add(null);
                studentComboBox.getItems().addAll(app.getStudents());
                studentComboBox.setCellFactory(cb -> new ListCell<>() {
                    @Override protected void updateItem(Student s, boolean empty) {
                        super.updateItem(s, empty);
                        setText(empty || s == null ? "All students" : s.getName());
                    }
                });
                studentComboBox.setButtonCell(new ListCell<>() {
                    @Override protected void updateItem(Student s, boolean empty) {
                        super.updateItem(s, empty);
                        setText(empty || s == null ? "All students" : s.getName());
                    }
                });
                studentComboBox.getSelectionModel().selectFirst();
                filterVBox.getChildren().addAll(new Label("Student:"), studentComboBox);

                Button applyButton = createApplyButton(this::filterGroups);
                filterVBox.getChildren().add(applyButton);
            }

            case EVENTS -> {
                groupComboBox = new ComboBox<>();
                groupComboBox.getItems().add(null);
                groupComboBox.getItems().addAll(app.getGroups());
                groupComboBox.setCellFactory(cb -> new ListCell<>() {
                    @Override protected void updateItem(Group g, boolean empty) {
                        super.updateItem(g, empty);
                        setText(empty || g == null ? "All groups" : g.getName());
                    }
                });
                groupComboBox.setButtonCell(new ListCell<>() {
                    @Override protected void updateItem(Group g, boolean empty) {
                        super.updateItem(g, empty);
                        setText(empty || g == null ? "All groups" : g.getName());
                    }
                });

                studentComboBox = new ComboBox<>();
                studentComboBox.getItems().add(null);
                studentComboBox.getItems().addAll(app.getStudents());
                studentComboBox.setCellFactory(cb -> new ListCell<>() {
                    @Override protected void updateItem(Student s, boolean empty) {
                        super.updateItem(s, empty);
                        setText(empty || s == null ? "All students" : s.getName());
                    }
                });
                studentComboBox.setButtonCell(new ListCell<>() {
                    @Override protected void updateItem(Student s, boolean empty) {
                        super.updateItem(s, empty);
                        setText(empty || s == null ? "All students" : s.getName());
                    }
                });

                startDatePicker = new DatePicker();
                endDatePicker = new DatePicker();
                happenedCheckBox = new CheckBox("Show only happened events");

                filterVBox.getChildren().addAll(
                        new Label("Group:"), groupComboBox,
                        new Label("Student:"), studentComboBox,
                        new Label("Start date:"), startDatePicker,
                        new Label("End date:"), endDatePicker,
                        happenedCheckBox
                );

                Button applyButton = createApplyButton(this::filterEvents);
                filterVBox.getChildren().add(applyButton);
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    protected void renderObject() {
        return;
    }

    /** {@inheritDoc} */
    @Override
    protected void renderAddPopup() {
        if (selectedTable == SelectedTable.STUDENTS) {

            Stage popup = new Stage();
            popup.setTitle("Create Student");
            popup.initModality(Modality.APPLICATION_MODAL);

            VBox root = new VBox(10);
            root.setPadding(new Insets(15));

            TextField nameField = new TextField();
            nameField.setPromptText("Student name");

            Button addBtn = new Button("Add");

            addBtn.setOnAction(e -> {
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    Student newStudent = StudentFactory.createStudent(name);
                    app.getStudents().add(newStudent);
                    showStudents();
                    popup.close();
                }
            });

            HBox buttons = new HBox(addBtn);
            root.getChildren().addAll(new Label("Student Name:"), nameField, buttons);

            popup.setScene(new Scene(root, 300, 150));
            popup.showAndWait();
        }

        if (selectedTable == SelectedTable.GROUPS) {
            Stage popup = new Stage();
            popup.setTitle("Create Group");
            popup.initModality(Modality.APPLICATION_MODAL);

            VBox root = new VBox(10);
            root.setPadding(new Insets(15));

            ComboBox<String> typeCombo = new ComboBox<>();
            typeCombo.getItems().addAll("Course", "Extracurricular");
            typeCombo.getSelectionModel().selectFirst();

            TextField nameField = new TextField();
            nameField.setPromptText("Group name");

            TextField descField = new TextField();
            descField.setPromptText("Description");

            Button addBtn = new Button("Add");
            Button closeBtn = new Button("Close");

            addBtn.setOnAction(e -> {
                String type = typeCombo.getValue();
                String name = nameField.getText().trim();
                String desc = descField.getText().trim();

                if (!name.isEmpty()) {
                    Group newGroup = GroupFactory.createGroup(type, name, desc);
                    app.getGroups().add(newGroup);
                    showGroups();
                    popup.close();
                }
            });

            closeBtn.setOnAction(e -> popup.close());

            HBox buttons = new HBox(10, addBtn, closeBtn);

            root.getChildren().addAll(
                    new Label("Type:"), typeCombo,
                    new Label("Name:"), nameField,
                    new Label("Description:"), descField,
                    buttons
            );

            popup.setScene(new Scene(root, 300, 250));
            popup.showAndWait();
        }
    }

    /** {@inheritDoc} */
    @Override
    protected ArrayList<Student> studentSource() {
        return app.getStudents();
    }

    /** {@inheritDoc} */
    @Override
    protected ArrayList<Group> groupSource() {
        return app.getGroups();
    }

    /** {@inheritDoc} */
    @Override
    protected ArrayList<Event> eventSource() {
        ArrayList<Event> events = new ArrayList<>();
        for (Group g : app.getGroups()) events.addAll(g.getEvents());
        return events;
    }

    /** {@inheritDoc} */
    @Override
    protected void removeStudent(Student student) {
        app.removeStudent(student);
    }

    /** {@inheritDoc} */
    @Override
    protected void removeGroup(Group group) {
        app.removeGroup(group);
    }

    /** {@inheritDoc} */
    @Override
    protected void removeEvent(Event event) {
        for (Group g : app.getGroups()) {
            if (g.getEvents().contains(event)) {
                g.removeEvent(event);
                break;
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    protected void renderAddButton() {
        if (selectedTable != SelectedTable.EVENTS) centerVBox.getChildren().add(createAddButtonCard());
    }
}
