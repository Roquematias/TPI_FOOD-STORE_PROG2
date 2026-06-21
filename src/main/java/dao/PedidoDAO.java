package dao;

import config.conexion_db;
import entities.Pedido;
import entities.DetallePedido;
import enums.Estado;
import entities.Usuario;
import entities.Producto;
import entities.Factura;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public void guardar(Pedido pedido) {
        String sqlFactura = "INSERT INTO factura (nro_comprobante, fecha_emision, eliminado) VALUES (?, ?, ?)";
        String sqlPedido = "INSERT INTO pedido (usuario_id, factura_id, fecha, total, estado, eliminado) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_pedido (pedido_id, producto_id, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
        String sqlUpdateStock = "UPDATE producto SET stock = stock - ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = config.conexion_db.getConexion();
            conn.setAutoCommit(false); // Transacción iniciada

            Long facturaIdGenerated = null;
            String nroComp = "FAC-" + System.currentTimeMillis(); // Genera un nro único basado en el tiempo
            try (PreparedStatement stmtFac = conn.prepareStatement(sqlFactura, Statement.RETURN_GENERATED_KEYS)) {
                stmtFac.setString(1, nroComp);
                stmtFac.setDate(2, Date.valueOf(pedido.getFecha()));
                stmtFac.setBoolean(3, false);
                stmtFac.executeUpdate();

                try (ResultSet gk = stmtFac.getGeneratedKeys()) {
                    if (gk.next()) {
                        facturaIdGenerated = gk.getLong(1);
                        Factura f = new Factura();
                        f.setId(facturaIdGenerated);
                        f.setNroComprobante(nroComp);
                        f.setFechaEmision(pedido.getFecha());
                        pedido.setFactura(f);
                    }
                }
            }

            try (PreparedStatement stmtPed = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                stmtPed.setLong(1, pedido.getUsuario().getId());
                stmtPed.setLong(2, facturaIdGenerated);
                stmtPed.setDate(3, Date.valueOf(pedido.getFecha()));
                stmtPed.setDouble(4, pedido.getTotal());
                stmtPed.setString(5, pedido.getEstado() != null ? pedido.getEstado().name() : "PENDIENTE");
                stmtPed.setBoolean(6, false);
                stmtPed.executeUpdate();

                try (ResultSet generatedKeys = stmtPed.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        pedido.setId(generatedKeys.getLong(1));
                    }
                }
            }

            try (PreparedStatement stmtDet = conn.prepareStatement(sqlDetalle);
                 PreparedStatement stmtStock = conn.prepareStatement(sqlUpdateStock)) {

                for (DetallePedido det : pedido.getDetalles()) {
                    stmtDet.setLong(1, pedido.getId());
                    stmtDet.setLong(2, det.getProducto().getId());
                    stmtDet.setInt(3, det.getCantidad());
                    stmtDet.setDouble(4, det.getProducto().getPrecio());
                    stmtDet.addBatch();

                    stmtStock.setInt(1, det.getCantidad());
                    stmtStock.setLong(2, det.getProducto().getId());
                    stmtStock.addBatch();
                }
                stmtDet.executeBatch();
                stmtStock.executeBatch();
            }

            conn.commit();
            System.out.println("¡Pedido registrado, Factura 1-1 emitida y Stock actualizado con éxito!");

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); System.err.println("Rollback ejecutado."); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            System.err.println("Error al guardar el pedido con su factura: " + e.getMessage());
        } finally {
            if (conn != null) { try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); } }
        }
    }

    public List<Pedido> listarTodo() {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT p.id, p.usuario_id, p.fecha, p.total, p.estado, f.nro_comprobante, f.fecha_emision " +
                "FROM pedido p " +
                "LEFT JOIN factura f ON p.factura_id = f.id " +
                "WHERE p.eliminado = 0";

        try (Connection conn = config.conexion_db.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Pedido ped = new Pedido();
                ped.setId(rs.getLong("id"));
                ped.setFecha(rs.getDate("fecha").toLocalDate());
                ped.setTotal(rs.getDouble("total"));

                Usuario usr = new Usuario();
                usr.setId(rs.getLong("usuario_id"));
                ped.setUsuario(usr);

                try {
                    ped.setEstado(Estado.valueOf(rs.getString("estado")));
                } catch (Exception e) {
                    ped.setEstado(Estado.PENDIENTE);
                }

                if (rs.getString("nro_comprobante") != null) {
                    Factura f = new Factura();
                    f.setNroComprobante(rs.getString("nro_comprobante"));
                    f.setFechaEmision(rs.getDate("fecha_emision").toLocalDate());
                    ped.setFactura(f);
                }

                pedidos.add(ped);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar pedidos con facturas: " + e.getMessage());
        }
        return pedidos;
    }

    public List<DetallePedido> buscarDetallesPorPedidoId(Long pedidoId) {
        List<DetallePedido> detalles = new ArrayList<>();
        String sql = "SELECT dp.cantidad, dp.precio_unitario, p.nombre " +
                "FROM detalle_pedido dp " +
                "JOIN producto p ON dp.producto_id = p.id " +
                "WHERE dp.pedido_id = ?";

        try (Connection conn = conexion_db.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, pedidoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    DetallePedido detalle = new DetallePedido();
                    detalle.setCantidad(rs.getInt("cantidad"));
                    detalle.setSubtotal(rs.getDouble("precio_unitario") * rs.getInt("cantidad"));

                    Producto prod = new Producto();
                    prod.setNombre(rs.getString("nombre"));
                    prod.setPrecio(rs.getDouble("precio_unitario"));

                    detalle.setProducto(prod);
                    detalles.add(detalle);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar los detalles del pedido: " + e.getMessage());
        }
        return detalles;
    }

    public void actualizarEstadoYPago(Long id, String nuevoEstado, String nuevaFormaPago) {
        String sqlCheck = "SELECT COUNT(*) FROM pedido WHERE id = ? AND eliminado = 0";
        String sqlUpdate = "UPDATE pedido SET estado = ?, forma_pago = ? WHERE id = ?";

        try (Connection conn = config.conexion_db.getConexion()) {

            try (PreparedStatement stmtCheck = conn.prepareStatement(sqlCheck)) {
                stmtCheck.setLong(1, id);
                try (ResultSet rs = stmtCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        throw new exception.EntityNotFoundException("No se encontró ningún pedido activo con el ID: " + id);
                    }
                }
            }

            try (PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate)) {
                stmtUpdate.setString(1, nuevoEstado);
                stmtUpdate.setString(2, nuevaFormaPago);
                stmtUpdate.setLong(3, id);
                stmtUpdate.executeUpdate();
                System.out.println("¡Pedido actualizado con éxito en la Base de Datos!");
            }

        } catch (SQLException e) {
            System.err.println("Error de base de datos al actualizar el pedido: " + e.getMessage());
        }
    }

    public void eliminarLogica(Long id) {
        String sqlCheck = "SELECT COUNT(*) FROM pedido WHERE id = ? AND eliminado = 0";
        String sqlUpdate = "UPDATE pedido SET eliminado = 1 WHERE id = ?";

        try (Connection conn = config.conexion_db.getConexion()) {

            try (PreparedStatement stmtCheck = conn.prepareStatement(sqlCheck)) {
                stmtCheck.setLong(1, id);
                try (ResultSet rs = stmtCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        throw new exception.EntityNotFoundException("No se encontró ningún pedido activo con el ID: " + id);
                    }
                }
            }

            try (PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate)) {
                stmtUpdate.setLong(1, id);
                stmtUpdate.executeUpdate();
                System.out.println("¡Pedido eliminado (baja lógica) con éxito!");
            }

        } catch (SQLException e) {
            System.err.println("Error al eliminar el pedido: " + e.getMessage());
        }
    }
}