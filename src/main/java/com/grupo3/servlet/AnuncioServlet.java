package com.grupo3.servlet;

import com.grupo3.dao.CatalogoDAO;
import com.grupo3.dao.ProductoDAO;
import com.grupo3.model.ImagenProducto;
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
import java.util.List;

/**
 * Servlet para la publicación, edición y retirada de anuncios (RF-01 a RF-04).
 */
@WebServlet(urlPatterns = {
        "/mis-anuncios",
        "/anuncio/nuevo",
        "/anuncio/editar",
        "/anuncio/retirar",
        "/libro/nuevo"
})
public class AnuncioServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Usuario usuario = obtenerUsuarioSesion(req, resp);
        if (usuario == null) {
            return;
        }

        String path = req.getServletPath();
        try {
            if ("/mis-anuncios".equals(path)) {
                List<Producto> anuncios = productoDAO.listarPorVendedor(usuario.getIdUsuario());
                req.setAttribute("anuncios", anuncios);
                req.getRequestDispatcher("/WEB-INF/views/mis_anuncios.jsp").forward(req, resp);
            } else if ("/anuncio/nuevo".equals(path)) {
                cargarDatosFormulario(req);
                String idLibroParam = req.getParameter("idLibro");
                if (idLibroParam != null && !idLibroParam.isBlank()) {
                    req.setAttribute("idLibroSeleccionado", Integer.valueOf(idLibroParam));
                }
                req.getRequestDispatcher("/WEB-INF/views/anuncio_form.jsp").forward(req, resp);
            } else if ("/anuncio/editar".equals(path)) {
                Integer id = parsearEntero(req.getParameter("id"));
                if (id == null) {
                    resp.sendRedirect(req.getContextPath() + "/mis-anuncios");
                    return;
                }
                Producto p = productoDAO.obtenerDetalle(id);
                if (p == null || p.getIdVendedor() != usuario.getIdUsuario()) {
                    req.getSession().setAttribute("mensajeError", "No tienes permiso para editar este anuncio.");
                    resp.sendRedirect(req.getContextPath() + "/mis-anuncios");
                    return;
                }
                if (!"Disponible".equals(p.getEstado())) {
                    req.getSession().setAttribute("mensajeError", "Solo se pueden editar anuncios en estado Disponible.");
                    resp.sendRedirect(req.getContextPath() + "/mis-anuncios");
                    return;
                }
                req.setAttribute("producto", p);
                req.setAttribute("rutasImagenesTexto", unirRutasImagenes(p.getImagenes()));
                if (p.getLibro() != null) {
                    req.setAttribute("idLibroSeleccionado", p.getLibro().getIdLibro());
                }
                cargarDatosFormulario(req);
                req.getRequestDispatcher("/WEB-INF/views/anuncio_form.jsp").forward(req, resp);
            }
        } catch (SQLException e) {
            throw new ServletException("Error al gestionar anuncios", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Usuario usuario = obtenerUsuarioSesion(req, resp);
        if (usuario == null) {
            return;
        }

        String path = req.getServletPath();
        if ("/anuncio/retirar".equals(path)) {
            procesarRetirada(req, resp, usuario);
        } else if ("/libro/nuevo".equals(path)) {
            procesarNuevoLibro(req, resp);
        } else if ("/anuncio/editar".equals(path)) {
            procesarGuardar(req, resp, usuario, true);
        } else {
            procesarGuardar(req, resp, usuario, false);
        }
    }

    private void procesarGuardar(HttpServletRequest req, HttpServletResponse resp, Usuario usuario, boolean esEdicion)
            throws ServletException, IOException {
        Producto p = new Producto();
        p.setIdVendedor(usuario.getIdUsuario());
        p.setTitulo(req.getParameter("titulo"));
        p.setDescripcion(req.getParameter("descripcion"));
        p.setConservacion(req.getParameter("conservacion"));

        Integer idCategoria = parsearEntero(req.getParameter("idCategoria"));
        p.setIdCategoria(idCategoria != null ? idCategoria : 0);

        BigDecimal precio = parsearDecimal(req.getParameter("precio"));
        p.setPrecio(precio);

        Integer stock = parsearEntero(req.getParameter("stock"));
        p.setStock(stock != null ? stock : 1);

        Integer idLibro = parsearEntero(req.getParameter("idLibro"));
        List<String> rutasImagenes = parsearRutasImagenes(req.getParameter("rutasImagenes"));

        if (esEdicion) {
            Integer idProducto = parsearEntero(req.getParameter("idProducto"));
            if (idProducto == null) {
                resp.sendRedirect(req.getContextPath() + "/mis-anuncios");
                return;
            }
            p.setIdProducto(idProducto);
        }

        try {
            if (esEdicion) {
                productoDAO.actualizarProducto(p, rutasImagenes, idLibro, usuario.getIdUsuario());
                req.getSession().setAttribute("mensajeExito", "Anuncio actualizado correctamente.");
            } else {
                ProductoDAO.ResultadoPublicacion resultado = productoDAO.crearProducto(p, rutasImagenes, idLibro);
                if (resultado.isAgrupado()) {
                    req.getSession().setAttribute("mensajeExito",
                            "Ya tenías este artículo publicado en ese estado y precio; se ha incrementado su stock.");
                } else {
                    req.getSession().setAttribute("mensajeExito", "Anuncio publicado correctamente.");
                }
                resp.sendRedirect(req.getContextPath() + "/producto?id=" + resultado.getIdProducto());
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/mis-anuncios");
        } catch (ReglaNegocioException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("producto", p);
            req.setAttribute("rutasImagenesTexto", req.getParameter("rutasImagenes"));
            req.setAttribute("idLibroSeleccionado", idLibro);
            try {
                cargarDatosFormulario(req);
            } catch (SQLException ex) {
                throw new ServletException(ex);
            }
            req.getRequestDispatcher("/WEB-INF/views/anuncio_form.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error al guardar el anuncio", e);
        }
    }

    private void procesarRetirada(HttpServletRequest req, HttpServletResponse resp, Usuario usuario)
            throws ServletException, IOException {
        Integer idProducto = parsearEntero(req.getParameter("idProducto"));
        if (idProducto != null) {
            try {
                productoDAO.retirarProducto(idProducto, usuario.getIdUsuario());
                req.getSession().setAttribute("mensajeExito", "Anuncio marcado como Retirado (RN-09).");
            } catch (ReglaNegocioException e) {
                req.getSession().setAttribute("mensajeError", e.getMessage());
            } catch (SQLException e) {
                throw new ServletException("Error al retirar anuncio", e);
            }
        }
        resp.sendRedirect(req.getContextPath() + "/mis-anuncios");
    }

    private void procesarNuevoLibro(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String titulo = req.getParameter("libroTitulo");
        String isbn = req.getParameter("libroIsbn");
        String descripcion = req.getParameter("libroDescripcion");
        Integer idEditorial = parsearEntero(req.getParameter("libroEditorial"));
        String nuevaEditorial = req.getParameter("libroNuevaEditorial");
        Integer idCategoria = parsearEntero(req.getParameter("libroCategoria"));
        String autores = req.getParameter("libroAutores");

        try {
            int cat = (idCategoria != null && idCategoria > 0) ? idCategoria : 1;
            int idLibro = catalogoDAO.registrarLibro(titulo, isbn, descripcion, idEditorial, nuevaEditorial, cat, autores);
            req.getSession().setAttribute("mensajeExito", "Libro añadido al catálogo y preseleccionado.");
            resp.sendRedirect(req.getContextPath() + "/anuncio/nuevo?idLibro=" + idLibro);
        } catch (ReglaNegocioException e) {
            req.getSession().setAttribute("mensajeError", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/anuncio/nuevo");
        } catch (SQLException e) {
            throw new ServletException("Error al registrar libro en el catálogo", e);
        }
    }

    private void cargarDatosFormulario(HttpServletRequest req) throws SQLException {
        req.setAttribute("categorias", catalogoDAO.listarCategorias());
        req.setAttribute("libros", catalogoDAO.buscarLibros(null));
        req.setAttribute("editoriales", catalogoDAO.listarEditoriales());
    }

    private Usuario obtenerUsuarioSesion(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuarioLogueado") : null;
        if (usuario == null) {
            req.getSession(true).setAttribute("mensajeError", "Debes iniciar sesión para gestionar anuncios.");
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        return usuario;
    }

    private List<String> parsearRutasImagenes(String texto) {
        List<String> rutas = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            for (String linea : texto.split("[\\r\\n,]+")) {
                String limpia = linea.trim();
                if (!limpia.isEmpty()) {
                    rutas.add(limpia);
                }
            }
        }
        return rutas;
    }

    private String unirRutasImagenes(List<ImagenProducto> imagenes) {
        if (imagenes == null || imagenes.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < imagenes.size(); i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append(imagenes.get(i).getRutaImagen());
        }
        return sb.toString();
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
