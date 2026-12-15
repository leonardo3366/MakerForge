package cl.duoc.makerforge.model;

public enum EstadoOrden {
    EN_COLA("En Cola"),
    IMPRIMIENDO("Imprimiendo"),
    DESPACHADO("Despachado"),
    ELIMINADO("Eliminado");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoOrden siguiente() {
        return switch (this) {
            case EN_COLA -> IMPRIMIENDO;
            case IMPRIMIENDO -> DESPACHADO;
            case DESPACHADO, ELIMINADO -> null;
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}