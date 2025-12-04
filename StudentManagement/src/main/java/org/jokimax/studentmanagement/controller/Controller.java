package org.jokimax.studentmanagement.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.jokimax.studentmanagement.enums.SelectedTable;
import org.jokimax.studentmanagement.model.*;
import org.jokimax.studentmanagement.singleton.App;
import org.jokimax.studentmanagement.singleton.SceneManager;
import org.jokimax.studentmanagement.util.Renderable;
import org.jokimax.studentmanagement.util.filter.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Bazinė valdiklio klasė, atsakinga už elementų atvaizdavimą, filtravimą,
 * navigaciją ir bendrą sąveiką tarp UI ir duomenų šaltinių.
 */
public abstract class Controller {
    /** Centrinių kortelių konteineris. */
    @FXML
    protected VBox centerVBox;

    /** Filtrų panelės konteineris. */
    @FXML
    protected VBox filterVBox;

    /** Mygtukas grįžti į pagrindinį langą. */
    @FXML
    protected Button homeButton;

    /** Mygtukas grįžti į ankstesnį langą. */
    @FXML
    protected Button backButton;

    /** Scenų valdymo singletonas. */
    protected SceneManager sceneManager;

    /** Pagrindinė aplikacijos būsena. */
    protected App app;

    /** Šiuo metu pasirinkta lentelė. */
    protected SelectedTable selectedTable;

    // Filtrų valdikliai
    protected CheckBox attendedCheckBox;
    protected TextField minIdField, maxIdField, nameField;
    protected ComboBox<Group> groupComboBox;
    protected ComboBox<Student> studentComboBox;
    protected DatePicker startDatePicker, endDatePicker;
    protected CheckBox happenedCheckBox;

    /**
     * Pradinė FX inicializacija.
     */
    @FXML
    protected void initialize() {
        app = App.getInstance();
        sceneManager = SceneManager.getInstance();
    }

    /**
     * Atvaizduoja pateiktų objektų sąrašą kartu su antrašte ir papildomais elementais.
     *
     * @param items     objektų sąrašas, kurie įgyvendina Renderable
     * @param titleText antraštė
     */
    private void render(ArrayList<? extends Renderable> items, String titleText) {
        centerVBox.getChildren().clear();
        renderObject();

        Label title = new Label(titleText);
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        centerVBox.getChildren().add(title);

        for (Renderable r : items) {
            HBox card = r.renderCard();

            Button deleteButton = createDeleteButton(r);

            if (selectedTable != SelectedTable.EVENT_ENTRIES)
                card.getChildren().add(deleteButton);

            centerVBox.getChildren().add(card);
        }

        renderAddButton();
    }

    /** Parodo visų studentų sąrašą. */
    @FXML
    protected void showStudents() {
        selectedTable = SelectedTable.STUDENTS;
        renderFilterPanel();
        renderStudents(studentSource());
    }

    /** Parodo visų grupių sąrašą. */
    @FXML
    protected void showGroups() {
        selectedTable = SelectedTable.GROUPS;
        renderFilterPanel();
        renderGroups(groupSource());
    }

    /** Parodo visus renginius. */
    @FXML
    protected void showEvents() {
        selectedTable = SelectedTable.EVENTS;
        renderFilterPanel();
        renderEvents(eventSource());
    }

    /** Parodo visus renginių įrašus. */
    @FXML
    protected void showEventEntries() {
        selectedTable = SelectedTable.EVENT_ENTRIES;
        renderFilterPanel();
        renderEvents(eventEntrySource());
    }

    private void renderStudents(ArrayList<? extends Renderable> list) {
        render(list, "Students");
    }

    private void renderGroups(ArrayList<? extends Renderable> list) {
        render(list, "Groups");
    }

    private void renderEvents(ArrayList<? extends Renderable> list) {
        render(list, "Events");
    }

    /**
     * Pritaiko filtrus studentams.
     */
    protected void filterStudents() {
        ArrayList<Student> students = getFilteredStudents();
        renderStudents(students);
    }

    /**
     * Pritaiko filtrus grupėms.
     */
    protected void filterGroups() {
        ArrayList<Group> groups = getFilteredGroups();
        renderGroups(groups);
    }

    /**
     * Pritaiko filtrus renginiams.
     */
    protected void filterEvents() {
        ArrayList<Event> events = getFilteredEvents();
        renderEvents(events);
    }

    /**
     * Pritaiko filtrus renginių įrašams.
     */
    protected void filterEventEntries() {
        ArrayList<EventEntry> entries = getFilteredEventEntries();
        renderEvents(entries);
    }

    /**
     * Filtruoja studentus pagal pateiktas reikšmes.
     */
    protected ArrayList<Student> getFilteredStudents() {
        int minId = parseOrDefault(minIdField.getText(), Integer.MIN_VALUE);
        int maxId = parseOrDefault(maxIdField.getText(), Integer.MAX_VALUE);
        String name = nameField.getText().trim();
        Group group = groupComboBox != null ? groupComboBox.getValue() : null;

        StudentFilter filter = new StudentFilter(minId, maxId, name, group);
        ArrayList<Student> filtered = new ArrayList<>();

        for (Student s : studentSource()) {
            if (s.filter(filter)) filtered.add(s);
        }
        return filtered;
    }

