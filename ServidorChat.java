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
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;

public class ServidorChat {
    private static final int PUERTO = 8081;
    private static final List<String> mensajes = new CopyOnWriteArrayList<>();
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) throws IOException {
        mensajes.add("[SISTEMA] Bienvenidos al chat global del cine.");

        HttpServer server = HttpServer.create(new InetSocketAddress(PUERTO), 0);
        server.setExecutor(Executors.newCachedThreadPool());

        // 1. Sirve la página web principal
        server.createContext("/", exchange -> {
            enviarRespuesta(exchange, 200, "text/html; charset=UTF-8", HTML_PAGINA);
        });

        // 2. Devuelve la lista de mensajes (uno por línea)
        server.createContext("/mensajes", exchange -> {
            String lista = String.join("\n", mensajes);
            enviarRespuesta(exchange, 200, "text/plain; charset=UTF-8", lista);
        });

        // 3. Recibe un mensaje nuevo por POST (formato: nombre|texto)
        server.createContext("/enviar", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String cuerpo = new String(
                    exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8
                );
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

        server.start();
        System.out.println("=== CHAT WEB INICIADO ===");
        System.out.println("Prueba local: http://localhost:" + PUERTO);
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

    private static final String HTML_PAGINA = """
        <!DOCTYPE html>
        <html lang="es">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Chat Global - Cine</title>
            <style>
                body { font-family: Arial, sans-serif; background: #121212; color: #f1f1f1;
                       display: flex; justify-content: center; margin: 0; padding: 20px; }
                .contenedor { width: 100%; max-width: 550px; background: #1e1e1e;
                              border-radius: 10px; padding: 20px; box-shadow: 0 4px 15px rgba(0,0,0,0.5); }
                h2 { margin-top: 0; text-align: center; color: #ff4d4d; }
                #chat { height: 350px; overflow-y: auto; background: #141414;
                        border: 1px solid #333; border-radius: 8px; padding: 12px; margin-bottom: 12px; }
                .msg { padding: 6px 8px; border-bottom: 1px solid #262626; word-wrap: break-word; }
                .fila { display: flex; gap: 8px; margin-bottom: 8px; }
                input { flex: 1; padding: 10px; border-radius: 6px; border: 1px solid #444;
                        background: #2a2a2a; color: #fff; font-size: 14px; }
                button { padding: 10px 18px; border: none; border-radius: 6px; background: #ff4d4d;
                         color: #fff; font-weight: bold; cursor: pointer; }
                button:hover { background: #e03e3e; }
            </style>
        </head>
        <body>
            <div class="contenedor">
                <h2>Chat Global del Cine</h2>
                <div class="fila">
                    <input id="nombre" type="text" placeholder="Tu nombre de usuario..." maxlength="25">
                </div>
                <div id="chat"></div>
                <div class="fila">
                    <input id="texto" type="text" placeholder="Escribe un mensaje..." maxlength="250">
                    <button onclick="enviar()">Enviar</button>
                </div>
            </div>

            <script>
                let ultimoTotal = 0;

                async function cargarMensajes() {
                    try {
                        const res = await fetch('/mensajes');
                        const data = await res.text();
                        const lineas = data ? data.split('\\n') : [];
                        if (lineas.length !== ultimoTotal) {
                            const chat = document.getElementById('chat');
                            chat.innerHTML = '';
                            lineas.forEach(linea => {
                                const div = document.createElement('div');
                                div.className = 'msg';
                                div.textContent = linea;
                                chat.appendChild(div);
                            });
                            chat.scrollTop = chat.scrollHeight;
                            ultimoTotal = lineas.length;
                        }
                    } catch (e) {}
                }

                async function enviar() {
                    const nombre = document.getElementById('nombre').value.trim() || 'Anónimo';
                    const inputTexto = document.getElementById('texto');
                    const texto = inputTexto.value.trim();
                    if (!texto) return;

                    inputTexto.value = '';
                    await fetch('/enviar', {
                        method: 'POST',
                        body: nombre + '|' + texto
                    });
                    cargarMensajes();
                }

                document.getElementById('texto').addEventListener('keydown', e => {
                    if (e.key === 'Enter') enviar();
                });

                cargarMensajes();
                setInterval(cargarMensajes, 1500);
            </script>
        </body>
        </html>
        """;
}