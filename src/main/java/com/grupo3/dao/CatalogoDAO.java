package com.grupo3.dao;

import com.grupo3.model.Autor;
import com.grupo3.model.Categoria;
import com.grupo3.model.Editorial;
import com.grupo3.model.Libro;
import com.grupo3.util.ConexionBD;
import com.grupo3.util.ReglaNegocioException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para el catálogo bibliográfico: categorías, editoriales, autores y libros.
 */
public class CatalogoDAO {

    /**
     * Lista todas las categorías ordenadas por jerarquía (padre e hija).
     */
    public List<Categoria> listarCategorias() throws SQLException {
        String sql = "SELECT c.id_categoria, c.id_categoria_padre, c.nombre, p.nombre AS nombre_padre "
                + "FROM CV_CATEGORIAS c "
                + "LEFT JOIN CV_CATEGORIAS p ON c.id_categoria_padre = p.id_categoria "
                + "ORDER BY COALESCE(p.nombre, c.nombre), c.id_categoria_padre IS NOT NULL, c.nombre";
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Categoria cat = new Categoria();
                cat.setIdCategoria(rs.getInt("id_categoria"));
                int padre = rs.getInt("id_categoria_padre");
                cat.setIdCategoriaPadre(rs.wasNull() ? null : padre);
                cat.setNombre(rs.getString("nombre"));
                cat.setNombrePadre(rs.getString("nombre_padre"));
                lista.add(cat);
            }
        }
        return lista;
    }

    /**
     * Lista todas las editoriales ordenadas alfabéticamente.
     */
    public List<Editorial> listarEditoriales() throws SQLException {
        String sql = "SELECT id_editorial, nombre FROM CV_EDITORIALES ORDER BY nombre";
        List<Editorial> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Editorial ed = new Editorial();
                ed.setIdEditorial(rs.getInt("id_editorial"));
                ed.setNombre(rs.getString("nombre"));
                lista.add(ed);
            }
        }
        return lista;
    }

    /**
     * Lista todos los libros del catálogo (opcionalmente filtrados por título o ISBN).
     */
    public List<Libro> buscarLibros(String texto) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT l.id_libro, l.titulo, l.isbn, l.descripcion, l.id_editorial, e.nombre AS nombre_editorial, "
                        + "l.id_categoria, c.nombre AS nombre_categoria, "
                        + "GROUP_CONCAT(a.nombre ORDER BY la.orden SEPARATOR ', ') AS autores_texto "
                        + "FROM CV_LIBROS l "
                        + "JOIN CV_EDITORIALES e ON l.id_editorial = e.id_editorial "
                        + "JOIN CV_CATEGORIAS c ON l.id_categoria = c.id_categoria "
                        + "LEFT JOIN CV_LIBROS_AUTORES la ON l.id_libro = la.id_libro "
                        + "LEFT JOIN CV_AUTORES a ON la.id_autor = a.id_autor ");

        boolean tieneFiltro = texto != null && !texto.isBlank();
        if (tieneFiltro) {
            sql.append("WHERE l.titulo LIKE ? OR l.isbn LIKE ? OR a.nombre LIKE ? ");
        }
        sql.append("GROUP BY l.id_libro, l.titulo, l.isbn, l.descripcion, l.id_editorial, e.nombre, l.id_categoria, c.nombre ");
        sql.append("ORDER BY l.titulo");

        List<Libro> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (tieneFiltro) {
                String patron = "%" + texto.trim() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
                ps.setString(3, patron);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearLibro(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Obtiene la ficha completa de un libro por su ID, incluyendo su lista ordenada de autores.
     */
    public Libro buscarLibroPorId(int idLibro) throws SQLException {
        String sql = "SELECT l.id_libro, l.titulo, l.isbn, l.descripcion, l.id_editorial, e.nombre AS nombre_editorial, "
                + "l.id_categoria, c.nombre AS nombre_categoria, "
                + "GROUP_CONCAT(a.nombre ORDER BY la.orden SEPARATOR ', ') AS autores_texto "
                + "FROM CV_LIBROS l "
                + "JOIN CV_EDITORIALES e ON l.id_editorial = e.id_editorial "
                + "JOIN CV_CATEGORIAS c ON l.id_categoria = c.id_categoria "
                + "LEFT JOIN CV_LIBROS_AUTORES la ON l.id_libro = la.id_libro "
                + "LEFT JOIN CV_AUTORES a ON la.id_autor = a.id_autor "
                + "WHERE l.id_libro = ? "
                + "GROUP BY l.id_libro, l.titulo, l.isbn, l.descripcion, l.id_editorial, e.nombre, l.id_categoria, c.nombre";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idLibro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Libro libro = mapearLibro(rs);
                    libro.setAutores(cargarAutoresLibro(con, idLibro));
                    return libro;
                }
            }
        }
        return null;
    }

    /**
     * Registra un nuevo libro en el catálogo (RF-03) validando ISBN único (RN-10).
     * Permite indicar una editorial existente o crear una nueva, así como uno o varios autores separados por coma.
     */
    public int registrarLibro(String titulo, String isbn, String descripcion,
                              Integer idEditorial, String nuevaEditorial,
                              int idCategoria, String autoresCsv)
            throws SQLException, ReglaNegocioException {
        if (titulo == null || titulo.isBlank()) {
            throw new ReglaNegocioException("El título del libro es obligatorio.");
        }
        if (autoresCsv == null || autoresCsv.isBlank()) {
            throw new ReglaNegocioException("Debe indicar al menos un autor para el libro.");
        }

        String isbnLimpio = (isbn != null && !isbn.isBlank()) ? isbn.trim() : null;

        Connection con = ConexionBD.obtenerConexion();
        try {
            con.setAutoCommit(false);

            // RN-10: El ISBN, cuando existe, identifica un único libro del catálogo
            if (isbnLimpio != null) {
                try (PreparedStatement psCheck = con.prepareStatement("SELECT id_libro FROM CV_LIBROS WHERE isbn = ?")) {
                    psCheck.setString(1, isbnLimpio);
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (rs.next()) {
                            throw new ReglaNegocioException("Ya existe un libro registrado con el ISBN " + isbnLimpio + ".");
                        }
                    }
                }
            }

            int editorialFinal = resolverEditorial(con, idEditorial, nuevaEditorial);

            String sqlLibro = "INSERT INTO CV_LIBROS (titulo, isbn, descripcion, id_editorial, id_categoria) "
                    + "VALUES (?, ?, ?, ?, ?)";
            int idLibro;
            try (PreparedStatement psLibro = con.prepareStatement(sqlLibro, Statement.RETURN_GENERATED_KEYS)) {
                psLibro.setString(1, titulo.trim());
                psLibro.setString(2, isbnLimpio);
                psLibro.setString(3, (descripcion != null && !descripcion.isBlank()) ? descripcion.trim() : null);
                psLibro.setInt(4, editorialFinal);
                psLibro.setInt(5, idCategoria);
                psLibro.executeUpdate();
                try (ResultSet keys = psLibro.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se pudo obtener el ID del libro creado.");
                    }
                    idLibro = keys.getInt(1);
                }
            }

            String[] nombresAutores = autoresCsv.split(",");
            int orden = 1;
            for (String nombreRaw : nombresAutores) {
                String nombreAutor = nombreRaw.trim();
                if (!nombreAutor.isEmpty()) {
                    int idAutor = obtenerOCrearAutor(con, nombreAutor);
                    try (PreparedStatement psRel = con.prepareStatement(
                            "INSERT INTO CV_LIBROS_AUTORES (id_libro, id_autor, orden) VALUES (?, ?, ?)")) {
                        psRel.setInt(1, idLibro);
                        psRel.setInt(2, idAutor);
                        psRel.setInt(3, orden++);
                        psRel.executeUpdate();
                    }
                }
            }

            con.commit();
            return idLibro;
        } catch (SQLException | ReglaNegocioException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
            con.close();
        }
    }

    private int resolverEditorial(Connection con, Integer idEditorial, String nuevaEditorial)
            throws SQLException, ReglaNegocioException {
        if (nuevaEditorial != null && !nuevaEditorial.isBlank()) {
            String nombre = nuevaEditorial.trim();
            try (PreparedStatement ps = con.prepareStatement("SELECT id_editorial FROM CV_EDITORIALES WHERE nombre = ?")) {
                ps.setString(1, nombre);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
            try (PreparedStatement psIns = con.prepareStatement(
                    "INSERT INTO CV_EDITORIALES (nombre) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                psIns.setString(1, nombre);
                psIns.executeUpdate();
                try (ResultSet keys = psIns.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        }
        if (idEditorial != null && idEditorial > 0) {
            return idEditorial;
        }
        throw new ReglaNegocioException("Debe seleccionar una editorial o indicar el nombre de una nueva.");
    }

    private int obtenerOCrearAutor(Connection con, String nombreAutor) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT id_autor FROM CV_AUTORES WHERE nombre = ?")) {
            ps.setString(1, nombreAutor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        try (PreparedStatement psIns = con.prepareStatement(
                "INSERT INTO CV_AUTORES (nombre) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            psIns.setString(1, nombreAutor);
            psIns.executeUpdate();
            try (ResultSet keys = psIns.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo crear el autor: " + nombreAutor);
    }

    private List<Autor> cargarAutoresLibro(Connection con, int idLibro) throws SQLException {
        String sql = "SELECT a.id_autor, a.nombre FROM CV_AUTORES a "
                + "JOIN CV_LIBROS_AUTORES la ON a.id_autor = la.id_autor "
                + "WHERE la.id_libro = ? ORDER BY la.orden";
        List<Autor> autores = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idLibro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Autor a = new Autor();
                    a.setIdAutor(rs.getInt("id_autor"));
                    a.setNombre(rs.getString("nombre"));
                    autores.add(a);
                }
            }
        }
        return autores;
    }

    private Libro mapearLibro(ResultSet rs) throws SQLException {
        Libro l = new Libro();
        l.setIdLibro(rs.getInt("id_libro"));
        l.setTitulo(rs.getString("titulo"));
        l.setIsbn(rs.getString("isbn"));
        l.setDescripcion(rs.getString("descripcion"));
        l.setIdEditorial(rs.getInt("id_editorial"));
        l.setNombreEditorial(rs.getString("nombre_editorial"));
        l.setIdCategoria(rs.getInt("id_categoria"));
        l.setNombreCategoria(rs.getString("nombre_categoria"));
        l.setAutoresTexto(rs.getString("autores_texto"));
        return l;
    }
}
