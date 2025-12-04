package org.jokimax.studentmanagement.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.jokimax.studentmanagement.enums.SelectedTable;
import org.jokimax.studentmanagement.model.EventEntry;
import org.jokimax.studentmanagement.model.Group;
import org.jokimax.studentmanagement.model.Student;

import java.util.ArrayList;

/**
 * Kontroleris, skirtas vieno studento duomenų rodymui.
 * Leidžia valdyti jo grupes, dalyvavimus renginiuose
 * ir redaguoti pagrindinę studento informaciją.
 */
public class StudentController extends Controller {
    private Student student;

    @FXML
    private TextField nameTextField;
    @FXML
    private Label idLabel;

    public void setStudent(Student student) {
        this.student = student;
        createNavbar();
        showGroups();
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

        if (selectedTable == SelectedTable.GROUPS) {
            Button apply = createApplyButton(this::filterGroups);
            filterVBox.getChildren().add(apply);
        } else {
            groupComboBox = new ComboBox<>();
            groupComboBox.getItems().add(null);
            groupComboBox.getItems().addAll(student.getGroups());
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

            attendedCheckBox = new CheckBox("Show only attended events");

            filterVBox.getChildren().addAll(
                    new Label("Group:"), groupComboBox,
                    attendedCheckBox
            );

            Button applyButton = createApplyButton(this::filterEventEntries);
            filterVBox.getChildren().add(applyButton);
        }
    }

    /** {@inheritDoc} */
    @Override
    protected void renderObject() {
        nameTextField = new TextField(student.getName());
        nameTextField.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        nameTextField.setMaxWidth(Double.MAX_VALUE);
        nameTextField.setOnAction(e -> student.setName(nameTextField.getText())); // update name on Enter

        Label idLabel = new Label("ID: " + student.getId());
        idLabel.setStyle("-fx-text-fill: #555;");

        VBox infoBox = new VBox(5, nameTextField, idLabel);
        centerVBox.getChildren().add(infoBox);
    }

    /** {@inheritDoc} */
    @Override
    protected void renderAddPopup() {
        if (selectedTable != SelectedTable.GROUPS) return;

        Stage popup = new Stage();
        popup.setTitle("Add Student to Group");
        popup.initModality(Modality.APPLICATION_MODAL);

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        ComboBox<Group> groupComboBox = new ComboBox<>();

        ArrayList<Group> availableGroups = new ArrayList<>(app.getGroups());
        availableGroups.removeAll(student.getGroups());

        groupComboBox.getItems().addAll(availableGroups);
        groupComboBox.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(Group g, boolean empty) {
                super.updateItem(g, empty);
                setText(empty || g == null ? "" : g.getName());
            }
        });
        groupComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Group g, boolean empty) {
                super.updateItem(g, empty);
                setText(empty || g == null ? "" : g.getName());
            }
        });

        Button addButton = new Button("Add");

        addButton.setOnAction(e -> {
            Group selectedGroup = groupComboBox.getValue();
            if (selectedGroup != null) {
                selectedGroup.addStudent(student);
                showGroups();
                popup.close();
            }
        });

        HBox buttons = new HBox(addButton);
        root.getChildren().addAll(new Label("Select Group:"), groupComboBox, buttons);

        popup.setScene(new Scene(root, 300, 150));
        popup.showAndWait();
    }

    /** {@inheritDoc} */
    @Override
    protected ArrayList<Group> groupSource() {
        return student.getGroups();
    }

    /** {@inheritDoc} */
    @Override
    protected ArrayList<EventEntry> eventEntrySource() {
        return student.getEvents();
    }

    /** {@inheritDoc} */
    @Override
    protected void removeGroup(Group group) {
        group.removeStudent(student);
    }

    /** {@inheritDoc} */
    @Override
    protected void renderAddButton() {
        if(selectedTable != SelectedTable.EVENT_ENTRIES) centerVBox.getChildren().add(createAddButtonCard());
    }
}
