package com.mycompany.servidorchat;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;

public class ServidorChat {
    private static final int PUERTO = 8081;
    private static final List<String> mensajes = new CopyOnWriteArrayList<>();
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    // Estado sincronizado del reproductor (Video de prueba: Big Buck Bunny en YouTube)
    private static volatile String videoId = "aqz-KE-bpKQ";
    private static volatile boolean reproduciendo = false;
    private static volatile double tiempoBase = 0.0;
    private static volatile long ultimoCambioMs = System.currentTimeMillis();

    public static void main(String[] args) throws IOException {
        mensajes.add("[SISTEMA] Bienvenidos a la sala de cine.");

        HttpServer server = HttpServer.create(new InetSocketAddress(PUERTO), 0);
        server.setExecutor(Executors.newCachedThreadPool());

        // 1. Vista para INVITADOS (solo ver video sincronizado + chat)
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/admin")) {
                enviarRespuesta(exchange, 200, "text/html; charset=UTF-8", generarHtml(true));
            } else {
                enviarRespuesta(exchange, 200, "text/html; charset=UTF-8", generarHtml(false));
            }
        });

        // 2. Obtener lista de mensajes
        server.createContext("/mensajes", exchange -> {
            enviarRespuesta(exchange, 200, "text/plain; charset=UTF-8", String.join("\n", mensajes));
        });

        // 3. Enviar mensaje al chat (formato: nombre|texto)
        server.createContext("/enviar", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String cuerpo = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String[] partes = cuerpo.split("\\|", 2);
                if (partes.length == 2) {
                    String nombre = limpiar(partes[0]);
                    String texto = limpiar(partes[1]);
                    if (!nombre.isEmpty() && !texto.isEmpty()) {
                        String hora = LocalTime.now().format(HORA_FMT);
                        String linea = "[" + hora + "] " + nombre + ": " + texto;
                        mensajes.add(linea);
                        System.out.println(linea);
                    }
                }
            }
            enviarRespuesta(exchange, 200, "text/plain; charset=UTF-8", "OK");
        });

        // 4. Consultar estado actual del video (videoId|reproduciendo|tiempoActual)
        server.createContext("/estado", exchange -> {
            String estado = String.format(Locale.US, "%s|%b|%.2f",
                    videoId, reproduciendo, calcularTiempoActual());
            enviarRespuesta(exchange, 200, "text/plain; charset=UTF-8", estado);
        });

        // 5. Controles exclusivos del Admin (formato: ACCION|VALOR)
        server.createContext("/control", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String cuerpo = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String[] partes = cuerpo.split("\\|", 2);
                if (partes.length == 2) {
                    actualizarEstado(partes[0].trim(), partes[1].trim());
                }
            }
            enviarRespuesta(exchange, 200, "text/plain; charset=UTF-8", "OK");
        });

        server.start();
        System.out.println("=== SALA DE CINE WEB INICIADA ===");
        System.out.println("Tu vista (ADMIN):      http://localhost:" + PUERTO + "/admin");
        System.out.println("Vista invitados local: http://localhost:" + PUERTO + "/");
    }

    private static synchronized double calcularTiempoActual() {
        if (!reproduciendo) {
            return tiempoBase;
        }
        double transcurrido = (System.currentTimeMillis() - ultimoCambioMs) / 1000.0;
        return Math.max(0.0, tiempoBase + transcurrido);
    }

    private static synchronized void actualizarEstado(String accion, String valor) {
        long ahora = System.currentTimeMillis();
        switch (accion) {
            case "PLAY" -> {
                tiempoBase = parseDoubleSeguro(valor, calcularTiempoActual());
                reproduciendo = true;
                ultimoCambioMs = ahora;
                System.out.printf(Locale.US, "[ADMIN] PLAY en %.1fs%n", tiempoBase);
            }
            case "PAUSE" -> {
                tiempoBase = parseDoubleSeguro(valor, calcularTiempoActual());
                reproduciendo = false;
                ultimoCambioMs = ahora;
                System.out.printf(Locale.US, "[ADMIN] PAUSE en %.1fs%n", tiempoBase);
            }
            case "SEEK" -> {
                tiempoBase = Math.max(0.0, parseDoubleSeguro(valor, 0.0));
                ultimoCambioMs = ahora;
                System.out.printf(Locale.US, "[ADMIN] SEEK a %.1fs%n", tiempoBase);
            }
            case "VIDEO" -> {
                if (!valor.isBlank()) {
                    videoId = valor;
                    tiempoBase = 0.0;
                    reproduciendo = false;
                    ultimoCambioMs = ahora;
                    mensajes.add("[SISTEMA] El administrador cambió el video.");
                    System.out.println("[ADMIN] Nuevo video: " + videoId);
                }
            }
        }
    }

    private static double parseDoubleSeguro(String val, double defecto) {
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    private static String limpiar(String s) {
        return s.replace("\r", " ").replace("\n", " ").trim();
    }

    private static void enviarRespuesta(HttpExchange exchange, int codigo, String tipo, String contenido)
            throws IOException {
        byte[] bytes = contenido.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", tipo);
        exchange.sendResponseHeaders(codigo, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String generarHtml(boolean esAdmin) {
        return HTML_PLANTILLA.replace("{{ES_ADMIN}}", String.valueOf(esAdmin));
    }

    private static final String HTML_PLANTILLA = """
        <!DOCTYPE html>
        <html lang="es">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Sala de Cine - Watch Party</title>
            <style>
                * { box-sizing: border-box; }
                body {
                    margin: 0; font-family: Arial, sans-serif;
                    background: #0f0f0f; color: #f1f1f1;
                    display: flex; height: 100vh; overflow: hidden;
                }
                /* Panel izquierdo: Video + Controles */
                .panel-video {
                    flex: 1; display: flex; flex-direction: column;
                    background: #000; padding: 15px; gap: 12px;
                }
                .barra-superior {
                    display: flex; justify-content: space-between; align-items: center;
                }
                .badge {
                    padding: 4px 10px; border-radius: 12px; font-size: 12px; font-weight: bold;
                    background: #333; color: #fff;
                }
                .badge.admin { background: #e50914; }
                .contenedor-player {
                    position: relative; flex: 1; width: 100%; background: #000;
                    border-radius: 8px; overflow: hidden;
                }
                #player { width: 100%; height: 100%; }
                /* Capa transparente para que los invitados no pausen ni adelanten */
                .escudo-invitado {
                    position: absolute; inset: 0; z-index: 5;
                    background: transparent;
                }
                .overlay-inicio {
                    position: absolute; inset: 0; z-index: 10;
                    background: rgba(0,0,0,0.82);
                    display: flex; flex-direction: column;
                    justify-content: center; align-items: center; gap: 12px;
                }
                .controles {
                    background: #1a1a1a; padding: 12px; border-radius: 8px;
                    display: flex; flex-wrap: wrap; align-items: center; gap: 10px;
                }
                .controles input[type="range"] { flex: 1; min-width: 150px; cursor: pointer; }
                .tiempo-label { font-family: monospace; font-size: 14px; min-width: 110px; }
                /* Panel derecho: Chat */
                .panel-chat {
                    width: 350px; background: #181818; border-left: 1px solid #2c2c2c;
                    display: flex; flex-direction: column; padding: 15px; gap: 10px;
                }
                .panel-chat h3 { margin: 0; color: #e50914; text-align: center; }
                #chat {
                    flex: 1; overflow-y: auto; background: #111;
                    border: 1px solid #2c2c2c; border-radius: 8px; padding: 10px;
                }
                .msg { padding: 6px 4px; border-bottom: 1px solid #222; word-wrap: break-word; font-size: 14px; }
                .fila { display: flex; gap: 8px; }
                input[type="text"] {
                    flex: 1; padding: 9px; border-radius: 6px; border: 1px solid #3a3a3a;
                    background: #252525; color: #fff; font-size: 14px;
                }
                button {
                    padding: 9px 14px; border: none; border-radius: 6px;
                    background: #e50914; color: #fff; font-weight: bold; cursor: pointer;
                }
                button:hover { background: #c40812; }
                button.sec { background: #333; }
                button.sec:hover { background: #444; }
                @media (max-width: 850px) {
                    body { flex-direction: column; height: auto; overflow: auto; }
                    .contenedor-player { height: 42vh; flex: none; }
                    .panel-chat { width: 100%; height: 50vh; border-left: none; border-top: 1px solid #2c2c2c; }
                }
            </style>
        </head>
        <body>
            <div class="panel-video">
                <div class="barra-superior">
                    <span style="font-weight:bold; font-size:18px;">Sala de Cine</span>
                    <span id="rolBadge" class="badge"></span>
                </div>

                <div class="contenedor-player">
                    <div id="player"></div>
                    <div id="escudo" class="escudo-invitado" style="display:none;"></div>
                    <div id="overlayInicio" class="overlay-inicio" style="display:none;">
                        <p style="margin:0; font-size:16px;">Haz clic para entrar y sincronizar el audio</p>
                        <button onclick="unirseInvitado()">Entrar a la Sala</button>
                    </div>
                </div>

                <!-- Controles solo para ADMIN -->
                <div id="controlesAdmin" class="controles" style="display:none;">
                    <button onclick="adminPlay()">Play</button>
                    <button class="sec" onclick="adminPause()">Pausa</button>
                    <button class="sec" onclick="adminSaltar(-10)">-10s</button>
                    <button class="sec" onclick="adminSaltar(10)">+10s</button>
                    <input id="barraTiempo" type="range" min="0" max="100" value="0" onchange="adminSeek(this.value)">
                    <span id="tiempoTxt" class="tiempo-label">00:00 / 00:00</span>
                    <div class="fila" style="width:100%;">
                        <input id="nuevoVideo" type="text" placeholder="Pega un link o ID de YouTube para cambiar el video...">
                        <button class="sec" onclick="cambiarVideo()">Cambiar video</button>
                    </div>
                </div>

                <!-- Barra informativa para INVITADO -->
                <div id="controlesInvitado" class="controles" style="display:none; justify-content:space-between;">
                    <span id="estadoInvitado">Sincronizado con el anfitrión</span>
                    <button class="sec" id="btnMute" onclick="alternarAudio()">Silenciar / Activar audio</button>
                </div>
            </div>

            <div class="panel-chat">
                <h3>Chat de la Sala</h3>
                <input id="nombre" type="text" placeholder="Tu nombre de usuario..." maxlength="25">
                <div id="chat"></div>
                <div class="fila">
                    <input id="texto" type="text" placeholder="Escribe un mensaje..." maxlength="250">
                    <button onclick="enviar()">Enviar</button>
                </div>
            </div>

            <script src="https://www.youtube.com/iframe_api"></script>
            <script>
                const ES_ADMIN = {{ES_ADMIN}};
                let player = null;
                let playerListo = false;
                let invitadoUnido = false;
                let videoActual = 'aqz-KE-bpKQ';
                let ultimoTotalMensajes = 0;

                // Configurar interfaz según el rol
                const badge = document.getElementById('rolBadge');
                if (ES_ADMIN) {
                    badge.textContent = 'ANFITRIÓN (CONTROL TOTAL)';
                    badge.classList.add('admin');
                    document.getElementById('controlesAdmin').style.display = 'flex';
                    document.getElementById('nombre').value = 'Admin';
                } else {
                    badge.textContent = 'ESPECTADOR';
                    document.getElementById('controlesInvitado').style.display = 'flex';
                    document.getElementById('escudo').style.display = 'block';
                    document.getElementById('overlayInicio').style.display = 'flex';
                }

                // Inicializar reproductor de YouTube
                function onYouTubeIframeAPIReady() {
                    player = new YT.Player('player', {
                        videoId: videoActual,
                        playerVars: {
                            controls: 0,
                            disablekb: 1,
                            rel: 0,
                            modestbranding: 1
                        },
                        events: {
                            onReady: () => {
                                playerListo = true;
                                sincronizarDesdeServidor();
                            }
                        }
                    });
                }

                function unirseInvitado() {
                    invitadoUnido = true;
                    document.getElementById('overlayInicio').style.display = 'none';
                    if (playerListo) {
                        player.unMute();
                        sincronizarDesdeServidor();
                    }
                }

                function alternarAudio() {
                    if (!playerListo) return;
                    if (player.isMuted()) player.unMute();
                    else player.mute();
                }

                // --- CONTROLES DEL ADMIN ---
                async function enviarControl(accion, valor) {
                    await fetch('/control', { method: 'POST', body: accion + '|' + valor });
                }

                function adminPlay() {
                    if (!playerListo) return;
                    const t = player.getCurrentTime() || 0;
                    player.playVideo();
                    enviarControl('PLAY', t.toFixed(2));
                }

                function adminPause() {
                    if (!playerListo) return;
                    const t = player.getCurrentTime() || 0;
                    player.pauseVideo();
                    enviarControl('PAUSE', t.toFixed(2));
                }

                function adminSaltar(segundos) {
                    if (!playerListo) return;
                    const nuevo = Math.max(0, (player.getCurrentTime() || 0) + segundos);
                    player.seekTo(nuevo, true);
                    enviarControl('SEEK', nuevo.toFixed(2));
                }

                function adminSeek(valor) {
                    if (!playerListo) return;
                    const nuevo = parseFloat(valor);
                    player.seekTo(nuevo, true);
                    enviarControl('SEEK', nuevo.toFixed(2));
                }

                function cambiarVideo() {
                    const entrada = document.getElementById('nuevoVideo').value.trim();
                    const id = extraerIdYouTube(entrada);
                    if (!id) {
                        alert('Pega un enlace válido de YouTube o un ID de 11 caracteres.');
                        return;
                    }
                    videoActual = id;
                    player.cueVideoById(id, 0);
                    enviarControl('VIDEO', id);
                    document.getElementById('nuevoVideo').value = '';
                }

                function extraerIdYouTube(url) {
                    if (/^[a-zA-Z0-9_-]{11}$/.test(url)) return url;
                    const match = url.match(/(?:v=|youtu\\.be\\/|embed\\/)([a-zA-Z0-9_-]{11})/);
                    return match ? match[1] : null;
                }

                // --- SINCRONIZACIÓN ---
                async function sincronizarDesdeServidor() {
                    if (!playerListo) return;
                    try {
                        const res = await fetch('/estado');
                        const texto = await res.text();
                        const [vid, repStr, tiempoStr] = texto.split('|');
                        const debeReproducir = (repStr === 'true');
                        const tiempoServidor = parseFloat(tiempoStr) || 0;

                        if (vid && vid !== videoActual) {
                            videoActual = vid;
                            player.loadVideoById(vid, tiempoServidor);
                            if (!debeReproducir) player.pauseVideo();
                        }

                        if (!ES_ADMIN && invitadoUnido) {
                            const estadoLocal = player.getPlayerState();
                            const tiempoLocal = player.getCurrentTime() || 0;
                            const desfase = Math.abs(tiempoLocal - tiempoServidor);

                            if (debeReproducir) {
                                if (desfase > 2.2) player.seekTo(tiempoServidor, true);
                                if (estadoLocal !== YT.PlayerState.PLAYING) player.playVideo();
                                document.getElementById('estadoInvitado').textContent = 'Reproduciendo (sincronizado)';
                            } else {
                                if (estadoLocal === YT.PlayerState.PLAYING) player.pauseVideo();
                                if (desfase > 1.5) player.seekTo(tiempoServidor, true);
                                document.getElementById('estadoInvitado').textContent = 'En pausa por el anfitrión';
                            }
                        }
                    } catch (e) {}
                }

                // Actualizar barra de tiempo del Admin cada segundo
                setInterval(() => {
                    if (ES_ADMIN && playerListo) {
                        const dur = player.getDuration() || 0;
                        const cur = player.getCurrentTime() || 0;
                        const barra = document.getElementById('barraTiempo');
                        if (dur > 0) {
                            barra.max = Math.floor(dur);
                            barra.value = Math.floor(cur);
                        }
                        document.getElementById('tiempoTxt').textContent =
                            formatearTiempo(cur) + ' / ' + formatearTiempo(dur);
                    }
                }, 1000);

                function formatearTiempo(seg) {
                    const m = Math.floor(seg / 60);
                    const s = Math.floor(seg % 60);
                    return String(m).padStart(2, '0') + ':' + String(s).padStart(2, '0');
                }

                // --- CHAT ---
                async function cargarMensajes() {
                    try {
                        const res = await fetch('/mensajes');
                        const data = await res.text();
                        const lineas = data ? data.split('\\n') : [];
                        if (lineas.length !== ultimoTotalMensajes) {
                            const chat = document.getElementById('chat');
                            chat.innerHTML = '';
                            lineas.forEach(linea => {
                                const div = document.createElement('div');
                                div.className = 'msg';
                                div.textContent = linea;
                                chat.appendChild(div);
                            });
                            chat.scrollTop = chat.scrollHeight;
                            ultimoTotalMensajes = lineas.length;
                        }
                    } catch (e) {}
                }

                async function enviar() {
                    const nombre = document.getElementById('nombre').value.trim() || 'Anónimo';
                    const inputTexto = document.getElementById('texto');
                    const texto = inputTexto.value.trim();
                    if (!texto) return;

                    inputTexto.value = '';
                    await fetch('/enviar', { method: 'POST', body: nombre + '|' + texto });
                    cargarMensajes();
                }

                document.getElementById('texto').addEventListener('keydown', e => {
                    if (e.key === 'Enter') enviar();
                });

                cargarMensajes();
                setInterval(cargarMensajes, 1500);
                setInterval(sincronizarDesdeServidor, 1200);
            </script>
        </body>
        </html>
        """;
}