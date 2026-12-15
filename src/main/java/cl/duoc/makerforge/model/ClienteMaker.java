package cl.duoc.makerforge.model;

import cl.duoc.makerforge.exception.DatoInvalidoException;

public class ClienteMaker {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public ClienteMaker(String rut, String nombreCompleto, String telefono) throws DatoInvalidoException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }

    public void setRut(String rut) throws DatoInvalidoException {
        if (rut == null || !rut.trim().matches("^[0-9]{7,8}-[0-9Kk]$")) {
            throw new DatoInvalidoException("RUT inválido. Use el formato 12345678-9.");
        }
        String limpio = rut.trim().toUpperCase();
        if (!validarModulo11(limpio)) {
            throw new DatoInvalidoException("El dígito verificador del RUT no es válido.");
        }
        this.rut = limpio;
    }

    public String getNombreCompleto() { return nombreCompleto; }

    public void setNombreCompleto(String nombreCompleto) throws DatoInvalidoException {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new DatoInvalidoException("El nombre del cliente debe tener al menos 3 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) throws DatoInvalidoException {
        if (telefono == null || !telefono.trim().matches("^[0-9]{9}$")) {
            throw new DatoInvalidoException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    private boolean validarModulo11(String rutCompleto) {
        String[] partes = rutCompleto.split("-");
        int numero = Integer.parseInt(partes[0]);
        char dvIngresado = partes[1].charAt(0);
        int suma = 0, multiplicador = 2;
        while (numero > 0) {
            suma += (numero % 10) * multiplicador;
            numero /= 10;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        char dvEsperado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) (resto + '0');
        return dvIngresado == dvEsperado;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}