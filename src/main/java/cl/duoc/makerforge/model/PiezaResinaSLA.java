package cl.duoc.makerforge.model;

import cl.duoc.makerforge.exception.DatoInvalidoException;

public class PiezaResinaSLA extends PedidoImpresion {
    private TipoResina tipoResina;
    private boolean curadoUvExtendido;

    public PiezaResinaSLA(String codigoOrden, String nombrePieza, double pesoGramos,
                          boolean urgente, EstadoOrden estado, ClienteMaker cliente,
                          TipoResina tipoResina, boolean curadoUvExtendido) throws DatoInvalidoException {
        super(codigoOrden, nombrePieza, pesoGramos, urgente, estado, cliente);
        setTipoResina(tipoResina);
        this.curadoUvExtendido = curadoUvExtendido;
    }

    @Override
    public double calcularCotizacion() {
        double total = 12000 + (getPesoGramos() * 90);
        if (curadoUvExtendido) total += 4500;
        if (isUrgente()) total += 5000;
        return Math.round(total);
    }

    @Override
    public double estimarHorasFabricacion() {
        double extraCurado = curadoUvExtendido ? 1.5 : 0.5;
        return Math.round(((getPesoGramos() / 60.0) + extraCurado) * 10.0) / 10.0;
    }

    @Override
    public String generarEtiquetaProduccion() {
        return String.format("[SLA-%s] Pieza: %s | Resina: %s | Curado UV: %s | Est: %.1f hrs",
                getCodigoOrden(), getNombrePieza(), tipoResina, curadoUvExtendido ? "EXTENDIDO" : "ESTÁNDAR",
                estimarHorasFabricacion());
    }

    @Override
    public String getTipoTecnologia() { return "SLA"; }

    @Override
    public String getDetalleTecnico() {
        return tipoResina + (curadoUvExtendido ? " + Curado UV" : "");
    }

    public TipoResina getTipoResina() { return tipoResina; }
    public void setTipoResina(TipoResina tipoResina) throws DatoInvalidoException {
        if (tipoResina == null) throw new DatoInvalidoException("Seleccione un tipo de resina SLA.");
        this.tipoResina = tipoResina;
    }

    public boolean isCuradoUvExtendido() { return curadoUvExtendido; }
    public void setCuradoUvExtendido(boolean curadoUvExtendido) { this.curadoUvExtendido = curadoUvExtendido; }
}
