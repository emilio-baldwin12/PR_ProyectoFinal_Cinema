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
import java.io.FileNotFoundException;
import java.io.InputStream;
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
    private static final String NAME_TRUSTSTORE = "client_truststore.jks";
    private static final String RUTA_TRUSTSTORE="config/client_truststore.jks";
    private static final String PASS_TRUSTSTORE="cinema123";
    private static InputStream abrirTrustStoreStream() throws FileNotFoundException {
        InputStream is = ClienteSSLPrueba.class.getClassLoader().getResourceAsStream(NAME_TRUSTSTORE);
        if (is != null) {
            return is;
        }
        return new FileInputStream(RUTA_TRUSTSTORE);
    }

    public static String enviarPeticionSegura(String mensaje) throws Exception {
        KeyStore trustStore = KeyStore.getInstance("JKS");
        try (InputStream is = abrirTrustStoreStream()) {
            trustStore.load(is, PASS_TRUSTSTORE.toCharArray());
        }

        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trustStore);

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, tmf.getTrustManagers(), null);

        SSLSocketFactory factory = sslContext.getSocketFactory();
        try (
            SSLSocket socket=(SSLSocket) factory.createSocket(HOST,PUERTO_SSL);
            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))
        ) {
            socket.setSoTimeout(10000);
            socket.startHandshake();
            System.out.println("[SSL-CLIENT] Túnel activo (" + socket.getSession().getProtocol()+ " | " + socket.getSession().getCipherSuite() + ")");
            out.println(mensaje);
            return in.readLine();
        }
    }
}

