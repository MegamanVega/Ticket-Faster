package com.mycompany.conciertos.controller;

import com.mycompany.conciertos.dao.*;
import com.mycompany.conciertos.modelo.*;
import com.mycompany.conciertos.util.*;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

public class ClienteController {
    @FXML private Label lblBienvenida, lblMensaje, lblTotal;
    @FXML private Label lblBannerEtiqueta, lblBannerTitulo, lblBannerDescripcion, lblBannerPill, lblBannerConteo;
    @FXML private HBox bannerCategoria;
    @FXML private ComboBox<String> cmbCategoria, cmbMetodoPago;
    @FXML private TilePane contenedorEventos;
    @FXML private ListView<Compra> listaCompras;
    @FXML private ComboBox<TipoBoleto> cmbTipoBoleto;
    @FXML private Spinner<Integer> spCantidad;

    private Cliente cliente;
    private Concierto eventoSeleccionado;
    private HBox tarjetaSeleccionada;
    private final ConciertoDAO conciertos = new ConciertoDAO();
    private final CompraDAO compras = new CompraDAO();
    private final TipoBoletoDAO tiposDAO = new TipoBoletoDAO();

    @FXML
    private void initialize() {
        cmbCategoria.setItems(FXCollections.observableArrayList("Deportes", "Teatro", "Conciertos"));
        cmbCategoria.setValue("Conciertos");
        cmbCategoria.setOnAction(e -> actualizarEventos());

        cmbMetodoPago.setItems(FXCollections.observableArrayList(
                "Tarjeta de crédito", "Tarjeta de débito", "Transferencia bancaria", "Efectivo"
        ));
        cmbMetodoPago.getSelectionModel().selectFirst();
        cmbTipoBoleto.setOnAction(e -> actualizarTotal());
        actualizarBanner(0);
    }

    public void setCliente(Cliente c) {
        cliente = c;
        lblBienvenida.setText("Hola, " + c.getNombre());
        spCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        spCantidad.valueProperty().addListener((o, a, b) -> actualizarTotal());
        actualizar();
    }

    @FXML
    private void actualizar() {
        actualizarEventos();
        if (cliente != null) {
            try {
                listaCompras.setItems(FXCollections.observableArrayList(compras.listar(cliente.getId())));
            } catch (Exception ex) {
                error("No se pudieron cargar tus tickets", ex);
            }
        }
    }

    private void actualizarEventos() {
        contenedorEventos.getChildren().clear();
        eventoSeleccionado = null;
        tarjetaSeleccionada = null;
        cmbTipoBoleto.getItems().clear();
        actualizarTotal();
        String categoria = cmbCategoria.getValue();
        if (categoria == null) {
            actualizarBanner(0);
            return;
        }
        try {
            List<Concierto> lista = conciertos.listar(true, categoria);
            for (Concierto e : lista) {
                contenedorEventos.getChildren().add(crearTarjeta(e));
            }
            actualizarBanner(lista.size());
        } catch (Exception ex) {
            actualizarBanner(0);
            error("No se pudo cargar la cartelera", ex);
        }
    }

    private void actualizarBanner(int totalEventos) {
        if (bannerCategoria == null) return;
        String cat = cmbCategoria == null || cmbCategoria.getValue() == null ? "Conciertos" : cmbCategoria.getValue();
        bannerCategoria.getStyleClass().removeAll("banner-conciertos", "banner-deportes", "banner-teatro");

        switch (cat) {
            case "Deportes":
                bannerCategoria.getStyleClass().add("banner-deportes");
                lblBannerEtiqueta.setText("CATEGORÍA ACTUAL · DEPORTES");
                lblBannerTitulo.setText("DEPORTES · VIVE LA EMOCIÓN");
                lblBannerDescripcion.setText("Encuentra partidos, finales y eventos deportivos en vivo");
                lblBannerPill.setText("DEPORTES");
                break;
            case "Teatro":
                bannerCategoria.getStyleClass().add("banner-teatro");
                lblBannerEtiqueta.setText("CATEGORÍA ACTUAL · TEATRO");
                lblBannerTitulo.setText("TEATRO · ARTES ESCÉNICAS");
                lblBannerDescripcion.setText("Descubre obras, musicales y funciones teatrales exclusivas");
                lblBannerPill.setText("TEATRO");
                break;
            default:
                bannerCategoria.getStyleClass().add("banner-conciertos");
                lblBannerEtiqueta.setText("CATEGORÍA ACTUAL · CONCIERTOS");
                lblBannerTitulo.setText("CONCIERTOS · MÚSICA EN VIVO");
                lblBannerDescripcion.setText("Explora giras, festivales y conciertos disponibles");
                lblBannerPill.setText("CONCIERTOS");
                break;
        }
        lblBannerConteo.setText(totalEventos == 1 ? "1 evento disponible" : totalEventos + " eventos disponibles");
    }

