
package red;

/**
 *
 * @author lalol
 */


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteMonitorConsola {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO_TCP = 5000;
    private static final int PUERTO_UDP = 5001;
    private static final int TIMEOUT_UDP_MS = 3000;

    private static volatile boolean activo = true;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, "UTF-8");
        System.out.println("=== CLIENTE MONITOR / CONSOLA (TCP + UDP) ===");
        System.out.print("Ingresa tu nombre de operador (ej. Monitor_Ivan): ");
        String usuario = scanner.nextLine().trim();
        if (usuario.isEmpty()) {
            usuario = "Monitor";
        }

        try (Socket socketTcp = new Socket(HOST, PUERTO_TCP);
             BufferedReader entradaTcp = new BufferedReader(
                     new InputStreamReader(socketTcp.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter salidaTcp = new PrintWriter(
                     new OutputStreamWriter(socketTcp.getOutputStream(), StandardCharsets.UTF_8), true);
             DatagramSocket socketUdp = new DatagramSocket()) {

            socketUdp.setSoTimeout(TIMEOUT_UDP_MS);
            InetAddress direccionServidor = InetAddress.getByName(HOST);

            // Hilo independiente para recibir mensajes TCP sin bloquear el menú
            Thread hiloEscuchaTcp = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String linea;
                        while (activo && (linea = entradaTcp.readLine()) != null) {
                            System.out.println("\n[TCP Servidor] " + linea);
                            System.out.print("> ");
                        }
                    } catch (IOException e) {
                        if (activo) {
                            System.err.println("\n[TCP] Conexion cerrada por el servidor.");
                        }
                    }
                }
            }, "Hilo-Escucha-TCP-Cliente");
            hiloEscuchaTcp.setDaemon(true);
            hiloEscuchaTcp.start();

            String salaActual = "SALA1";
            mostrarMenu();

            while (activo) {
                System.out.print("> ");
                String opcion = scanner.nextLine().trim();

                switch (opcion) {
                    case "1":
                        System.out.print("ID de la sala (ej. SALA1): ");
                        salaActual = scanner.nextLine().trim();
                        if (!salaActual.isEmpty()) {
                            salidaTcp.println("UNIRSE|" + salaActual + "|" + usuario);
                        }
                        break;

                    case "2":
                        System.out.print("Mensaje para " + salaActual + ": ");
                        String msg = scanner.nextLine().trim();
                        if (!msg.isEmpty()) {
                            salidaTcp.println("CHAT|" + salaActual + "|" + usuario + "|" + msg);
                        }
                        break;

                    case "3":
                        salidaTcp.println("LISTAR_SALAS");
                        break;

                    case "4":
                        enviarYRecibirUdp(socketUdp, direccionServidor, "PING|" + usuario + "|" + salaActual);
                        break;

                    case "5":
                        System.out.print("Reaccion (ej. FUEGO, APLAUSO, RISA): ");
                        String emoji = scanner.nextLine().trim();
                        if (!emoji.isEmpty()) {
                            enviarYRecibirUdp(socketUdp, direccionServidor,
                                    "REACCION|" + salaActual + "|" + usuario + "|" + emoji);
                        }
                        break;

                    case "6":
                        enviarYRecibirUdp(socketUdp, direccionServidor, "ACTIVOS");
                        break;

                    case "7":
                        mostrarMenu();
                        break;

                    case "0":
                        activo = false;
                        salidaTcp.println("SALIR");
                        System.out.println("Cerrando Cliente Monitor...");
                        break;

                    default:
                        System.out.println("Opcion no valida. Escribe 7 para ver el menu.");
                        break;
                }
            }

        } catch (IOException e) {
            System.err.println("No se pudo conectar al servidor en " + HOST + ":" + PUERTO_TCP
                    + " -> " + e.getMessage());
            System.err.println("Asegurate de tener corriendo el proyecto web en Tomcat primero.");
        } finally {
            scanner.close();
        }
    }

    private static void enviarYRecibirUdp(DatagramSocket socketUdp, InetAddress servidor, String mensaje) {
        try {
            byte[] datosEnvio = mensaje.getBytes(StandardCharsets.UTF_8);
            DatagramPacket paqueteEnvio = new DatagramPacket(datosEnvio, datosEnvio.length, servidor, PUERTO_UDP);
            socketUdp.send(paqueteEnvio);

            byte[] bufferRespuesta = new byte[1024];
            DatagramPacket paqueteRespuesta = new DatagramPacket(bufferRespuesta, bufferRespuesta.length);
            socketUdp.receive(paqueteRespuesta);

            String respuesta = new String(
                    paqueteRespuesta.getData(), 0, paqueteRespuesta.getLength(), StandardCharsets.UTF_8
            ).trim();
            System.out.println("[UDP Respuesta] " + respuesta);

        } catch (SocketTimeoutException e) {
            System.err.println("[UDP Timeout] El servidor no respondio en " + TIMEOUT_UDP_MS
                    + " ms (paquete perdido o servidor UDP apagado).");
        } catch (IOException e) {
            System.err.println("[UDP Error] " + e.getMessage());
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n--- MENU MONITOR ---");
        System.out.println("1. [TCP] Unirse a una sala");
        System.out.println("2. [TCP] Enviar mensaje al chat de la sala");
        System.out.println("3. [TCP] Listar salas activas");
        System.out.println("4. [UDP] Enviar Heartbeat (PING)");
        System.out.println("5. [UDP] Enviar Reaccion rapida");
        System.out.println("6. [UDP] Consultar usuarios activos por UDP");
        System.out.println("7. Mostrar menu");
        System.out.println("0. Salir");
    }
}