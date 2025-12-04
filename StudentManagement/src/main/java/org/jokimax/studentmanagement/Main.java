package org.jokimax.studentmanagement;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jokimax.studentmanagement.factory.GroupFactory;
import org.jokimax.studentmanagement.factory.StudentFactory;
import org.jokimax.studentmanagement.model.Event;
import org.jokimax.studentmanagement.model.Group;
import org.jokimax.studentmanagement.model.Student;
import org.jokimax.studentmanagement.singleton.App;
import org.jokimax.studentmanagement.singleton.SceneManager;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Programos įėjimo klasė, studentų registracijos sistemą
 *
 * @author
 *   Jonas Žilys INF 2 grupė
 */
public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        App app = App.getInstance();
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.setMainStage(stage);
        stage.setTitle("Student Management");
        sceneManager.loadMainScene();
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}