    /**
     * Filtruoja grupes pagal nustatytus kriterijus.
     */
    protected ArrayList<Group> getFilteredGroups() {
        int minId = parseOrDefault(minIdField.getText(), Integer.MIN_VALUE);
        int maxId = parseOrDefault(maxIdField.getText(), Integer.MAX_VALUE);
        String name = nameField.getText().trim();
        Student student = studentComboBox != null ? studentComboBox.getValue() : null;

        GroupFilter filter = new GroupFilter(minId, maxId, name, student);
        ArrayList<Group> filtered = new ArrayList<>();

        for (Group g : groupSource()) {
            if (g.filter(filter)) filtered.add(g);
        }
        return filtered;
    }

    /**
     * Filtruoja renginius pagal filtrą.
     */
    protected ArrayList<Event> getFilteredEvents() {
        int minId = parseOrDefault(minIdField.getText(), Integer.MIN_VALUE);
        int maxId = parseOrDefault(maxIdField.getText(), Integer.MAX_VALUE);
        String name = nameField.getText().trim();
        Student student = studentComboBox != null ? studentComboBox.getValue() : null;
        Group group = groupComboBox != null ? groupComboBox.getValue() : null;
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        boolean happened = happenedCheckBox.isSelected();

        EventFilter filter = new EventFilter(minId, maxId, name, group, student, start, end, happened);

        ArrayList<Event> filtered = new ArrayList<>();
        for (Event e : eventSource()) {
            if (e.filter(filter)) filtered.add(e);
        }
        return filtered;
    }

    /**
     * Filtruoja renginių įrašus.
     */
    protected ArrayList<EventEntry> getFilteredEventEntries() {
        int minId = parseOrDefault(minIdField.getText(), Integer.MIN_VALUE);
        int maxId = parseOrDefault(maxIdField.getText(), Integer.MAX_VALUE);
        String name = nameField != null ? nameField.getText().trim() : null;
        Student student = studentComboBox != null ? studentComboBox.getValue() : null;
        Group group = groupComboBox != null ? groupComboBox.getValue() : null;
        boolean attended = attendedCheckBox.isSelected();

        EventEntryFilter filter = new EventEntryFilter(minId, maxId, name, group, student, attended);
        ArrayList<EventEntry> filtered = new ArrayList<>();

        for (EventEntry entry : eventEntrySource()) {
            if (entry.filter(filter)) filtered.add(entry);
        }
        return filtered;
    }

    /** Duomenų šaltinis - studentai. Pakeičiamas vaikų klasėse. */
    protected ArrayList<Student> studentSource() { return null; }

    /** Duomenų šaltinis - grupės. */
    protected ArrayList<Group> groupSource() { return null; }

    /** Duomenų šaltinis - renginiai. */
    protected ArrayList<Event> eventSource() { return null; }

    /** Duomenų šaltinis - renginių įrašai. */
    protected ArrayList<EventEntry> eventEntrySource() { return null; }

    /** Pašalina studentą - realizuojama vaikų klasėse. */
    protected void removeStudent(Student student) {}

    /** Pašalina grupę. */
    protected void removeGroup(Group group) {}

    /** Pašalina renginį. */
    protected void removeEvent(Event event) {}

    /** Atvaizduoja mygtuką objektui pridėti. */
    protected abstract void renderAddButton();

    /** Atvaizduoja filtrų panelę. */
    protected abstract void renderFilterPanel();

    /** Atvaizduoja pagrindinę objekto informaciją. */
    protected abstract void renderObject();

    /** Atidaro pridėjimo langą. */
    protected abstract void renderAddPopup();

    /**
     * Sukuria filtrų taikymo mygtuką.
     */
    protected Button createApplyButton(Runnable action) {
        Button button = new Button("Apply Filter");
        button.setStyle("-fx-background-color: #2E86C1; -fx-text-fill: white;");
        button.setOnAction(e -> action.run());
        return button;
    }

    /**
     * Sukuria kortelę su "+" mygtuku naujam objektui pridėti.
     */
    protected HBox createAddButtonCard() {
        HBox card = new HBox();
        card.setAlignment(javafx.geometry.Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-background-color: #d9eaf7; -fx-border-color: #b3cde0; -fx-border-radius: 5; -fx-background-radius: 5;");

        Button addButton = new Button("+");
        addButton.setPrefHeight(50);
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setStyle("""
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-background-color: #2E86C1;
            -fx-text-fill: white;
            -fx-background-radius: 8;
            -fx-border-radius: 8;
            -fx-cursor: hand;
        """);
        addButton.setOnAction(e -> renderAddPopup());
        HBox.setHgrow(addButton, Priority.ALWAYS);
        card.getChildren().add(addButton);
        return card;
    }

    /**
     * Sukuria šalinimo mygtuką kortelėms.
     */
    private Button createDeleteButton(Renderable r) {
        Button deleteButton = new Button("Delete");
        deleteButton.setStyle("-fx-background-color: #C12E2E; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> {

            if (selectedTable == SelectedTable.STUDENTS) {
                removeStudent((Student) r);
                showStudents();

            } else if (selectedTable == SelectedTable.GROUPS) {
                removeGroup((Group) r);
                showGroups();

            } else if (selectedTable == SelectedTable.EVENTS) {
                removeEvent((Event) r);
                showEvents();
            }
        });
        return deleteButton;
    }

    /**
     * Sukuria navigacijos mygtukų logiką.
     */
    protected void createNavbar() {
        homeButton.setOnAction(e -> {
            try {
                sceneManager.loadMainScene();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

        backButton.setOnAction(e -> {
            try {
                sceneManager.closeRenderablePage();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
    }

    /**
     * Bando nuskaityti skaičių, arba grąžina numatytąją reikšmę.
     */
    protected int parseOrDefault(String text, int def) {
        try {
            return Integer.parseInt(text);
        } catch (Exception e) {
            return def;
        }
    }
}
