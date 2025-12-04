package org.jokimax.studentmanagement.controller;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.jokimax.studentmanagement.enums.SelectedTable;
import org.jokimax.studentmanagement.factory.EventFactory;
import org.jokimax.studentmanagement.model.*;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Kontroleris, skirtas vienos grupės informacijos rodymui ir jos studentų bei renginių valdymui.
 * Leidžia redaguoti grupės informaciją, pridėti naujus studentus arba renginius,
 * bei taikyti filtrus pagal pasirinktus kriterijus.
 */
public class GroupController extends Controller {
    private Group group;

    private TextField nameTextField;
    private TextArea descriptionTextArea;

    public void setGroup(Group group) {
        this.group = group;
        createNavbar();
        showStudents();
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

        filterVBox.getChildren().addAll(
                new Label("Min ID:"), minIdField,
                new Label("Max ID:"), maxIdField,
                new Label("Name contains:"), nameField
        );

        if (selectedTable == SelectedTable.STUDENTS) {
            Button apply = createApplyButton(this::filterStudents);
            filterVBox.getChildren().add(apply);
        } else {
            startDatePicker = new DatePicker();
            endDatePicker = new DatePicker();
            happenedCheckBox = new CheckBox("Show only happened events");

            filterVBox.getChildren().addAll(
                    new Label("Start date:"), startDatePicker,
                    new Label("End date:"), endDatePicker,
                    happenedCheckBox
            );

            Button applyButton = createApplyButton(this::filterEvents);
            filterVBox.getChildren().add(applyButton);
        }
    }

    /** {@inheritDoc} */
    @Override
    protected void renderObject() {
        centerVBox.getChildren().clear();

        nameTextField = new TextField(group.getName());
        nameTextField.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        nameTextField.setMaxWidth(Double.MAX_VALUE);
        nameTextField.setOnAction(e -> group.setName(nameTextField.getText())); // update on Enter
        nameTextField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) group.setName(nameTextField.getText()); // update on focus lost
        });

        descriptionTextArea = new TextArea(group.getDescription());
        descriptionTextArea.setWrapText(true);
        descriptionTextArea.setPrefRowCount(2);
        descriptionTextArea.setMaxWidth(Double.MAX_VALUE);
        descriptionTextArea.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) group.setDescription(descriptionTextArea.getText()); // update on focus lost
        });

        Label idLabel = new Label("ID: " + group.getId());
        idLabel.setStyle("-fx-text-fill: #555;");
        Label typeLabel = new Label("Type: " + group.getType());
        typeLabel.setStyle("-fx-text-fill: #555; -fx-font-size: 12px;");

        VBox groupInfoBox = new VBox(5, nameTextField, idLabel, typeLabel, descriptionTextArea);
        centerVBox.getChildren().add(groupInfoBox);
    }

    /** {@inheritDoc} */
    @Override
    protected void renderAddPopup() {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);

        VBox root = new VBox(12);
        root.setPadding(new Insets(15));

        if (selectedTable == SelectedTable.STUDENTS) {
            popup.setTitle("Add Student to Group");

            ArrayList<Student> available = new ArrayList<>(app.getStudents());
            available.removeAll(group.getStudents());

            ComboBox<Student> studentBox = new ComboBox<>();
            studentBox.getItems().addAll(available);

            studentBox.setCellFactory(cb -> new ListCell<>() {
                @Override protected void updateItem(Student s, boolean empty) {
                    super.updateItem(s, empty);
                    setText(empty || s == null ? "" : s.getName());
                }
            });
            studentBox.setButtonCell(new ListCell<>() {
                @Override protected void updateItem(Student s, boolean empty) {
                    super.updateItem(s, empty);
                    setText(empty || s == null ? "" : s.getName());
                }
            });

            Button addBtn = new Button("Add");

            addBtn.setOnAction(e -> {
                Student selected = studentBox.getValue();
                if (selected != null) {
                    group.addStudent(selected);
                    showStudents();
                    popup.close();
                }
            });

            root.getChildren().addAll(
                    new Label("Select Student:"),
                    studentBox,
                    new HBox(addBtn)
            );
        }

        else if (selectedTable == SelectedTable.EVENTS) {
            popup.setTitle("Create New Event");

            TextField nameField = new TextField();
            nameField.setPromptText("Event Name");

            TextArea descArea = new TextArea();
            descArea.setPromptText("Event Description");
            descArea.setPrefRowCount(3);

            DatePicker datePicker = new DatePicker();

            Button addButton = new Button("Create Event");
            Button closeButton = new Button("Close");

            addButton.setOnAction(e -> {
                String name = nameField.getText().trim();
                String desc = descArea.getText().trim();
                LocalDate date = datePicker.getValue();

                if (!name.isEmpty() && date != null) {
                    EventFactory.createEvent(name, desc, group, date);
                    showEvents();
                    popup.close();
                }
            });

            closeButton.setOnAction(e -> popup.close());

            root.getChildren().addAll(
                    new Label("Event Name:"), nameField,
                    new Label("Description:"), descArea,
                    new Label("Event Date:"), datePicker,
                    new HBox(10, addButton, closeButton)
            );
        }

        popup.setScene(new Scene(root));
        popup.showAndWait();
    }

    /** {@inheritDoc} */
    @Override
    protected ArrayList<Student> studentSource() {
        return group.getStudents();
    }

    /** {@inheritDoc} */
    @Override
    protected ArrayList<Event> eventSource() {
        return group.getEvents();
    }

    /** {@inheritDoc} */
    @Override
    protected void removeStudent(Student student) {
        group.removeStudent(student);
    }

    /** {@inheritDoc} */
    @Override
    protected void removeEvent(Event event) {
        group.removeEvent(event);
    }

    /** {@inheritDoc} */
    @Override
    protected void renderAddButton() {
        centerVBox.getChildren().add(createAddButtonCard());
    }
}
