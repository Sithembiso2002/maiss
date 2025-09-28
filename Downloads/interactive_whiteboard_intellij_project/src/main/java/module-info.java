module com.whiteboard {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.media;
    requires javafx.swing;
    exports com.whiteboard;
    opens com.whiteboard to javafx.fxml;
}


