package dao;



import config.conexion_db;
import entities.Producto;
import entities.Categoria;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {


    public List<Producto> listarTodo() {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT id, nombre, precio, stock, categoria_id, eliminado FROM producto WHERE eliminado = 0";

        try (Connection conn = conexion_db.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Producto prod = new Producto();
                prod.setId(rs.getLong("id"));
                prod.setNombre(rs.getString("nombre"));
                prod.setPrecio(rs.getDouble("precio"));
                prod.setStock(rs.getInt("stock"));
                prod.setEliminado(rs.getBoolean("eliminado"));

                Categoria cat = new Categoria();
                cat.setId(rs.getLong("categoria_id"));
                cat.setNombre("ID: " + rs.getInt("categoria_id"));
                prod.setCategoria(cat);

                productos.add(prod);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar productos: " + e.getMessage());
        }
        return productos;
    }

    public void guardar(Producto producto) {
        String sql = "INSERT INTO producto (nombre, precio, stock, categoria_id, eliminado) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = conexion_db.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, producto.getNombre());
            stmt.setDouble(2, producto.getPrecio());
            stmt.setInt(3, producto.getStock());

            if (producto.getCategoria() != null) {
                stmt.setLong(4, producto.getCategoria().getId());
            } else {
                System.err.println("Error: El producto debe tener una categoría asignada.");
                return;
            }

            stmt.setBoolean(5, producto.isEliminado());

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    producto.setId(generatedKeys.getLong(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al guardar producto: " + e.getMessage());
        }
    }

    public void eliminarLogica(Long id) {
        String sql = "UPDATE producto SET eliminado = 1 WHERE id = ?";
        try (Connection conn = conexion_db.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            int filasAfectadas = stmt.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("¡Producto desactivado con éxito!");
            } else {
                System.out.println("No se encontró el ID del producto.");
            }
        } catch (SQLException e) {
            System.err.println("Error al eliminar producto: " + e.getMessage());
        }
    }
}