    private HBox crearTarjeta(Concierto e) {
        HBox card = new HBox(14);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("ticket-box");
        card.setPrefWidth(340);
        card.setMinWidth(270);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPadding(new Insets(12));

        ImageViewPoster poster = new ImageViewPoster(e.getImagen(), e.getCategoria());

        VBox textContainer = new VBox(5);
        textContainer.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(textContainer, Priority.ALWAYS);

        Label titulo = new Label(e.getNombre());
        titulo.getStyleClass().add("ticket-text");
        titulo.setWrapText(true);

        Label subtitulo = new Label(e.getArtista() + " · " + e.getFecha() + " · " + e.getLugar());
        subtitulo.getStyleClass().add("muted-text");
        subtitulo.setWrapText(true);

        String resumenBoletos;
        try {
            List<TipoBoleto> zonas = tiposDAO.listar(e.getId(), true);
            if (!zonas.isEmpty()) {
                resumenBoletos = zonas.stream()
                        .map(z -> z.getNombre() + " $" + String.format(Locale.US, "%.2f", z.getPrecio())
                                + " (" + z.getDisponibles() + " disp.)")
                        .collect(Collectors.joining(" · "));
            } else {
                resumenBoletos = "General · $" + String.format(Locale.US, "%.2f", e.getPrecio())
                        + " (" + e.getDisponibles() + " disp.)";
            }
        } catch (Exception ex) {
            resumenBoletos = "General · $" + String.format(Locale.US, "%.2f", e.getPrecio())
                    + " (" + e.getDisponibles() + " disp.)";
        }

        Label tipoBoletoLbl = new Label(resumenBoletos);
        tipoBoletoLbl.getStyleClass().add("accent-text");
        tipoBoletoLbl.setWrapText(true);

        textContainer.getChildren().addAll(titulo, subtitulo, tipoBoletoLbl);
        card.getChildren().addAll(poster.view, textContainer);
        card.setOnMouseClicked(ev -> seleccionarEvento(e, card));
        return card;
    }

    private static class ImageViewPoster {
        final javafx.scene.image.ImageView view = new javafx.scene.image.ImageView();

