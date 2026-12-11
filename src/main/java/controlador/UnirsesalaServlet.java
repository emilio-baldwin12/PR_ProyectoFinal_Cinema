/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controlador;

import datos.salaDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.sala;
import modelo.usuario;
import red.GestorMulticast;

@WebServlet(name = "UnirseSalaServlet", urlPatterns = {"/UnirseSalaServlet"})
public class UnirsesalaServlet extends HttpServlet {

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

        String codigo = request.getParameter("codigoInvitacion");
        if (codigo == null || codigo.trim().isEmpty()) {
            response.sendRedirect("main.jsp?error=codigo_vacio");
            return;
        }

        salaDAO dao = new salaDAO();
        try {
            sala salaEncontrada = dao.obtenerPorCodigo(codigo.trim().toUpperCase());

            if (salaEncontrada != null) {
                dao.agregarMiembro(salaEncontrada.getid(), usuarioLogueado.getid(), "MEMBER");

                // Notificar por UDP Multicast a los miembros de la sala
                GestorMulticast.enviarAviso(
                    String.valueOf(salaEncontrada.getid()),
                    "INGRESO",
                    usuarioLogueado.getnombre() + " se ha unido a la sala"
                );

                response.sendRedirect("sala.jsp?id=" + salaEncontrada.getid());
            } else {
                response.sendRedirect("main.jsp?error=codigo_invalido");
            }
        } catch (SQLException e) {
            String sqlState = e.getSQLState();
            System.err.println("[BD-ERROR] UnirseSala SQLState=" + sqlState + " | Mensaje=" + e.getMessage());

            if ("22001".equals(sqlState)) {
                response.sendRedirect("main.jsp?error=codigo_largo");
            } else if ("23503".equals(sqlState)) {
                response.sendRedirect("main.jsp?error=referencia_invalida");
            } else if (sqlState != null && sqlState.startsWith("08")) {
                response.sendRedirect("main.jsp?error=bd_caida");
            } else {
                response.sendRedirect("main.jsp?error=error_bd");
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("main.jsp");
    }
}