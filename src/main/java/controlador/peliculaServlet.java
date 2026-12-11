/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controlador;

import datos.peliculasDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.pelicula;
import modelo.usuario;

/**
 *
 * @author luise
 */
@WebServlet(name = "peliculaServlet", urlPatterns = {"/peliculaServlet", "/PeliculasServlet"})
public class peliculaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
                request.setCharacterEncoding("UTF-8");
                String accion = request.getParameter("accion");
                peliculasDAO dao = new peliculasDAO();
                if ("descargar".equalsIgnoreCase(accion)) {
                    HttpSession session = request.getSession(false);
                    usuario user = (session != null) ? (usuario) session.getAttribute("usuarioLogueado") : null;

                    if (user == null) {
                        response.sendRedirect("login.jsp?error=no_session");
                        return;
                    }
                    try{
                        int idPelicula = Integer.parseInt(request.getParameter("id"));
                        pelicula peli = dao.obtenerPorId(idPelicula);
                        if (peli == null) {
                            response.sendRedirect("peliculaServlet?error=pelicula_no_encontrada");
                            return;
                        }
                        dao.registrarDescarga(user.getid(), idPelicula, "COMPLETADA");
                        System.out.println("[BDR] Descarga registrada -> Usuario=" + user.getid() + " | Pelicula=" + idPelicula);

                        response.sendRedirect(peli.geturlDescarga());
                    } catch (NumberFormatException e) {
                        System.err.println("[PROTOCOLO-ERROR] ID de película inválido: " + e.getMessage());
                        response.sendRedirect("peliculaServlet?error=id_invalido");
                    } catch (SQLException e) {
                        String sqlState = e.getSQLState();
                        System.err.println("[BD-ERROR] Descarga SQLState=" + sqlState + " | Mensaje=" + e.getMessage());

                        if ("23503".equals(sqlState)) {
                            response.sendRedirect("peliculaServlet?error=referencia_invalida");
                        } else if (sqlState != null && sqlState.startsWith("08")) {
                            response.sendRedirect("peliculaServlet?error=bd_caida");
                        } else {
                            response.sendRedirect("peliculaServlet?error=error_bd");
                        }
                    }
                    return;
                }
                try {
                    List<pelicula> catalogo = dao.listarTodas();
                    request.setAttribute("listaPeliculas", catalogo);
                    request.getRequestDispatcher("main.jsp").forward(request, response);
                } catch (SQLException e) {
                    System.err.println("[BD-ERROR] ListarPeliculas SQLState=" + e.getSQLState() + " | Mensaje=" + e.getMessage());
                    request.setAttribute("listaPeliculas", new ArrayList<pelicula>());
                    request.setAttribute("errorBD", "No se pudo consultar el catálogo en PostgreSQL.");
                    request.getRequestDispatcher("main.jsp").forward(request, response);
                }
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
        doGet(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Controlador para la gestión y despliegue del catálogo de películas";
    }
}
    
