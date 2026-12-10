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
@ServerEndpoint("/ws/sala/{idSala}")
public class WebSocketBridge {
    private static final Map<String, Set<Session>> sesionesPorSala=new ConcurrentHashMap<>();
    @OnOpen
    public void onOpen(Session session, @PathParam("idSala")String idSala) {
        sesionesPorSala.computeIfAbsent(idSala,k->new CopyOnWriteArraySet<>()).add(session);
        System.out.println("[WS-BRIDGE] Cliente web conectado a sala "+idSala +"(ID: "+session.getId()+")");
    }
    @OnMessage
    public void onMessage(String mensaje, Session session, @PathParam("idSala") String idSala) {
        if (mensaje.startsWith("AVISO|")) {
            String texto = mensaje.substring(6);
            GestorMulticast.enviarAviso(idSala, "ANUNCIO", texto);
        }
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
}
