/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package red;

/**
 *
 * @author luise
 */
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.nio.charset.StandardCharsets;
@ServerEndpoint("/ws/sala/{idSala}")
public class WebSocketBridge {
    private static final Map<String, Set<Session>> sesionesPorSala=new ConcurrentHashMap<>();
    private static final Map<String, String> estadoVideoPorSala = new ConcurrentHashMap<>();
    @OnOpen
    public void onOpen(Session session, @PathParam("idSala")String idSala) {
        sesionesPorSala.computeIfAbsent(idSala,k->new CopyOnWriteArraySet<>()).add(session);
        System.out.println("[WS-BRIDGE] Cliente web conectado a sala "+idSala +"(ID: "+session.getId()+")");
        String estadoActual = estadoVideoPorSala.get(idSala);
    if (estadoActual != null && session.isOpen()) {
        try {
            session.getBasicRemote().sendText(estadoActual);
        } catch (IOException e) {
            System.err.println("No se pudo enviar estado inicial de video: " + e.getMessage());
        }
        }
    }
    @OnMessage
    public void onMessage(String mensaje, Session session, @PathParam("idSala") String idSala) {
        if (mensaje.startsWith("AVISO|")){//Avisos globales
            String texto = mensaje.substring(6);
            GestorMulticast.enviarAviso(idSala, "ANUNCIO", texto);
            return;
        }
        if (mensaje.startsWith("UDP|")) {
            String cargaUdp = mensaje.substring(4);
            String ack = enviarDatagramaUDP(cargaUdp);

            if (ack != null && ack.startsWith("ACK|SYNC|")) {
                // Formato ACK: ACK|SYNC|idSala|ACCION|tiempo
                String[] partes = ack.split("\\|", 5);
                if (partes.length == 5) {
                    Set<Session> grupo = sesionesPorSala.get(partes[2]);
                    if (grupo != null) {
                        String tramaClientes = "SYNC|" + partes[3] + "|" + partes[4];
                        for (Session s : grupo) {
                            // No reenviar al mismo navegador que originó el play/pause
                            if (s.isOpen() && !s.getId().equals(session.getId())) {
                                try {
                                    s.getBasicRemote().sendText(tramaClientes);
                                } catch (IOException ignored) {}
                            }
                        }
                    }
                }
            }
            return;
        }
        if (mensaje.startsWith("VIDEO|")) {
             // Formato: VIDEO|ACCION|videoId|tiempo
               String[] partes = mensaje.split("\\|", 4);
           if (partes.length < 4) {
                System.err.println("[PROTOCOLO-ERROR] Trama VIDEO malformada: " + mensaje);
            return;
       }
        estadoVideoPorSala.put(idSala, mensaje);
        Set<Session> grupo = sesionesPorSala.get(idSala);
        if (grupo != null) {
        enviarASesiones(grupo, mensaje);
        }
        return;
        }
        if (mensaje.startsWith("CHAT|")) {
            String[] partes=mensaje.split("\\|", 4);
            if(partes.length<4){
                System.err.println("[PROTOCOLO-ERROR] Trama CHAT malformada descartada: " + mensaje);
                return;
            }

            try{
                int idSalaInt=Integer.parseInt(idSala);
                int idUsuario=Integer.parseInt(partes[1]);
                String nombreUsuario=partes[2].trim();
                String contenido=partes[3].trim();

                if (contenido.isEmpty()){
                    return;
                }
                datos.mensajeDAO mDao=new datos.mensajeDAO();
                int idCanal=mDao.obtenerIdCanalTexto(idSalaInt);
                if (idCanal>0){
                    mDao.guardarMensaje(idCanal,idUsuario,contenido);
                } else {
                    System.err.println("[BD-WARN] La sala "+idSalaInt+" no tiene canal creado; mensaje no persistido.");
                }
                Set<Session>grupo=sesionesPorSala.get(idSala);
                if (grupo!= null){
                    enviarASesiones(grupo,"CHAT|"+nombreUsuario+"|"+contenido);
                }
            } catch (NumberFormatException e) {
                System.err.println("[PROTOCOLO-ERROR] ID numérico inválido en trama CHAT: " +e.getMessage());
            } catch (java.sql.SQLException e) {
                System.err.println("[BD-ERROR] Error al guardar mensaje SQLState=" +e.getSQLState()+" | " + e.getMessage());
            }
            return;
        }
        System.err.println("[PROTOCOLO-ERROR] Prefijo de trama desconocido: " + mensaje);
    }
    @OnClose
    public void onClose(Session session, @PathParam("idSala") String idSala) {
        Set<Session> sesiones = sesionesPorSala.get(idSala);
        if (sesiones != null) {
            sesiones.remove(session);
        }
    }
    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("[WS-BRIDGE] Error en sesión: " + throwable.getMessage());
    }

    public static void difundirDesdeMulticast(String tramaMulticast){
        String[] partes = tramaMulticast.split("\\|",4);
        if (partes.length<4)return;
        String idSalaDestino = partes[1];
        if ("GLOBAL".equalsIgnoreCase(idSalaDestino)) {
            for (Set<Session> grupo : sesionesPorSala.values()) {
                enviarASesiones(grupo, tramaMulticast);
            }
        }else{
            Set<Session> grupo=sesionesPorSala.get(idSalaDestino);//Enviar solo a los navegadores dentro de esa sala
            if(grupo!=null) {
                enviarASesiones(grupo,tramaMulticast);
            }
        }
    }
    private static void enviarASesiones(Set<Session> sesiones, String texto) {
        for (Session s : sesiones) {
            if (s.isOpen()) {
                try {
                    s.getBasicRemote().sendText(texto);
                } catch (IOException e) {
                    System.err.println("[WS-BRIDGE] No se pudo enviar a cliente: " + e.getMessage());
                }
            }
        }
    }
    
    private String enviarDatagramaUDP(String trama) {
        byte[] datos = trama.getBytes(StandardCharsets.UTF_8);
        byte[] bufferResp = new byte[1024];

        try (java.net.DatagramSocket clienteUdp = new java.net.DatagramSocket()) {
            clienteUdp.setSoTimeout(1000);
            java.net.InetAddress destino = java.net.InetAddress.getByName("127.0.0.1");

            // Hasta 2 intentos para tolerancia ante pérdida de datagramas
            for (int intento = 1; intento <= 2; intento++) {
                try {
                    java.net.DatagramPacket envio = new java.net.DatagramPacket(datos, datos.length, destino, 5001);
                    clienteUdp.send(envio);

                    java.net.DatagramPacket recibo = new java.net.DatagramPacket(bufferResp, bufferResp.length);
                    recibo.setLength(bufferResp.length);
                    clienteUdp.receive(recibo);

                    return new String(recibo.getData(), 0, recibo.getLength(), StandardCharsets.UTF_8).trim();
                } catch (java.net.SocketTimeoutException ste) {
                    System.err.println("[UDP-BRIDGE] Timeout en intento " + intento + " para: " + trama);
                }
            }
        } catch (IOException e) {
            System.err.println("[UDP-BRIDGE] Error de E/S UDP: " + e.getMessage());
        }
        return null;
    }
    public static void enviarMensajeDesdeTCP(String idSala, String autor, String mensaje) {
        Set<Session> grupo = sesionesPorSala.get(idSala);
        if (grupo == null || grupo.isEmpty()) {
            return;
        }
        String trama = "CHAT|" + autor + " [TCP]|" + mensaje;
        for (Session s : grupo) {
            if (s.isOpen()) {
                try {
                    s.getBasicRemote().sendText(trama);
                } catch (IOException e) {
                    System.err.println("[WS-BRIDGE] Error al reenviar mensaje TCP: " + e.getMessage());
                }
            }
        }
    }
    public static java.util.Map<String, Integer> obtenerConteoSalasWeb() {
        java.util.Map<String, Integer> conteo = new java.util.HashMap<>();
        sesionesPorSala.forEach((idSala, sesiones) -> {
            if (sesiones != null && !sesiones.isEmpty()) {
                conteo.put(idSala, sesiones.size());
            }
        });
        return conteo;
    }
    
}
