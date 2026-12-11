/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package red;

/*
 *
 *
 * @author luise
 */
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class InicializadorRedesListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("*************INICIANDO SERVICIOS DE RED DE CINEMA*************");
        GestorMulticast.getInstancia().iniciar();

        ServidorSSL ssl = ServidorSSL.getInstancia();
        ssl.setRutaBaseWeb(sce.getServletContext().getRealPath("/"));
        ssl.iniciar();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("*************DETENIENDO SERVICIOS DE RED DE CINEMA*************");
        GestorMulticast.getInstancia().detener();
        ServidorSSL.getInstancia().detener();
    }
}