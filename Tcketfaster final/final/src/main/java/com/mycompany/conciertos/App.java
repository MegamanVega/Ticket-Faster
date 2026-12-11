package com.mycompany.conciertos;

import com.mycompany.conciertos.dao.BaseDatos;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        BaseDatos.inicializar();
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/mycompany/conciertos/vista/inicio.fxml"));
        Scene scene = new Scene(loader.load(), 1020, 720);
        stage.setTitle("Sistema de Conciertos");
        com.mycompany.conciertos.util.Estilo.aplicar(scene);
        stage.setScene(scene);
        stage.setMinWidth(760);
        stage.setMinHeight(560);
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}
