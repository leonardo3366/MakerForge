package cl.duoc.makerforge.model;

import cl.duoc.makerforge.exception.DatoInvalidoException;

public abstract class PedidoImpresion implements Fabricable {
    private final String codigoOrden;
    private String nombrePieza;
    private double pesoGramos;
    private boolean urgente;
    private EstadoOrden estado;
    private ClienteMaker cliente;

    public PedidoImpresion(String codigoOrden, String nombrePieza, double pesoGramos,
                           boolean urgente, ClienteMaker cliente) throws DatoInvalidoException {
        this(codigoOrden, nombrePieza, pesoGramos, urgente, EstadoOrden.EN_COLA, cliente);
    }

    public PedidoImpresion(String codigoOrden, String nombrePieza, double pesoGramos,
                           boolean urgente, EstadoOrden estado, ClienteMaker cliente) throws DatoInvalidoException {
        if (codigoOrden == null || !codigoOrden.trim().matches("^MK3D-[0-9]{4}$")) {
            throw new DatoInvalidoException("El código de orden debe tener formato MK3D-XXXX (ej. MK3D-1024).");
        }
        this.codigoOrden = codigoOrden.trim().toUpperCase();
        setNombrePieza(nombrePieza);
        setPesoGramos(pesoGramos);
        this.urgente = urgente;
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract double calcularCotizacion();

    public double calcularCotizacion(double porcentajeDescuento) {
        double base = calcularCotizacion();
        if (porcentajeDescuento <= 0) {
            return base;
        }
        double descuentoLimitado = Math.min(porcentajeDescuento, 100.0);
        return Math.round(base * (1.0 - (descuentoLimitado / 100.0)));
    }

    public abstract String getTipoTecnologia();
    public abstract String getDetalleTecnico();

    public String getCodigoOrden() { return codigoOrden; }
    public String getNombrePieza() { return nombrePieza; }

    public void setNombrePieza(String nombrePieza) throws DatoInvalidoException {
        if (nombrePieza == null || nombrePieza.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre de la pieza es obligatorio.");
        }
        this.nombrePieza = nombrePieza.trim();
    }

    public double getPesoGramos() { return pesoGramos; }

    public void setPesoGramos(double pesoGramos) throws DatoInvalidoException {
        if (pesoGramos < 5.0 || pesoGramos > 5000.0) {
            throw new DatoInvalidoException("El peso debe estar entre 5.0 y 5000.0 gramos.");
        }
        this.pesoGramos = pesoGramos;
    }

    public boolean isUrgente() { return urgente; }
    public void setUrgente(boolean urgente) { this.urgente = urgente; }

    public EstadoOrden getEstado() { return estado; }

    public void setEstado(EstadoOrden estado) throws DatoInvalidoException {
        if (estado == null) {
            throw new DatoInvalidoException("El estado de la orden es obligatorio.");
        }
        this.estado = estado;
    }

    public ClienteMaker getCliente() { return cliente; }

    public void setCliente(ClienteMaker cliente) throws DatoInvalidoException {
        if (cliente == null) {
            throw new DatoInvalidoException("Debe asociar un cliente válido a la orden.");
        }
        this.cliente = cliente;
    }
}