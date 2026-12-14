package cl.duoc.makerforge.dao;

import cl.duoc.makerforge.model.EstadoOrden;
import cl.duoc.makerforge.model.PedidoImpresion;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PedidoDAO {
    void insertar(PedidoImpresion pedido) throws SQLException;
    void actualizar(PedidoImpresion pedido) throws SQLException;
    void actualizarEstado(String codigoOrden, EstadoOrden nuevoEstado) throws SQLException;
    void eliminar(String codigoOrden) throws SQLException;
    Optional<PedidoImpresion> buscarPorCodigo(String codigoOrden) throws SQLException;
    List<PedidoImpresion> listarTodos() throws SQLException;
    List<PedidoImpresion> listarActivos() throws SQLException;
    List<PedidoImpresion> listarPorEstado(EstadoOrden estado) throws SQLException;
}