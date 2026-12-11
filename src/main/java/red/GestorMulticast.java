/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package red;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
/**
 *
 * @author luise
 */
public class GestorMulticast implements Runnable {
    private static final String IP_MULTICAST = "230.0.0.1";//Dirección Clase D
    private static final int PUERTO = 4446;
    private static GestorMulticast instancia;
    private MulticastSocket socket;
    private InetAddress grupo;
    private InetSocketAddress grupoSocket;
    private NetworkInterface interfazRed;
    private volatile boolean activo = false;
    private static final int TIMEOUT_MS = 30000;

    private GestorMulticast(){
    }

    public static synchronized GestorMulticast getInstancia() {
        if (instancia == null) {
            instancia = new GestorMulticast();
        }
        return instancia;
    }

    public synchronized void iniciar() {
        if (activo) return;
        try {
            grupo = InetAddress.getByName(IP_MULTICAST);
            grupoSocket = new InetSocketAddress(grupo, PUERTO);

            interfazRed = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
            if (interfazRed == null) {
                interfazRed = NetworkInterface.getByName("lo");
            }

            socket = new MulticastSocket(PUERTO);
            socket.setReuseAddress(true);
            socket.setSoTimeout(TIMEOUT_MS);

            if (interfazRed != null) {
                socket.setNetworkInterface(interfazRed);
            }

            socket.joinGroup(grupoSocket, interfazRed);
            activo = true;

            Thread hiloOyente = new Thread(this, "Hilo-Oyente-Multicast");
            hiloOyente.setDaemon(true);
            hiloOyente.start();

            System.out.println("[MULTICAST] Suscrito a grupo Clase D " + IP_MULTICAST + ":" + PUERTO+ " en interfaz: " + (interfazRed != null ? interfazRed.getDisplayName() : "default"));
        } catch (SocketException se) {
            System.err.println("[MULTICAST-SOCKET] Error al configurar socket/interfaz: " + se.getMessage());
        } catch (IOException ioe) {
            System.err.println("[MULTICAST-RED] Error de E/S al iniciar: " + ioe.getMessage());
        }
    }

    @Override
    public void run() {
        byte[] buffer = new byte[2048];
        DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

        while (activo && socket != null && !socket.isClosed()) {
            try {
                paquete.setLength(buffer.length);
                socket.receive(paquete);

                String trama = new String(
                        paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8).trim();

                String[] partes = trama.split("\\|", 4);
                if (partes.length < 4 || !"MULTICAST".equals(partes[0])) {
                    System.err.println("[PROTOCOLO-ERROR] Trama Multicast malformada descartada: " + trama);
                    continue;
                }

                String idSala = partes[1].trim();
                if (!"GLOBAL".equalsIgnoreCase(idSala)) {
                    try {
                        Integer.parseInt(idSala);
                    } catch (NumberFormatException nfe) {
                        System.err.println("[PROTOCOLO-ERROR] ID_SALA inválido descartado: " + idSala);
                        continue;
                    }
                }

                System.out.println("[MULTICAST-RX] Aviso recibido desde "
                        + paquete.getAddress().getHostAddress() + " -> " + trama);

                WebSocketBridge.difundirDesdeMulticast(trama);

            } catch (SocketTimeoutException ste) {
            } catch (SocketException se) {
                if (activo) {
                    System.err.println("[MULTICAST-SOCKET] Socket cerrado inesperadamente: " + se.getMessage());
                }
            } catch (IOException ioe) {
                if (activo) {
                    System.err.println("[MULTICAST-RED] Error al recibir datagrama: " + ioe.getMessage());
                }
            }
        }
    }

    public static void enviarAviso(String idSala, String tipo, String mensaje) {
        String trama = "MULTICAST|" + idSala + "|" + tipo + "|" + mensaje;
        byte[] datos = trama.getBytes(StandardCharsets.UTF_8);

        try {
            InetAddress destino = InetAddress.getByName(IP_MULTICAST);
            DatagramPacket paquete = new DatagramPacket(datos, datos.length, destino, PUERTO);
            GestorMulticast gestor = getInstancia();

            if (gestor.socket != null && !gestor.socket.isClosed()) {
                gestor.socket.send(paquete);
            } else {
                try (MulticastSocket tempSocket = new MulticastSocket()) {
                    tempSocket.send(paquete);
                }
            }
        } catch (IOException e) {
            System.err.println("[MULTICAST-TX] Error al enviar aviso multicast: " + e.getMessage());
        }
    }

    public synchronized void detener() {
        activo = false;
        if (socket != null && !socket.isClosed()) {
            try {
                socket.leaveGroup(grupoSocket, interfazRed);
                System.out.println("[MULTICAST] Salida ordenada completada.");
            } catch (IOException ioe) {
                System.err.println("[MULTICAST-RED] Error en leaveGroup: " + ioe.getMessage());
            } finally {
                socket.close();
            }
        }
    }
}