/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controlador;

import datos.salaDAO;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.sala;
import modelo.usuario;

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
        if (codigo != null && !codigo.trim().isEmpty()) {
            salaDAO dao = new salaDAO();
            sala salaEncontrada = dao.obtenerPorCodigo(codigo.trim().toUpperCase());

            if (salaEncontrada != null) {
                dao.agregarMiembro(salaEncontrada.getid(), usuarioLogueado.getid(),"MEMBER");
                red.GestorMulticast.enviarAviso(String.valueOf(salaEncontrada.getid()),"INGRESO",usuarioLogueado.getnombre()+" se ha unido a la sala");
                response.sendRedirect("sala.jsp?id=" + salaEncontrada.getid());
            } else {
                response.sendRedirect("main.jsp?error=codigo_vacio");
            }
        }
    }
}