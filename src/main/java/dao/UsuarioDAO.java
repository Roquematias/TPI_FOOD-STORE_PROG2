package dao;

import config.conexion_db;
import entities.Usuario;
import enums.Rol;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public void guardar(Usuario usuario) {
        String sql = "INSERT INTO usuario (nombre, apellido, mail, celular, contrasenia, rol, eliminado) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = config.conexion_db.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getApellido());
            stmt.setString(3, usuario.getMail());
            stmt.setString(4, usuario.getCelular());
            stmt.setString(5, usuario.getContasenia());
            stmt.setString(6, usuario.getRol().name());
            stmt.setBoolean(7, false);

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    usuario.setId(generatedKeys.getLong(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al guardar usuario: " + e.getMessage());
        }
    }

    public List<Usuario> listarTodo() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, mail, celular, rol FROM usuario WHERE eliminado = 0";

        try (Connection conn = config.conexion_db.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getLong("id"));
                u.setNombre(rs.getString("nombre"));
                u.setApellido(rs.getString("apellido"));
                u.setMail(rs.getString("mail"));
                u.setCelular(rs.getString("celular"));

                try {
                    u.setRol(enums.Rol.valueOf(rs.getString("rol")));
                } catch (Exception e) {
                    u.setRol(enums.Rol.USUARIO);
                }
                lista.add(u);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar usuarios: " + e.getMessage());
        }
        return lista;
    }

    public void eliminarLogica(Long id) {
        String sql = "UPDATE usuario SET eliminado = 1 WHERE id = ?";
        try (Connection conn = conexion_db.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            int filasAfectadas = stmt.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("¡Usuario desactivado con éxito!");
            } else {
                System.out.println("No se encontró el ID del usuario.");
            }
        } catch (SQLException e) {
            System.err.println("Error al eliminar usuario: " + e.getMessage());
        }
    }
}