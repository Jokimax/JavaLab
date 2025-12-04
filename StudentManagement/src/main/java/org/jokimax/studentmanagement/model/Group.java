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
import org.jokimax.studentmanagement.controller.GroupController;
import org.jokimax.studentmanagement.factory.EventEntryFactory;
import org.jokimax.studentmanagement.singleton.SceneManager;
import org.jokimax.studentmanagement.util.Filterable;
import org.jokimax.studentmanagement.util.Renderable;
import org.jokimax.studentmanagement.util.filter.GroupFilter;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Abstrakti grupės klasė, kuriai gali priklausyti studentai ir renginiai.
 */
public abstract class Group implements Filterable<GroupFilter>, Renderable {
    private int id;
    protected String name;
    protected String description;

    protected ArrayList<Event> events = new ArrayList<>();
    protected ArrayList<Student> students = new ArrayList<>();

    public Group(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    /**
     * Prideda studentą į grupę ir automatiškai sukuria renginio įrašus.
     *
     * @param student studentas
     */
    public void addStudent(Student student) {
        students.add(student);
        student.addGroup(this);
        for (Event event : events) {
            EventEntryFactory.createEventEntry(event, student);
        }
    }

    /**
     * Prideda renginį prie grupės.
     *
     * @param event renginys
     */
    public void addEvent(Event event) {
        events.add(event);
    }

    /**
     * Pašalina studentą iš grupės kartu su jo renginių įrašais.
     *
     * @param student studentas
     */
    public void removeStudent(Student student) {
        students.remove(student);
        student.getGroups().remove(this);
        for (Event event : events) {
            for (EventEntry entry : event.getEventEntries()) {
                if (entry.getStudent().equals(student)) {
                    event.getEventEntries().remove(entry);
                    break;
                }
            }
        }
    }

    /**
     * Pašalina renginį iš grupės ir jo įrašus.
     *
     * @param event renginys
     */
    public void removeEvent(Event event) {
        events.remove(event);
        for (EventEntry entry : event.getEventEntries()) {
            entry.getStudent().removeEvent(entry);
        }
    }

    /**
     * Grąžina grupės tipą.
     *
     * @return grupės tipas
     */
    public abstract String getType();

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
        idLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #777;");

        Label descriptionLabel = new Label(description);
        descriptionLabel.setStyle("-fx-text-fill: #555;");

        Label typeLabel = new Label("Type: " + getType());
        typeLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #777;");

        info.getChildren().addAll(nameLabel, idLabel, descriptionLabel, typeLabel);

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
            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("group-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            GroupController controller = fxmlLoader.getController();
            controller.setGroup(this);
            return scene;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean filter(GroupFilter filter) {
        if (id < filter.getMinId()) return false;
        if (id > filter.getMaxId()) return false;
        if (!filter.getNameFilter().isEmpty() && !name.toLowerCase().contains(filter.getNameFilter().toLowerCase())) return false;
        if (filter.getStudent() != null && !students.contains(filter.getStudent())) return false;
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

    public ArrayList<Event> getEvents() {
        return events;
    }

    public ArrayList<Student> getStudents() {
        return students;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
