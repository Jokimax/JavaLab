package org.jokimax.studentmanagement.model;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jokimax.studentmanagement.Main;
import org.jokimax.studentmanagement.controller.EventController;
import org.jokimax.studentmanagement.singleton.SceneManager;
import org.jokimax.studentmanagement.util.Filterable;
import org.jokimax.studentmanagement.util.Renderable;
import org.jokimax.studentmanagement.util.filter.EventFilter;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Renginio modelio klasė, susieta su grupe ir turinti renginių įrašus.
 */
public class Event implements Filterable<EventFilter>, Renderable {
    private int id;
    private String name;
    private String description;
    private Group group;
    private LocalDate date;
    private boolean happened = false;

    private ArrayList<EventEntry> eventEntries = new ArrayList<>();

    public Event(int id, String name, String description, Group group, LocalDate date) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.group = group;
        this.date = date;
    }

    /**
     * Prideda įrašą prie renginio.
     *
     * @param entry renginio įrašas
     */
    public void addEventEntry(EventEntry entry) {
        eventEntries.add(entry);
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

        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        Label dateLabel = new Label("Date: " + (date != null
                ? date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
                : "N/A"));
        dateLabel.setStyle("-fx-text-fill: #555;");

        Label descLabel = new Label(description != null && !description.isEmpty()
                ? description
                : "No description provided");
        descLabel.setStyle("-fx-text-fill: #666;");

        Label groupLabel = new Label("Group: " + (group != null ? group.getName() : "None"));
        groupLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #777;");

        Label statusLabel = new Label(happened ? "Status: Completed" : "Status: Upcoming");
        statusLabel.setStyle(happened
                ? "-fx-text-fill: green; -fx-font-weight: bold;"
                : "-fx-text-fill: orange; -fx-font-weight: bold;");

        info.getChildren().addAll(nameLabel, dateLabel, descLabel, groupLabel, statusLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button detailsButton = new Button("Details");
        SceneManager sceneManager = SceneManager.getInstance();
        detailsButton.setOnAction(e -> {
            try {
                sceneManager.loadRenderablePage(this);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

        card.getChildren().addAll(info, spacer, detailsButton);
        return card;
    }

    /** {@inheritDoc} */
    @Override
    public Scene renderScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("event-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            EventController controller = fxmlLoader.getController();
            controller.setEvent(this);
            return scene;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean filter(EventFilter filter) {
        if (id < filter.getMinId()) return false;
        if (id > filter.getMaxId()) return false;
        if (!filter.getNameFilter().isEmpty() && !name.toLowerCase().contains(filter.getNameFilter().toLowerCase())) return false;
        if (filter.getGroup() != null && !group.equals(filter.getGroup())) return false;
        if (filter.getStudent() != null) {
            boolean foundStudent = false;
            for (EventEntry eventEntry : eventEntries) {
                if (eventEntry.getStudent().equals(filter.getStudent())) {
                    foundStudent = true;
                    break;
                }
            }
            if (!foundStudent) return false;
        }
        if (filter.getStartDate() != null && date.isBefore(filter.getStartDate())) return false;
        if (filter.getEndDate() != null && date.isAfter(filter.getEndDate())) return false;
        if (happened != filter.getHappened()) return false;
        return true;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Group getGroup() {
        return group;
    }

    public ArrayList<EventEntry> getEventEntries() {
        return eventEntries;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setHappened(boolean happened) {
        this.happened = happened;
    }

    public LocalDate getDate() {
        return date;
    }

    public boolean isHappened() {
        return happened;
    }
}
