/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controlador;

import datos.salaDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.sala;
import modelo.usuario;
/**
 *
 * @author luise
 */
@WebServlet(name = "CrearSalaServlet", urlPatterns = {"/CrearSalaServlet"})
public class CrearsalaServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        usuario usuarioLogueado = (session != null) ? (usuario) session.getAttribute("usuarioLogueado") : null;

        if (usuarioLogueado == null) {
            response.sendRedirect("login.jsp?error=no_session");
            return;
        }

        String nombre = request.getParameter("nombreSala");
        String descripcion = request.getParameter("descripcionSala");

        if (nombre == null || nombre.trim().isEmpty()) {
            response.sendRedirect("main.jsp?error=nombre_invalido");
            return;
        }

        String codigoInvitacion = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        sala nuevaSala = new sala(
            nombre.trim(),
            descripcion != null ? descripcion.trim() : "",
            usuarioLogueado.getid(),
            codigoInvitacion
        );

        salaDAO dao = new salaDAO();
        try {
            boolean creada = dao.crearSala(nuevaSala);
            if (creada) {
                response.sendRedirect("main.jsp?status=sala_creada");
            } else {
                response.sendRedirect("main.jsp?error=error_sala");
            }
        } catch (SQLException e) {
            String sqlState = e.getSQLState();
            System.err.println("[BD-ERROR] CrearsalaServlet SQLState=" + sqlState + " | Mensaje=" + e.getMessage());

            if ("23505".equals(sqlState)) {
                response.sendRedirect("main.jsp?error=codigo_duplicado");
            } else if ("22001".equals(sqlState)) {
                response.sendRedirect("main.jsp?error=texto_largo");
            } else if (sqlState != null && sqlState.startsWith("08")) {
                response.sendRedirect("main.jsp?error=bd_caida");
            } else {
                response.sendRedirect("main.jsp?error=error_sala");
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("main.jsp");
    }

    @Override
    public String getServletInfo() {
        return "Controlador para el registro de salas e inclusión del creador";
    }
}