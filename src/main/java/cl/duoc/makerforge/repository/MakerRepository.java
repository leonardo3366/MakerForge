package cl.duoc.makerforge.repository;

import cl.duoc.makerforge.dao.ClienteDAO;
import cl.duoc.makerforge.dao.PedidoDAO;
import cl.duoc.makerforge.model.ClienteMaker;
import cl.duoc.makerforge.model.EstadoOrden;
import cl.duoc.makerforge.model.PedidoImpresion;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MakerRepository {

    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;

    public MakerRepository(PedidoDAO pedidoDAO, ClienteDAO clienteDAO) {
        this.pedidoDAO = Objects.requireNonNull(pedidoDAO, "pedidoDAO no puede ser nulo.");
        this.clienteDAO = Objects.requireNonNull(clienteDAO, "clienteDAO no puede ser nulo.");
    }

    public List<PedidoImpresion> obtenerTodosLosPedidos() throws SQLException {
        return pedidoDAO.listarTodos();
    }

    public List<PedidoImpresion> obtenerPedidosActivos() throws SQLException {
        return pedidoDAO.listarActivos();
    }

    public List<PedidoImpresion> obtenerPedidosEliminados() throws SQLException {
        return pedidoDAO.listarPorEstado(EstadoOrden.ELIMINADO);
    }

    public Optional<PedidoImpresion> buscarPedidoPorCodigo(String codigoOrden) throws SQLException {
        return pedidoDAO.buscarPorCodigo(codigoOrden);
    }

    public void insertarPedido(PedidoImpresion pedido) throws SQLException {
        pedidoDAO.insertar(pedido);
    }

    public void actualizarPedido(PedidoImpresion pedido) throws SQLException {
        pedidoDAO.actualizar(pedido);
    }

    public void actualizarEstadoPedido(String codigoOrden, EstadoOrden nuevoEstado) throws SQLException {
        pedidoDAO.actualizarEstado(codigoOrden, nuevoEstado);
    }

    public void eliminarFisicamentePedido(String codigoOrden) throws SQLException {
        pedidoDAO.eliminar(codigoOrden);
    }

    public List<ClienteMaker> obtenerTodosLosClientes() throws SQLException {
        return clienteDAO.listarTodos();
    }

    public Optional<ClienteMaker> buscarClientePorRut(String rut) throws SQLException {
        return clienteDAO.buscarPorRut(rut);
    }

    public void insertarCliente(ClienteMaker cliente) throws SQLException {
        clienteDAO.insertar(cliente);
    }

    public void actualizarCliente(ClienteMaker cliente) throws SQLException {
        clienteDAO.actualizar(cliente);
    }
}