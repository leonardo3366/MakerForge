package cl.duoc.makerforge.controller;

import cl.duoc.makerforge.exception.DatoInvalidoException;
import cl.duoc.makerforge.exception.ReglaNegocioException;
import cl.duoc.makerforge.model.*;
import cl.duoc.makerforge.service.MakerService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Locale;

public class FormController {

    private TextField txtCodigo;
    private ComboBox<String> cmbTipo;
    private TextField txtNombrePieza;
    private TextField txtPeso;
    private CheckBox chkUrgente;
    private ComboBox<EstadoOrden> cmbEstado;

    private ComboBox<ClienteMaker> cmbClientesExistentes;
    private TextField txtRutCliente;
    private TextField txtNombreCliente;
    private TextField txtTelefonoCliente;

    private VBox boxFdm;
    private ComboBox<MaterialFDM> cmbMaterialFdm;
    private TextField txtRellenoFdm;

    private VBox boxSla;
    private ComboBox<TipoResina> cmbTipoResina;
    private CheckBox chkCuradoUv;

    private VBox boxFibra;
    private ComboBox<DensidadRefuerzo> cmbDensidadFibra;
    private TextField txtTempCamara;

    private Label lblPreviewCosto;
    private Label lblPreviewHoras;

    private MakerService service;
    private PedidoImpresion pedidoEditando;
    private boolean guardadoExitoso = false;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    public Parent crearVista() {
        txtCodigo = new TextField();
        txtCodigo.setPromptText("Ej: MK3D-1050");

        cmbTipo = new ComboBox<>(FXCollections.observableArrayList("FDM", "SLA", "FIBRA_CARBONO"));
        cmbTipo.setMaxWidth(Double.MAX_VALUE);

        txtNombrePieza = new TextField();
        txtNombrePieza.setPromptText("Ej: Engranaje Helicoidal");

        txtPeso = new TextField();
        txtPeso.setPromptText("Ej: 150.5");

        cmbEstado = new ComboBox<>(FXCollections.observableArrayList(
                Arrays.stream(EstadoOrden.values())
                        .filter(e -> e != EstadoOrden.ELIMINADO)
                        .toList()
        ));
        cmbEstado.setMaxWidth(Double.MAX_VALUE);

        chkUrgente = new CheckBox("Orden Prioritaria / Urgente (+$5.000 CLP)");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);

        VBox boxCodigo = new VBox(4, new Label("Código Orden (MK3D-XXXX) *"), txtCodigo);
        VBox boxTipo = new VBox(4, new Label("Tecnología de Impresión *"), cmbTipo);
        VBox boxPieza = new VBox(4, new Label("Nombre de la Pieza *"), txtNombrePieza);

        VBox boxPeso = new VBox(4, new Label("Peso (5 - 5000 g) *"), txtPeso);
        HBox.setHgrow(boxPeso, Priority.ALWAYS);

        VBox boxEstado = new VBox(4, new Label("Estado"), cmbEstado);
        boxEstado.setPrefWidth(160);

        HBox filaPesoEstado = new HBox(10, boxPeso, boxEstado);

        grid.add(boxCodigo, 0, 0);
        grid.add(boxTipo, 1, 0);
        grid.add(boxPieza, 0, 1);
        grid.add(filaPesoEstado, 1, 1);

        cmbClientesExistentes = new ComboBox<>();
        cmbClientesExistentes.setPromptText("Seleccionar cliente ya registrado (o completar abajo)");
        cmbClientesExistentes.setMaxWidth(Double.MAX_VALUE);

        txtRutCliente = new TextField();
        txtRutCliente.setPromptText("RUT (12345678-9) *");
        txtRutCliente.setPrefWidth(160);

        txtNombreCliente = new TextField();
        txtNombreCliente.setPromptText("Nombre completo o empresa *");
        HBox.setHgrow(txtNombreCliente, Priority.ALWAYS);

        txtTelefonoCliente = new TextField();
        txtTelefonoCliente.setPromptText("Teléfono (9 dígitos) *");
        txtTelefonoCliente.setPrefWidth(150);

        HBox filaCliente = new HBox(10, txtRutCliente, txtNombreCliente, txtTelefonoCliente);
        VBox cardCliente = new VBox(8,
                new Label("DATOS DEL CLIENTE SOLICITANTE"),
                cmbClientesExistentes,
                filaCliente
        );
        cardCliente.setPadding(new Insets(10));

        cmbMaterialFdm = new ComboBox<>(FXCollections.observableArrayList(MaterialFDM.values()));
        cmbMaterialFdm.setPromptText("Material");
        cmbMaterialFdm.setMaxWidth(Double.MAX_VALUE);

        txtRellenoFdm = new TextField();
        txtRellenoFdm.setPromptText("Relleno (10-100)");

        boxFdm = new VBox(6, new Label("PARÁMETROS FDM"), cmbMaterialFdm, txtRellenoFdm);
        boxFdm.setPadding(new Insets(10));
        HBox.setHgrow(boxFdm, Priority.ALWAYS);

