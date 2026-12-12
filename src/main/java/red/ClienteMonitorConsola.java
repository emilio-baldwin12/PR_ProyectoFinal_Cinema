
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
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteMonitorConsola {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO_TCP = 5000;
    private static final int PUERTO_UDP = 5001;
    private static final int TIMEOUT_UDP_MS = 3000;
    //luise:Constantes para el grupo Multicast Clase D
    private static final String IP_MULTICAST = "230.0.0.1";
    private static final int PUERTO_MULTICAST = 4446;
    private static final int TIMEOUT_MULTICAST_MS = 5000;

    private static volatile boolean activo = true;
    //luise:Recursos Multicast compartidos para ejecutar leaveGroup ordenado al salir
    private static MulticastSocket socketMulticast;
    private static InetAddress grupoMulticast;
    private static InetSocketAddress grupoSocketMulticast;
    private static NetworkInterface interfazMulticast;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, "UTF-8");
        System.out.println("=== CLIENTE MONITOR / CONSOLA (TCP + UDP + MULTICAST) ===");
        System.out.print("Ingresa tu nombre de operador (ej. Monitor_Ivan): ");
        String usuario = scanner.nextLine().trim();
        if (usuario.isEmpty()) {
            usuario = "Monitor";
        }

        //luise:Garantiza salida ordenada del grupo Multicast si se detiene el proceso desde el IDE
        Runtime.getRuntime().addShutdownHook(new Thread(ClienteMonitorConsola::cerrarMulticastOrdenado));

        try (Socket socketTcp = new Socket(HOST, PUERTO_TCP);
             BufferedReader entradaTcp = new BufferedReader(
                     new InputStreamReader(socketTcp.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter salidaTcp = new PrintWriter(
                     new OutputStreamWriter(socketTcp.getOutputStream(), StandardCharsets.UTF_8), true);
             DatagramSocket socketUdp = new DatagramSocket()) {

            socketUdp.setSoTimeout(TIMEOUT_UDP_MS);
            InetAddress direccionServidor = InetAddress.getByName(HOST);

            //luise:Configuracion de interfaz de red y union (joinGroup) al grupo Multicast
            iniciarReceptorMulticast();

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
                        System.out.print("ID de la sala (ej. 1): ");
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

                    case "8":
                        //luise:Difusion de aviso grupal al grupo Multicast 230.0.0.1:4446
                        System.out.print("ID de sala destino (ej. 1 o GLOBAL): ");
                        String idSalaMulticast = scanner.nextLine().trim();
                        System.out.print("Aviso a difundir por Multicast: ");
                        String avisoMulticast = scanner.nextLine().trim();
                        if (!idSalaMulticast.isEmpty() && !avisoMulticast.isEmpty()) {
                            enviarAvisoMulticast(idSalaMulticast, usuario + ": " + avisoMulticast);
                        }
                        break;

                    case "0": //luise: autenticar por canal seguro SSL y enviar solo el token opaco por TCP
                        System.out.print("Correo registrado: ");
                        String correoAuth = scanner.nextLine().trim();
                        System.out.print("Password: ");
                        String passAuth = scanner.nextLine().trim();
                        try {
                            String respSsl = ClienteSSLPrueba.enviarPeticionSegura("AUTH|" + correoAuth + "|" + passAuth); 
                            if (respSsl != null && respSsl.startsWith("OK|AUTH_EXITOSA|")) {
                                String[] datosSsl = respSsl.split("\\|");
                                if (datosSsl.length >= 6) {
                                    salidaTcp.println("TOKEN|" + datosSsl[5]);
                                }
                            } else {
                                System.out.println("[SSL-AUTH] Acceso denegado: " + respSsl);
                            }
                        } catch (Exception ex) {
                            System.err.println("[SSL-AUTH] Error de conexion segura: " + ex.getMessage());
                        }
                        break;
                }
            }

        } catch (IOException e) {
            System.err.println("No se pudo conectar al servidor en " + HOST + ":" + PUERTO_TCP
                    + " -> " + e.getMessage());
            System.err.println("Asegurate de tener corriendo el proyecto web en Tomcat primero.");
        } finally {
            cerrarMulticastOrdenado();
            scanner.close();
        }
    }

    //luise:Inicializa el MulticastSocket con reutilizacion de puerto, interfaz explicita y joinGroup
    private static void iniciarReceptorMulticast() throws IOException {
        grupoMulticast = InetAddress.getByName(IP_MULTICAST);
        grupoSocketMulticast = new InetSocketAddress(grupoMulticast, PUERTO_MULTICAST);

        interfazMulticast = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
        if (interfazMulticast == null) {
            interfazMulticast = NetworkInterface.getByName("lo");
        }

        socketMulticast = new MulticastSocket(null);
        socketMulticast.setReuseAddress(true);
        socketMulticast.setSoTimeout(TIMEOUT_MULTICAST_MS);
        socketMulticast.bind(new InetSocketAddress(PUERTO_MULTICAST));

        if (interfazMulticast != null) {
            socketMulticast.setNetworkInterface(interfazMulticast);
        }

        socketMulticast.joinGroup(grupoSocketMulticast, interfazMulticast);

        System.out.println("[MULTICAST] Unido a grupo " + IP_MULTICAST + ":" + PUERTO_MULTICAST
                + " | Interfaz: " + (interfazMulticast != null
                ? interfazMulticast.getName() + " (" + interfazMulticast.getDisplayName() + ")"
                : "default"));

        Thread hiloEscuchaMulticast = new Thread(new Runnable() {
            @Override
            public void run() {
                byte[] buffer = new byte[2048];
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

                while (activo && socketMulticast != null && !socketMulticast.isClosed()) {
                    try {
                        paquete.setLength(buffer.length);
                        socketMulticast.receive(paquete);

                        String trama = new String(
                                paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8
                        ).trim();
                        System.out.println("\n[MULTICAST Grupo] " + trama);
                        System.out.print("> ");
                    } catch (SocketTimeoutException ste) {
                        //luise:Timeout periodico para evaluar la bandera activo sin bloquear el cierre
                    } catch (SocketException se) {
                        if (activo) {
                            System.err.println("\n[MULTICAST] Socket cerrado inesperadamente: " + se.getMessage());
                        }
                    } catch (IOException ioe) {
                        if (activo) {
                            System.err.println("\n[MULTICAST] Error al recibir datagrama: " + ioe.getMessage());
                        }
                    }
                }
            }
        }, "Hilo-Escucha-Multicast-Cliente");
        hiloEscuchaMulticast.setDaemon(true);
        hiloEscuchaMulticast.start();
    }

    //luise:Envia un datagrama al grupo Multicast 230.0.0.1:4446
    private static void enviarAvisoMulticast(String idSala, String mensaje) {
        if (socketMulticast == null || socketMulticast.isClosed()) {
            System.err.println("[MULTICAST Error] Socket Multicast no disponible.");
            return;
        }
        String trama = "MULTICAST|" + idSala + "|MONITOR|" + mensaje;
        byte[] datos = trama.getBytes(StandardCharsets.UTF_8);
        try {
            DatagramPacket paquete = new DatagramPacket(datos, datos.length, grupoMulticast, PUERTO_MULTICAST);
            socketMulticast.send(paquete);
            System.out.println("[MULTICAST Enviado] " + trama);
        } catch (IOException e) {
            System.err.println("[MULTICAST Error] " + e.getMessage());
        }
    }

    //luise:Ejecuta leaveGroup y cierra el MulticastSocket de forma ordenada
    private static synchronized void cerrarMulticastOrdenado() {
        if (socketMulticast != null && !socketMulticast.isClosed()) {
            try {
                if (grupoSocketMulticast != null) {
                    socketMulticast.leaveGroup(grupoSocketMulticast, interfazMulticast);
                    System.out.println(" Salida ordenada completada.");
                }
            } catch (IOException e) {
                System.err.println(" Error en leaveGroup: " + e.getMessage());
            } finally {
                socketMulticast.close();
            }
        }
    }

    private static void enviarYRecibirUdp(DatagramSocket socketUdp, InetAddress servidor, String mensaje) {
        int maxReintentos = 3;
        byte[] datosEnvio = mensaje.getBytes(StandardCharsets.UTF_8);
        for (int intento = 1; intento <= maxReintentos; intento++) {
            try {
                DatagramPacket paqueteEnvio = new DatagramPacket(datosEnvio, datosEnvio.length, servidor, PUERTO_UDP);
                socketUdp.send(paqueteEnvio);
                byte[] bufferRespuesta = new byte[1024];
                DatagramPacket paqueteRespuesta = new DatagramPacket(bufferRespuesta, bufferRespuesta.length);
                socketUdp.receive(paqueteRespuesta);
                String respuesta = new String(
                        paqueteRespuesta.getData(), 0, paqueteRespuesta.getLength(), StandardCharsets.UTF_8
                ).trim();
                System.out.println("Respuesta:" + respuesta);
                return;

            } catch (SocketTimeoutException e) {
                System.err.println(" Intento " + intento + " de " + maxReintentos + " sin respuesta...");
                if (intento == maxReintentos) {
                    System.err.println(" No se recibio respuesta tras " + maxReintentos + " intentos.");
                }
            } catch (IOException e) {
                System.err.println("Error " + e.getMessage());
                return;
            }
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
        System.out.println("8. [MULTICAST] Enviar aviso grupal");
        System.out.println("0. [TCP] Autenticarse (AUTH|correo|password)");
    }
}