        ImageViewPoster(String path, String categoria) {
            view.setFitWidth(96);
            view.setFitHeight(96);
            view.setPreserveRatio(true);
            view.getStyleClass().add("poster-image");
            try {
                if (path != null && !path.isBlank() && new File(path).exists()) {
                    view.setImage(new Image(new File(path).toURI().toString()));
                } else {
                    String archivo = "Deportes".equals(categoria) ? "deportes.png"
                            : "Teatro".equals(categoria) ? "teatro.png" : "conciertos.png";
                    var stream = getClass().getResourceAsStream("/com/mycompany/conciertos/imagenes/" + archivo);
                    if (stream != null) {
                        view.setImage(new Image(stream));
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void seleccionarEvento(Concierto e, HBox card) {
        eventoSeleccionado = e;
        if (tarjetaSeleccionada != null) {
            tarjetaSeleccionada.getStyleClass().remove("ticket-box-selected");
        }
        tarjetaSeleccionada = card;
        if (!card.getStyleClass().contains("ticket-box-selected")) {
            card.getStyleClass().add("ticket-box-selected");
        }

        try {
            cmbTipoBoleto.setItems(FXCollections.observableArrayList(tiposDAO.listar(e.getId(), true)));
            if (!cmbTipoBoleto.getItems().isEmpty()) {
                cmbTipoBoleto.getSelectionModel().selectFirst();
            }
            actualizarTotal();
            lblMensaje.setText("Seleccionaste: " + e.getNombre() + ". Elige tu zona, cantidad y método de pago.");
        } catch (Exception ex) {
            error("No se pudieron consultar los boletos", ex);
        }
    }

    private void actualizarTotal() {
        TipoBoleto t = cmbTipoBoleto.getValue();
        int q = spCantidad == null || spCantidad.getValue() == null ? 1 : spCantidad.getValue();
        if (t == null) {
            lblTotal.setText("Selecciona un evento y una zona");
            return;
        }
        lblTotal.setText("Precio unitario: $" + String.format(Locale.US, "%.2f", t.getPrecio())
                + " · Total: $" + String.format(Locale.US, "%.2f", t.getPrecio() * q)
                + " · Disponibles: " + t.getDisponibles());
    }

    @FXML
    private void comprar() {
        if (eventoSeleccionado == null) {
            Dialogos.error("Falta seleccionar evento", "Haz clic sobre un evento de la cartelera antes de continuar.");
            return;
        }
        TipoBoleto tipo = cmbTipoBoleto.getValue();
        if (tipo == null) {
            Dialogos.error("Sin zonas disponibles", "Este evento no tiene tipos de boleto disponibles.");
            return;
        }
        int cantidad = spCantidad.getValue() == null ? 1 : spCantidad.getValue();
        if (cantidad > tipo.getDisponibles()) {
            Dialogos.error("Boletos insuficientes", "Solo quedan " + tipo.getDisponibles() + " boletos disponibles en la zona " + tipo.getNombre() + ".");
            return;
        }
        String metodoInicial = cmbMetodoPago.getValue() != null ? cmbMetodoPago.getValue() : "Tarjeta de crédito";
        double total = tipo.getPrecio() * cantidad;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Formulario de pago");
        dialog.setHeaderText(null);
        Window owner = lblMensaje != null && lblMensaje.getScene() != null ? lblMensaje.getScene().getWindow() : null;
        if (owner != null) {
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
        }

        VBox root = new VBox(14);
        root.setPadding(new Insets(18, 22, 12, 22));
        root.setPrefWidth(450);

        // Resumen de compra
        VBox resumenBox = new VBox(4);
        resumenBox.getStyleClass().add("glass-panel-small");
        Label lblTituloResumen = new Label("RESUMEN DE TU COMPRA");
        lblTituloResumen.getStyleClass().add("eyebrow");
        Label lblEventoResumen = new Label(eventoSeleccionado.getNombre() + " · " + eventoSeleccionado.getFecha());
        lblEventoResumen.getStyleClass().add("section-title");
        lblEventoResumen.setWrapText(true);
        Label lblDetalleResumen = new Label("Zona: " + tipo.getNombre() + "  |  Cantidad: " + cantidad + " boleto(s)");
        lblDetalleResumen.getStyleClass().add("muted-text");
        Label lblTotalResumen = new Label("Total a pagar: $" + String.format(Locale.US, "%.2f", total));
        lblTotalResumen.getStyleClass().add("accent-text");
        resumenBox.getChildren().addAll(lblTituloResumen, lblEventoResumen, lblDetalleResumen, lblTotalResumen);

        // Selector de método de pago dentro del formulario
        VBox metodoBox = new VBox(6);
        Label lblMetodo = new Label("Método de pago");
        lblMetodo.getStyleClass().add("field-label");
        ComboBox<String> cmbMetodoDialog = new ComboBox<>(FXCollections.observableArrayList(
                "Tarjeta de crédito", "Tarjeta de débito", "Transferencia bancaria", "Efectivo"
        ));
        cmbMetodoDialog.setValue(metodoInicial);
        cmbMetodoDialog.setMaxWidth(Double.MAX_VALUE);
        metodoBox.getChildren().addAll(lblMetodo, cmbMetodoDialog);

        // Contenedor dinámico de campos según método de pago
        VBox panelCampos = new VBox(10);

        // Campos de tarjeta
        TextField txtTitularTarjeta = new TextField();
        txtTitularTarjeta.setPromptText("Nombre completo como aparece en la tarjeta");
        if (cliente != null && cliente.getNombre() != null) {
            txtTitularTarjeta.setText(cliente.getNombre());
        }
        TextField txtNumeroTarjeta = new TextField();
        txtNumeroTarjeta.setPromptText("16 dígitos (ej. 4532 1234 5678 9012)");
        TextField txtVencimiento = new TextField();
        txtVencimiento.setPromptText("MMAA (4 dígitos, ej. 0928)");
        txtVencimiento.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) return;
            String digitsOnly = newVal.replaceAll("\\D", "");
            if (digitsOnly.length() > 4) {
                digitsOnly = digitsOnly.substring(0, 4);
            }
            if (!digitsOnly.equals(newVal)) {
                txtVencimiento.setText(digitsOnly);
            }
        });
        PasswordField txtCVV = new PasswordField();
        txtCVV.setPromptText("3 o 4 dígitos");

        // Campos de transferencia
        TextField txtOrdenante = new TextField();
        txtOrdenante.setPromptText("Nombre del titular de la cuenta");
        if (cliente != null && cliente.getNombre() != null) {
            txtOrdenante.setText(cliente.getNombre());
        }
        ComboBox<String> cmbBanco = new ComboBox<>(FXCollections.observableArrayList(
                "BBVA", "Santander", "Banorte", "Citibanamex", "HSBC", "Scotiabank", "Nu", "Otro"
        ));
        cmbBanco.getSelectionModel().selectFirst();
        cmbBanco.setMaxWidth(Double.MAX_VALUE);
        TextField txtReferencia = new TextField();
        txtReferencia.setPromptText("Clave de rastreo o CLABE (10 a 18 dígitos)");

        // Campos de efectivo
        TextField txtNombreEfectivo = new TextField();
        txtNombreEfectivo.setPromptText("Nombre completo de quien liquida en taquilla");
        if (cliente != null && cliente.getNombre() != null) {
            txtNombreEfectivo.setText(cliente.getNombre());
        }
        TextField txtContactoEfectivo = new TextField();
        txtContactoEfectivo.setPromptText("Teléfono (10 dígitos) o correo electrónico");

        Runnable renderCampos = () -> {
            panelCampos.getChildren().clear();
            String sel = cmbMetodoDialog.getValue();
            if ("Tarjeta de crédito".equals(sel) || "Tarjeta de débito".equals(sel)) {
                Label l1 = new Label("Titular de la tarjeta");
                l1.getStyleClass().add("field-label");
                Label l2 = new Label("Número de tarjeta (16 dígitos)");
                l2.getStyleClass().add("field-label");

                HBox filaFechaCvv = new HBox(12);
                VBox colFecha = new VBox(5);
                Label l3 = new Label("Vencimiento (4 dígitos MMAA)");
                l3.getStyleClass().add("field-label");
                colFecha.getChildren().addAll(l3, txtVencimiento);
                HBox.setHgrow(colFecha, Priority.ALWAYS);

                VBox colCvv = new VBox(5);
                Label l4 = new Label("Código CVV");
                l4.getStyleClass().add("field-label");
                colCvv.getChildren().addAll(l4, txtCVV);
                HBox.setHgrow(colCvv, Priority.ALWAYS);

                filaFechaCvv.getChildren().addAll(colFecha, colCvv);
                panelCampos.getChildren().addAll(l1, txtTitularTarjeta, l2, txtNumeroTarjeta, filaFechaCvv);
            } else if ("Transferencia bancaria".equals(sel)) {
                Label infoClabe = new Label("CLABE destino: 012180015489234561 · Beneficiario: SistemaConciertos S.A.");
                infoClabe.getStyleClass().add("muted-text");
                infoClabe.setWrapText(true);
                Label l1 = new Label("Titular de la cuenta ordenante");
                l1.getStyleClass().add("field-label");
                Label l2 = new Label("Banco de origen");
                l2.getStyleClass().add("field-label");
                Label l3 = new Label("Clave de rastreo / Referencia");
                l3.getStyleClass().add("field-label");
                panelCampos.getChildren().addAll(infoClabe, l1, txtOrdenante, l2, cmbBanco, l3, txtReferencia);
            } else {
                Label infoEfectivo = new Label("Genera tu pase de pago y liquida en taquilla o punto autorizado con tu folio.");
                infoEfectivo.getStyleClass().add("muted-text");
                infoEfectivo.setWrapText(true);
                Label l1 = new Label("Nombre de quien paga / recoge");
                l1.getStyleClass().add("field-label");
                Label l2 = new Label("Teléfono o correo de contacto");
                l2.getStyleClass().add("field-label");
                panelCampos.getChildren().addAll(infoEfectivo, l1, txtNombreEfectivo, l2, txtContactoEfectivo);
            }
            if (dialog.getDialogPane().getScene() != null && dialog.getDialogPane().getScene().getWindow() != null) {
                dialog.getDialogPane().getScene().getWindow().sizeToScene();
            }
        };

        cmbMetodoDialog.setOnAction(ev -> {
            cmbMetodoPago.setValue(cmbMetodoDialog.getValue());
            renderCampos.run();
        });
        renderCampos.run();

        Label lblErrorPago = new Label();
        lblErrorPago.getStyleClass().add("payment-error");
        lblErrorPago.setWrapText(true);
        lblErrorPago.setVisible(false);
        lblErrorPago.setManaged(false);

        root.getChildren().addAll(resumenBox, metodoBox, panelCampos, lblErrorPago);

        ButtonType btnPagarType = new ButtonType("Confirmar y pagar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelarType = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().setContent(root);
        dialog.getDialogPane().getButtonTypes().addAll(btnPagarType, btnCancelarType);
        Dialogos.estilizar(dialog);

        Button btnPagar = (Button) dialog.getDialogPane().lookupButton(btnPagarType);
        btnPagar.getStyleClass().add("primary-button");

        AtomicReference<String> metodoRegistradoRef = new AtomicReference<>("");
        AtomicReference<String> mensajeConfirmacionRef = new AtomicReference<>("");

        btnPagar.addEventFilter(ActionEvent.ACTION, ev -> {
            String sel = cmbMetodoDialog.getValue();
            if ("Tarjeta de crédito".equals(sel) || "Tarjeta de débito".equals(sel)) {
                String titular = txtTitularTarjeta.getText().trim();
                String tarjeta = txtNumeroTarjeta.getText().replaceAll("[\s-]+", "");
                String vencimiento = txtVencimiento.getText().trim();
                String cvv = txtCVV.getText().trim();

                if (titular.length() < 3) {
                    mostrarErrorFormulario(lblErrorPago, "Ingresa el nombre completo del titular de la tarjeta.");
                    ev.consume();
                    return;
                }
                if (!tarjeta.matches("\\d{16}")) {
                    mostrarErrorFormulario(lblErrorPago, "El número de tarjeta debe contener exactamente 16 dígitos.");
                    ev.consume();
                    return;
                }
                String vencDigits = vencimiento.replaceAll("\\D", "");
                if (!vencDigits.matches("(0[1-9]|1[0-2])\\d{2}")) {
                    mostrarErrorFormulario(lblErrorPago, "Ingresa una fecha de vencimiento válida de 4 dígitos en formato MMAA (ej. 0928).");
                    ev.consume();
                    return;
                }
                if (!cvv.matches("\\d{3,4}")) {
                    mostrarErrorFormulario(lblErrorPago, "El código CVV debe tener 3 o 4 dígitos.");
                    ev.consume();
                    return;
                }
                String ultimos4 = tarjeta.substring(12);
                metodoRegistradoRef.set(sel + " (•••• " + ultimos4 + ")");
                mensajeConfirmacionRef.set("Pago aprobado con " + sel.toLowerCase(Locale.ROOT)
                        + " terminada en " + ultimos4 + "\n" +
                        "Tu ticket quedó guardado en Mis tickets.");
            } else if ("Transferencia bancaria".equals(sel)) {
                String ordenante = txtOrdenante.getText().trim();
                String banco = cmbBanco.getValue() != null ? cmbBanco.getValue() : "Banco";
                String ref = txtReferencia.getText().replaceAll("\s+", "");

                if (ordenante.length() < 3) {
                    mostrarErrorFormulario(lblErrorPago, "Ingresa el nombre del titular de la cuenta ordenante.");
                    ev.consume();
                    return;
                }
                if (!ref.matches("\\d{10,18}")) {
                    mostrarErrorFormulario(lblErrorPago, "La clave de rastreo o CLABE debe tener entre 10 y 18 dígitos.");
                    ev.consume();
                    return;
                }
                String ultimos4 = ref.substring(ref.length() - 4);
                metodoRegistradoRef.set("Transferencia " + banco + " (Ref. ••••" + ultimos4 + ")");
                mensajeConfirmacionRef.set("Transferencia bancaria (" + banco + ") registrada correctamente.\n" +
                        "Tu ticket quedó guardado en Mis tickets.");
            } else {
                String nombre = txtNombreEfectivo.getText().trim();
                String contacto = txtContactoEfectivo.getText().trim();

                if (nombre.length() < 3) {
                    mostrarErrorFormulario(lblErrorPago, "Ingresa el nombre completo de quien realizará el pago.");
                    ev.consume();
                    return;
                }
                if (contacto.length() < 6) {
                    mostrarErrorFormulario(lblErrorPago, "Ingresa un teléfono o correo electrónico válido.");
                    ev.consume();
                    return;
                }
                metodoRegistradoRef.set("Efectivo (" + nombre + ")");
                mensajeConfirmacionRef.set("Orden de pago en efectivo registrada a nombre de " + nombre + ".\n" +
                        "Tu ticket quedó guardado en Mis tickets.");
            }
        });

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnPagarType) {
            try {
                compras.comprar(cliente.getId(), eventoSeleccionado.getId(), tipo.getId(), cantidad, metodoRegistradoRef.get());
                actualizar();
                Compra nueva = listaCompras.getItems().isEmpty() ? null : listaCompras.getItems().get(0);
                if (nueva != null) {
                    mostrarTicket(nueva);
                }
                Dialogos.info("Compra exitosa", mensajeConfirmacionRef.get());
            } catch (Exception ex) {
                error("No se pudo completar la compra", ex);
            }
        }
    }

    private void mostrarErrorFormulario(Label lbl, String mensaje) {
        lbl.setText(mensaje);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    @FXML
    private void verTicket() {
        Compra c = listaCompras.getSelectionModel().getSelectedItem();
        if (c == null) {
            Dialogos.error("Selecciona un ticket", "Selecciona una compra de la lista para consultar su comprobante.");
            return;
        }
        mostrarTicket(c);
    }

    private void mostrarTicket(Compra c) {
        String contenido = "FOLIO: " + c.getFolio()
                + "\n\nEVENTO\n" + c.getConcierto()
                + "\nFecha del evento: " + c.getFechaEvento()
                + "\nLugar: " + c.getLugar()
                + "\n\nBOLETOS\nZona: " + c.getTipoBoleto()
                + "\nCantidad: " + c.getCantidad()
                + "\nPrecio unitario: $" + String.format(Locale.US, "%.2f", c.getPrecioUnitario())
                + "\nTotal pagado: $" + String.format(Locale.US, "%.2f", c.getTotal())
                + "\nMétodo registrado: " + c.getMetodoPago()
                + "\nFecha de compra: " + c.getFechaCompra()
                + "\n\nTitular: " + cliente.getNombre()
                + "\nConserva este folio para identificar tu compra.";
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Ticket de compra");
        a.setHeaderText("Sistema de eventos · " + c.getFolio());
        TextArea ta = new TextArea(contenido);
        ta.setEditable(false);
        ta.setWrapText(true);
        ta.setPrefColumnCount(38);
        ta.setPrefRowCount(17);
        a.getDialogPane().setContent(ta);
        Dialogos.estilizar(a);
        a.showAndWait();
    }

    @FXML
    private void cancelar() {
        Compra c = listaCompras.getSelectionModel().getSelectedItem();
        if (c == null) {
            Dialogos.error("Selecciona una compra", "Selecciona el ticket que deseas cancelar.");
            return;
        }
        if (Dialogos.confirmar("Cancelar compra", "¿Deseas cancelar el ticket " + c.getFolio() + "? Los boletos se liberarán.")) {
            try {
                compras.cancelar(c.getId(), cliente.getId());
                actualizar();
                Dialogos.info("Compra cancelada", "La compra fue cancelada y las existencias se actualizaron.");
            } catch (Exception ex) {
                error("No se pudo cancelar la compra", ex);
            }
        }
    }

    @FXML
    private void cerrarSesion() throws Exception {
        Stage s = (Stage) lblMensaje.getScene().getWindow();
        double w = s.getScene().getWidth();
        double h = s.getScene().getHeight();
        Scene sc = new Scene(FXMLLoader.load(getClass().getResource("/com/mycompany/conciertos/vista/inicio.fxml")), w, h);
        Estilo.aplicar(sc);
        s.setScene(sc);
        s.setTitle("Sistema de Conciertos");
    }

    private void error(String t, Exception ex) {
        Dialogos.error(t, ex.getMessage() == null ? "Ocurrió un error inesperado." : ex.getMessage());
    }
}
