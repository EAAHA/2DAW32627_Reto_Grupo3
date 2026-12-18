package com.grupo3.dao;

import com.grupo3.model.ImagenProducto;
import com.grupo3.model.Libro;
import com.grupo3.model.Producto;
import com.grupo3.util.ConexionBD;
import com.grupo3.util.ReglaNegocioException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Acceso a datos para anuncios de productos (CV_PRODUCTOS, CV_IMAGENES_PRODUCTO, CV_PROD_LIB).
 */
public class ProductoDAO {

    private static final Set<String> CONSERVACIONES_VALIDAS = new HashSet<>(
            Arrays.asList("Nuevo", "Como nuevo", "Bueno", "Aceptable"));

    private final CatalogoDAO catalogoDAO = new CatalogoDAO();

    /**
     * Busca productos disponibles aplicando filtros de texto, categoría, conservación,
     * rango de precios, ordenación y paginación (RF-05, RF-06).
     */
    public List<Producto> buscarDisponibles(String q, Integer idCategoria, String conservacion,
                                            BigDecimal precioMin, BigDecimal precioMax,
                                            String orden, int pagina, int tamPagina) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = construirWhereBusqueda(q, idCategoria, conservacion, precioMin, precioMax, params);

        String orderBy;
        if ("precio_asc".equals(orden)) {
            orderBy = "p.precio ASC, p.fecha_publicacion DESC";
        } else if ("precio_desc".equals(orden)) {
            orderBy = "p.precio DESC, p.fecha_publicacion DESC";
        } else if ("fecha_asc".equals(orden)) {
            orderBy = "p.fecha_publicacion ASC";
        } else {
            orderBy = "p.fecha_publicacion DESC";
        }

        int offset = Math.max(0, (pagina - 1) * tamPagina);

        String sql = "SELECT DISTINCT p.id_producto, p.id_vendedor, u.nombre_usuario AS nombre_vendedor, "
                + "p.id_categoria, c.nombre AS nombre_categoria, p.titulo, p.descripcion, "
                + "p.precio, p.conservacion, p.stock, p.estado, p.fecha_publicacion "
                + "FROM CV_PRODUCTOS p "
                + "JOIN RS_USUARIOS u ON p.id_vendedor = u.id_usuario "
                + "JOIN CV_CATEGORIAS c ON p.id_categoria = c.id_categoria "
                + "LEFT JOIN CV_PROD_LIB pl ON p.id_producto = pl.id_producto "
                + "LEFT JOIN CV_LIBROS l ON pl.id_libro = l.id_libro "
                + "LEFT JOIN CV_EDITORIALES e ON l.id_editorial = e.id_editorial "
                + "LEFT JOIN CV_LIBROS_AUTORES la ON l.id_libro = la.id_libro "
                + "LEFT JOIN CV_AUTORES a ON la.id_autor = a.id_autor "
                + where
                + " ORDER BY " + orderBy
                + " LIMIT ? OFFSET ?";

