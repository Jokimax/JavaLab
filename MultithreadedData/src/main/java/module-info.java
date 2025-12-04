module org.jokimax.multithreadeddata {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.jokimax.multithreadeddata to javafx.fxml;
    exports org.jokimax.multithreadeddata;
}