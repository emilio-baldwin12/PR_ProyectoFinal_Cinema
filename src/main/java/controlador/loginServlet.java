/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controlador;

import java.io.IOException;
import javax.net.ssl.SSLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.usuario;
import red.ClienteSSLPrueba;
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

        if (correo == null || password == null || correo.trim().isEmpty() || password.trim().isEmpty()) {
            response.sendRedirect("login.jsp?error=credenciales");
            return;
        }
        try {
            String tramaAuth = "AUTH|" + correo.trim() + "|" + password.trim();
            String respuestaSSL = ClienteSSLPrueba.enviarPeticionSegura(tramaAuth);

            if (respuestaSSL != null && respuestaSSL.startsWith("OK|AUTH_EXITOSA|")) {
                String[] datos = respuestaSSL.split("\\|");
                int idUsuario = Integer.parseInt(datos[2]);
                String nombre = datos[3];
                String tipoUsuario = (datos.length >= 5) ? datos[4] : "cliente";

                usuario usuarioLogueado = new usuario(
                    idUsuario,
                    nombre,
                    "",
                    correo.trim(),
                    "",
                    "",
                    tipoUsuario
                );
                // 3. Crear sesión HTTP y redirigir al dashboard
                HttpSession session = request.getSession();
                session.setAttribute("usuarioLogueado", usuarioLogueado);
                response.sendRedirect("main.jsp");
            } else {
                response.sendRedirect("login.jsp?error=credenciales");
            }

        } catch (SSLException e) {
            System.err.println("[LOGIN-SSL] Error de certificado o cifrado TLS: " + e.getMessage());
            response.sendRedirect("login.jsp?error=ssl_error");
        } catch (Exception e) {
            System.err.println("[LOGIN-SSL] Error comunicando con ServidorSSL: " + e.getMessage());
            response.sendRedirect("login.jsp?error=ssl_error");
        }
    }

    @Override
    public String getServletInfo() {
        return "Controlador de inicio de sesión autenticado mediante túnel SSL/TLS";
    }
}