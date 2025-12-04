package org.jokimax.studentmanagement.controller;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.jokimax.studentmanagement.model.Event;
import org.jokimax.studentmanagement.model.EventEntry;
import org.jokimax.studentmanagement.model.Student;
import org.jokimax.studentmanagement.singleton.SceneManager;

import java.util.ArrayList;

/**
 * Kontroleris, atsakingas už konkretaus renginio atvaizdavimą ir jo įrašų valdymą.
 * Leidžia redaguoti renginio informaciją, filtruoti studentų dalyvavimus
 * ir keisti renginio atributus.
 */
public class EventController extends Controller {
    private Event event;
    private SceneManager sceneManager;

    private TextField nameTextField;
    private TextArea descriptionTextArea;
    private DatePicker datePicker;
    private CheckBox happenedCheckBox;

    public void setEvent(Event event) {
        this.event = event;
        createNavbar();
        showEventEntries();
    }

    /** {@inheritDoc} */
    @Override
    protected void renderFilterPanel() {
        filterVBox.getChildren().clear();
        Label title = new Label("Event Filters");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
        filterVBox.getChildren().add(title);

        minIdField = new TextField(); minIdField.setPromptText("Min ID");
        maxIdField = new TextField(); maxIdField.setPromptText("Max ID");

        studentComboBox = new ComboBox<>();
        studentComboBox.getItems().add(null);
        for (EventEntry entry : event.getEventEntries()) {
            studentComboBox.getItems().add(entry.getStudent());
        }
        studentComboBox.setCellFactory(cb -> new ListCell<>() {
            @Override protected void updateItem(Student student, boolean empty) {
                super.updateItem(student, empty);
                setText(empty || student == null ? "All students" : student.getName());
            }
        });
        studentComboBox.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Student student, boolean empty) {
                super.updateItem(student, empty);
                setText(empty || student == null ? "All students" : student.getName());
            }
        });
        studentComboBox.getSelectionModel().selectFirst();

        attendedCheckBox = new CheckBox("Show only attended");

        filterVBox.getChildren().addAll(
                new Label("Min ID:"), minIdField,
                new Label("Max ID:"), maxIdField,
                new Label("Student:"), studentComboBox,
                attendedCheckBox
        );

        Button apply = new Button("Apply Filter");
        apply.setStyle("-fx-background-color: #2E86C1; -fx-text-fill: white;");
        apply.setOnAction(e -> filterEventEntries());
        filterVBox.getChildren().add(apply);
    }

    /** {@inheritDoc} */
    @Override
    protected void renderObject() {
        nameTextField = new TextField(event.getName());
        nameTextField.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        nameTextField.setMaxWidth(Double.MAX_VALUE);
        nameTextField.setOnAction(e -> event.setName(nameTextField.getText()));
        nameTextField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) event.setName(nameTextField.getText());
        });

        descriptionTextArea = new TextArea(event.getDescription() != null ? event.getDescription() : "");
        descriptionTextArea.setWrapText(true);
        descriptionTextArea.setPrefRowCount(2);
        descriptionTextArea.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) event.setDescription(descriptionTextArea.getText());
        });

        datePicker = new DatePicker(event.getDate());
        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> event.setDate(newVal));

        happenedCheckBox = new CheckBox("Happened");
        happenedCheckBox.setSelected(event.isHappened());
        happenedCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> event.setHappened(newVal));

        Label groupLabel = new Label("Group: " + (event.getGroup() != null ? event.getGroup().getName() : "None"));
        groupLabel.setStyle("-fx-text-fill: #555;");

        VBox eventInfoBox = new VBox(5, nameTextField, descriptionTextArea, datePicker, happenedCheckBox, groupLabel);
        centerVBox.getChildren().add(eventInfoBox);
    }

    /** {@inheritDoc} */
    @Override
    protected void renderAddPopup() {

    }

    /** {@inheritDoc} */
    @Override
    protected ArrayList<EventEntry> eventEntrySource() {
        return event.getEventEntries();
    }

    /** {@inheritDoc} */
    @Override
    protected void renderAddButton() {

    }
}
