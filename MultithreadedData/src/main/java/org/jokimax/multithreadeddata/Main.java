package org.jokimax.multithreadeddata;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * @author Jonas Žilys Inf grp 2 pogrp 2
 * Pagrindinė JavaFX programos klasė.
 */
public class Main extends Application {

    /**
     * Paleidžia JavaFX aplikaciją.
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1920, 1080);

        stage.setTitle("Multithreaded data loading");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Programos įėjimo taškas.
     */
    public static void main(String[] args) {
        launch();
    }
}
