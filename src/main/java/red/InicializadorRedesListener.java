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
<<<<<<< HEAD
        ServidorSSL.getInstancia().iniciar();
        ServidorTCP.getInstancia().iniciar();// lo agrego sonrisas es la inicializacion del tcp perdon bawin
        ServidorUDP.getInstancia().iniciar();// same
        ServidorSSL ssl = ServidorSSL.getInstancia();
        ssl.setRutaBaseWeb(sce.getServletContext().getRealPath("/"));
        ssl.iniciar();
=======

        ServidorTCP.getInstancia().iniciar();// lo agrego sonrisas es la inicializacion del tcp perdon bawin
        ServidorUDP.getInstancia().iniciar();// same
        ServidorSSL.getInstancia().iniciar();
>>>>>>> 6d5426150c6ee6153bb0ae94e5e04deef4a7cac1
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("*************DETENIENDO SERVICIOS DE RED DE CINEMA*************");
        GestorMulticast.getInstancia().detener();
        ServidorSSL.getInstancia().detener();
        ServidorTCP.getInstancia().detener();//tambien agregado por mi perdon bawin
        ServidorUDP.getInstancia().detener();// same
        
    }
}