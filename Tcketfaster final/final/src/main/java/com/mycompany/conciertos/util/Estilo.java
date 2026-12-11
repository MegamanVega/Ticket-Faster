package com.mycompany.conciertos.util;
import javafx.scene.Scene;
public final class Estilo { private Estilo(){} public static void aplicar(Scene scene){String css=Estilo.class.getResource("/com/mycompany/conciertos/vista/dark-glass.css").toExternalForm();if(!scene.getStylesheets().contains(css))scene.getStylesheets().add(css);scene.getRoot().getStyleClass().add("app-root");} }
