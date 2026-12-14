package cl.duoc.makerforge.controller;

import cl.duoc.makerforge.exception.DatoInvalidoException;
import cl.duoc.makerforge.exception.ReglaNegocioException;
import cl.duoc.makerforge.model.EstadoOrden;
import cl.duoc.makerforge.model.PedidoImpresion;
import cl.duoc.makerforge.service.MakerService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<PedidoImpresion> tablaPedidos;
    @FXML private TableColumn<PedidoImpresion, String> colCodigo;
    @FXML private TableColumn<PedidoImpresion, String> colTipo;
    @FXML private TableColumn<PedidoImpresion, String> colPieza;
    @FXML private TableColumn<PedidoImpresion, String> colCliente;
    @FXML private TableColumn<PedidoImpresion, String> colEstado;
    @FXML private TableColumn<PedidoImpresion, String> colValor;

    @FXML private Label lblTotalOrdenes;
    @FXML private Label lblSumaValores;
    @FXML private Label lblEtiquetaProduccion;

    private MakerService service;
    private final ObservableList<PedidoImpresion> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<PedidoImpresion> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    public void setService(MakerService service) {
        this.service = service;
        cargarDatosDesdeBD();
    }

    @FXML
    public void initialize() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "FDM", "SLA", "FIBRA_CARBONO"));
        cmbFiltroTipo.setValue("Todos");

        configurarColumnas();
        configurarFiltrosTiempoReal();

        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                lblEtiquetaProduccion.setText(newSel.generarEtiquetaProduccion());
            } else {
                lblEtiquetaProduccion.setText("Seleccione una orden para ver su ficha técnica de máquina.");
            }
        });
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoOrden()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoTecnologia()));
        colPieza.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombrePieza()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colValor.setCellValueFactory(c -> {
            double valor = (service != null) ? service.calcularValorEfectivo(c.getValue(), listaMaestra) : 0.0;
            return new SimpleStringProperty(formatoMoneda.format(valor));
        });

        tablaPedidos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(PedidoImpresion item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("row-cola", "row-imprimiendo", "row-despachado");
                if (item != null && !empty) {
                    switch (item.getEstado()) {
                        case EN_COLA -> getStyleClass().add("row-cola");
                        case IMPRIMIENDO -> getStyleClass().add("row-imprimiendo");
                        case DESPACHADO -> getStyleClass().add("row-despachado");
                        case ELIMINADO -> { }
                    }
                }
            }
        });
    }

    private void configurarFiltrosTiempoReal() {
        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tablaPedidos.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(pedido -> {
            if (pedido.getEstado() == EstadoOrden.ELIMINADO) {
                return false;
            }
            boolean coincideTipo = "Todos".equals(tipoSeleccionado)
                    || pedido.getTipoTecnologia().equals(tipoSeleccionado);
            boolean coincideTexto = texto.isEmpty()
                    || pedido.getCodigoOrden().toLowerCase().contains(texto)
                    || pedido.getCliente().getRut().toLowerCase().contains(texto)
                    || pedido.getCliente().getNombreCompleto().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });

        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        lblTotalOrdenes.setText(String.valueOf(listaFiltrada.size()));
        double suma = (service == null) ? 0.0 : listaFiltrada.stream()
                .mapToDouble(p -> service.calcularValorEfectivo(p, listaMaestra))
                .sum();
        lblSumaValores.setText(formatoMoneda.format(suma));
    }

    private void cargarDatosDesdeBD() {
        if (service == null) return;
        try {
            listaMaestra.setAll(service.obtenerPedidosActivos());
            aplicarFiltros();
            tablaPedidos.refresh();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void handleNuevoPedido() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarPedido() {
        PedidoImpresion seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione una orden de la tabla para editar.");
            return;
        }
        if ("R1".equals(MakerService.REGLA_ACTIVA) && seleccionado.getEstado() == EstadoOrden.DESPACHADO) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación bloqueada (R1)",
                    "Una orden en estado DESPACHADO no puede ser editada.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void handleEliminarPedido() {
        PedidoImpresion seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione una orden de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Mover orden " + seleccionado.getCodigoOrden() + " a Eliminados?");
        confirmacion.setContentText("El registro no se borrará de la base de datos; pasará a estado Eliminado.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                service.eliminarPedidoLogicamente(seleccionado);
                cargarDatosDesdeBD();
            } catch (ReglaNegocioException | DatoInvalidoException | SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleVerEliminados() {
        EliminadosController controller = new EliminadosController();
        controller.setService(service);

        Scene scene = new Scene(controller.crearVista(), 800, 440);
        aplicarEstilo(scene);

        Stage ventana = new Stage();
        ventana.setTitle("Órdenes Eliminadas - MakerForge 3D");
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setScene(scene);
        ventana.showAndWait();

        cargarDatosDesdeBD();
    }

    private void abrirFormulario(PedidoImpresion pedidoAEditar) {
        try {
            FormController controller = new FormController();
            Parent root = controller.crearVista();
            controller.inicializarDatos(service, pedidoAEditar);

            Stage modal = new Stage();
            modal.setTitle(pedidoAEditar == null
                    ? "Registrar Nueva Orden - MakerForge 3D"
                    : "Editar Orden " + pedidoAEditar.getCodigoOrden());
            modal.initModality(Modality.APPLICATION_MODAL);

            Scene scene = new Scene(root);
            aplicarEstilo(scene);
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatosDesdeBD();
            }
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir formulario", e.toString());
        }
    }

    private void aplicarEstilo(Scene scene) {
        var url = getClass().getResource("/css/makeforge.css");
        if (url != null) {
            scene.getStylesheets().add(url.toExternalForm());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String contenido) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}