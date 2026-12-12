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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManagerFactory;
public class ClienteSSLPrueba {
    private static final String HOST = ConfiguracionRed.get("red.host", "127.0.0.1");
    private static final int PUERTO_SSL = ConfiguracionRed.getInt("red.puerto.ssl", 8443);
    private static final String NAME_TRUSTSTORE = ConfiguracionRed.get("ssl.truststore.archivo", "client_truststore.jks");
    private static final String PASS_TRUSTSTORE = ConfiguracionRed.get("ssl.keystore.password", "cinema123");

    private static final String[] CIPHER_SUITES_SEGURAS = {
        "TLS_AES_256_GCM_SHA384",
        "TLS_AES_128_GCM_SHA256",
        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384",
        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
    };

    private static InputStream abrirTrustStoreStream() throws FileNotFoundException {
        InputStream is = ClienteSSLPrueba.class.getClassLoader().getResourceAsStream(NAME_TRUSTSTORE);
        if (is != null) {
            return is;
        }
        return new FileInputStream("config/" + NAME_TRUSTSTORE);
    }

    private static String[] filtrarCipherSuitesSoportadas(SSLSocket socket) {
        Set<String> soportadas = new HashSet<String>(Arrays.asList(socket.getSupportedCipherSuites()));
        List<String> activas = new ArrayList<String>();
        for (String suite : CIPHER_SUITES_SEGURAS) {
            if (soportadas.contains(suite)) {
                activas.add(suite);
            }
        }
        return activas.toArray(new String[0]);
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
            SSLSocket socket = (SSLSocket) factory.createSocket(HOST, PUERTO_SSL);
            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))
        ) {
            socket.setSoTimeout(10000);
            socket.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});

            String[] suites = filtrarCipherSuitesSoportadas(socket);
            if (suites.length > 0) {
                socket.setEnabledCipherSuites(suites);
            }

            socket.startHandshake();
            System.out.println("[SSL-CLIENT] Túnel activo (" + socket.getSession().getProtocol()
                    + " | " + socket.getSession().getCipherSuite() + ")");
            out.println(mensaje);
            return in.readLine();
        }
    }
}