        List<Producto> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int idx = 1;
            for (Object param : params) {
                ps.setObject(idx++, param);
            }
            ps.setInt(idx++, tamPagina);
            ps.setInt(idx, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto p = mapearProductoBasico(rs);
                    p.setImagenes(cargarImagenes(con, p.getIdProducto()));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    /**
     * Cuenta el total de productos disponibles que coinciden con los filtros de búsqueda.
     */
    public int contarDisponibles(String q, Integer idCategoria, String conservacion,
                                 BigDecimal precioMin, BigDecimal precioMax) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = construirWhereBusqueda(q, idCategoria, conservacion, precioMin, precioMax, params);

        String sql = "SELECT COUNT(DISTINCT p.id_producto) "
                + "FROM CV_PRODUCTOS p "
                + "JOIN CV_CATEGORIAS c ON p.id_categoria = c.id_categoria "
                + "LEFT JOIN CV_PROD_LIB pl ON p.id_producto = pl.id_producto "
                + "LEFT JOIN CV_LIBROS l ON pl.id_libro = l.id_libro "
                + "LEFT JOIN CV_EDITORIALES e ON l.id_editorial = e.id_editorial "
                + "LEFT JOIN CV_LIBROS_AUTORES la ON l.id_libro = la.id_libro "
                + "LEFT JOIN CV_AUTORES a ON la.id_autor = a.id_autor "
                + where;

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int idx = 1;
            for (Object param : params) {
                ps.setObject(idx++, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private String construirWhereBusqueda(String q, Integer idCategoria, String conservacion,
                                          BigDecimal precioMin, BigDecimal precioMax,
                                          List<Object> params) {
        StringBuilder sb = new StringBuilder(" WHERE p.estado = 'Disponible' AND p.stock > 0 ");

        if (q != null && !q.isBlank()) {
            String patron = "%" + q.trim() + "%";
            sb.append(" AND (p.titulo LIKE ? OR p.descripcion LIKE ? OR l.titulo LIKE ? "
                    + "OR l.isbn LIKE ? OR e.nombre LIKE ? OR a.nombre LIKE ?) ");
            for (int i = 0; i < 6; i++) {
                params.add(patron);
            }
        }
        if (idCategoria != null && idCategoria > 0) {
            sb.append(" AND (p.id_categoria = ? OR c.id_categoria_padre = ?) ");
            params.add(idCategoria);
            params.add(idCategoria);
        }
        if (conservacion != null && !conservacion.isBlank() && CONSERVACIONES_VALIDAS.contains(conservacion)) {
            sb.append(" AND p.conservacion = ? ");
            params.add(conservacion);
        }
        if (precioMin != null && precioMin.compareTo(BigDecimal.ZERO) > 0) {
            sb.append(" AND p.precio >= ? ");
            params.add(precioMin);
        }
        if (precioMax != null && precioMax.compareTo(BigDecimal.ZERO) > 0) {
            sb.append(" AND p.precio <= ? ");
            params.add(precioMax);
        }
        return sb.toString();
    }

    /**
     * Obtiene el detalle completo de un anuncio (RF-07), incluyendo imágenes,
     * datos del vendedor y ficha del libro si está vinculado en CV_PROD_LIB.
     */
    public Producto obtenerDetalle(int idProducto) throws SQLException {
        String sql = "SELECT p.id_producto, p.id_vendedor, u.nombre_usuario AS nombre_vendedor, "
                + "u.foto_perfil AS foto_vendedor, u.descripcion AS descripcion_vendedor, "
                + "p.id_categoria, c.nombre AS nombre_categoria, p.titulo, p.descripcion, "
                + "p.precio, p.conservacion, p.stock, p.estado, p.fecha_publicacion, pl.id_libro "
                + "FROM CV_PRODUCTOS p "
                + "JOIN RS_USUARIOS u ON p.id_vendedor = u.id_usuario "
                + "JOIN CV_CATEGORIAS c ON p.id_categoria = c.id_categoria "
                + "LEFT JOIN CV_PROD_LIB pl ON p.id_producto = pl.id_producto "
                + "WHERE p.id_producto = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Producto p = mapearProductoBasico(rs);
                    p.setFotoVendedor(rs.getString("foto_vendedor"));
                    p.setDescripcionVendedor(rs.getString("descripcion_vendedor"));
                    p.setImagenes(cargarImagenes(con, idProducto));

                    int idLibro = rs.getInt("id_libro");
                    if (!rs.wasNull() && idLibro > 0) {
                        Libro libro = catalogoDAO.buscarLibroPorId(idLibro);
                        p.setLibro(libro);
                    }
                    return p;
                }
            }
        }
        return null;
    }

