package org.jokimax.studentmanagement.util;

import javafx.scene.Scene;
import javafx.scene.layout.HBox;

import java.io.IOException;

/**
 * Sąsaja objektams, kurie gali būti atvaizduojami UI.
 */
public interface Renderable {

    /**
     * Sukuria ir grąžina HBox tipo kortelės vaizdą.
     *
     * @return UI kortelė
     */
    HBox renderCard();

    /**
     * Sukuria ir grąžina sceną, skirtą detalesniam objekto atvaizdavimui.
     *
     * @return scena
     * @throws IOException jei nepavyksta įkelti FXML
     */
    Scene renderScene() throws IOException;
}

