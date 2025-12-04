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
import org.jokimax.studentmanagement.controller.StudentController;
import org.jokimax.studentmanagement.singleton.SceneManager;
import org.jokimax.studentmanagement.util.Filterable;
import org.jokimax.studentmanagement.util.Renderable;
import org.jokimax.studentmanagement.util.filter.StudentFilter;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Studentų modelio klasė, sauganti studento informaciją, grupes ir renginių įrašus.
 */
public class Student implements Filterable<StudentFilter>, Renderable {
    private int id;
    private String name;

    private ArrayList<Group> groups = new ArrayList<>();
    private ArrayList<EventEntry> events = new ArrayList<>();

    public Student(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Prideda studentui renginio įrašą.
     *
     * @param entry renginio įrašas
     */
    public void addEvent(EventEntry entry) {
        events.add(entry);
    }

    /**
     * Pašalina renginio įrašą iš studento.
     *
     * @param entry renginio įrašas
     */
    public void removeEvent(EventEntry entry) {
        events.remove(entry);
    }

    /**
     * Prideda studentą į grupę.
     *
     * @param group grupė
     */
    public void addGroup(Group group) {
        groups.add(group);
    }

    /**
     * Pašalina studentą iš grupės.
     *
     * @param group grupė
     */
    public void removeGroup(Group group) {
        group.removeStudent(this);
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
        Label idLabel = new Label("ID: " + id);
        idLabel.setStyle("-fx-text-fill: #555;");
        info.getChildren().addAll(nameLabel, idLabel);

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
            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("student-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            StudentController controller = fxmlLoader.getController();
            controller.setStudent(this);
            return scene;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean filter(StudentFilter filter) {
        if (id < filter.getMinId()) return false;
        if (id > filter.getMaxId()) return false;
        if (!filter.getNameFilter().isEmpty() && !name.toLowerCase().contains(filter.getNameFilter().toLowerCase())) return false;
        if (filter.getGroup() != null && !groups.contains(filter.getGroup())) return false;
        return true;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ArrayList<EventEntry> getEvents() {
        return events;
    }

    public ArrayList<Group> getGroups() {
        return groups;
    }

    public void setName(String name) {
        this.name = name;
    }
}
