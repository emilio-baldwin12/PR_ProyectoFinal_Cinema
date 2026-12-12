/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controlador;

import datos.usuarioDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import modelo.usuario;
/**
 *
 * @author luise
 */
@WebServlet(name = "registroServlet", urlPatterns = {"/registroServlet", "/RegistroServlet"})
public class registroServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("registro.jsp");
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
@Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");

        String nombre = request.getParameter("nombre");
        String apellido = request.getParameter("apellido");
        String correo = request.getParameter("correo");
        String password = request.getParameter("password");
        String telefono = request.getParameter("telefono");
        String tipoUsuario = request.getParameter("tipoUsuario");

        if (tipoUsuario == null || tipoUsuario.trim().isEmpty()) {
            tipoUsuario = "cliente";
        }

        if (nombre == null || correo == null || password == null ||
            nombre.trim().isEmpty() || correo.trim().isEmpty() || password.trim().isEmpty()) {
            response.sendRedirect("registro.jsp?error=campos_vacios");
            return;
        }

        usuario nuevoUsuario = new usuario(
            nombre.trim(),
            apellido != null ? apellido.trim() : "",
            correo.trim(),
            password.trim(),
            telefono != null ? telefono.trim() : "",
            tipoUsuario.trim()
        );

        usuarioDAO dao = new usuarioDAO();
        try {
            int filasInsertadas = dao.registrar(nuevoUsuario);
            if (filasInsertadas > 0) {
                response.sendRedirect("login.jsp?registro=exito");
            } else {
                response.sendRedirect("registro.jsp?error=registro");
            }
        }catch (SQLException e) {
            String sqlState = e.getSQLState();
            System.err.println("[BD-ERROR] RegistroServlet SQLState=" + sqlState + " | Mensaje=" + e.getMessage());
            if ("23505".equals(sqlState)) {//violación de restricción única
                response.sendRedirect("registro.jsp?error=correo_duplicado");
            } else if ("22001".equals(sqlState)) {//truncamiento de datos de cadena: intentas guardar o convertir un texto (o valor de cadena) que es más largo que el tamaño máximo permitido por la columna o el tipo de dato destino
                response.sendRedirect("registro.jsp?error=texto_largo");
            } else if (sqlState != null && sqlState.startsWith("08")) {//por caída/fallo de comunicación
                response.sendRedirect("registro.jsp?error=bd_caida");
            } else {
                response.sendRedirect("registro.jsp?error=registro");
            }
        }
    }
    @Override
    public String getServletInfo() {
        return "Controlador encargado de procesar el registro de usuarios";
    }
}