package com.grupo3.dao;

import com.grupo3.model.DetallePedido;
import com.grupo3.model.Pedido;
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
import java.util.List;
import java.util.Map;

/**
 * Acceso a datos y lógica transaccional para pedidos (CV_PEDIDOS, CV_DETALLE_PEDIDO).
 * Implementa las reglas de negocio RN-02, RN-05 (control de stock), RN-06, RN-07 y RN-08.
 */
public class PedidoDAO {

    /**
     * Crea un pedido en estado 'Pendiente', valida el stock disponible con bloqueo pesimista
     * (SELECT ... FOR UPDATE), descuenta las unidades solicitadas y cambia el estado del producto
     * a 'Vendido' únicamente cuando su stock llega a 0.
     */
    public int crearPedido(int idComprador, Map<Integer, Integer> cantidadesPorProducto)
            throws SQLException, ReglaNegocioException {
        if (idComprador <= 0) {
            throw new ReglaNegocioException("Debes iniciar sesión para realizar un pedido (RN-01).");
        }
        if (cantidadesPorProducto == null || cantidadesPorProducto.isEmpty()) {
            throw new ReglaNegocioException("El carrito está vacío. Añade al menos un artículo.");
        }

        Connection con = ConexionBD.obtenerConexion();
        try {
            con.setAutoCommit(false);

            Integer idVendedorComun = null;
            BigDecimal total = BigDecimal.ZERO;
            List<DetallePedido> lineas = new ArrayList<>();
            List<Integer> stocksRestantes = new ArrayList<>();

            String sqlProd = "SELECT id_producto, id_vendedor, titulo, precio, stock, estado "
                    + "FROM CV_PRODUCTOS WHERE id_producto = ? FOR UPDATE";

            for (Map.Entry<Integer, Integer> entry : cantidadesPorProducto.entrySet()) {
                int idProducto = entry.getKey();
                int cantidad = entry.getValue() != null ? entry.getValue() : 0;
                if (cantidad < 1) {
                    throw new ReglaNegocioException("La cantidad mínima por artículo es 1 unidad.");
                }

                int idVendedor;
                String titulo;
                BigDecimal precio;
                int stockActual;
                String estado;

                try (PreparedStatement psProd = con.prepareStatement(sqlProd)) {
                    psProd.setInt(1, idProducto);
                    try (ResultSet rs = psProd.executeQuery()) {
                        if (!rs.next()) {
                            throw new ReglaNegocioException("Uno de los productos seleccionados ya no existe.");
                        }
                        idVendedor = rs.getInt("id_vendedor");
                        titulo = rs.getString("titulo");
                        precio = rs.getBigDecimal("precio");
                        stockActual = rs.getInt("stock");
                        estado = rs.getString("estado");
                    }
                }

                // RN-02: Un usuario no puede comprar sus propios productos
                if (idVendedor == idComprador) {
                    throw new ReglaNegocioException(
                            "No puedes comprar tu propio anuncio \"" + titulo + "\" (RN-02).");
                }

                // RN-06: Todos los productos de un pedido son del mismo vendedor
                if (idVendedorComun == null) {
                    idVendedorComun = idVendedor;
                } else if (idVendedorComun != idVendedor) {
                    throw new ReglaNegocioException(
                            "Todos los productos de un mismo pedido deben pertenecer al mismo vendedor (RN-06).");
                }

                // RN-05: Validar disponibilidad y stock suficiente
                if (!"Disponible".equals(estado) || stockActual < 1) {
                    throw new ReglaNegocioException(
                            "El producto \"" + titulo + "\" ya no tiene unidades disponibles.");
                }
                if (stockActual < cantidad) {
                    throw new ReglaNegocioException(
                            "Stock insuficiente para \"" + titulo + "\" (disponibles: " + stockActual + ").");
                }

                // RN-07 y RN-08: Conservar precio en el momento de la compra y sumar al total
                DetallePedido det = new DetallePedido();
                det.setIdProducto(idProducto);
                det.setPrecioUnitario(precio);
                det.setCantidad(cantidad);
                lineas.add(det);
                stocksRestantes.add(stockActual - cantidad);

                total = total.add(precio.multiply(BigDecimal.valueOf(cantidad)));
            }

            // Insertar cabecera de pedido (estado Pendiente)
            int idPedido;
            String sqlInsPed = "INSERT INTO CV_PEDIDOS (id_comprador, total, estado) VALUES (?, ?, 'Pendiente')";
            try (PreparedStatement psPed = con.prepareStatement(sqlInsPed, Statement.RETURN_GENERATED_KEYS)) {
                psPed.setInt(1, idComprador);
                psPed.setBigDecimal(2, total);
                psPed.executeUpdate();
                try (ResultSet keys = psPed.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se pudo crear el pedido.");
                    }
                    idPedido = keys.getInt(1);
                }
            }

            // Insertar líneas de detalle y descontar stock
            String sqlInsDet = "INSERT INTO CV_DETALLE_PEDIDO (id_pedido, id_producto, precio_unitario, cantidad) "
                    + "VALUES (?, ?, ?, ?)";
            String sqlUpdStock = "UPDATE CV_PRODUCTOS SET stock = ?, estado = ? WHERE id_producto = ?";

            try (PreparedStatement psDet = con.prepareStatement(sqlInsDet);
                 PreparedStatement psUpd = con.prepareStatement(sqlUpdStock)) {
                for (int i = 0; i < lineas.size(); i++) {
                    DetallePedido det = lineas.get(i);
                    int nuevoStock = stocksRestantes.get(i);
                    String nuevoEstadoProd = (nuevoStock == 0) ? "Vendido" : "Disponible";

                    psDet.setInt(1, idPedido);
                    psDet.setInt(2, det.getIdProducto());
                    psDet.setBigDecimal(3, det.getPrecioUnitario());
                    psDet.setInt(4, det.getCantidad());
                    psDet.addBatch();

                    psUpd.setInt(1, nuevoStock);
                    psUpd.setString(2, nuevoEstadoProd);
                    psUpd.setInt(3, det.getIdProducto());
                    psUpd.addBatch();
                }
                psDet.executeBatch();
                psUpd.executeBatch();
            }

            con.commit();
            return idPedido;
        } catch (SQLException | ReglaNegocioException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
            con.close();
        }
    }

    /**
     * Lista los pedidos realizados por un comprador (Mis Pedidos).
     */
    public List<Pedido> listarPedidosComprador(int idComprador) throws SQLException {
        String sql = "SELECT DISTINCT p.id_pedido, p.id_comprador, uc.nombre_usuario AS nombre_comprador, "
                + "pr.id_vendedor, uv.nombre_usuario AS nombre_vendedor, "
                + "p.fecha_pedido, p.total, p.estado "
                + "FROM CV_PEDIDOS p "
                + "JOIN RS_USUARIOS uc ON p.id_comprador = uc.id_usuario "
                + "JOIN CV_DETALLE_PEDIDO dp ON p.id_pedido = dp.id_pedido "
                + "JOIN CV_PRODUCTOS pr ON dp.id_producto = pr.id_producto "
                + "JOIN RS_USUARIOS uv ON pr.id_vendedor = uv.id_usuario "
                + "WHERE p.id_comprador = ? "
                + "ORDER BY p.fecha_pedido DESC";
        return ejecutarListadoPedidos(sql, idComprador);
    }

    /**
     * Lista los pedidos recibidos por un vendedor (Pedidos Recibidos).
     */
    public List<Pedido> listarPedidosVendedor(int idVendedor) throws SQLException {
        String sql = "SELECT DISTINCT p.id_pedido, p.id_comprador, uc.nombre_usuario AS nombre_comprador, "
                + "pr.id_vendedor, uv.nombre_usuario AS nombre_vendedor, "
                + "p.fecha_pedido, p.total, p.estado "
                + "FROM CV_PEDIDOS p "
                + "JOIN RS_USUARIOS uc ON p.id_comprador = uc.id_usuario "
                + "JOIN CV_DETALLE_PEDIDO dp ON p.id_pedido = dp.id_pedido "
                + "JOIN CV_PRODUCTOS pr ON dp.id_producto = pr.id_producto "
                + "JOIN RS_USUARIOS uv ON pr.id_vendedor = uv.id_usuario "
                + "WHERE pr.id_vendedor = ? "
                + "ORDER BY p.fecha_pedido DESC";
        return ejecutarListadoPedidos(sql, idVendedor);
    }

    private List<Pedido> ejecutarListadoPedidos(String sql, int idUsuario) throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pedido ped = mapearPedido(rs);
                    ped.setDetalles(cargarDetallesPedido(con, ped.getIdPedido()));
                    lista.add(ped);
                }
            }
        }
        return lista;
    }

    /**
     * Obtiene el detalle completo de un pedido validando que el usuario sea comprador o vendedor.
     */
    public Pedido obtenerDetallePedido(int idPedido, int idUsuarioActual)
            throws SQLException, ReglaNegocioException {
        String sql = "SELECT DISTINCT p.id_pedido, p.id_comprador, uc.nombre_usuario AS nombre_comprador, "
                + "pr.id_vendedor, uv.nombre_usuario AS nombre_vendedor, "
                + "p.fecha_pedido, p.total, p.estado "
                + "FROM CV_PEDIDOS p "
                + "JOIN RS_USUARIOS uc ON p.id_comprador = uc.id_usuario "
                + "JOIN CV_DETALLE_PEDIDO dp ON p.id_pedido = dp.id_pedido "
                + "JOIN CV_PRODUCTOS pr ON dp.id_producto = pr.id_producto "
                + "JOIN RS_USUARIOS uv ON pr.id_vendedor = uv.id_usuario "
                + "WHERE p.id_pedido = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pedido ped = mapearPedido(rs);
                    if (ped.getIdComprador() != idUsuarioActual && ped.getIdVendedor() != idUsuarioActual) {
                        throw new ReglaNegocioException("No tienes permiso para consultar este pedido.");
                    }
                    ped.setDetalles(cargarDetallesPedido(con, idPedido));
                    return ped;
                }
            }
        }
        return null;
    }

    /**
     * Cambia el estado de un pedido respetando las transiciones y roles permitidos:
     * - Aceptado: solo vendedor, desde Pendiente.
     * - Cancelado: comprador o vendedor, desde Pendiente o Aceptado (devuelve stock y restaura Disponible).
     * - Entregado: solo comprador, desde Aceptado.
     */
    public void cambiarEstadoPedido(int idPedido, int idUsuarioActual, String nuevoEstado)
            throws SQLException, ReglaNegocioException {
        Connection con = ConexionBD.obtenerConexion();
        try {
            con.setAutoCommit(false);

            String sqlPed = "SELECT DISTINCT p.id_comprador, pr.id_vendedor, p.estado "
                    + "FROM CV_PEDIDOS p "
                    + "JOIN CV_DETALLE_PEDIDO dp ON p.id_pedido = dp.id_pedido "
                    + "JOIN CV_PRODUCTOS pr ON dp.id_producto = pr.id_producto "
                    + "WHERE p.id_pedido = ? FOR UPDATE";

            int idComprador;
            int idVendedor;
            String estadoActual;
            try (PreparedStatement ps = con.prepareStatement(sqlPed)) {
                ps.setInt(1, idPedido);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new ReglaNegocioException("El pedido indicado no existe.");
                    }
                    idComprador = rs.getInt("id_comprador");
                    idVendedor = rs.getInt("id_vendedor");
                    estadoActual = rs.getString("estado");
                }
            }

            if (idUsuarioActual != idComprador && idUsuarioActual != idVendedor) {
                throw new ReglaNegocioException("No tienes permiso para modificar este pedido.");
            }

            boolean devolverStock = false;
            if ("Aceptado".equals(nuevoEstado)) {
                if (idUsuarioActual != idVendedor) {
                    throw new ReglaNegocioException("Solo el vendedor puede aceptar el pedido.");
                }
                if (!"Pendiente".equals(estadoActual)) {
                    throw new ReglaNegocioException("Solo se pueden aceptar pedidos en estado Pendiente.");
                }
            } else if ("Cancelado".equals(nuevoEstado)) {
                if (!"Pendiente".equals(estadoActual) && !"Aceptado".equals(estadoActual)) {
                    throw new ReglaNegocioException("No se puede cancelar un pedido en estado " + estadoActual + ".");
                }
                devolverStock = true;
            } else if ("Entregado".equals(nuevoEstado)) {
                if (idUsuarioActual != idComprador) {
                    throw new ReglaNegocioException("Solo el comprador puede confirmar la recepción del pedido.");
                }
                if (!"Aceptado".equals(estadoActual)) {
                    throw new ReglaNegocioException("El pedido debe haber sido aceptado antes de confirmar la entrega.");
                }
            } else {
                throw new ReglaNegocioException("Estado de pedido no válido.");
            }

            try (PreparedStatement psUpdPed = con.prepareStatement(
                    "UPDATE CV_PEDIDOS SET estado = ? WHERE id_pedido = ?")) {
                psUpdPed.setString(1, nuevoEstado);
                psUpdPed.setInt(2, idPedido);
                psUpdPed.executeUpdate();
            }

            if (devolverStock) {
                String sqlDevolver = "UPDATE CV_PRODUCTOS pr "
                        + "JOIN CV_DETALLE_PEDIDO dp ON pr.id_producto = dp.id_producto "
                        + "SET pr.stock = pr.stock + dp.cantidad, pr.estado = 'Disponible' "
                        + "WHERE dp.id_pedido = ?";
                try (PreparedStatement psDev = con.prepareStatement(sqlDevolver)) {
                    psDev.setInt(1, idPedido);
                    psDev.executeUpdate();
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

    private List<DetallePedido> cargarDetallesPedido(Connection con, int idPedido) throws SQLException {
        String sql = "SELECT dp.id_detalle, dp.id_pedido, dp.id_producto, pr.titulo AS titulo_producto, "
                + "pr.estado AS estado_producto, dp.precio_unitario, dp.cantidad, "
                + "(SELECT ruta_imagen FROM CV_IMAGENES_PRODUCTO ip WHERE ip.id_producto = pr.id_producto ORDER BY ip.orden LIMIT 1) AS imagen_producto "
                + "FROM CV_DETALLE_PEDIDO dp "
                + "JOIN CV_PRODUCTOS pr ON dp.id_producto = pr.id_producto "
                + "WHERE dp.id_pedido = ?";

        List<DetallePedido> detalles = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetallePedido d = new DetallePedido();
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setIdPedido(rs.getInt("id_pedido"));
                    d.setIdProducto(rs.getInt("id_producto"));
                    d.setTituloProducto(rs.getString("titulo_producto"));
                    d.setEstadoProducto(rs.getString("estado_producto"));
                    d.setImagenProducto(rs.getString("imagen_producto"));
                    d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    d.setCantidad(rs.getInt("cantidad"));
                    detalles.add(d);
                }
            }
        }
        return detalles;
    }

    private Pedido mapearPedido(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setIdPedido(rs.getInt("id_pedido"));
        p.setIdComprador(rs.getInt("id_comprador"));
        p.setNombreComprador(rs.getString("nombre_comprador"));
        p.setIdVendedor(rs.getInt("id_vendedor"));
        p.setNombreVendedor(rs.getString("nombre_vendedor"));
        p.setTotal(rs.getBigDecimal("total"));
        p.setEstado(rs.getString("estado"));
        Timestamp ts = rs.getTimestamp("fecha_pedido");
        if (ts != null) {
            p.setFechaPedido(ts.toLocalDateTime());
        }
        return p;
    }
}
