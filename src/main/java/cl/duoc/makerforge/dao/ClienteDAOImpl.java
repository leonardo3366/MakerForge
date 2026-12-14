package cl.duoc.makerforge.dao;

import cl.duoc.makerforge.exception.DatoInvalidoException;
import cl.duoc.makerforge.model.ClienteMaker;
import cl.duoc.makerforge.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public void insertar(ClienteMaker cliente) throws SQLException {
        String sql = "INSERT INTO cliente_maker (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se pudo insertar el cliente.");
            }
        }
    }

    @Override
    public void actualizar(ClienteMaker cliente) throws SQLException {
        String sql = "UPDATE cliente_maker SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<ClienteMaker> buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente_maker WHERE rut = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCliente(rs));
                }
            }
        } catch (DatoInvalidoException e) {
            throw new SQLException("Datos corruptos en tabla cliente_maker: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<ClienteMaker> listarTodos() throws SQLException {
        List<ClienteMaker> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente_maker ORDER BY nombre_completo";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        } catch (DatoInvalidoException e) {
            throw new SQLException("Error al mapear clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    private ClienteMaker mapearCliente(ResultSet rs) throws SQLException, DatoInvalidoException {
        return new ClienteMaker(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
    }
}