        cmbTipoResina = new ComboBox<>(FXCollections.observableArrayList(TipoResina.values()));
        cmbTipoResina.setPromptText("Tipo Resina");
        cmbTipoResina.setMaxWidth(Double.MAX_VALUE);

        chkCuradoUv = new CheckBox("Curado UV extendido");

        boxSla = new VBox(6, new Label("PARÁMETROS SLA"), cmbTipoResina, chkCuradoUv);
        boxSla.setPadding(new Insets(10));
        HBox.setHgrow(boxSla, Priority.ALWAYS);

        cmbDensidadFibra = new ComboBox<>(FXCollections.observableArrayList(DensidadRefuerzo.values()));
        cmbDensidadFibra.setPromptText("Densidad Refuerzo");
        cmbDensidadFibra.setMaxWidth(Double.MAX_VALUE);

        txtTempCamara = new TextField();
        txtTempCamara.setPromptText("Temp. Cámara (60-120°C)");

        boxFibra = new VBox(6, new Label("FIBRA DE CARBONO"), cmbDensidadFibra, txtTempCamara);
        boxFibra.setPadding(new Insets(10));
        HBox.setHgrow(boxFibra, Priority.ALWAYS);

        HBox filaTecnologias = new HBox(10, boxFdm, boxSla, boxFibra);

        lblPreviewCosto = new Label("$ ---");
        lblPreviewHoras = new Label("-- hrs");

        HBox previewBar = new HBox(20,
                new Label("COTIZACIÓN ESTIMADA:"),
                lblPreviewCosto,
                new Label("TIEMPO MÁQUINA:"),
                lblPreviewHoras
        );
        previewBar.setAlignment(Pos.CENTER_LEFT);
        previewBar.setPadding(new Insets(10));

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setOnAction(e -> handleCancelar());

        Button btnGuardar = new Button("Guardar Orden");
        btnGuardar.setOnAction(e -> handleGuardar());

        HBox filaBotones = new HBox(12, btnCancelar, btnGuardar);
        filaBotones.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(14,
                new Label("FICHA TÉCNICA DE ORDEN DE IMPRESIÓN"),
                grid,
                chkUrgente,
                cardCliente,
                filaTecnologias,
                previewBar,
                filaBotones
        );
        root.setPrefWidth(680);
        root.setPadding(new Insets(20, 24, 20, 24));