    /**
     * Lista todos los anuncios publicados por un vendedor (para su panel "Mis Anuncios").
     */
    public List<Producto> listarPorVendedor(int idVendedor) throws SQLException {
        String sql = "SELECT p.id_producto, p.id_vendedor, u.nombre_usuario AS nombre_vendedor, "
                + "p.id_categoria, c.nombre AS nombre_categoria, p.titulo, p.descripcion, "
                + "p.precio, p.conservacion, p.stock, p.estado, p.fecha_publicacion "
                + "FROM CV_PRODUCTOS p "
                + "JOIN RS_USUARIOS u ON p.id_vendedor = u.id_usuario "
                + "JOIN CV_CATEGORIAS c ON p.id_categoria = c.id_categoria "
                + "WHERE p.id_vendedor = ? "
                + "ORDER BY p.fecha_publicacion DESC";

        List<Producto> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVendedor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto p = mapearProductoBasico(rs);
                    p.setImagenes(cargarImagenes(con, p.getIdProducto()));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    /**
     * Resultado de publicar un anuncio: indica el ID del producto y si se ha agrupado stock
     * en un anuncio ya existente del mismo vendedor.
     */
    public static class ResultadoPublicacion {
        private final int idProducto;
        private final boolean agrupado;

        public ResultadoPublicacion(int idProducto, boolean agrupado) {
            this.idProducto = idProducto;
            this.agrupado = agrupado;
        }

        public int getIdProducto() {
            return idProducto;
        }

        public boolean isAgrupado() {
            return agrupado;
        }
    }

    /**
     * Crea un nuevo anuncio en estado Disponible o incrementa el stock si el vendedor
     * ya tiene un anuncio activo idéntico (mismo libro o mismo título+categoría,
     * misma conservación y mismo precio).
     */
    public ResultadoPublicacion crearProducto(Producto p, List<String> rutasImagenes, Integer idLibro)
            throws SQLException, ReglaNegocioException {
        validarDatosProducto(p);

        Connection con = ConexionBD.obtenerConexion();
        try {
            con.setAutoCommit(false);

            Integer idExistente = buscarAnuncioAgrupable(con, p, idLibro);
            if (idExistente != null) {
                try (PreparedStatement psUpd = con.prepareStatement(
                        "UPDATE CV_PRODUCTOS SET stock = stock + ? WHERE id_producto = ?")) {
                    psUpd.setInt(1, p.getStock());
                    psUpd.setInt(2, idExistente);
                    psUpd.executeUpdate();
                }
                con.commit();
                return new ResultadoPublicacion(idExistente, true);
            }

            String sql = "INSERT INTO CV_PRODUCTOS "
                    + "(id_vendedor, id_categoria, titulo, descripcion, precio, conservacion, stock, estado) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Disponible')";
            int idProducto;
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, p.getIdVendedor());
                ps.setInt(2, p.getIdCategoria());
                ps.setString(3, p.getTitulo().trim());
                ps.setString(4, p.getDescripcion().trim());
                ps.setBigDecimal(5, p.getPrecio());
                ps.setString(6, p.getConservacion());
                ps.setInt(7, p.getStock());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se pudo generar el identificador del anuncio.");
                    }
                    idProducto = keys.getInt(1);
                }
            }

            guardarImagenes(con, idProducto, rutasImagenes);

            if (idLibro != null && idLibro > 0) {
                try (PreparedStatement psLib = con.prepareStatement(
                        "INSERT INTO CV_PROD_LIB (id_producto, id_libro) VALUES (?, ?)")) {
                    psLib.setInt(1, idProducto);
                    psLib.setInt(2, idLibro);
                    psLib.executeUpdate();
                }
            }

            con.commit();
            return new ResultadoPublicacion(idProducto, false);
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
            con.close();
        }
    }

    private Integer buscarAnuncioAgrupable(Connection con, Producto p, Integer idLibro) throws SQLException {
        if (idLibro != null && idLibro > 0) {
            String sql = "SELECT pr.id_producto FROM CV_PRODUCTOS pr "
                    + "JOIN CV_PROD_LIB pl ON pr.id_producto = pl.id_producto "
                    + "WHERE pr.id_vendedor = ? AND pr.estado = 'Disponible' "
                    + "AND pl.id_libro = ? AND pr.conservacion = ? AND pr.precio = ? "
                    + "LIMIT 1 FOR UPDATE";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, p.getIdVendedor());
                ps.setInt(2, idLibro);
                ps.setString(3, p.getConservacion());
                ps.setBigDecimal(4, p.getPrecio());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
            return null;
        }

        String sql = "SELECT pr.id_producto FROM CV_PRODUCTOS pr "
                + "LEFT JOIN CV_PROD_LIB pl ON pr.id_producto = pl.id_producto "
                + "WHERE pr.id_vendedor = ? AND pr.estado = 'Disponible' "
                + "AND pl.id_producto IS NULL AND LOWER(TRIM(pr.titulo)) = LOWER(?) "
                + "AND pr.id_categoria = ? AND pr.conservacion = ? AND pr.precio = ? "
                + "LIMIT 1 FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getIdVendedor());
            ps.setString(2, p.getTitulo().trim());
            ps.setInt(3, p.getIdCategoria());
            ps.setString(4, p.getConservacion());
            ps.setBigDecimal(5, p.getPrecio());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return null;
    }

    /**
     * Actualiza un anuncio propio mientras esté en estado Disponible (RF-04).
     */
    public void actualizarProducto(Producto p, List<String> rutasImagenes, Integer idLibro, int idUsuarioActual)
            throws SQLException, ReglaNegocioException {
        validarDatosProducto(p);

        Connection con = ConexionBD.obtenerConexion();
        try {
            con.setAutoCommit(false);

            String sqlCheck = "SELECT id_vendedor, estado FROM CV_PRODUCTOS WHERE id_producto = ? FOR UPDATE";
            try (PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
                psCheck.setInt(1, p.getIdProducto());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next()) {
                        throw new ReglaNegocioException("El anuncio indicado no existe.");
                    }
                    if (rs.getInt("id_vendedor") != idUsuarioActual) {
                        throw new ReglaNegocioException("Solo el propietario puede modificar este anuncio.");
                    }
                    if (!"Disponible".equals(rs.getString("estado"))) {
                        throw new ReglaNegocioException("Solo se pueden modificar anuncios en estado Disponible.");
                    }
                }
            }

            String sqlUpd = "UPDATE CV_PRODUCTOS SET id_categoria = ?, titulo = ?, descripcion = ?, "
                    + "precio = ?, conservacion = ?, stock = ? WHERE id_producto = ?";
            try (PreparedStatement psUpd = con.prepareStatement(sqlUpd)) {
                psUpd.setInt(1, p.getIdCategoria());
                psUpd.setString(2, p.getTitulo().trim());
                psUpd.setString(3, p.getDescripcion().trim());
                psUpd.setBigDecimal(4, p.getPrecio());
                psUpd.setString(5, p.getConservacion());
                psUpd.setInt(6, p.getStock());
                psUpd.setInt(7, p.getIdProducto());
                psUpd.executeUpdate();
            }

            if (rutasImagenes != null && !rutasImagenes.isEmpty()) {
                try (PreparedStatement psDelImg = con.prepareStatement(
                        "DELETE FROM CV_IMAGENES_PRODUCTO WHERE id_producto = ?")) {
                    psDelImg.setInt(1, p.getIdProducto());
                    psDelImg.executeUpdate();
                }
                guardarImagenes(con, p.getIdProducto(), rutasImagenes);
            }

            try (PreparedStatement psDelLib = con.prepareStatement(
                    "DELETE FROM CV_PROD_LIB WHERE id_producto = ?")) {
                psDelLib.setInt(1, p.getIdProducto());
                psDelLib.executeUpdate();
            }
            if (idLibro != null && idLibro > 0) {
                try (PreparedStatement psLib = con.prepareStatement(
                        "INSERT INTO CV_PROD_LIB (id_producto, id_libro) VALUES (?, ?)")) {
                    psLib.setInt(1, p.getIdProducto());
                    psLib.setInt(2, idLibro);
                    psLib.executeUpdate();
                }
            }

            con.commit();
        } catch (SQLException | ReglaNegocioException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
            con.close();
        }
    }

    /**
     * Retira un anuncio propio marcándolo como 'Retirado' (RF-04, RN-09).
     */
    public void retirarProducto(int idProducto, int idUsuarioActual) throws SQLException, ReglaNegocioException {
        Connection con = ConexionBD.obtenerConexion();
        try {
            con.setAutoCommit(false);

            String sqlCheck = "SELECT id_vendedor, estado FROM CV_PRODUCTOS WHERE id_producto = ? FOR UPDATE";
            try (PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
                psCheck.setInt(1, idProducto);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next()) {
                        throw new ReglaNegocioException("El anuncio no existe.");
                    }
                    if (rs.getInt("id_vendedor") != idUsuarioActual) {
                        throw new ReglaNegocioException("Solo el propietario puede retirar este anuncio.");
                    }
                    if (!"Disponible".equals(rs.getString("estado"))) {
                        throw new ReglaNegocioException("Solo se pueden retirar anuncios en estado Disponible.");
                    }
                }
            }

            try (PreparedStatement psUpd = con.prepareStatement(
                    "UPDATE CV_PRODUCTOS SET estado = 'Retirado' WHERE id_producto = ?")) {
                psUpd.setInt(1, idProducto);
                psUpd.executeUpdate();
            }

            con.commit();
        } catch (SQLException | ReglaNegocioException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
            con.close();
        }
    }

    private void validarDatosProducto(Producto p) throws ReglaNegocioException {
        if (p.getTitulo() == null || p.getTitulo().isBlank() || p.getTitulo().trim().length() > 150) {
            throw new ReglaNegocioException("El título es obligatorio y no puede superar 150 caracteres.");
        }
        if (p.getDescripcion() == null || p.getDescripcion().isBlank()) {
            throw new ReglaNegocioException("La descripción del anuncio es obligatoria.");
        }
        if (p.getPrecio() == null || p.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El precio debe ser mayor que cero (RN-04).");
        }
        if (p.getConservacion() == null || !CONSERVACIONES_VALIDAS.contains(p.getConservacion())) {
            throw new ReglaNegocioException("Selecciona un estado de conservación válido.");
        }
        if (p.getIdCategoria() <= 0) {
            throw new ReglaNegocioException("Selecciona una categoría válida.");
        }
        if (p.getStock() < 1) {
            throw new ReglaNegocioException("El stock inicial debe ser al menos de 1 unidad.");
        }
    }

    private void guardarImagenes(Connection con, int idProducto, List<String> rutasImagenes) throws SQLException {
        List<String> rutas = new ArrayList<>();
        if (rutasImagenes != null) {
            for (String r : rutasImagenes) {
                if (r != null && !r.isBlank()) {
                    rutas.add(r.trim());
                }
            }
        }
        if (rutas.isEmpty()) {
            rutas.add("assets/img/sin-imagen.svg");
        }
        String sqlImg = "INSERT INTO CV_IMAGENES_PRODUCTO (id_producto, ruta_imagen, orden) VALUES (?, ?, ?)";
        try (PreparedStatement psImg = con.prepareStatement(sqlImg)) {
            int orden = 1;
            for (String ruta : rutas) {
                psImg.setInt(1, idProducto);
                psImg.setString(2, ruta);
                psImg.setInt(3, orden++);
                psImg.addBatch();
            }
            psImg.executeBatch();
        }
    }

    private List<ImagenProducto> cargarImagenes(Connection con, int idProducto) throws SQLException {
        String sql = "SELECT id_imagen, id_producto, ruta_imagen, orden "
                + "FROM CV_IMAGENES_PRODUCTO WHERE id_producto = ? ORDER BY orden ASC";
        List<ImagenProducto> imgs = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ImagenProducto img = new ImagenProducto();
                    img.setIdImagen(rs.getInt("id_imagen"));
                    img.setIdProducto(rs.getInt("id_producto"));
                    img.setRutaImagen(rs.getString("ruta_imagen"));
                    img.setOrden(rs.getInt("orden"));
                    imgs.add(img);
                }
            }
        }
        return imgs;
    }

    private Producto mapearProductoBasico(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setIdVendedor(rs.getInt("id_vendedor"));
        p.setNombreVendedor(rs.getString("nombre_vendedor"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setNombreCategoria(rs.getString("nombre_categoria"));
        p.setTitulo(rs.getString("titulo"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setConservacion(rs.getString("conservacion"));
        p.setStock(rs.getInt("stock"));
        p.setEstado(rs.getString("estado"));
        Timestamp ts = rs.getTimestamp("fecha_publicacion");
        if (ts != null) {
            p.setFechaPublicacion(ts.toLocalDateTime());
        }
        return p;
    }
}
