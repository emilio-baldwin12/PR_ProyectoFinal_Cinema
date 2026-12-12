/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package red;
import config.conexion;
import datos.usuarioDAO;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocket;
import modelo.usuario;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
/**
 *
 * @author luise
 */
public class ServidorSSL {

    private static final int PUERTO_SSL = ConfiguracionRed.getInt("red.puerto.ssl", 8443);
    private static final String NAME_KEYSTORE = ConfiguracionRed.get("ssl.keystore.archivo", "server_keystore.jks");
    private static final String PASS_KEYSTORE = ConfiguracionRed.get("ssl.keystore.password", "cinema123");
    private static final int CLIENT_TIMEOUT_MS = 15000;
    private static final long TOKEN_TTL_MS = 60_000L;

    private static final String[] PROTOCOLOS_SEGUROS = {
        "TLSv1.2",
        "TLSv1.3"
    };

    private static final String[] CIPHER_SUITES_SEGURAS = {
        "TLS_AES_256_GCM_SHA384",
        "TLS_AES_128_GCM_SHA256",
        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384",
        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
    };

    private static ServidorSSL instancia;
    private SSLServerSocket serverSocket;
    private ExecutorService poolHilos;
    private volatile boolean activo = false;

    private static final Map<String, TokenSesion> tokensActivos = new ConcurrentHashMap<String, TokenSesion>();

    private static class TokenSesion {
        final usuario user;
        final long expiraEnMs;

        TokenSesion(usuario user, long expiraEnMs) {
            this.user = user;
            this.expiraEnMs = expiraEnMs;
        }
    }

    private ServidorSSL() {
    }

    public static synchronized ServidorSSL getInstancia() {
        if (instancia == null) {
            instancia = new ServidorSSL();
        }
        return instancia;
    }

    private static void limpiarTokensExpirados() {
        long ahora = System.currentTimeMillis();
        tokensActivos.entrySet().removeIf(entry -> ahora > entry.getValue().expiraEnMs);
    }

    public static usuario consumirToken(String token) {
        limpiarTokensExpirados();
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        TokenSesion sesion = tokensActivos.remove(token.trim());
        if (sesion == null || System.currentTimeMillis() > sesion.expiraEnMs) {
            return null;
        }
        return sesion.user;
    }

    private InputStream abrirKeyStoreStream() throws FileNotFoundException {
        InputStream is = ServidorSSL.class.getClassLoader().getResourceAsStream(NAME_KEYSTORE);
        if (is != null) {
            return is;
        }
        File f = new File("config" + File.separator + NAME_KEYSTORE);
        if (f.exists() && f.isFile()) {
            return new FileInputStream(f);
        }
        throw new FileNotFoundException("No se encontró " + NAME_KEYSTORE);
    }

