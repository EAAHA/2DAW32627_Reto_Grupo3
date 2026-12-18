package com.grupo3.servlet;

import com.grupo3.dao.UsuarioDAO;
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

/**
 * Servlet encargado del inicio de sesión, registro y cierre de sesión.
 */
@WebServlet(urlPatterns = {"/login", "/registro", "/logout"})
public class AuthServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/logout".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/productos");
            return;
        }

        if ("/registro".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/registro.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/registro".equals(path)) {
            procesarRegistro(req, resp);
        } else {
            procesarLogin(req, resp);
        }
    }

    private void procesarLogin(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String identificador = req.getParameter("identificador");
        String password = req.getParameter("password");

        try {
            Usuario usuario = usuarioDAO.autenticar(identificador, password);
            if (usuario == null) {
                req.setAttribute("error", "Usuario/correo o contraseña incorrectos.");
                req.setAttribute("identificador", identificador);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("usuarioLogueado", usuario);
            session.setAttribute("mensajeExito", "Bienvenido de nuevo, " + usuario.getNombreUsuario() + ".");
            resp.sendRedirect(req.getContextPath() + "/productos");
        } catch (SQLException e) {
            throw new ServletException("Error al autenticar usuario", e);
        }
    }

    private void procesarRegistro(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String nombreUsuario = req.getParameter("nombreUsuario");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String passwordConfirm = req.getParameter("passwordConfirm");
        String descripcion = req.getParameter("descripcion");

        req.setAttribute("nombreUsuario", nombreUsuario);
        req.setAttribute("email", email);
        req.setAttribute("descripcion", descripcion);

        if (password == null || !password.equals(passwordConfirm)) {
            req.setAttribute("error", "Las contraseñas no coinciden.");
            req.getRequestDispatcher("/WEB-INF/views/registro.jsp").forward(req, resp);
            return;
        }

        try {
            Usuario nuevo = usuarioDAO.registrar(nombreUsuario, email, password, descripcion);
            HttpSession session = req.getSession(true);
            session.setAttribute("usuarioLogueado", nuevo);
            session.setAttribute("mensajeExito", "¡Cuenta creada correctamente! Ya puedes comprar y publicar anuncios.");
            resp.sendRedirect(req.getContextPath() + "/productos");
        } catch (ReglaNegocioException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/registro.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error al registrar usuario", e);
        }
    }
}
