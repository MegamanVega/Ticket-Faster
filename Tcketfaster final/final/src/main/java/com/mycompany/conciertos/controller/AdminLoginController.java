package com.mycompany.conciertos.controller;

import com.mycompany.conciertos.dao.UsuarioDAO;
import com.mycompany.conciertos.modelo.Administrador;
import com.mycompany.conciertos.util.*;
import javafx.fxml.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AdminLoginController {
    @FXML private TextField txtNumero;
    @FXML private PasswordField txtContrasena;
    @FXML private Label lblMensaje;

    @FXML
    private void iniciarSesion() {
        try {
            if (txtNumero.getText().isBlank() || txtContrasena.getText().isBlank()) {
                Dialogos.error("Datos incompletos", "Escribe tu número de trabajador y contraseña.");
                return;
            }
            Administrador a = new UsuarioDAO().loginAdmin(txtNumero.getText().trim(), txtContrasena.getText());
            if (a == null) {
                Dialogos.error("Acceso denegado", "El número de trabajador o la contraseña son incorrectos.");
                return;
            }
            Stage s = (Stage) lblMensaje.getScene().getWindow();
            double w = Math.max(1040, s.getScene().getWidth());
            double h = Math.max(760, s.getScene().getHeight());
            FXMLLoader f = new FXMLLoader(getClass().getResource("/com/mycompany/conciertos/vista/admin.fxml"));
            Scene sc = new Scene(f.load(), w, h);
            f.<AdminController>getController().setAdministrador(a);
            Estilo.aplicar(sc);
            s.setScene(sc);
            s.setTitle("Administración de eventos");
        } catch (Exception ex) {
            Dialogos.error("Error de acceso", ex.getMessage());
        }
    }

    @FXML
    private void volver() throws Exception {
        Stage s = (Stage) lblMensaje.getScene().getWindow();
        Scene sc = new Scene(FXMLLoader.load(getClass().getResource("/com/mycompany/conciertos/vista/inicio.fxml")),
                s.getScene().getWidth(), s.getScene().getHeight());
        Estilo.aplicar(sc);
        s.setScene(sc);
        s.setTitle("Sistema de Conciertos");
    }
}
