package com.grupo3.servlet;

import com.grupo3.dao.PedidoDAO;
import com.grupo3.dao.ProductoDAO;
import com.grupo3.model.ItemCarrito;
import com.grupo3.model.Producto;
import com.grupo3.model.Usuario;
import com.grupo3.util.ReglaNegocioException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servlet para gestionar el carrito en sesión con cantidades y confirmar el pedido
 * (CU-03, RN-02, RN-05, RN-06).
 */
@WebServlet("/carrito")
public class CarritoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String ATTR_CARRITO = "carrito";

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<ItemCarrito> carrito = obtenerCarrito(req.getSession(true));
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrito item : carrito) {
            total = total.add(item.getSubtotal());
        }
        req.setAttribute("totalCarrito", total);
        req.getRequestDispatcher("/WEB-INF/views/carrito.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(true);
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        String accion = req.getParameter("accion");

        if (usuario == null) {
            session.setAttribute("mensajeError", "Debes iniciar sesión para comprar artículos (RN-01).");
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if ("agregar".equals(accion)) {
            agregarProducto(req, resp, session, usuario);
        } else if ("actualizar".equals(accion)) {
            actualizarCantidad(req, resp, session);
        } else if ("quitar".equals(accion)) {
            quitarProducto(req, resp, session);
        } else if ("vaciar".equals(accion)) {
            session.removeAttribute(ATTR_CARRITO);
            session.setAttribute("mensajeExito", "Carrito vaciado.");
            resp.sendRedirect(req.getContextPath() + "/carrito");
        } else if ("confirmar".equals(accion)) {
            confirmarPedido(req, resp, session, usuario);
        } else {
            resp.sendRedirect(req.getContextPath() + "/carrito");
        }
    }

    private void agregarProducto(HttpServletRequest req, HttpServletResponse resp, HttpSession session, Usuario usuario)
            throws ServletException, IOException {
        Integer idProducto = parsearEntero(req.getParameter("idProducto"));
        if (idProducto == null) {
            resp.sendRedirect(req.getContextPath() + "/productos");
            return;
        }
        Integer cantParam = parsearEntero(req.getParameter("cantidad"));
        int cantidadSolicitada = (cantParam != null && cantParam > 0) ? cantParam : 1;

        try {
            Producto p = productoDAO.obtenerDetalle(idProducto);
            if (p == null) {
                session.setAttribute("mensajeError", "El anuncio ya no existe.");
                resp.sendRedirect(req.getContextPath() + "/productos");
                return;
            }
            if (!"Disponible".equals(p.getEstado()) || p.getStock() < 1) {
                session.setAttribute("mensajeError", "Este artículo ya no tiene unidades disponibles.");
                resp.sendRedirect(req.getContextPath() + "/producto?id=" + idProducto);
                return;
            }
            if (p.getIdVendedor() == usuario.getIdUsuario()) {
                session.setAttribute("mensajeError", "No puedes añadir tu propio anuncio al carrito (RN-02).");
                resp.sendRedirect(req.getContextPath() + "/producto?id=" + idProducto);
                return;
            }

            List<ItemCarrito> carrito = obtenerCarrito(session);
            for (ItemCarrito item : carrito) {
                if (item.getProducto().getIdVendedor() != p.getIdVendedor()) {
                    session.setAttribute("mensajeError",
                            "Todos los productos de un pedido deben ser del mismo vendedor (RN-06). "
                                    + "Vacía el carrito actual o confirma ese pedido antes de comprar a "
                                    + p.getNombreVendedor() + ".");
                    resp.sendRedirect(req.getContextPath() + "/carrito");
                    return;
                }
                if (item.getProducto().getIdProducto() == idProducto) {
                    int nuevaCantidad = item.getCantidad() + cantidadSolicitada;
                    if (nuevaCantidad > p.getStock()) {
                        session.setAttribute("mensajeError",
                                "No puedes añadir más unidades que el stock disponible (" + p.getStock() + ").");
                    } else {
                        item.setProducto(p);
                        item.setCantidad(nuevaCantidad);
                        session.setAttribute("mensajeExito", "Cantidad actualizada en el carrito.");
                    }
                    resp.sendRedirect(req.getContextPath() + "/carrito");
                    return;
                }
            }

            if (cantidadSolicitada > p.getStock()) {
                session.setAttribute("mensajeError",
                        "Solo hay " + p.getStock() + " unidad(es) disponible(s) de este artículo.");
                resp.sendRedirect(req.getContextPath() + "/producto?id=" + idProducto);
                return;
            }

            carrito.add(new ItemCarrito(p, cantidadSolicitada));
            session.setAttribute(ATTR_CARRITO, carrito);
            session.setAttribute("mensajeExito", "Artículo añadido al carrito.");
            resp.sendRedirect(req.getContextPath() + "/carrito");
        } catch (SQLException e) {
            throw new ServletException("Error al añadir producto al carrito", e);
        }
    }

    private void actualizarCantidad(HttpServletRequest req, HttpServletResponse resp, HttpSession session)
            throws ServletException, IOException {
        Integer idProducto = parsearEntero(req.getParameter("idProducto"));
        Integer cantidad = parsearEntero(req.getParameter("cantidad"));
        if (idProducto == null || cantidad == null || cantidad < 1) {
            session.setAttribute("mensajeError", "La cantidad debe ser al menos 1.");
            resp.sendRedirect(req.getContextPath() + "/carrito");
            return;
        }

        try {
            Producto p = productoDAO.obtenerDetalle(idProducto);
            if (p == null || !"Disponible".equals(p.getEstado()) || p.getStock() < 1) {
                session.setAttribute("mensajeError", "El artículo ya no está disponible.");
                resp.sendRedirect(req.getContextPath() + "/carrito");
                return;
            }
            if (cantidad > p.getStock()) {
                session.setAttribute("mensajeError",
                        "No puedes seleccionar más de " + p.getStock() + " unidad(es) para \"" + p.getTitulo() + "\".");
                resp.sendRedirect(req.getContextPath() + "/carrito");
                return;
            }

            List<ItemCarrito> carrito = obtenerCarrito(session);
            for (ItemCarrito item : carrito) {
                if (item.getProducto().getIdProducto() == idProducto) {
                    item.setProducto(p);
                    item.setCantidad(cantidad);
                    break;
                }
            }
            session.setAttribute(ATTR_CARRITO, carrito);
            session.setAttribute("mensajeExito", "Cantidad actualizada.");
            resp.sendRedirect(req.getContextPath() + "/carrito");
        } catch (SQLException e) {
            throw new ServletException("Error al actualizar la cantidad del carrito", e);
        }
    }

    private void quitarProducto(HttpServletRequest req, HttpServletResponse resp, HttpSession session)
            throws IOException {
        Integer idProducto = parsearEntero(req.getParameter("idProducto"));
        if (idProducto != null) {
            List<ItemCarrito> carrito = obtenerCarrito(session);
            Iterator<ItemCarrito> it = carrito.iterator();
            while (it.hasNext()) {
                if (it.next().getProducto().getIdProducto() == idProducto) {
                    it.remove();
                    break;
                }
            }
            session.setAttribute(ATTR_CARRITO, carrito);
        }
        resp.sendRedirect(req.getContextPath() + "/carrito");
    }

    private void confirmarPedido(HttpServletRequest req, HttpServletResponse resp, HttpSession session, Usuario usuario)
            throws ServletException, IOException {
        List<ItemCarrito> carrito = obtenerCarrito(session);
        if (carrito.isEmpty()) {
            session.setAttribute("mensajeError", "Tu carrito está vacío.");
            resp.sendRedirect(req.getContextPath() + "/carrito");
            return;
        }

        Map<Integer, Integer> cantidades = new LinkedHashMap<>();
        for (ItemCarrito item : carrito) {
            cantidades.put(item.getProducto().getIdProducto(), item.getCantidad());
        }

        try {
            int idPedido = pedidoDAO.crearPedido(usuario.getIdUsuario(), cantidades);
            session.removeAttribute(ATTR_CARRITO);
            session.setAttribute("mensajeExito",
                    "¡Pedido #" + idPedido + " realizado! Se ha descontado el stock y queda a la espera del vendedor.");
            resp.sendRedirect(req.getContextPath() + "/pedido?id=" + idPedido);
        } catch (ReglaNegocioException e) {
            session.setAttribute("mensajeError", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/carrito");
        } catch (SQLException e) {
            throw new ServletException("Error al confirmar el pedido", e);
        }
    }

    @SuppressWarnings("unchecked")
    private List<ItemCarrito> obtenerCarrito(HttpSession session) {
        Object obj = session.getAttribute(ATTR_CARRITO);
        if (obj instanceof List<?>) {
            return (List<ItemCarrito>) obj;
        }
        List<ItemCarrito> nuevo = new ArrayList<>();
        session.setAttribute(ATTR_CARRITO, nuevo);
        return nuevo;
    }

    private Integer parsearEntero(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
