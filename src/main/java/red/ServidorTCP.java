package red;
import datos.usuarioDAO; 
import modelo.usuario;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServidorTCP {

    private static final int PUERTO = ConfiguracionRed.getInt("red.puerto.tcp", 5000); //luise: el puerto TCP desde red.properties
    private static final int TIMEOUT_CLIENTE_MS = 300_000; // 5 min de inactividad
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static ServidorTCP instancia;

    private ServerSocket serverSocket;
    private ExecutorService poolClientes;
    private Thread hiloAceptador;
    private volatile boolean ejecutando = false;

    // Mapa seguro para hilos: idSala -> lista de escritores (clientes) en esa sala
    private final Map<String, List<PrintWriter>> salasActivas = new ConcurrentHashMap<>();

    private ServidorTCP() {
    }

    public static synchronized ServidorTCP getInstancia() {
        if (instancia == null) {
            instancia = new ServidorTCP();
        }
        return instancia;
    }

    public void iniciar() {
        if (ejecutando) {
            return;
        }
        ejecutando = true;
        poolClientes = Executors.newCachedThreadPool();

        hiloAceptador = new Thread(() -> {
            try (ServerSocket ss = new ServerSocket(PUERTO)) {
                this.serverSocket = ss;
                System.out.println("[ServidorTCP] Escuchando en el puerto " + PUERTO);

                while (ejecutando) {
                    try {
                        Socket cliente = ss.accept();
                        poolClientes.execute(() -> manejarCliente(cliente));
                    } catch (IOException e) {
                        if (ejecutando) {
                            System.err.println("[ServidorTCP] Error al aceptar cliente: " + e.getMessage());
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("[ServidorTCP] No se pudo iniciar en puerto " + PUERTO + ": " + e.getMessage());
            }
        }, "Hilo-Aceptador-TCP");

        hiloAceptador.start();
    }

    private void manejarCliente(Socket socket) {
        String salaActual = null;
        String usuarioActual = "Anonimo";
        usuario usuarioAutenticado = null; //luise:guardar sesion del usuario validado en este socket
        PrintWriter salidaRef = null;

        try (Socket s = socket; BufferedReader entrada = new BufferedReader(
                new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8)); PrintWriter salida = new PrintWriter(
                new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {
            salidaRef = salida;
            s.setSoTimeout(TIMEOUT_CLIENTE_MS);
            salida.println("OK|Conectado a ServidorTCP (Puerto " + PUERTO + "). Comandos: TOKEN|tokenSSL, UNIRSE|sala, CHAT|sala|msg, LISTAR_SALAS, SALIR"); //luis: indicar uso obligatorio de TOKEN emitido por SSL~

            String linea;
            while ((linea = entrada.readLine()) != null) {
                String[] partes = linea.trim().split("\\|", 4);
                String comando = partes[0].toUpperCase();

                switch (comando) {
                    case "AUTH": //luise:bloquear envio de credenciales en texto plano por TCP sin cifrar
                        salida.println("ERROR|RECHAZADO_POR_SEGURIDAD: Autenticate primero por SSL (puerto 8443) y envia TOKEN|<uuid>"); 
                        break; 

                    case "TOKEN": //luise:autenticar sesion TCP mediante token emitido por ServidorSSL
                        if (partes.length < 2 || partes[1].trim().isEmpty()) { 
                            salida.println("ERROR|Formato invalido. Usa: TOKEN|tokenSSL"); 
                            continue;
                        } 
                        usuario userToken = ServidorSSL.consumirToken(partes[1].trim()); 
                        if (userToken != null) { 
                            usuarioAutenticado = userToken; 
                            usuarioActual = userToken.getnombre(); 
                            salida.println("OK|AUTENTICADO|" + usuarioActual); 
                        } else { 
                            salida.println("ERROR|TOKEN_INVALIDO_O_EXPIRADO"); 
                        } 
                        break;

                    case "UNIRSE":
                        if (usuarioAutenticado == null) { //luise:bloquear union a sala sin autenticacion previa
                            salida.println("ERROR|Debes autenticarte primero con: AUTH|correo|password");
                            continue;
                        }
                        if (partes.length < 2) {
                            salida.println("ERROR|Formato invalido. Usa: UNIRSE|idSala");
                            continue;
                        }
                        if (salaActual != null) {
                            removerDeSala(salaActual, salida);
                        }
                        salaActual = partes[1].trim();
                        usuarioActual = usuarioAutenticado.getnombre(); //luise:usar siempre el nombre autenticado y evitar suplantacion
                        salasActivas.computeIfAbsent(salaActual, k -> new CopyOnWriteArrayList<>()).add(salida);

                        salida.println("OK|Te uniste a la sala " + salaActual);
                        difundirEnSala(salaActual, "[SISTEMA] " + usuarioActual + " se unio a la sala.");
                        break;

<<<<<<< HEAD
   case "CHAT":
        if (usuarioAutenticado == null) {
            salida.println("ERROR|Debes autenticarte primero con: AUTH|correo|password");
            continue;
        }
        if (partes.length < 3) {
            salida.println("ERROR|Formato invalido. Usa: CHAT|idSala|mensaje");
            continue;
        }
        String idSala = partes[1].trim();
        // Ignora el nombre que mande el cliente y usa siempre el autenticado
        String usuario = usuarioAutenticado.getnombre();
        String texto = (partes.length >= 4) ? partes[3].trim() : partes[2].trim();
        String hora = LocalTime.now().format(HORA_FMT);

        String msgFormateado = "MSG|" + idSala + "|[" + hora + "] " + usuario + ": " + texto;
        difundirEnSala(idSala, msgFormateado);
        WebSocketBridge.enviarMensajeDesdeTCP(idSala, usuario, texto);
        System.out.println("[ServidorTCP] " + msgFormateado);
        break;
=======
                    case "CHAT":
                        if (partes.length < 4) {
                            salida.println("ERROR|Formato invalido. Usa: CHAT|idSala|usuario|mensaje");
                            continue;
                        }
                        String idSala = partes[1].trim();
                        String usuario = partes[2].trim();
                        String texto = partes[3].trim();
                        String hora = LocalTime.now().format(HORA_FMT);

                        String msgFormateado = "MSG|" + idSala + "|[" + hora + "] " + usuario + ": " + texto;
                        difundirEnSala(idSala, msgFormateado);
                        WebSocketBridge.enviarMensajeDesdeTCP(idSala, usuario, texto);
                        System.out.println("ServidorTCP " + msgFormateado);
                        break;
>>>>>>> 80fac0efd87afd36056aee7b7abe5dabeff34375

                    case "LISTAR_SALAS":
                        java.util.Map<String, Integer> salasWeb = WebSocketBridge.obtenerConteoSalasWeb();
                        if (salasActivas.isEmpty() && salasWeb.isEmpty()) {
                            salida.println("SALAS|Ninguna sala activa en memoria");
                        } else {
                            StringBuilder sb = new StringBuilder("SALAS");
                            java.util.Set<String> todasLasSalas = new java.util.LinkedHashSet<>();
                            todasLasSalas.addAll(salasWeb.keySet());
                            todasLasSalas.addAll(salasActivas.keySet());

                            for (String id : todasLasSalas) {
                                int webCount = salasWeb.getOrDefault(id, 0);
                                int tcpCount = salasActivas.containsKey(id) ? salasActivas.get(id).size() : 0;
                                sb.append("|Sala_").append(id)
                                  .append("(Web:").append(webCount)
                                  .append(",TCP:").append(tcpCount).append(")");
                            }
                            salida.println(sb.toString());
                        }
                        break;

                    case "SALIR":
                        salida.println("OK|Desconectado correctamente");
                        return;

                    default:
                        salida.println("ERROR|Comando desconocido: " + comando);
                        break;
                }
            }
        } catch (SocketTimeoutException e) {
            System.out.println("TCP Cliente desconectado por inactividad: " + usuarioActual);
        } catch (IOException e) {
            System.out.println(" Conexion TCP cerrada con " + usuarioActual + ": " + e.getMessage());
        } finally {
            if (salaActual != null) {
                if (salidaRef != null) removerDeSala(salaActual, salidaRef);//luis: remover PrintWriter desconectado de la sala
                difundirEnSala(salaActual, "SISTEMA " + usuarioActual + " salio de la sala.");
            }
        }
    }

    private void removerDeSala(String idSala, PrintWriter salida) {
        List<PrintWriter> clientes = salasActivas.get(idSala);
        if (clientes != null) {
            clientes.remove(salida);
            if (clientes.isEmpty()) {
                salasActivas.remove(idSala);
            }
        }
    }

    private void difundirEnSala(String idSala, String mensaje) {
        List<PrintWriter> clientes = salasActivas.get(idSala);
        if (clientes != null) {
            for (PrintWriter pw : clientes) {
                pw.println(mensaje);
            }
        }
    }

    public void detener() {
        ejecutando = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error al cerrar ServerSocket: " + e.getMessage());
        }
        if (poolClientes != null) {
            poolClientes.shutdownNow();
        }
        salasActivas.clear();
        System.out.println("Servidor  Detenido.");
    }
}