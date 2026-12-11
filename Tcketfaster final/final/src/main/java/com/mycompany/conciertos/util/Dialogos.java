package com.mycompany.conciertos.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.stage.Window;

public final class Dialogos {
    private Dialogos() {}

    public static void error(String titulo, String mensaje) {
        mostrar(Alert.AlertType.ERROR, titulo, mensaje);
    }

    public static void info(String titulo, String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, titulo, mensaje);
    }

    public static boolean confirmar(String titulo, String mensaje) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        a.setTitle(titulo);
        a.setHeaderText(null);
        estilizar(a);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    public static void estilizar(Dialog<?> dialog) {
        var res = Dialogos.class.getResource("/com/mycompany/conciertos/vista/dark-glass.css");
        if (res != null) {
            String css = res.toExternalForm();
            if (!dialog.getDialogPane().getStylesheets().contains(css)) {
                dialog.getDialogPane().getStylesheets().add(css);
            }
        }
        if (!dialog.getDialogPane().getStyleClass().contains("dialog-glass")) {
            dialog.getDialogPane().getStyleClass().add("dialog-glass");
        }
    }

    public static void estilizar(Dialog<?> dialog, Window owner) {
        if (owner != null) {
            dialog.initOwner(owner);
        }
        estilizar(dialog);
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(mensaje);
        estilizar(a);
        a.showAndWait();
    }
}
