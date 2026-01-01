module oi.hamadeni.tp4_javafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens oi.hamadeni.tp4_javafx to javafx.fxml;
    opens oi.hamadeni.tp4_javafx.View to javafx.fxml;
    opens oi.hamadeni.tp4_javafx.Model to javafx.base;

    exports oi.hamadeni.tp4_javafx;
    exports oi.hamadeni.tp4_javafx.Controller;
    opens oi.hamadeni.tp4_javafx.Controller to javafx.fxml;
}