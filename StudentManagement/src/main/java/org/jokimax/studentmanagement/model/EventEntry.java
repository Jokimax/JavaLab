package org.jokimax.studentmanagement.model;

import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jokimax.studentmanagement.util.Filterable;
import org.jokimax.studentmanagement.util.Renderable;
import org.jokimax.studentmanagement.util.filter.EventEntryFilter;

/**
 * Renginio įrašas, susietas su konkrečiu studentu ir renginiu.
 */
public class EventEntry implements Filterable<EventEntryFilter>, Renderable {
    private int id;
    private Event event;
    private Student student;
    private boolean attended = false;

    public EventEntry(int id, Event event, Student student) {
        this.id = id;
        this.event = event;
        this.student = student;
    }

    /** {@inheritDoc} */
    @Override
    public HBox renderCard() {
        HBox card = new HBox(10);
        card.setStyle("""
            -fx-background-color: white;
            -fx-border-color: #ccc;
            -fx-border-radius: 5;
            -fx-background-radius: 5;
            -fx-padding: 10;
        """);

        VBox info = new VBox(5);

        Label idLabel = new Label("Entry ID: " + id);
        idLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #777;");

        Label eventNameLabel = new Label("Event: " +
                (event != null ? event.getName() : "Unknown"));
        eventNameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13;");

        Label eventDescriptionLabel = new Label(event != null && event.getDescription() != null
                ? event.getDescription()
                : "No event description");
        eventDescriptionLabel.setStyle("-fx-text-fill: #555;");

        Label studentLabel = new Label("Student: " +
                (student != null ? student.getName() : "Unknown"));
        studentLabel.setStyle("-fx-text-fill: #555;");

        info.getChildren().addAll(eventNameLabel, eventDescriptionLabel, studentLabel, idLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        CheckBox attendanceCheck = new CheckBox("Attended");
        attendanceCheck.setSelected(attended);
        attendanceCheck.setOnAction(e -> attended = attendanceCheck.isSelected());

        card.getChildren().addAll(info, spacer, attendanceCheck);
        return card;
    }

    /** {@inheritDoc} */
    @Override
    public Scene renderScene() {
        return null;
    }

    /** {@inheritDoc} */
    @Override
    public boolean filter(EventEntryFilter filter) {
        if (id < filter.getMinId()) return false;
        if (id > filter.getMaxId()) return false;
        if (!filter.getNameFilter().isEmpty() && !event.getName().toLowerCase().contains(filter.getNameFilter().toLowerCase())) return false;
        if (filter.getGroup() != null && !event.getGroup().equals(filter.getGroup())) return false;
        if (filter.getStudent() != null && !student.equals(filter.getStudent())) return false;
        if (attended != filter.getAttended()) return false;
        return true;
    }

    public int getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public void setAttended(boolean attended) {
        this.attended = attended;
    }

    public boolean isAttended() {
        return attended;
    }
}
