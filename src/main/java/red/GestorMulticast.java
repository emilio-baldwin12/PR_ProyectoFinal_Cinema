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
import java.nio.charset.StandardCharsets;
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

    private GestorMulticast(){
    }

    public static synchronized GestorMulticast getInstancia(){
        if(instancia==null){
            instancia=new GestorMulticast();
        }
        return instancia;
    }
    public void iniciar(){
        if(activo)return;
        try{
            grupo=InetAddress.getByName(IP_MULTICAST);
            grupoSocket=new InetSocketAddress(grupo, PUERTO);
            interfazRed = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());//Configuracion de interfaz de red, evita bloqueos 
            if(interfazRed==null){
                interfazRed=NetworkInterface.getByName("lo");
            }
            socket=new MulticastSocket(PUERTO);
            socket.setReuseAddress(true);
            if (interfazRed!=null){
                socket.setNetworkInterface(interfazRed);
            }
            
            socket.joinGroup(grupoSocket, interfazRed);
            activo = true;

            Thread hiloOyente=new Thread(this, "Hilo-Oyente-Multicast");
            hiloOyente.setDaemon(true);
            hiloOyente.start();
            System.out.println("[MULTICAST] Suscrito a grupo Clase D "+IP_MULTICAST+":"+PUERTO+" en interfaz: "+(interfazRed!=null?interfazRed.getDisplayName() : "default"));
        }catch(IOException ioe){
            System.err.println("[MULTICAST] Error al iniciar: "+ ioe.getMessage());
        }
    }

    @Override
    public void run(){
        byte[] buffer=new byte[1024];
        DatagramPacket paquete=new DatagramPacket(buffer, buffer.length);
        while (activo && socket != null && !socket.isClosed()) {
            try{
                paquete.setLength(buffer.length);
                socket.receive(paquete);
                String mensajeRecibido=new String(
                        paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8);
                System.out.println("[MULTICAST-RX] Aviso recibido desde "+ paquete.getAddress().getHostAddress()+" -> "+mensajeRecibido);
                WebSocketBridge.difundirDesdeMulticast(mensajeRecibido);

            }catch(IOException ioe){
                if(activo){
                    System.err.println("[MULTICAST] Error al recibir datagrama: " + ioe.getMessage());
                }
            }
        }
    }
    public static void enviarAviso(String idSala,String tipo,String mensaje){
        try(MulticastSocket emi=new MulticastSocket()) {
            InetAddress dirGrupo = InetAddress.getByName(IP_MULTICAST);
            String trama = "MULTICAST|" + idSala + "|" + tipo + "|" + mensaje;
            byte[] datos = trama.getBytes(StandardCharsets.UTF_8);
            DatagramPacket paquete = new DatagramPacket(datos, datos.length, dirGrupo, PUERTO);
            emi.send(paquete);
        } catch (IOException ioe){
            System.err.println("[MULTICAST-TX] Error al enviar aviso: " +ioe.getMessage());
        }
    }

    public void detener() {
        activo=false;
        if(socket != null && !socket.isClosed()) {
            try{
                socket.leaveGroup(grupoSocket, interfazRed);
                System.out.println("[MULTICAST] Salida ordenada completada.");
            }catch(IOException ioe) {
                System.err.println("[MULTICAST] Error en leaveGroup: "+ioe.getMessage());
            }finally{
                socket.close();
            }
        }
    }    
}