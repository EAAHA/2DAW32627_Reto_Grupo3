package com.grupo3.servlet;

import com.grupo3.dao.PedidoDAO;
import com.grupo3.model.Pedido;
import com.grupo3.model.Usuario;
import com.grupo3.util.ReglaNegocioException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet para consultar Mis Pedidos, Pedidos Recibidos, Detalle de Pedido
 * y gestionar sus transiciones de estado (RF-10 a RF-13).
 */
@WebServlet(urlPatterns = {"/mis-pedidos", "/pedidos-recibidos", "/pedido", "/pedido/estado"})
public class PedidoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Usuario usuario = obtenerUsuarioSesion(req, resp);
        if (usuario == null) {
            return;
        }

        String path = req.getServletPath();
        try {
            if ("/mis-pedidos".equals(path)) {
                List<Pedido> pedidos = pedidoDAO.listarPedidosComprador(usuario.getIdUsuario());
                req.setAttribute("pedidos", pedidos);
                req.setAttribute("modo", "comprador");
                req.getRequestDispatcher("/WEB-INF/views/pedidos_lista.jsp").forward(req, resp);
            } else if ("/pedidos-recibidos".equals(path)) {
                List<Pedido> pedidos = pedidoDAO.listarPedidosVendedor(usuario.getIdUsuario());
                req.setAttribute("pedidos", pedidos);
                req.setAttribute("modo", "vendedor");
                req.getRequestDispatcher("/WEB-INF/views/pedidos_lista.jsp").forward(req, resp);
            } else if ("/pedido".equals(path)) {
                Integer idPedido = parsearEntero(req.getParameter("id"));
                if (idPedido == null) {
                    resp.sendRedirect(req.getContextPath() + "/mis-pedidos");
                    return;
                }
                Pedido pedido = pedidoDAO.obtenerDetallePedido(idPedido, usuario.getIdUsuario());
                if (pedido == null) {
                    req.getSession().setAttribute("mensajeError", "El pedido solicitado no existe.");
                    resp.sendRedirect(req.getContextPath() + "/mis-pedidos");
                    return;
                }
                req.setAttribute("pedido", pedido);
                req.getRequestDispatcher("/WEB-INF/views/pedido_detalle.jsp").forward(req, resp);
            }
        } catch (ReglaNegocioException e) {
            req.getSession().setAttribute("mensajeError", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/mis-pedidos");
        } catch (SQLException e) {
            throw new ServletException("Error al consultar pedidos", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Usuario usuario = obtenerUsuarioSesion(req, resp);
        if (usuario == null) {
            return;
        }

        Integer idPedido = parsearEntero(req.getParameter("idPedido"));
        String nuevoEstado = req.getParameter("nuevoEstado");

        if (idPedido == null || nuevoEstado == null || nuevoEstado.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/mis-pedidos");
            return;
        }

        try {
            pedidoDAO.cambiarEstadoPedido(idPedido, usuario.getIdUsuario(), nuevoEstado);
            req.getSession().setAttribute("mensajeExito", "Estado del pedido actualizado a " + nuevoEstado + ".");
        } catch (ReglaNegocioException e) {
            req.getSession().setAttribute("mensajeError", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Error al actualizar el estado del pedido", e);
        }

        resp.sendRedirect(req.getContextPath() + "/pedido?id=" + idPedido);
    }

    private Usuario obtenerUsuarioSesion(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuarioLogueado") : null;
        if (usuario == null) {
            req.getSession(true).setAttribute("mensajeError", "Debes iniciar sesión para acceder a tus pedidos.");
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        return usuario;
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
