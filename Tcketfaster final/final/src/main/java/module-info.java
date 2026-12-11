module com.mycompany.conciertos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jbcrypt;

    opens com.mycompany.conciertos to javafx.fxml;
    opens com.mycompany.conciertos.controller to javafx.fxml;
    exports com.mycompany.conciertos;
}
