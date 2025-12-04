package org.jokimax.studentmanagement.singleton;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jokimax.studentmanagement.Main;
import org.jokimax.studentmanagement.util.Renderable;

import java.io.IOException;
import java.util.LinkedList;

public class SceneManager {
    private static SceneManager instance;

    private Stage mainStage;

    private LinkedList<Renderable> pageSceneOrder = new LinkedList<>();

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    public void loadMainScene() throws IOException {
        pageSceneOrder.clear();
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        mainStage.setScene(scene);
    }

    public void loadRenderablePage(Renderable newPage) throws IOException {
        pageSceneOrder.addFirst(newPage);
        Scene scene = newPage.renderScene();
        mainStage.setScene(scene);
    }

    public void closeRenderablePage() throws IOException {
        pageSceneOrder.removeFirst();
        if (pageSceneOrder.isEmpty()) {
            loadMainScene();
        } else {
            Scene scene = pageSceneOrder.getFirst().renderScene();
            mainStage.setScene(scene);
        }
    }

    public void setMainStage(Stage stage) {
        this.mainStage = stage;
    }
}