    private String[] filtrarElementosSoportados(String[] disponibles, String[] permitidos) {
        Set<String> soportados = new HashSet<String>(Arrays.asList(disponibles));
        List<String> activos = new ArrayList<String>();
        for (String item : permitidos) {
            if (soportados.contains(item)) {
                activos.add(item);
            }
        }
        return activos.toArray(new String[0]);
    }

    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        try {
            KeyStore ks = KeyStore.getInstance("JKS");
            try (InputStream is = abrirKeyStoreStream()) {
                ks.load(is, PASS_KEYSTORE.toCharArray());
            }

            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(ks, PASS_KEYSTORE.toCharArray());

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(kmf.getKeyManagers(), null, null);

            SSLServerSocketFactory factory = sslContext.getServerSocketFactory();
            serverSocket = (SSLServerSocket) factory.createServerSocket(PUERTO_SSL);
            serverSocket.setReuseAddress(true);

            String[] protocolos = filtrarElementosSoportados(serverSocket.getSupportedProtocols(), PROTOCOLOS_SEGUROS);
            if (protocolos.length > 0) {
                serverSocket.setEnabledProtocols(protocolos);
            }

            String[] suites = filtrarElementosSoportados(serverSocket.getSupportedCipherSuites(), CIPHER_SUITES_SEGURAS);
            if (suites.length > 0) {
                serverSocket.setEnabledCipherSuites(suites);
            }

            poolHilos = Executors.newFixedThreadPool(10);
            activo = true;

            Thread hiloAceptador = new Thread(this::aceptarClientes, "Hilo-ServidorSSL-Cinema");
            hiloAceptador.setDaemon(true);
            hiloAceptador.start();

            System.out.println("[SSL-SERVER] Escuchando en puerto " + PUERTO_SSL
                    + " | Protocolos: " + Arrays.toString(serverSocket.getEnabledProtocols())
                    + " | CipherSuites: " + Arrays.toString(serverSocket.getEnabledCipherSuites()));

        } catch (FileNotFoundException e) {
            System.err.println("[SSL-CONFIG] " + e.getMessage());
        } catch (GeneralSecurityException e) {
            System.err.println("[SSL-SEGURIDAD] Error TLS/Certificado: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[SSL-RED] Error abriendo puerto " + PUERTO_SSL + ": " + e.getMessage());
        }
    }

    private void aceptarClientes() {
        while (activo && serverSocket != null && !serverSocket.isClosed()) {
            try {
                SSLSocket clienteSSL = (SSLSocket) serverSocket.accept();
                poolHilos.submit(() -> atenderClienteSSL(clienteSSL));
            } catch (SocketException e) {
                if (activo) {
                    System.err.println("[SSL-SOCKET] Error aceptando conexión: " + e.getMessage());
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
                throw new IllegalArgumentException("Trama SSL vacía.");
            }

            String[] partes = peticion.trim().split("\\|");
            String comando = partes[0].toUpperCase();

            switch (comando) {
                case "AUTH":
                    if (partes.length != 3) {
                        throw new IllegalArgumentException("Formato esperado: AUTH|correo|password");
                    }
                    try {
                        usuarioDAO uDao = new usuarioDAO();
                        usuario u = uDao.validar(partes[1].trim(), partes[2].trim());
                        if (u != null) {
                            limpiarTokensExpirados();
                            String token = UUID.randomUUID().toString();
                            tokensActivos.put(token, new TokenSesion(u, System.currentTimeMillis() + TOKEN_TTL_MS));
                            salida.println("OK|AUTH_EXITOSA|" + u.getid() + "|" + u.getnombre() + "|" + u.gettipousuario() + "|" + token);
                        } else {
                            salida.println("ERROR|CREDENCIALES_INVALIDAS");
                        }
                    } catch (SQLException e) {
                        String sqlState = e.getSQLState();
                        System.err.println("[SSL-BD] Error en AUTH SQLState=" + sqlState + " | " + e.getMessage());
                        if (sqlState != null && sqlState.startsWith("08")) {
                            salida.println("ERROR|BD_CAIDA");
                        } else {
                            salida.println("ERROR|BD_ERROR");
                        }
                    }
                    break;

                case "CONTROL":
                    if (partes.length < 5) {
                        throw new IllegalArgumentException("Formato esperado: CONTROL|correo|password|idSala|ACCION");
                    }
                    try {
                        usuarioDAO daoCtrl = new usuarioDAO();
                        usuario solicitante = daoCtrl.validar(partes[1].trim(), partes[2].trim());
                        if (solicitante == null) {
                            salida.println("ERROR|NO_AUTENTICADO");
                            break;
                        }
                        int idSala = Integer.parseInt(partes[3].trim());
                        String accion = partes[4].trim().toUpperCase();

                        if (!esOwnerDeSala(solicitante.getid(), idSala)) {
                            System.err.println("[SSL-AUTHZ] Usuario " + solicitante.getcorreo() + " sin permisos en sala " + idSala);
                            salida.println("ERROR|NO_AUTORIZADO_SOLO_OWNER");
                            break;
                        }

                        System.out.println("[SSL-CONTROL] Autorizado (" + solicitante.getnombre() + "): " + accion + " en sala " + idSala);
                        salida.println("OK|CONTROL|" + accion + "|" + idSala);
                    } catch (SQLException e) {
                        String sqlState = e.getSQLState();
                        System.err.println("[SSL-BD] Error en CONTROL SQLState=" + sqlState + " | " + e.getMessage());
                        if (sqlState != null && sqlState.startsWith("08")) {
                            salida.println("ERROR|BD_CAIDA");
                        } else {
                            salida.println("ERROR|BD_ERROR");
                        }
                    }
                    break;

                default:
                    throw new IllegalArgumentException("Comando SSL desconocido: " + comando);
            }

        } catch (NumberFormatException e) {
            System.err.println("[SSL-PROTOCOLO] ID numérico inválido: " + e.getMessage());
        } catch (SocketTimeoutException e) {
            System.err.println("[SSL-TIMEOUT] Cliente inactivo desconectado: " + e.getMessage());
        } catch (SSLException e) {
            System.err.println("[SSL-SEGURIDAD] Error de cifrado/certificado TLS: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("[SSL-PROTOCOLO] Trama rechazada: " + e.getMessage());
        } catch (IOException ioe) {
            System.err.println("[SSL-RED] Error de E/S en socket seguro: " + ioe.getMessage());
        }
    }

    private boolean esOwnerDeSala(int idUsuario, int idSala) throws SQLException {
        String sql = "SELECT rol_en_sala FROM sala_miembro WHERE id_usuario = ? AND id_sala = ?";
        try (Connection conn = conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idSala);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "OWNER".equalsIgnoreCase(rs.getString("rol_en_sala"));
                }
            }
        }
        return false;
    }

    public synchronized void detener() {
        activo = false;
        tokensActivos.clear();
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                System.out.println("[SSL-SERVER] Puerto seguro " + PUERTO_SSL + " cerrado correctamente.");
            }
        } catch (IOException ioe) {
            System.err.println("[SSL-RED] Error al cerrar ServidorSSL: " + ioe.getMessage());
        }
        if (poolHilos != null && !poolHilos.isShutdown()) {
            poolHilos.shutdownNow();
        }
    }
}