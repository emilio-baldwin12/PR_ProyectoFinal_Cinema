/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controlador;
import datos.salaDAO;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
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
@WebServlet(name = "EliminarsalaServlet", urlPatterns = {"/EliminarsalaServlet"})
public class EliminarsalaServlet extends HttpServlet {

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
            out.println("<title>Servlet EliminarsalaServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet EliminarsalaServlet at " + request.getContextPath() + "</h1>");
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

        HttpSession session = request.getSession(false);
        usuario usuarioLogueado = (session != null) ? (usuario) session.getAttribute("usuarioLogueado") : null;

        if (usuarioLogueado == null) {
            response.sendRedirect("login.jsp?error=no_session");
            return;
        }

        String idParam = request.getParameter("idSala");
        int idSala;
        try {
            idSala = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            response.sendRedirect("main.jsp?error=id_invalido");
            return;
        }

        salaDAO dao = new salaDAO();
        try {
            boolean eliminada = dao.eliminarSala(idSala, usuarioLogueado.getid());
            if (eliminada) {
                response.sendRedirect("main.jsp?status=sala_eliminada");
            } else {
                response.sendRedirect("main.jsp?error=sin_permiso");
            }
        } catch (SQLException e) {
            String sqlState = e.getSQLState();
            System.err.println("[BD-ERROR] EliminarSalaServlet SQLState=" + sqlState + " | Mensaje=" + e.getMessage());

            if (sqlState != null && sqlState.startsWith("08")) {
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
