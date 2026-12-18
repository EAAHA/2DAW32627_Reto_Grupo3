package com.grupo3.dao;

import com.grupo3.model.Usuario;
import com.grupo3.util.ConexionBD;
import com.grupo3.util.PasswordUtil;
import com.grupo3.util.ReglaNegocioException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Acceso a datos para la gestión de usuarios registrados (RS_USUARIOS).
 */
public class UsuarioDAO {

    /**
     * Busca un usuario por nombre de usuario o correo electrónico.
     */
    public Usuario buscarPorCredencial(String identificador) throws SQLException {
        String sql = "SELECT id_usuario, nombre_usuario, email, password_hash, descripcion, foto_perfil "
                + "FROM RS_USUARIOS WHERE nombre_usuario = ? OR email = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, identificador);
            ps.setString(2, identificador);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    /**
     * Busca un usuario por su identificador numérico.
     */
    public Usuario buscarPorId(int idUsuario) throws SQLException {
        String sql = "SELECT id_usuario, nombre_usuario, email, password_hash, descripcion, foto_perfil "
                + "FROM RS_USUARIOS WHERE id_usuario = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    /**
     * Autentica un usuario validando su contraseña.
     */
    public Usuario autenticar(String identificador, String passwordPlano) throws SQLException {
        if (identificador == null || identificador.isBlank() || passwordPlano == null || passwordPlano.isEmpty()) {
            return null;
        }
        Usuario usuario = buscarPorCredencial(identificador.trim());
        if (usuario != null && PasswordUtil.verificar(passwordPlano, usuario.getPasswordHash())) {
            return usuario;
        }
        return null;
    }

    /**
     * Registra un nuevo usuario en RS_USUARIOS verificando unicidad de nombre y correo.
     */
    public Usuario registrar(String nombreUsuario, String email, String passwordPlano, String descripcion)
            throws SQLException, ReglaNegocioException {
        String nombreLimpio = nombreUsuario != null ? nombreUsuario.trim() : "";
        String emailLimpio = email != null ? email.trim().toLowerCase() : "";

        if (nombreLimpio.length() < 3 || nombreLimpio.length() > 50) {
            throw new ReglaNegocioException("El nombre de usuario debe tener entre 3 y 50 caracteres.");
        }
        if (!emailLimpio.contains("@") || emailLimpio.length() > 100) {
            throw new ReglaNegocioException("Introduce un correo electrónico válido.");
        }
        if (passwordPlano == null || passwordPlano.length() < 6) {
            throw new ReglaNegocioException("La contraseña debe tener al menos 6 caracteres.");
        }

        try (Connection con = ConexionBD.obtenerConexion()) {
            if (existeValor(con, "nombre_usuario", nombreLimpio)) {
                throw new ReglaNegocioException("El nombre de usuario ya está en uso.");
            }
            if (existeValor(con, "email", emailLimpio)) {
                throw new ReglaNegocioException("El correo electrónico ya está registrado.");
            }

            String sql = "INSERT INTO RS_USUARIOS (nombre_usuario, email, password_hash, descripcion, foto_perfil) "
                    + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nombreLimpio);
                ps.setString(2, emailLimpio);
                ps.setString(3, PasswordUtil.hashSha256(passwordPlano));
                ps.setString(4, (descripcion != null && !descripcion.isBlank()) ? descripcion.trim() : null);
                ps.setString(5, "assets/img/avatar-default.svg");
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        Usuario nuevo = new Usuario();
                        nuevo.setIdUsuario(keys.getInt(1));
                        nuevo.setNombreUsuario(nombreLimpio);
                        nuevo.setEmail(emailLimpio);
                        nuevo.setDescripcion(descripcion);
                        nuevo.setFotoPerfil("assets/img/avatar-default.svg");
                        return nuevo;
                    }
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID del usuario registrado.");
    }

    private boolean existeValor(Connection con, String columna, String valor) throws SQLException {
        String sql = "SELECT 1 FROM RS_USUARIOS WHERE " + columna + " = ? LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setNombreUsuario(rs.getString("nombre_usuario"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setDescripcion(rs.getString("descripcion"));
        u.setFotoPerfil(rs.getString("foto_perfil"));
        return u;
    }
}
