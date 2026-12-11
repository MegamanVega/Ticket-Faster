package com.mycompany.conciertos.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import java.io.IOException;

public class InicioController {
    @FXML private void abrirCliente(ActionEvent e) throws IOException {
        abrir(e, "/com/mycompany/conciertos/vista/cliente-login.fxml", "Acceso de cliente");
    }

    @FXML private void abrirAdmin(ActionEvent e) throws IOException {
        abrir(e, "/com/mycompany/conciertos/vista/admin-login.fxml", "Acceso de administrador");
    }

    private void abrir(ActionEvent e, String ruta, String titulo) throws IOException {
        Stage s = (Stage) ((Node) e.getSource()).getScene().getWindow();
        double w = s.getScene().getWidth();
        double h = s.getScene().getHeight();
        Scene sc = new Scene(FXMLLoader.load(getClass().getResource(ruta)), w, h);
        com.mycompany.conciertos.util.Estilo.aplicar(sc);
        s.setScene(sc);
        s.setTitle(titulo);
    }
}
