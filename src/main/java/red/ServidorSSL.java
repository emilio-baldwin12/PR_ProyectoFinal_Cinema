/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package red;
import datos.usuarioDAO;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocket;
import modelo.usuario;
/**
 *
 * @author luise
 */
public class ServidorSSL implements Runnable {

    private static final int PUERTO_SSL=8443;
    private static final String RUTA_KEYSTORE="config/server_keystore.jks";
    private static final String PASS_KEYSTORE="cinema123";
    private volatile boolean activo=true;
    private SSLServerSocket serverSocket;
    private final ExecutorService poolHilos=Executors.newCachedThreadPool();

    @Override
    public void run(){
        try{ //Cargar el KeyStore
            KeyStore keyStore=KeyStore.getInstance("JKS");
            try (FileInputStream fizz=new FileInputStream(RUTA_KEYSTORE)){
                keyStore.load(fizz,PASS_KEYSTORE.toCharArray());
            }
            //Inicializando
            KeyManagerFactory kmf=KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(keyStore,PASS_KEYSTORE.toCharArray());
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(kmf.getKeyManagers(),null,null);
            SSLServerSocketFactory factory = sslContext.getServerSocketFactory();//Creacion y restricccion protocolos/cipher suites seguros
            serverSocket = (SSLServerSocket) factory.createServerSocket(PUERTO_SSL);
            serverSocket.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});
            System.out.println("[SSL-SERVER] Escuchando conexiones seguras en puerto "+PUERTO_SSL);

            while(activo){
                try{
                    SSLSocket clienteSSL=(SSLSocket) serverSocket.accept();
                    poolHilos.execute(()->atenderClienteSSL(clienteSSL));
                }catch(SSLException e){
                    System.err.println("[SSL-SERVER] Fallo de handshake TLS: "+ e.getMessage());
                }
            }
        }catch(Exception e){
            System.err.println("[SSL-SERVER] Error crítico al iniciar: "+e.getMessage());
            e.printStackTrace();
        } finally {
            detener();
        }
    }

    private void atenderClienteSSL(SSLSocket socket) {
        try(
            BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream(),StandardCharsets.UTF_8));
            PrintWriter out=new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ){
            String peticion=in.readLine();
            if(peticion==null || peticion.isBlank()) {
                out.println("ERROR|PETICION_VACIA");
                return;
            }
            //Protocolo:COMANDO|PARAM1|PARAM2
            String[] partes = peticion.split("\\|");
            String comando = partes[0].trim().toUpperCase();
            switch(comando){
                case "AUTH":
                    if(partes.length==3){
                        usuarioDAO dao=new usuarioDAO();
                        usuario user =dao.validar(partes[1].trim(), partes[2].trim());
                        if (user != null) {
                            out.println("OK|AUTH_EXITOSA|" + user.getid() + "|" + user.getnombre() + "|" + user.gettipousuario());
                        }else{
                            out.println("ERROR|CREDENCIALES_INVALIDAS");
                        }
                    }else{
                        out.println("ERROR|FORMATO_AUTH_INVALIDO");
                    }
                    break;
                case "CONTROL":
                    if (partes.length>=2){
                        System.out.println("[SSL-CONTROL] Acción segura recibida: "+peticion);
                        out.println("OK|CONTROL_PROCESADO");
                    }else{
                        out.println("ERROR|FORMATO_CONTROL_INVALIDO");
                    }
                    break;
                default:
                    out.println("ERROR|COMANDO_DESCONOCIDO");
                    break;
            }
        }catch(IOException e){
            System.err.println("[SSL-SERVER] Error de E/S con cliente: " + e.getMessage());
        }finally{
            try{
                if(!socket.isClosed()) socket.close();
            }catch(IOException ignored){
            }
        }
    }
    public void detener(){
        activo = false;
        poolHilos.shutdown();
        try{
            if(serverSocket!=null&&!serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e){
            System.err.println("[SSL-SERVER] Error al cerrar socket: "+e.getMessage());
        }
    }
    
    public static void main(String[] args){//prueba para validar sin levantar Tomcat 
        new Thread(new ServidorSSL()).start();
    }
}