        configurarEventos();
        return root;
    }

    private void configurarEventos() {
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> {
            actualizarPanelesPorTipo(newVal);
            recalcularPreview();
        });

        cmbClientesExistentes.valueProperty().addListener((obs, oldVal, sel) -> {
            if (sel != null) {
                txtRutCliente.setText(sel.getRut());
                txtNombreCliente.setText(sel.getNombreCompleto());
                txtTelefonoCliente.setText(sel.getTelefono());
            }
        });

        txtPeso.textProperty().addListener((o, a, b) -> recalcularPreview());
        chkUrgente.selectedProperty().addListener((o, a, b) -> recalcularPreview());
        txtRellenoFdm.textProperty().addListener((o, a, b) -> recalcularPreview());
        chkCuradoUv.selectedProperty().addListener((o, a, b) -> recalcularPreview());
        cmbDensidadFibra.valueProperty().addListener((o, a, b) -> recalcularPreview());
    }

    public void inicializarDatos(MakerService service, PedidoImpresion pedidoAEditar) {
        this.service = service;
        this.pedidoEditando = pedidoAEditar;

        try {
            cmbClientesExistentes.setItems(FXCollections.observableArrayList(service.obtenerTodosLosClientes()));
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los clientes existentes: " + e.getMessage());
        }

        if (pedidoAEditar == null) {
            cmbTipo.setValue("FDM");
            cmbEstado.setValue(EstadoOrden.EN_COLA);
            cmbEstado.setDisable(true);
        } else {
            txtCodigo.setText(pedidoAEditar.getCodigoOrden());
            txtCodigo.setDisable(true);
            cmbTipo.setValue(pedidoAEditar.getTipoTecnologia());
            cmbTipo.setDisable(true);
            txtNombrePieza.setText(pedidoAEditar.getNombrePieza());
            txtPeso.setText(String.valueOf(pedidoAEditar.getPesoGramos()));
            chkUrgente.setSelected(pedidoAEditar.isUrgente());
            cmbEstado.setValue(pedidoAEditar.getEstado());
            cmbEstado.setDisable(false);

            ClienteMaker c = pedidoAEditar.getCliente();
            txtRutCliente.setText(c.getRut());
            txtRutCliente.setDisable(true);
            txtNombreCliente.setText(c.getNombreCompleto());
            txtTelefonoCliente.setText(c.getTelefono());

            if (pedidoAEditar instanceof PiezaFilamentoFDM fdm) {
                cmbMaterialFdm.setValue(fdm.getMaterial());
                txtRellenoFdm.setText(String.valueOf(fdm.getPorcentajeRelleno()));
            } else if (pedidoAEditar instanceof PiezaResinaSLA sla) {
                cmbTipoResina.setValue(sla.getTipoResina());
                chkCuradoUv.setSelected(sla.isCuradoUvExtendido());
            } else if (pedidoAEditar instanceof PiezaFibraCarbono cf) {
                cmbDensidadFibra.setValue(cf.getDensidadRefuerzo());
                txtTempCamara.setText(String.valueOf(cf.getTemperaturaCamara()));
            }
        }
        actualizarPanelesPorTipo(cmbTipo.getValue());
        recalcularPreview();
    }

    private void actualizarPanelesPorTipo(String tipo) {
        boolean esFdm = "FDM".equals(tipo);
        boolean esSla = "SLA".equals(tipo);
        boolean esFibra = "FIBRA_CARBONO".equals(tipo);

        boxFdm.setDisable(!esFdm);
        boxSla.setDisable(!esSla);
        boxFibra.setDisable(!esFibra);
    }

    private void recalcularPreview() {
        try {
            PedidoImpresion temp = construirObjetoDesdeFormulario();
            lblPreviewCosto.setText(formatoMoneda.format(temp.calcularCotizacion()));
            lblPreviewHoras.setText(temp.estimarHorasFabricacion() + " hrs");
        } catch (Exception e) {
            lblPreviewCosto.setText("$ ---");
            lblPreviewHoras.setText("-- hrs");
        }
    }

    private void handleGuardar() {
        try {
            PedidoImpresion pedido = construirObjetoDesdeFormulario();
            if (pedidoEditando == null) {
                service.registrarPedido(pedido, true);
            } else {
                service.editarPedido(pedido);
            }
            guardadoExitoso = true;
            cerrarVentana();
        } catch (DatoInvalidoException | ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (NumberFormatException e) {
            mostrarError("Verifique que peso, relleno o temperatura sean valores numéricos válidos.");
        } catch (SQLException e) {
            mostrarError("Error al persistir en la base de datos: " + e.getMessage());
        }
    }

    private PedidoImpresion construirObjetoDesdeFormulario() throws DatoInvalidoException {
        ClienteMaker cliente = new ClienteMaker(
                txtRutCliente.getText(),
                txtNombreCliente.getText(),
                txtTelefonoCliente.getText()
        );

        String codigo = txtCodigo.getText();
        String nombrePieza = txtNombrePieza.getText();

        String textoPeso = (txtPeso.getText() == null) ? "" : txtPeso.getText().trim();
        if (textoPeso.isEmpty()) {
            throw new DatoInvalidoException("Debe ingresar el peso de la pieza en gramos (5 a 5000 g).");
        }
        double peso;
        try {
            peso = Double.parseDouble(textoPeso);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("El peso debe ser un número válido (ej. 150.5).");
        }

        boolean urgente = chkUrgente.isSelected();
        EstadoOrden estado = cmbEstado.getValue();
        String tipo = cmbTipo.getValue();

        return switch (tipo) {
            case "FDM" -> {
                String textoRelleno = (txtRellenoFdm.getText() == null) ? "" : txtRellenoFdm.getText().trim();
                if (textoRelleno.isEmpty()) {
                    throw new DatoInvalidoException("Debe ingresar el porcentaje de relleno FDM (10% a 100%).");
                }
                int relleno;
                try {
                    relleno = Integer.parseInt(textoRelleno);
                } catch (NumberFormatException e) {
                    throw new DatoInvalidoException("El porcentaje de relleno debe ser un número entero entre 10 y 100.");
                }
                yield new PiezaFilamentoFDM(
                        codigo, nombrePieza, peso, urgente, estado, cliente,
                        cmbMaterialFdm.getValue(),
                        relleno
                );
            }
            case "SLA" -> new PiezaResinaSLA(
                    codigo, nombrePieza, peso, urgente, estado, cliente,
                    cmbTipoResina.getValue(),
                    chkCuradoUv.isSelected()
            );
            case "FIBRA_CARBONO" -> {
                String textoTemp = (txtTempCamara.getText() == null) ? "" : txtTempCamara.getText().trim();
                if (textoTemp.isEmpty()) {
                    throw new DatoInvalidoException("Debe ingresar la temperatura de cámara (60°C a 120°C).");
                }
                int temp;
                try {
                    temp = Integer.parseInt(textoTemp);
                } catch (NumberFormatException e) {
                    throw new DatoInvalidoException("La temperatura de cámara debe ser un número entero entre 60 y 120.");
                }
                yield new PiezaFibraCarbono(
                        codigo, nombrePieza, peso, urgente, estado, cliente,
                        cmbDensidadFibra.getValue(),
                        temp
                );
            }
            default -> throw new DatoInvalidoException("Debe seleccionar un tipo de tecnología válido.");
        };
    }

    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Validación de Formulario");
        alert.setHeaderText("No se pudo procesar la orden");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}