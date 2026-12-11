package com.mycompany.conciertos.controller;

import com.mycompany.conciertos.dao.UsuarioDAO;
import com.mycompany.conciertos.modelo.Cliente;
import com.mycompany.conciertos.util.*;
import javafx.fxml.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.SQLException;

public class ClienteLoginController {
    @FXML private VBox boxLogin, boxRegistro;
    @FXML private TextField txtUsuario, txtNombreRegistro, txtUsuarioRegistro;
    @FXML private PasswordField txtContrasena, txtContrasenaRegistro;
    private final UsuarioDAO dao = new UsuarioDAO();

    @FXML
    private void mostrarRegistro() {
        boxLogin.setVisible(false);
        boxLogin.setManaged(false);
        boxRegistro.setVisible(true);
        boxRegistro.setManaged(true);
    }

    @FXML
    private void mostrarLogin() {
        boxRegistro.setVisible(false);
        boxRegistro.setManaged(false);
        boxLogin.setVisible(true);
        boxLogin.setManaged(true);
    }

    @FXML
    private void iniciarSesion() {
        try {
            String u = txtUsuario.getText().trim(), p = txtContrasena.getText();
            if (u.isBlank() || p.isBlank()) {
                Dialogos.error("Datos incompletos", "Escribe tu usuario y contraseña.");
                return;
            }
            Cliente c = dao.loginCliente(u, p);
            if (c == null) {
                Dialogos.error("No se pudo iniciar sesión", "El usuario o la contraseña son incorrectos.");
                return;
            }
            Stage s = (Stage) boxLogin.getScene().getWindow();
            double w = Math.max(1020, s.getScene().getWidth());
            double h = Math.max(760, s.getScene().getHeight());
            FXMLLoader f = new FXMLLoader(getClass().getResource("/com/mycompany/conciertos/vista/cliente.fxml"));
            Scene sc = new Scene(f.load(), w, h);
            f.<ClienteController>getController().setCliente(c);
            Estilo.aplicar(sc);
            s.setScene(sc);
            s.setTitle("Cartelera · Área del cliente");
        } catch (Exception ex) {
            Dialogos.error("Error de acceso", ex.getMessage());
        }
    }

    @FXML
    private void registrar() {
        try {
            String n = txtNombreRegistro.getText().trim(), u = txtUsuarioRegistro.getText().trim(), p = txtContrasenaRegistro.getText();
            if (n.isBlank() || u.isBlank() || p.isBlank()) {
                Dialogos.error("Datos incompletos", "Todos los campos del registro son obligatorios.");
                return;
            }
            if (n.length() < 3 || u.length() < 4 || p.length() < 8) {
                Dialogos.error("No se puede registrar", "Usa un nombre de al menos 3 caracteres, usuario de 4 y contraseña de 8 caracteres.");
                return;
            }
            dao.registrar(n, u, p);
            Dialogos.info("Cuenta creada", "Tu registro fue exitoso. Ahora puedes iniciar sesión.");
            txtUsuario.setText(u);
            txtContrasena.clear();
            txtNombreRegistro.clear();
            txtUsuarioRegistro.clear();
            txtContrasenaRegistro.clear();
            mostrarLogin();
        } catch (SQLException ex) {
            Dialogos.error("No se pudo registrar", "El nombre de usuario ya existe o ocurrió un problema al guardar la cuenta.");
        }
    }

    @FXML
    private void volver() throws Exception {
        Stage s = (Stage) boxLogin.getScene().getWindow();
        Scene sc = new Scene(FXMLLoader.load(getClass().getResource("/com/mycompany/conciertos/vista/inicio.fxml")),
                s.getScene().getWidth(), s.getScene().getHeight());
        Estilo.aplicar(sc);
        s.setScene(sc);
        s.setTitle("Sistema de Conciertos");
    }
}
