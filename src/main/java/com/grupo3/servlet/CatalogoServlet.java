package com.grupo3.servlet;

import com.grupo3.dao.CatalogoDAO;
import com.grupo3.dao.ProductoDAO;
import com.grupo3.model.Producto;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet para el catálogo de productos disponibles, búsqueda con filtros y detalle de anuncio.
 */
@WebServlet(urlPatterns = {"/productos", "/producto"})
public class CatalogoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int TAM_PAGINA = 6;

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/producto".equals(path)) {
            mostrarDetalle(req, resp);
        } else {
            mostrarCatalogo(req, resp);
        }
    }

    private void mostrarCatalogo(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String q = req.getParameter("q");
        Integer idCategoria = parsearEntero(req.getParameter("categoria"));
        String conservacion = req.getParameter("conservacion");
        BigDecimal precioMin = parsearDecimal(req.getParameter("precioMin"));
        BigDecimal precioMax = parsearDecimal(req.getParameter("precioMax"));
        String orden = req.getParameter("orden");
        Integer paginaObj = parsearEntero(req.getParameter("pagina"));
        int pagina = (paginaObj != null && paginaObj > 0) ? paginaObj : 1;

        try {
            int totalResultados = productoDAO.contarDisponibles(q, idCategoria, conservacion, precioMin, precioMax);
            int totalPaginas = Math.max(1, (int) Math.ceil((double) totalResultados / TAM_PAGINA));
            if (pagina > totalPaginas) {
                pagina = totalPaginas;
            }

            List<Producto> productos = productoDAO.buscarDisponibles(
                    q, idCategoria, conservacion, precioMin, precioMax, orden, pagina, TAM_PAGINA);

            req.setAttribute("productos", productos);
            req.setAttribute("categorias", catalogoDAO.listarCategorias());
            req.setAttribute("totalResultados", totalResultados);
            req.setAttribute("paginaActual", pagina);
            req.setAttribute("totalPaginas", totalPaginas);

            req.setAttribute("q", q);
            req.setAttribute("categoriaSeleccionada", idCategoria);
            req.setAttribute("conservacionSeleccionada", conservacion);
            req.setAttribute("precioMin", precioMin);
            req.setAttribute("precioMax", precioMax);
            req.setAttribute("ordenSeleccionado", orden);

            req.getRequestDispatcher("/WEB-INF/views/productos.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error al consultar el catálogo de productos", e);
        }
    }

    private void mostrarDetalle(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer id = parsearEntero(req.getParameter("id"));
        if (id == null || id <= 0) {
            resp.sendRedirect(req.getContextPath() + "/productos");
            return;
        }
        try {
            Producto producto = productoDAO.obtenerDetalle(id);
            if (producto == null) {
                req.getSession().setAttribute("mensajeError", "El anuncio solicitado no existe.");
                resp.sendRedirect(req.getContextPath() + "/productos");
                return;
            }
            req.setAttribute("producto", producto);
            req.getRequestDispatcher("/WEB-INF/views/producto_detalle.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error al cargar el detalle del producto", e);
        }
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

    private BigDecimal parsearDecimal(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(valor.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
