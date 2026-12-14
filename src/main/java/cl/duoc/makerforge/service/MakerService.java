package cl.duoc.makerforge.service;

import cl.duoc.makerforge.exception.DatoInvalidoException;
import cl.duoc.makerforge.exception.ReglaNegocioException;
import cl.duoc.makerforge.model.ClienteMaker;
import cl.duoc.makerforge.model.EstadoOrden;
import cl.duoc.makerforge.model.PedidoImpresion;
import cl.duoc.makerforge.repository.MakerRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MakerService {

    public static final String REGLA_ACTIVA = "R4";

    private final MakerRepository repository;

    public MakerService(MakerRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository no puede ser nulo.");
    }

    public List<PedidoImpresion> obtenerPedidosActivos() throws SQLException {
        return repository.obtenerPedidosActivos();
    }

    public List<PedidoImpresion> obtenerPedidosEliminados() throws SQLException {
        return repository.obtenerPedidosEliminados();
    }

    public List<ClienteMaker> obtenerTodosLosClientes() throws SQLException {
        return repository.obtenerTodosLosClientes();
    }

    public Optional<ClienteMaker> buscarClientePorRut(String rut) throws SQLException {
        return repository.buscarClientePorRut(rut);
    }

    public void registrarPedido(PedidoImpresion nuevoPedido, boolean registrarClienteSiNoExiste)
            throws SQLException, ReglaNegocioException, DatoInvalidoException {

        if (nuevoPedido.getEstado() == EstadoOrden.ELIMINADO) {
            nuevoPedido.setEstado(EstadoOrden.EN_COLA);
        }

        if (repository.buscarPedidoPorCodigo(nuevoPedido.getCodigoOrden()).isPresent()) {
            throw new DatoInvalidoException("El código " + nuevoPedido.getCodigoOrden() + " ya existe en el sistema.");
        }

        List<PedidoImpresion> activos = repository.obtenerPedidosActivos();

        if ("R2".equals(REGLA_ACTIVA)) {
            String rutNuevo = normalizarRut(nuevoPedido.getCliente().getRut());
            long countCliente = activos.stream()
                    .filter(p -> normalizarRut(p.getCliente().getRut()).equals(rutNuevo))
                    .count();
            if (countCliente >= 4) {
                throw new ReglaNegocioException("Límite alcanzado (R2): El cliente ya posee el máximo de 4 órdenes.");
            }
        }

        if ("R3".equals(REGLA_ACTIVA)) {
            String tipo = nuevoPedido.getTipoTecnologia();
            long activosTipo = activos.stream()
                    .filter(p -> p.getTipoTecnologia().equals(tipo) && p.getEstado() != EstadoOrden.DESPACHADO)
                    .count();
            int limite = switch (tipo) {
                case "FDM" -> 10;
                case "SLA" -> 6;
                case "FIBRA_CARBONO" -> 4;
                default -> 10;
            };
            if (activosTipo >= limite) {
                throw new ReglaNegocioException("Capacidad máxima alcanzada (R3) para " + tipo + " (" + limite + " en taller).");
            }
        }

        Optional<ClienteMaker> clienteExistente = repository.buscarClientePorRut(nuevoPedido.getCliente().getRut());
        if (clienteExistente.isEmpty()) {
            if (registrarClienteSiNoExiste) {
                repository.insertarCliente(nuevoPedido.getCliente());
            } else {
                throw new DatoInvalidoException("El cliente no está registrado.");
            }
        } else {
            repository.actualizarCliente(nuevoPedido.getCliente());
        }

        repository.insertarPedido(nuevoPedido);
    }

    public void editarPedido(PedidoImpresion pedidoEditado)
            throws SQLException, ReglaNegocioException, DatoInvalidoException {

        PedidoImpresion anterior = repository.buscarPedidoPorCodigo(pedidoEditado.getCodigoOrden())
                .orElseThrow(() -> new DatoInvalidoException("La orden a editar no existe."));

        if ("R1".equals(REGLA_ACTIVA)) {
            if (anterior.getEstado() == EstadoOrden.DESPACHADO) {
                throw new ReglaNegocioException("Regla R1: Una orden en estado DESPACHADO no puede editarse.");
            }
            EstadoOrden estadoPrevio = anterior.getEstado();
            EstadoOrden estadoNuevo = pedidoEditado.getEstado();
            if (estadoNuevo != estadoPrevio && estadoNuevo != estadoPrevio.siguiente()) {
                throw new ReglaNegocioException("Regla R1: El estado solo puede avanzar de "
                        + estadoPrevio.getEtiqueta() + " a " + estadoPrevio.siguiente().getEtiqueta() + ".");
            }
        }

        repository.actualizarCliente(pedidoEditado.getCliente());
        repository.actualizarPedido(pedidoEditado);
    }

    public void eliminarPedidoLogicamente(PedidoImpresion pedido)
            throws SQLException, ReglaNegocioException, DatoInvalidoException {
        if (pedido == null) {
            throw new ReglaNegocioException("Debe seleccionar una orden para eliminar.");
        }
        if ("R1".equals(REGLA_ACTIVA) && pedido.getEstado() == EstadoOrden.DESPACHADO) {
            throw new ReglaNegocioException("Regla R1: No se puede eliminar una orden en estado DESPACHADO.");
        }
        if (pedido.getEstado() == EstadoOrden.ELIMINADO) {
            throw new ReglaNegocioException("La orden ya se encuentra en estado Eliminado.");
        }
        repository.actualizarEstadoPedido(pedido.getCodigoOrden(), EstadoOrden.ELIMINADO);
        pedido.setEstado(EstadoOrden.ELIMINADO);
    }

    public void restaurarPedido(PedidoImpresion pedido)
            throws SQLException, ReglaNegocioException, DatoInvalidoException {
        if (pedido == null) {
            throw new ReglaNegocioException("Debe seleccionar una orden eliminada para restaurar.");
        }
        if (pedido.getEstado() != EstadoOrden.ELIMINADO) {
            throw new ReglaNegocioException("Solo se pueden restaurar órdenes en estado Eliminado.");
        }
        EstadoOrden estadoRestaurado = EstadoOrden.EN_COLA;
        repository.actualizarEstadoPedido(pedido.getCodigoOrden(), estadoRestaurado);
        pedido.setEstado(estadoRestaurado);
    }

    public double calcularValorEfectivo(PedidoImpresion pedido, List<PedidoImpresion> todos) {
        if ("R4".equals(REGLA_ACTIVA)) {
            String rutObjetivo = normalizarRut(pedido.getCliente().getRut());
            long cantidadDelCliente = todos.stream()
                    .filter(p -> p.getEstado() != EstadoOrden.ELIMINADO)
                    .filter(p -> normalizarRut(p.getCliente().getRut()).equals(rutObjetivo))
                    .count();
            if (cantidadDelCliente >= 3) {
                return pedido.calcularCotizacion(10.0);
            }
        }
        return pedido.calcularCotizacion();
    }

    private String normalizarRut(String rut) {
        if (rut == null) {
            return "";
        }
        return rut.replace(".", "")
                .replace("-", "")
                .replaceAll("\\s+", "")
                .toUpperCase();
    }
}