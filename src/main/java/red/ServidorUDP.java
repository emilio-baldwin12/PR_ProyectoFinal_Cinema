package red;

/**
 *
- @author lalol
 */
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServidorUDP {

    private static final int PUERTO = 5001;
    private static final int TAMANO_BUFFER = 1024;
    private static final int TIMEOUT_MS = 3000;

    private static ServidorUDP instancia;

    private DatagramSocket socket;
    private Thread hiloEscucha;
    private volatile boolean ejecutando = false;

    // Mapa seguro para hilos: "usuario@idSala" -> último timestamp (ms) de heartbeat
    private final Map<String, Long> usuariosActivos = new ConcurrentHashMap<>();

    private ServidorUDP() {}

    public static synchronized ServidorUDP getInstancia() {
        if (instancia == null) {
            instancia = new ServidorUDP();
        }
        return instancia;
    }

    public void iniciar() {
        if (ejecutando) return;
        ejecutando = true;

        hiloEscucha = new Thread(() ->{//luise
            byte[] buffer = new byte[TAMANO_BUFFER];
            try (DatagramSocket ds = new DatagramSocket(PUERTO)) {
                socket = ds;
                socket.setSoTimeout(TIMEOUT_MS);
                System.out.println("[ServidorUDP] Escuchando en el puerto " + PUERTO);

                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

                while (ejecutando) {
                    try {
                        // Obligatorio: restablecer el tamaño del buffer antes de cada recepción
                        paquete.setLength(buffer.length);
                        socket.receive(paquete);

                        String mensaje = new String(
                                paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8
                        ).trim();

                        procesarDatagrama(mensaje, paquete.getAddress(), paquete.getPort());

                    } catch (SocketTimeoutException e) {
                        // Permite revisar periódicamente la bandera 'ejecutando' y limpiar inactivos
                        limpiarInactivos(30_000); // Elimina usuarios sin PING en 30s
                    } catch (IOException e) {
                        if (ejecutando) {
                            System.err.println("[ServidorUDP] Error al recibir paquete: " + e.getMessage());
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("[ServidorUDP] No se pudo iniciar en puerto " + PUERTO + ": " + e.getMessage());
            }
        }, "Hilo-Servidor-UDP");
        
        hiloEscucha.setDaemon(true);//luise
        hiloEscucha.start();
    }

    private void procesarDatagrama(String mensaje, InetAddress direccion, int puertoCliente) {
        String[] partes = mensaje.split("\\|", 4);
        String comando = partes[0].toUpperCase();
        String respuesta;

        switch (comando) {
            case "PING":
                if (partes.length < 3) {
                    respuesta = "ERROR|Formato invalido. Usa: PING|usuario|idSala";
                } else {
                    String clave = partes[1].trim() + "@" + partes[2].trim();
                    usuariosActivos.put(clave, System.currentTimeMillis());
                    respuesta = "ACK|PONG|" + usuariosActivos.size();
                }
                break;
                
            case "SYNC"://luise
                if (partes.length < 4) {
                    respuesta = "ERROR|Formato invalido. Usa: SYNC|idSala|ACCION|TIEMPO";
                } else {
                    try {
                        Integer.parseInt(partes[1].trim());
                        double tiempo = Double.parseDouble(partes[3].trim());
                        String accion = partes[2].trim().toUpperCase();
                        System.out.println("[ServidorUDP] SYNC Sala " + partes[1] + " -> " + accion + " @ " + tiempo + "s");
                        respuesta = "ACK|SYNC|" + partes[1].trim() + "|" + accion + "|" + tiempo;
                    } catch (NumberFormatException e) {
                        respuesta = "ERROR|Protocolo SYNC: idSala o tiempo no numerico";
                    }
                }
                break;    
            case "REACCION":
                if (partes.length < 4) {
                    respuesta = "ERROR|Formato invalido. Usa: REACCION|idSala|usuario|emoji";
                } else {
                    String idSala = partes[1].trim();
                    String usuario = partes[2].trim();
                    String emoji = partes[3].trim();
                    System.out.println("[ServidorUDP] Sala " + idSala + " - " + usuario + " reacciono: " + emoji);
                    respuesta = "ACK|REACCION_RECIBIDA";
                }
                break;

            case "ACTIVOS":
                respuesta = "ACTIVOS|" + obtenerResumenActivos();
                break;

            default:
                respuesta = "ERROR|Comando UDP desconocido: " + comando;
                break;
        }

        enviarRespuesta(respuesta, direccion, puertoCliente);
    }

    private void enviarRespuesta(String texto, InetAddress direccion, int puertoCliente) {
        try {
            byte[] datos = texto.getBytes(StandardCharsets.UTF_8);
            DatagramPacket paqueteRespuesta = new DatagramPacket(datos, datos.length, direccion, puertoCliente);
            if (socket != null && !socket.isClosed()) {
                socket.send(paqueteRespuesta);
            }
        } catch (IOException e) {
            System.err.println("[ServidorUDP] Error al enviar respuesta: " + e.getMessage());
        }
    }

    private void limpiarInactivos(long maxInactividadMs) {
        long ahora = System.currentTimeMillis();
        usuariosActivos.entrySet().removeIf(entry -> (ahora - entry.getValue()) > maxInactividadMs);
    }
 
    public String obtenerResumenActivos() {
        if (usuariosActivos.isEmpty()) {
            return "Ningun usuario activo por UDP";
        }
        return String.join(",", usuariosActivos.keySet());
    }
    public void detener() {
        ejecutando = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        usuariosActivos.clear();
        System.out.println("[ServidorUDP] Detenido.");
    }
}