/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controlador;

import datos.usuarioDAO;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.usuario;
/**
 *
 * @author luise
 */
@WebServlet(name = "loginServlet", urlPatterns = {"/loginServlet", "/LoginServlet"})
public class loginServlet extends HttpServlet {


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
        response.sendRedirect("login.jsp");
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

        // 1. Obtener credenciales del formulario
        String correo = request.getParameter("correo");
        String password = request.getParameter("password");

        // Validar que no lleguen campos vacíos
        if (correo == null || password == null || correo.trim().isEmpty() || password.trim().isEmpty()) {
            response.sendRedirect("login.jsp?error=credenciales");
            return;
        }

        // 2. Validar credenciales con usuarioDAO (compara el hash BCrypt)
        usuarioDAO dao = new usuarioDAO();
        usuario usuarioLogueado = dao.validar(correo.trim(), password.trim());

        if (usuarioLogueado != null) {
            // 3. Crear o recuperar sesión HTTP y guardar el objeto usuario
            HttpSession session = request.getSession();
            session.setAttribute("usuarioLogueado", usuarioLogueado);
            
            // Redirigir a la vista principal en JSP
            response.sendRedirect("main.jsp");
        } else {
            // Credenciales incorrectas -> Redirigir a login.jsp con parámetro de error
            response.sendRedirect("login.jsp?error=credenciales");
        }
    }

    @Override
    public String getServletInfo() {
        return "Controlador de inicio de sesión de usuarios";
    }
}