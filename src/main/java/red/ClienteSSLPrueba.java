/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package red;

/**
 *
 * @author luise
 */
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManagerFactory;
public class ClienteSSLPrueba {
    private static final String HOST="localhost";
    private static final int PUERTO_SSL=8443;
    private static final String RUTA_TRUSTSTORE="config/client_truststore.jks";
    private static final String PASS_TRUSTSTORE="cinema123";
    public static String enviarPeticionSegura(String mensaje)throws Exception{
        KeyStore trustStore = KeyStore.getInstance("JKS");//Cargar el TrustStore con el certificado confiable del servidor
        try (FileInputStream fizz= new FileInputStream(RUTA_TRUSTSTORE)) {
            trustStore.load(fizz, PASS_TRUSTSTORE.toCharArray());
        }
        TrustManagerFactory mf=TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        mf.init(trustStore);
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, mf.getTrustManagers(), null);
        
        SSLSocketFactory factory=sslContext.getSocketFactory();
        try(SSLSocket socket=(SSLSocket) factory.createSocket(HOST, PUERTO_SSL);
            PrintWriter out=new PrintWriter(new OutputStreamWriter(socket.getOutputStream(),StandardCharsets.UTF_8),true);
            BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream(),StandardCharsets.UTF_8))
        ){
            socket.startHandshake();
            System.out.println("[SSL-CLIENT] Conectado usando protocolo: " + socket.getSession().getProtocol()+ " | CipherSuite: " + socket.getSession().getCipherSuite());
            out.println(mensaje);
            return in.readLine();
        }
    }
    public static void main(String[] args) {
        try {
            //Autenticación segura contra PostgreSQL
            String respAuth=enviarPeticionSegura("AUTH|luisemiliobald12@gmail.com|admin");
            System.out.println("Respuesta AUTH: " + respAuth);
            //Comando de control cifrado
            String respControl=enviarPeticionSegura("CONTROL|BLOQUEAR_SALA|1");
            System.out.println("Respuesta CONTROL: " + respControl);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

