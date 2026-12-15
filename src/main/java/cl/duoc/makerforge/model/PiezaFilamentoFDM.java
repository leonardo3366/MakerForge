package cl.duoc.makerforge.model;

import cl.duoc.makerforge.exception.DatoInvalidoException;

public class PiezaFilamentoFDM extends PedidoImpresion {
    private MaterialFDM material;
    private int porcentajeRelleno;

    public PiezaFilamentoFDM(String codigoOrden, String nombrePieza, double pesoGramos,
                             boolean urgente, EstadoOrden estado, ClienteMaker cliente,
                             MaterialFDM material, int porcentajeRelleno) throws DatoInvalidoException {
        super(codigoOrden, nombrePieza, pesoGramos, urgente, estado, cliente);
        setMaterial(material);
        setPorcentajeRelleno(porcentajeRelleno);
    }

    @Override
    public double calcularCotizacion() {
        double total = 5000 + (getPesoGramos() * 40);
        if (porcentajeRelleno > 50) total += 3000;
        if (isUrgente()) total += 5000;
        return Math.round(total);
    }

    @Override
    public double estimarHorasFabricacion() {
        return Math.round(((getPesoGramos() / 45.0) * (1 + porcentajeRelleno / 200.0)) * 10.0) / 10.0;
    }

    @Override
    public String generarEtiquetaProduccion() {
        return String.format("[FDM-%s] Pieza: %s | Material: %s | Infill: %d%% | Est: %.1f hrs",
                getCodigoOrden(), getNombrePieza(), material, porcentajeRelleno, estimarHorasFabricacion());
    }

    @Override
    public String getTipoTecnologia() { return "FDM"; }

    @Override
    public String getDetalleTecnico() { return material + " (" + porcentajeRelleno + "% relleno)"; }

    public MaterialFDM getMaterial() { return material; }
    public void setMaterial(MaterialFDM material) throws DatoInvalidoException {
        if (material == null) throw new DatoInvalidoException("Seleccione un material FDM.");
        this.material = material;
    }

    public int getPorcentajeRelleno() { return porcentajeRelleno; }
    public void setPorcentajeRelleno(int porcentajeRelleno) throws DatoInvalidoException {
        if (porcentajeRelleno < 10 || porcentajeRelleno > 100) {
            throw new DatoInvalidoException("El porcentaje de relleno debe estar entre 10% y 100%.");
        }
        this.porcentajeRelleno = porcentajeRelleno;
    }
}