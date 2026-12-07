/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controlador;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 *
 * @author luise
 */
@WebFilter(filterName= "AutFiltro", urlPatterns = {"/*"})
public class Filtro implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String path = requestURI.substring(contextPath.length());

        HttpSession session = httpRequest.getSession(false);
        boolean usuarioAutenticado = (session != null && session.getAttribute("usuarioLogueado") != null);

        boolean esPaginaPublica = path.equals("/") ||
                                  path.equals("/login.jsp") || 
                                  path.equals("/registro.jsp") || 
                                  path.equals("/LoginServlet") || 
                                  path.equals("/RegistroServlet");

        boolean esRecursoEstatico = path.startsWith("/css/") || 
                                    path.startsWith("/js/") || 
                                    path.startsWith("/images/") || 
                                    path.endsWith(".css") || 
                                    path.endsWith(".js") || 
                                    path.endsWith(".png") || 
                                    path.endsWith(".jpg") || 
                                    path.endsWith(".ico");

        if (usuarioAutenticado || esPaginaPublica || esRecursoEstatico) {
            chain.doFilter(request, response);
        } else {
            httpResponse.sendRedirect(contextPath + "/login.jsp?error=no_session");
        }
    }

    @Override
    public void destroy() {
    }
}