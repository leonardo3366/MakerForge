package cl.duoc.makerforge.controller;

import cl.duoc.makerforge.exception.DatoInvalidoException;
import cl.duoc.makerforge.exception.ReglaNegocioException;
import cl.duoc.makerforge.model.PedidoImpresion;
import cl.duoc.makerforge.service.MakerService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.sql.SQLException;

public class EliminadosController {

    private MakerService service;
    private final ObservableList<PedidoImpresion> eliminados = FXCollections.observableArrayList();
    private final TableView<PedidoImpresion> tablaEliminados = new TableView<>();

    public void setService(MakerService service) {
        this.service = service;
        cargarEliminados();
    }

    public Parent crearVista() {
        TableColumn<PedidoImpresion, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoOrden()));

        TableColumn<PedidoImpresion, String> colTipo = new TableColumn<>("Tecnología");
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoTecnologia()));

        TableColumn<PedidoImpresion, String> colPieza = new TableColumn<>("Pieza");
        colPieza.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombrePieza()));

        TableColumn<PedidoImpresion, String> colCliente = new TableColumn<>("Cliente");
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));

        TableColumn<PedidoImpresion, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));

        tablaEliminados.getColumns().addAll(colCodigo, colTipo, colPieza, colCliente, colEstado);
        tablaEliminados.setItems(eliminados);

        Button btnRestaurar = new Button("Restaurar a En Cola");
        btnRestaurar.setOnAction(e -> restaurarSeleccionado());

        HBox bottom = new HBox(10, btnRestaurar);
        bottom.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setCenter(tablaEliminados);
        root.setBottom(bottom);
        return root;
    }

    private void cargarEliminados() {
        if (service == null) return;
        try {
            eliminados.setAll(service.obtenerPedidosEliminados());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Error al cargar eliminados: " + e.getMessage()).showAndWait();
        }
    }

    private void restaurarSeleccionado() {
        PedidoImpresion sel = tablaEliminados.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Selección requerida");
            alerta.setHeaderText(null);
            alerta.setContentText("Seleccione una orden eliminada para restaurar.");
            alerta.showAndWait();
            return;
        }
        try {
            service.restaurarPedido(sel);
            cargarEliminados();
        } catch (ReglaNegocioException | DatoInvalidoException | SQLException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText(null);
            alerta.setContentText("No se pudo restaurar: " + e.getMessage());
            alerta.showAndWait();
        }
    }
}