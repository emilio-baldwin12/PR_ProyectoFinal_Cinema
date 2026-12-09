/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controlador;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 *
 * @author luise
 */
@WebServlet(name = "logOutServlet", urlPatterns = {"/LogoutServlet", "/logOutServlet", "/logOut"})
public class logOutServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet logOut</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet logOut at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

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
        
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();//Invalida la sesión activa
        }
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='es'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta http-equiv='refresh' content='2.5;url=login.jsp'>");
            out.println("<title>Cinema - Cerrando sesión</title>");
            out.println("<style>");
            out.println("  * { margin: 0; padding: 0; box-sizing: border-box; font-family: 'gg sans', 'Helvetica Neue', Helvetica, Arial, sans-serif; }");
            out.println("  body { background: radial-gradient(circle at center, #2b2d31 0%, #1e1f22 100%); color: #dbdee1; display: flex; align-items: center; justify-content: center; height: 100vh; }");
            out.println("  .tarjeta-despedida { background-color: #2b2d31; padding: 36px 40px; border-radius: 8px; box-shadow: 0 8px 24px rgba(0,0,0,0.4); text-align: center; max-width: 400px; width: 90%; }");
            out.println("  h1 { color: #f2f3f5; font-size: 24px; margin-bottom: 10px; }");
            out.println("  p { color: #949ba4; font-size: 14px; margin-bottom: 20px; }");
            out.println("  .barra-progreso { width: 100%; height: 4px; background-color: #1e1f22; border-radius: 2px; overflow: hidden; }");
            out.println("  .progreso { width: 100%; height: 100%; background-color: #5865f2; animation: cargar 2.5s linear forwards; }");
            out.println("  @keyframes cargar { from { width: 0%; } to { width: 100%; } }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("  <div class='tarjeta-despedida'>");
            out.println("    <h1>¡Hasta la próxima!</h1>");
            out.println("    <p>Has cerrado sesión correctamente. Cerrando.....</p>");
            out.println("    <div class='barra-progreso'><div class='progreso'></div></div>");
            out.println("  </div>");
            out.println("  <script>");
            out.println("    setTimeout(function() { window.location.href = 'login.jsp'; }, 2500);");
            out.println("  </script>");
            out.println("</body>");
            out.println("</html>");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Controlador para cerrar la sesión del usuario";
    }
}

