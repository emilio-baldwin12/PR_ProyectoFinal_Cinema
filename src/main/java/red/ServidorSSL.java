/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package red;
import datos.usuarioDAO;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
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
public class ServidorSSL {

    private static final int PUERTO_SSL = 8443;
    private static final String PASS_KEYSTORE = "cinema123";
    private static final int CLIENT_TIMEOUT_MS = 15000;
    private static ServidorSSL instancia;
    private SSLServerSocket serverSocket;
    private ExecutorService poolHilos;
    private volatile boolean activo = false;
    private String rutaBaseWeb = null;

    private ServidorSSL() {
    }

    public static synchronized ServidorSSL getInstancia() {
        if (instancia == null) {
            instancia = new ServidorSSL();
        }
        return instancia;
    }

    public void setRutaBaseWeb(String rutaBaseWeb) {
        this.rutaBaseWeb = rutaBaseWeb;
    }

    private File localizarKeyStore() throws FileNotFoundException {
        String[] rutasCandidatas = new String[]{
            "config/server_keystore.jks",rutaBaseWeb != null ? rutaBaseWeb + File.separator + "config" + File.separator + "server_keystore.jks" : "",
            rutaBaseWeb != null ? rutaBaseWeb + File.separator + "WEB-INF" + File.separator + "config" + File.separator + "server_keystore.jks" : "",
            System.getProperty("user.home") + File.separator + "OneDrive" + File.separator + "Documentos"+ File.separator + "NetBeansProjects" + File.separator + "Cinema" + File.separator + "config" + File.separator + "server_keystore.jks",
            System.getProperty("user.home") + File.separator + "Documents"+ File.separator + "NetBeansProjects" + File.separator + "Cinema" + File.separator + "config" + File.separator + "server_keystore.jks"
        };

        for (String ruta : rutasCandidatas) {
            if (ruta != null && !ruta.isEmpty()) {
                File f = new File(ruta);
                if (f.exists() && f.isFile()) {
                    return f;
                }
            }
        }
        throw new FileNotFoundException("No se encontró server_keystore.jks en config/. Verifica la carpeta config/ en la raíz del proyecto.");
    }

    public synchronized void iniciar() {
        if (activo) return;

        try {
            File archivoKeyStore = localizarKeyStore();

            KeyStore ks = KeyStore.getInstance("JKS");
            try (FileInputStream fis = new FileInputStream(archivoKeyStore)) {
                ks.load(fis, PASS_KEYSTORE.toCharArray());
            }

            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(ks, PASS_KEYSTORE.toCharArray());

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(kmf.getKeyManagers(), null, null);

            SSLServerSocketFactory factory = sslContext.getServerSocketFactory();
            serverSocket = (SSLServerSocket) factory.createServerSocket(PUERTO_SSL);
            serverSocket.setReuseAddress(true);
            serverSocket.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});

            poolHilos = Executors.newFixedThreadPool(10);
            activo = true;

            Thread hiloAceptador = new Thread(this::aceptarClientes, "Hilo-ServidorSSL-Cinema");
            hiloAceptador.setDaemon(true);
            hiloAceptador.start();

            System.out.println("[SSL-SERVER] Escuchando conexiones seguras TLS en puerto " + PUERTO_SSL
                    + " (KeyStore: " + archivoKeyStore.getAbsolutePath() + ")");

        } catch (FileNotFoundException e) {
            System.err.println("[SSL-CONFIG] " + e.getMessage());
        } catch (GeneralSecurityException e) {
            System.err.println("[SSL-SEGURIDAD] Error al inicializar certificado/TLS: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[SSL-RED] No se pudo abrir el puerto " + PUERTO_SSL + ": " + e.getMessage());
        }
    }

    private void aceptarClientes() {
        while (activo && serverSocket != null && !serverSocket.isClosed()) {
            try {
                SSLSocket clienteSSL = (SSLSocket) serverSocket.accept();
                poolHilos.submit(() -> atenderClienteSSL(clienteSSL));
            } catch (SocketException e) {
                if (activo) {
                    System.err.println("[SSL-SOCKET] Error al aceptar conexión: " + e.getMessage());
                }
            } catch (IOException e) {
                if (activo) {
                    System.err.println("[SSL-RED] Error de E/S en accept(): " + e.getMessage());
                }
            }
        }
    }

    private void atenderClienteSSL(SSLSocket clienteSSL) {
        try (
            SSLSocket socket = clienteSSL;
            BufferedReader entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter salida = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            socket.setSoTimeout(CLIENT_TIMEOUT_MS);
            socket.startHandshake();

            String peticion = entrada.readLine();
            if (peticion == null || peticion.trim().isEmpty()) {
                throw new IllegalArgumentException("Petición vacía recibida por canal SSL.");
            }

            String[] partes = peticion.trim().split("\\|");
            String comando = partes[0].toUpperCase();

            switch (comando) {
                case "AUTH":
                    if (partes.length < 3) {
                        throw new IllegalArgumentException("Formato esperado: AUTH|correo|password");
                    }
                    usuarioDAO uDao = new usuarioDAO();
                    usuario u = uDao.validar(partes[1], partes[2]);
                    if (u != null) {
                        salida.println("OK|AUTH|" + u.getid() + "|" + u.getnombre());
                    } else {
                        salida.println("ERROR|CREDENCIALES_INVALIDAS");
                    }
                    break;

                case "CONTROL":
                    if (partes.length < 3) {
                        throw new IllegalArgumentException("Formato esperado: CONTROL|ACCION|ID_SALA");
                    }
                    System.out.println("[SSL-CONTROL] Acción cifrada ejecutada: " + partes[1] + " en sala " + partes[2]);
                    salida.println("OK|CONTROL|" + partes[1] + "|" + partes[2]);
                    break;

                default:
                    throw new IllegalArgumentException("Comando SSL desconocido: " + comando);
            }

        } catch (SocketTimeoutException e) {
            System.err.println("[SSL-TIMEOUT] Cliente inactivo desconectado: " + e.getMessage());
        } catch (SSLException e) {
            System.err.println("[SSL-SEGURIDAD] Error de cifrado/certificado TLS: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("[SSL-PROTOCOLO] Comando inválido recibido: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[SSL-RED] Error de E/S en socket seguro: " + e.getMessage());
        }
    }

    public synchronized void detener() {
        activo = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                System.out.println("[SSL-SERVER] Puerto seguro " + PUERTO_SSL + " cerrado correctamente.");
            }
        } catch (IOException e) {
            System.err.println("[SSL-RED] Error al cerrar ServidorSSL: " + e.getMessage());
        }
        if (poolHilos != null && !poolHilos.isShutdown()) {
            poolHilos.shutdownNow();
        }
    }

    public static void main(String[] args) {
        getInstancia().iniciar();
    }
}