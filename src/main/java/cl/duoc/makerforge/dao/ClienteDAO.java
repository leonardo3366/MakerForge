package cl.duoc.makerforge.dao;

import cl.duoc.makerforge.model.ClienteMaker;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ClienteDAO {
    void insertar(ClienteMaker cliente) throws SQLException;
    void actualizar(ClienteMaker cliente) throws SQLException;
    Optional<ClienteMaker> buscarPorRut(String rut) throws SQLException;
    List<ClienteMaker> listarTodos() throws SQLException;
}