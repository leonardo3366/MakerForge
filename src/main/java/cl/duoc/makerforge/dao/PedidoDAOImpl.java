package cl.duoc.makerforge.dao;

import cl.duoc.makerforge.exception.DatoInvalidoException;
import cl.duoc.makerforge.model.*;
import cl.duoc.makerforge.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PedidoDAOImpl implements PedidoDAO {

    @Override
    public void insertar(PedidoImpresion pedido) throws SQLException {
        String sql = """
            INSERT INTO pedido_impresion
            (codigo_orden, tipo_pieza, nombre_pieza, peso_gramos, urgente, estado, rut_cliente,
             material_fdm, porcentaje_relleno, tipo_resina, curado_uv_extendido, densidad_refuerzo, temperatura_camara)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametros(ps, pedido, true);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se insertó ninguna fila en pedido_impresion.");
            }
        }
    }

    @Override
    public void actualizar(PedidoImpresion pedido) throws SQLException {
        String sql = """
            UPDATE pedido_impresion SET
            tipo_pieza = ?, nombre_pieza = ?, peso_gramos = ?, urgente = ?, estado = ?, rut_cliente = ?,
            material_fdm = ?, porcentaje_relleno = ?, tipo_resina = ?, curado_uv_extendido = ?,
            densidad_refuerzo = ?, temperatura_camara = ?
            WHERE codigo_orden = ?
            """;
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametros(ps, pedido, false);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró la orden para actualizar: " + pedido.getCodigoOrden());
            }
        }
    }

    @Override
    public void actualizarEstado(String codigoOrden, EstadoOrden nuevoEstado) throws SQLException {
        String sql = "UPDATE pedido_impresion SET estado = ? WHERE codigo_orden = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.name());
            ps.setString(2, codigoOrden);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró la orden para actualizar estado: " + codigoOrden);
            }
        }
    }

    @Override
    public void eliminar(String codigoOrden) throws SQLException {
        String sql = "DELETE FROM pedido_impresion WHERE codigo_orden = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoOrden);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró la orden a eliminar.");
            }
        }
    }

    @Override
    public Optional<PedidoImpresion> buscarPorCodigo(String codigoOrden) throws SQLException {
        String sql = """
            SELECT p.*, c.nombre_completo, c.telefono
            FROM pedido_impresion p
            INNER JOIN cliente_maker c ON p.rut_cliente = c.rut
            WHERE p.codigo_orden = ?
            """;
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoOrden.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapearPedido(rs));
            }
        } catch (DatoInvalidoException e) {
            throw new SQLException("Error de integridad en datos leídos: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<PedidoImpresion> listarTodos() throws SQLException {
        List<PedidoImpresion> lista = new ArrayList<>();
        String sql = """
            SELECT p.*, c.nombre_completo, c.telefono
            FROM pedido_impresion p
            INNER JOIN cliente_maker c ON p.rut_cliente = c.rut
            ORDER BY p.codigo_orden ASC
            """;
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPedido(rs));
            }
        } catch (DatoInvalidoException e) {
            throw new SQLException("Error al reconstruir objetos del modelo: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<PedidoImpresion> listarActivos() throws SQLException {
        List<PedidoImpresion> lista = new ArrayList<>();
        String sql = """
            SELECT p.*, c.nombre_completo, c.telefono
            FROM pedido_impresion p
            INNER JOIN cliente_maker c ON p.rut_cliente = c.rut
            WHERE p.estado <> ?
            ORDER BY p.codigo_orden ASC
            """;
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, EstadoOrden.ELIMINADO.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPedido(rs));
                }
            }
        } catch (DatoInvalidoException e) {
            throw new SQLException("Error al reconstruir objetos del modelo: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<PedidoImpresion> listarPorEstado(EstadoOrden estado) throws SQLException {
        List<PedidoImpresion> lista = new ArrayList<>();
        String sql = """
            SELECT p.*, c.nombre_completo, c.telefono
            FROM pedido_impresion p
            INNER JOIN cliente_maker c ON p.rut_cliente = c.rut
            WHERE p.estado = ?
            ORDER BY p.codigo_orden ASC
            """;
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPedido(rs));
                }
            }
        } catch (DatoInvalidoException e) {
            throw new SQLException("Error al reconstruir objetos del modelo: " + e.getMessage(), e);
        }
        return lista;
    }

    private void asignarParametros(PreparedStatement ps, PedidoImpresion p, boolean esInsert) throws SQLException {
        int idx = 1;
        if (esInsert) ps.setString(idx++, p.getCodigoOrden());

        ps.setString(idx++, p.getTipoTecnologia());
        ps.setString(idx++, p.getNombrePieza());
        ps.setDouble(idx++, p.getPesoGramos());
        ps.setBoolean(idx++, p.isUrgente());
        ps.setString(idx++, p.getEstado().name());
        ps.setString(idx++, p.getCliente().getRut());

        ps.setNull(idx, Types.VARCHAR);
        ps.setNull(idx + 1, Types.INTEGER);
        ps.setNull(idx + 2, Types.VARCHAR);
        ps.setNull(idx + 3, Types.BOOLEAN);
        ps.setNull(idx + 4, Types.VARCHAR);
        ps.setNull(idx + 5, Types.INTEGER);

        if (p instanceof PiezaFilamentoFDM fdm) {
            ps.setString(idx, fdm.getMaterial().name());
            ps.setInt(idx + 1, fdm.getPorcentajeRelleno());
        } else if (p instanceof PiezaResinaSLA sla) {
            ps.setString(idx + 2, sla.getTipoResina().name());
            ps.setBoolean(idx + 3, sla.isCuradoUvExtendido());
        } else if (p instanceof PiezaFibraCarbono cf) {
            ps.setString(idx + 4, cf.getDensidadRefuerzo().name());
            ps.setInt(idx + 5, cf.getTemperaturaCamara());
        }

        if (!esInsert) ps.setString(idx + 6, p.getCodigoOrden());
    }

    private PedidoImpresion mapearPedido(ResultSet rs) throws SQLException, DatoInvalidoException {
        ClienteMaker cliente = new ClienteMaker(
                rs.getString("rut_cliente"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo_orden");
        String tipo = rs.getString("tipo_pieza");
        String nombrePieza = rs.getString("nombre_pieza");
        double peso = rs.getDouble("peso_gramos");
        boolean urgente = rs.getBoolean("urgente");
        EstadoOrden estado = EstadoOrden.valueOf(rs.getString("estado"));

        return switch (tipo) {
            case "FDM" -> new PiezaFilamentoFDM(
                    codigo, nombrePieza, peso, urgente, estado, cliente,
                    MaterialFDM.valueOf(rs.getString("material_fdm")),
                    rs.getInt("porcentaje_relleno")
            );
            case "SLA" -> new PiezaResinaSLA(
                    codigo, nombrePieza, peso, urgente, estado, cliente,
                    TipoResina.valueOf(rs.getString("tipo_resina")),
                    rs.getBoolean("curado_uv_extendido")
            );
            case "FIBRA_CARBONO" -> new PiezaFibraCarbono(
                    codigo, nombrePieza, peso, urgente, estado, cliente,
                    DensidadRefuerzo.valueOf(rs.getString("densidad_refuerzo")),
                    rs.getInt("temperatura_camara")
            );
            default -> throw new DatoInvalidoException("Tipo de pieza desconocido en BD: " + tipo);
        };
    }
}