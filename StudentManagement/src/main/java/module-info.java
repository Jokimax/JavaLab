module org.jokimax.studentmanagement {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.compiler;
    requires com.opencsv;
    requires org.apache.poi.poi;
    requires org.apache.poi.ooxml;
    requires org.apache.pdfbox;

    exports org.jokimax.studentmanagement;
    opens org.jokimax.studentmanagement.controller to javafx.fxml;
}