package cl.duoc.makerforge.model;

import cl.duoc.makerforge.exception.DatoInvalidoException;

public class PiezaFibraCarbono extends PedidoImpresion {
    private DensidadRefuerzo densidadRefuerzo;
    private int temperaturaCamara;

    public PiezaFibraCarbono(String codigoOrden, String nombrePieza, double pesoGramos,
                             boolean urgente, EstadoOrden estado, ClienteMaker cliente,
                             DensidadRefuerzo densidadRefuerzo, int temperaturaCamara) throws DatoInvalidoException {
        super(codigoOrden, nombrePieza, pesoGramos, urgente, estado, cliente);
        setDensidadRefuerzo(densidadRefuerzo);
        setTemperaturaCamara(temperaturaCamara);
    }

    @Override
    public double calcularCotizacion() {
        double total = 20000 + (getPesoGramos() * 150);
        if (densidadRefuerzo == DensidadRefuerzo.ALTA) total += 8000;
        if (isUrgente()) total += 5000;
        return Math.round(total);
    }

    @Override
    public double estimarHorasFabricacion() {
        return Math.round(((getPesoGramos() / 30.0) + 1.0) * 10.0) / 10.0;
    }

    @Override
    public String generarEtiquetaProduccion() {
        return String.format("[CF-%s] Pieza: %s | Refuerzo: %s | Cámara: %d°C | Est: %.1f hrs",
                getCodigoOrden(), getNombrePieza(), densidadRefuerzo, temperaturaCamara, estimarHorasFabricacion());
    }

    @Override
    public String getTipoTecnologia() { return "FIBRA_CARBONO"; }

    @Override
    public String getDetalleTecnico() {
        return "Refuerzo " + densidadRefuerzo + " (" + temperaturaCamara + "°C)";
    }

    public DensidadRefuerzo getDensidadRefuerzo() { return densidadRefuerzo; }
    public void setDensidadRefuerzo(DensidadRefuerzo densidadRefuerzo) throws DatoInvalidoException {
        if (densidadRefuerzo == null) throw new DatoInvalidoException("Seleccione densidad de refuerzo.");
        this.densidadRefuerzo = densidadRefuerzo;
    }

    public int getTemperaturaCamara() { return temperaturaCamara; }
    public void setTemperaturaCamara(int temperaturaCamara) throws DatoInvalidoException {
        if (temperaturaCamara < 60 || temperaturaCamara > 120) {
            throw new DatoInvalidoException("La temperatura de cámara debe estar entre 60°C y 120°C.");
        }
        this.temperaturaCamara = temperaturaCamara;
    }
}