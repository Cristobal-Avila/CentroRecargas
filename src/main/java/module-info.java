module com.example.centrorecargas {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.example.centrorecargas to javafx.fxml;
    opens com.example.centrorecargas.controller to javafx.fxml;
    opens com.example.centrorecargas.clases to javafx.base;

    exports com.example.centrorecargas;
    exports com.example.centrorecargas.controller;
}