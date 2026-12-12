<%-- 
    Document   : sala
    Created on : 8 dic 2026, 09:58:00 p.m.
    Author     : luise
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="modelo.usuario" %>
<%@ page import="modelo.sala" %>
<%@ page import="modelo.canal" %>
<%@ page import="datos.salaDAO" %>
<%@ page import="datos.canalDAO" %>
<%@ page import="datos.mensajeDAO" %>
<%@ page import="java.sql.SQLException" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%  
    usuario user = (usuario) session.getAttribute("usuarioLogueado");
    if (user == null) {
        response.sendRedirect("login.jsp?error=no_session");
        return;
    }

    String idParam = request.getParameter("id");
    if (idParam == null || idParam.trim().isEmpty()) {
        response.sendRedirect("main.jsp");
        return;
    }

    int idSalaActual = 0;
    try {
        idSalaActual = Integer.parseInt(idParam);
    } catch (NumberFormatException e) {
        response.sendRedirect("main.jsp");
        return;
    }

    salaDAO sDao = new salaDAO();
    List<sala> misSalas = new ArrayList<>();
    try {
        misSalas = sDao.listarPorUsuario(user.getid());
    } catch (Exception e) {
        String sqlState = (e instanceof SQLException) ? ((SQLException) e).getSQLState() : null;
        System.err.println("[BD-ERROR] sala.jsp listarPorUsuario SQLState=" + sqlState + " | " + e.getMessage());
        if (sqlState != null && sqlState.startsWith("08")) {
            response.sendRedirect("main.jsp?error=bd_caida");
        } else {
            response.sendRedirect("main.jsp?error=error_bd");
        }
        return;
    }

    sala salaActual = null;
    if (misSalas != null) {
        for (sala s : misSalas) {
            if (s.getid() == idSalaActual) {
                salaActual = s;
                break;
            }
        }
    }
    if (salaActual == null) {
        response.sendRedirect("main.jsp?error=acceso_denegado");
        return;
    }

    String nombreUsuario = user.getnombre();
    boolean esOwner = (salaActual.getidCreador() == user.getid());

    List<canal> canalesSala = new ArrayList<>();
    try {
        canalDAO cDao = new canalDAO();
        canalesSala = cDao.listarPorSala(salaActual.getid());
    } catch (Exception e) {
        String sqlState = (e instanceof SQLException) ? ((SQLException) e).getSQLState() : null;
        System.err.println("[BD-ERROR] sala.jsp listarCanales SQLState=" + sqlState + " | " + e.getMessage());
    }

    List<String[]> historialChat = new ArrayList<>();
    try {
        mensajeDAO mDao = new mensajeDAO();
        historialChat = mDao.listarPorSala(salaActual.getid());
    } catch (Exception e) {
        String sqlState = (e instanceof SQLException) ? ((SQLException) e).getSQLState() : null;
        System.err.println("[BD-ERROR] sala.jsp listarMensajes SQLState=" + sqlState + " | " + e.getMessage());
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cinema - <%= salaActual.getnombre() %></title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: 'gg sans', 'Helvetica Neue', Helvetica, Arial, sans-serif;
        }
        body {
            background-color: #313338;
            color: #dbdee1;
            display: flex;
            flex-direction: column;
            height: 100vh;
            overflow: hidden;
        }

        .barra-superior {
            height: 48px;
            background-color: #1e1f22;
            border-bottom: 1px solid #1f2023;
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 0 20px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.3);
            z-index: 100;
        }

        .marca-app {
            display: flex;
            align-items: center;
            gap: 12px;
            font-size: 18px;
            font-weight: 700;
            color: #f2f3f5;
        }

        .badge-codigo {
            background-color: #2b2d31;
            border: 1px solid #4e5058;
            color: #dbdee1;
            padding: 4px 10px;
            border-radius: 4px;
            font-size: 12px;
            font-family: monospace;
            cursor: pointer;
            display: flex;
            align-items: center;
            gap: 6px;
            transition: background-color 0.2s;
        }

        .badge-codigo:hover {
            background-color: #35373c;
            border-color: #5865f2;
        }

        .contenedor-auth {
            display: flex;
            gap: 10px;
            align-items: center;
        }

        .btn-auth {
            padding: 6px 14px;
            border-radius: 4px;
            font-size: 13px;
            font-weight: 600;
            text-decoration: none;
            color: #f2f3f5;
            border: 1px solid #4e5058;
            transition: background-color 0.2s;
        }

        .btn-auth:hover {
            background-color: #35373c;
        }

        .contenedor-cuerpo {
            display: flex;
            flex: 1;
            height: calc(100vh - 48px);
        }

        .barra-salas {
            width: 72px;
            background-color: #1e1f22;
            border-right: 1px solid #1f2023;
            display: flex;
            flex-direction: column;
            align-items: center;
            padding: 12px 0;
            gap: 8px;
            overflow-y: auto;
        }

        .icono-sala {
            width: 48px;
            height: 48px;
            border-radius: 50%;
            background-color: #313338;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #dbdee1;
            text-decoration: none;
            font-weight: bold;
            cursor: pointer;
            transition: all 0.2s ease;
            flex-shrink: 0;
        }

        .icono-sala:hover, .icono-sala.activo {
            border-radius: 16px;
            background-color: #5865f2;
            color: #ffffff;
        }

        .separador {
            height: 2px;
            width: 32px;
            background-color: #35363c;
            margin: 4px 0;
            flex-shrink: 0;
        }

        .menu-lateral {
            width: 240px;
            background-color: #2b2d31;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            border-right: 1px solid #1f2023;
        }

        .info-sala-header {
            padding: 14px 16px;
            border-bottom: 1px solid #1f2023;
        }

        .info-sala-header h2 {
            font-size: 16px;
            color: #f2f3f5;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
        }

        .info-sala-header p {
            font-size: 12px;
            color: #949ba4;
            margin-top: 4px;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
        }

        .lista-canales {
            padding: 12px 8px;
            flex: 1;
            overflow-y: auto;
        }

        .categoria-canal {
            font-size: 11px;
            font-weight: 700;
            color: #949ba4;
            text-transform: uppercase;
            padding: 8px 8px 4px;
            letter-spacing: 0.5px;
        }

        .canal-item {
            display: flex;
            align-items: center;
            gap: 8px;
            padding: 8px 10px;
            border-radius: 4px;
            color: #949ba4;
            font-size: 14px;
            font-weight: 500;
            cursor: pointer;
            margin-bottom: 2px;
        }

        .canal-item:hover {
            background-color: #35373c;
            color: #dbdee1;
        }

        .canal-item.activo {
            background-color: #404249;
            color: #ffffff;
        }

        .caja-url-video {
            margin-top: 16px;
            padding: 10px;
            background-color: #232428;
            border-radius: 6px;
        }

        .caja-url-video label {
            display: block;
            font-size: 11px;
            font-weight: 700;
            color: #b5bac1;
            text-transform: uppercase;
            margin-bottom: 6px;
        }

        .caja-url-video input {
            width: 100%;
            padding: 6px 8px;
            background-color: #1e1f22;
            border: 1px solid #3f4147;
            border-radius: 4px;
            color: #dbdee1;
            font-size: 12px;
            margin-bottom: 6px;
        }

        .btn-cargar-video {
            width: 100%;
            padding: 6px;
            background-color: #5865f2;
            color: white;
            border: none;
            border-radius: 4px;
            font-size: 12px;
            font-weight: 600;
            cursor: pointer;
        }

        .btn-cargar-video:hover {
            background-color: #4752c4;
        }

        .panel-usuario {
            height: 52px;
            background-color: #232428;
            padding: 8px 12px;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }

        .info-usuario {
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .avatar-usuario {
            width: 32px;
            height: 32px;
            border-radius: 50%;
            background-color: #5865f2;
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: bold;
            color: #fff;
            position: relative;
        }

        .estado-enlinea {
            width: 10px;
            height: 10px;
            background-color: #23a55a;
            border-radius: 50%;
            position: absolute;
            bottom: 0;
            right: 0;
            border: 2px solid #232428;
        }

        .detalles-usuario .nombre-usuario {
            font-size: 14px;
            font-weight: 600;
            color: #f2f3f5;
        }

        .detalles-usuario .texto-estado {
            font-size: 11px;
            color: #949ba4;
        }

        .area-cine {
            flex: 1;
            display: flex;
            flex-direction: column;
            background-color: #141517;
            position: relative;
            overflow: hidden;
        }

        .encabezado-cine {
            height: 48px;
            background-color: #313338;
            border-bottom: 1px solid #1f2023;
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 0 16px;
            z-index: 10;
        }

        .estado-red {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 12px;
            color: #949ba4;
        }

        .punto-red {
            width: 8px;
            height: 8px;
            border-radius: 50%;
            background-color: #f0b232;
        }

        .contenedor-proyeccion {
            flex: 1;
            position: relative;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 24px;
        }

        #webgl-cinema {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            z-index: 1;
            pointer-events: none;
        }

        .marco-video {
            position: relative;
            z-index: 5;
            width: 100%;
            max-width: 900px;
            aspect-ratio: 16 / 9;
            background-color: #000000;
            border-radius: 10px;
            overflow: hidden;
            box-shadow: 0 12px 40px rgba(0, 0, 0, 0.85), 0 0 25px rgba(88, 101, 242, 0.25);
            border: 1px solid #2b2d31;
        }

        video {
            width: 100%;
            height: 100%;
            object-fit: contain;
            background: #000;
        }

        /* 4. Panel Lateral Derecho: Chat de la Sala */
        .panel-chat {
            width: 310px;
            background-color: #2b2d31;
            border-left: 1px solid #1f2023;
            display: flex;
            flex-direction: column;
            z-index: 10;
        }

        .header-chat {
            height: 48px;
            padding: 0 16px;
            border-bottom: 1px solid #1f2023;
            display: flex;
            align-items: center;
            gap: 8px;
            font-weight: 600;
            font-size: 14px;
            color: #f2f3f5;
        }

        .lista-mensajes {
            flex: 1;
            padding: 14px;
            overflow-y: auto;
            display: flex;
            flex-direction: column;
            gap: 10px;
        }

        .mensaje-item {
            background-color: #313338;
            padding: 8px 10px;
            border-radius: 6px;
            font-size: 13px;
            line-height: 1.4;
            word-wrap: break-word;
        }

        .mensaje-item.sistema {
            background-color: rgba(88, 101, 242, 0.15);
            border-left: 3px solid #5865f2;
            color: #b5bac1;
            font-size: 12px;
        }

        .mensaje-meta {
            display: flex;
            justify-content: space-between;
            margin-bottom: 3px;
            font-size: 11px;
        }

        .mensaje-autor {
            font-weight: 700;
            color: #f2f3f5;
        }

        .mensaje-hora {
            color: #949ba4;
        }

        .form-chat {
            padding: 12px;
            background-color: #232428;
            display: flex;
            gap: 8px;
        }

        .form-chat input {
            flex: 1;
            background-color: #1e1f22;
            border: none;
            border-radius: 4px;
            padding: 10px;
            color: #dbdee1;
            font-size: 13px;
            outline: none;
        }

        .form-chat button {
            background-color: #5865f2;
            color: #ffffff;
            border: none;
            border-radius: 4px;
            padding: 0 14px;
            cursor: pointer;
            font-weight: 600;
            transition: background-color 0.2s;
        }

        .form-chat button:hover {
            background-color: #4752c4;
        }
        #player {
            width: 100%; 
            height: 100%; }
        .escudo-invitado {
            position: absolute; 
            inset: 0; 
            z-index: 6; 
            background: transparent;
        }
        .overlay-inicio {
            position: absolute; 
            inset: 0;
            z-index: 10;
            background: rgba(0,0,0,0.82);
            display: flex; 
            flex-direction: column;
            justify-content: center;
            align-items: center;
            gap: 12px; 
            color: #fff;
        }
        .barra-controles-yt {
            position: relative;
            z-index: 5; 
            width: 100%;
            max-width: 900px;
            margin-top: 12px;
            background: #1e1f22; 
            border: 1px solid #2b2d31;
            padding: 10px 14px;
            border-radius: 8px;
            display: flex;
            flex-wrap: wrap; 
            align-items: center;
            gap: 8px;
        }
        .barra-controles-yt button {
            padding: 6px 12px; 
            border: none; 
            border-radius: 4px;
            background: #5865f2; 
            color: #fff; 
            font-weight: 600;
            cursor: pointer;
            font-size: 12px;
        }
        .barra-controles-yt button.sec { 
            background: #35373c; 
        }
        .barra-controles-yt input[type="range"] {
            flex: 1; 
            min-width: 120px; 
            cursor: pointer; 
        }
        .tiempo-yt { 
            font-family: monospace; 
            font-size: 12px; 
            color: #b5bac1;
            min-width: 95px; 
        }
        
        .btn-eliminar-sala {
            padding: 6px 14px;
            border-radius: 4px;
            font-size: 13px;
            font-weight: 600;
            color: #ffffff;
            background-color: #da373c;
            border: 1px solid #da373c;
            cursor: pointer;
            display: inline-flex;
            align-items: center;
            gap: 6px;
            transition: background-color 0.2s;
        }

        .btn-eliminar-sala:hover {
            background-color: #a12828;
            border-color: #a12828;
        }
    </style>
</head>
<body>

    <!-- Barra Superior -->
    <header class="barra-superior">
        <div class="marca-app">
            <a href="main.jsp" style="color: #f2f3f5; text-decoration: none;">Cinema</a>
            <span style="color: #4e5058;">/</span>
            <span style="font-size: 15px; color: #dbdee1;"><%= salaActual.getnombre() %></span>
            <button class="badge-codigo" onclick="copiarCodigo('<%= salaActual.getcodigoInvitacion() %>')" title="Clic para copiar código de invitación">
                <i class="fa-solid fa-key"></i>
                <span id="textoCodigo"><%= salaActual.getcodigoInvitacion() %></span>
                <i class="fa-regular fa-copy"></i>
            </button>
        </div>

        <div class="contenedor-auth">
            <% if (esOwner) { %>
                <form action="EliminarsalaServlet" method="POST" style="margin: 0;"
                      onsubmit="return confirm('¿Seguro que deseas eliminar esta sala? Se borrarán todos sus canales y mensajes.');">
                    <input type="hidden" name="idSala" value="<%= salaActual.getid() %>">
                    <button type="submit" class="btn-eliminar-sala">
                        <i class="fa-solid fa-trash"></i> Eliminar Sala
                    </button>
                </form>
            <% } %>
            <a href="main.jsp" class="btn-auth">
                <i class="fa-solid fa-arrow-left"></i> Volver al Inicio
            </a>
        </div>
    </header>

    <!-- Cuerpo Principal -->
    <div class="contenedor-cuerpo">

        <!-- Barra Lateral de Salas -->
        <aside class="barra-salas">
            <a href="main.jsp" class="icono-sala" title="Inicio">
                <i class="fa-solid fa-house"></i>
            </a>
            <div class="separador"></div>

            <% if (misSalas != null) {
                for (sala s : misSalas) {
                    boolean esEsta = (s.getid() == salaActual.getid());
            %>
                <a href="sala.jsp?id=<%= s.getid() %>"
                   class="icono-sala <%= esEsta ? "activo" : "" %>"
                   title="<%= s.getnombre() %>">
                    <%= s.getnombre().substring(0, 1).toUpperCase() %>
                </a>
            <%  }
            } %>
        </aside>

        <!-- Menú Lateral de Canales -->
        <aside class="menu-lateral">
            <div>
                <div class="info-sala-header">
                    <h2><%= salaActual.getnombre() %></h2>
                    <p><%= (salaActual.getdescripcion() != null && !salaActual.getdescripcion().isEmpty())
                            ? salaActual.getdescripcion()
                            : "Sala de proyección compartida" %></p>
                </div>

                <div class="lista-canales">
                    <div class="categoria-canal">Canales de Sala</div>
                    <div class="canal-item activo">
                        <i class="fa-solid fa-film"></i>
                        <span>sala-de-cine</span>
                    </div>
                    <div class="canal-item">
                        <i class="fa-solid fa-hashtag"></i>
                        <span>general</span>
                    </div>

                    <% if (esOwner) { %>
                    <div class="caja-url-video">
                        <label for="inputUrlVideo">Link de YouTube</label>
                        <input type="text" id="inputUrlVideo" placeholder="https://youtu.be/... o ID">
                        <button type="button" class="btn-cargar-video" onclick="cambiarVideoSala()">
                            <i class="fa-solid fa-play"></i> Cargar en Pantalla
                        </button>
                    </div>
                    <% } %>
                </div>
            </div>

            <!-- Panel Inferior de Usuario -->
            <div class="panel-usuario">
                <div class="info-usuario">
                    <div class="avatar-usuario">
                        <%= nombreUsuario.substring(0, 1).toUpperCase() %>
                        <div class="estado-enlinea"></div>
                    </div>
                    <div class="detalles-usuario">
                        <div class="nombre-usuario"><%= nombreUsuario %></div>
                        <div class="texto-estado"><%= esOwner ? "Anfitrión (Owner)" : "Miembro" %></div>
                    </div>
                </div>
            </div>
        </aside>

        <!-- Área Central: Proyector + WebGL -->
        <main class="area-cine">
            <div class="encabezado-cine">
                <div style="display: flex; align-items: center; gap: 8px; font-weight: 600; color: #f2f3f5;">
                    <i class="fa-solid fa-film" style="color: #5865f2;"></i>
                    <span>Proyección en Vivo</span>
                </div>
                <div class="estado-red">
                    <span class="punto-red" id="indicadorSocket"></span>
                    <span id="textoEstadoSocket">Conectando Sockets...</span>
                </div>
            </div>

            <div class="contenedor-proyeccion" style="flex-direction: column;">
                <canvas id="webgl-cinema"></canvas>
                <div class="marco-video">
                <div id="player"></div>
                <% if (!esOwner) { %>
                    <div class="escudo-invitado"></div>
                    <div id="overlayInicio" class="overlay-inicio">
                        <p>Haz clic para sincronizar el video con el anfitrión</p>
                            <button type="button" class="btn-cargar-video" style="width:auto; padding:8px 16px;" onclick="unirseInvitado()">
                                 Entrar a la Proyección
                            </button>
                    </div>
                 <% } %>
           </div>

            <% if (esOwner) { %>
                <div class="barra-controles-yt">
                <button type="button" onclick="adminPlay()"><i class="fa-solid fa-play"></i> Play</button>
                <button type="button" class="sec" onclick="adminPause()"><i class="fa-solid fa-pause"></i> Pausa</button>
                <button type="button" class="sec" onclick="adminSaltar(-10)">-10s</button>
                <button type="button" class="sec" onclick="adminSaltar(10)">+10s</button>
                <input id="barraTiempo" type="range" min="0" max="100" value="0" onchange="adminSeek(this.value)">
                 <span id="tiempoTxt" class="tiempo-yt">00:00 / 00:00</span>
            </div>
            <% } else { %>
                <div class="barra-controles-yt" style="justify-content: space-between;">
                 <span id="estadoInvitado" style="font-size:12px; color:#b5bac1;">Sincronizado con el anfitrión</span>
                 <button type="button" class="sec" onclick="alternarAudio()">Silenciar / Activar audio</button>
                </div>
                <% } %>
            </div>
        </main>

        <!-- Panel Derecho: Chat de la Sala -->
        <aside class="panel-chat">
            <div class="header-chat">
                <i class="fa-solid fa-comments" style="color: #5865f2;"></i>
                <span>Chat de la Sala</span>
            </div>

            <div class="lista-mensajes" id="listaMensajes">
                <div class="mensaje-item sistema">
                    Bienvenido a <strong><%= salaActual.getnombre() %></strong>. Comparte el código
                    <strong><%= salaActual.getcodigoInvitacion() %></strong> para invitar amigos.
                </div>

                <% if (historialChat != null) {
                    for (String[] msg : historialChat) {
                        String autorGuardado = msg[0].replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
                        String textoGuardado = msg[1].replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
                %>
                    <div class="mensaje-item">
                        <div class="mensaje-meta">
                            <span class="mensaje-autor"><%= autorGuardado %></span>
                            <span class="mensaje-hora">Guardado</span>
                        </div>
                        <div class="mensaje-cuerpo"><%= textoGuardado %></div>
                    </div>
                <%  }
                } %>
            </div>

            <form class="form-chat" onsubmit="enviarMensajeLocal(event)">
                <input type="text" id="inputMensaje" placeholder="Enviar mensaje a la sala..." maxlength="250" autocomplete="off">
                <button type="submit" title="Enviar"><i class="fa-solid fa-paper-plane"></i></button>
            </form>
        </aside>

    </div>
    <script src="https://www.youtube.com/iframe_api"></script>
    <script>
        const SALA_ID = <%= salaActual.getid() %>;
        const USUARIO_ID = <%= user.getid() %>;
        const USUARIO_NOMBRE = "<%= nombreUsuario.replace("\"", "\\\"") %>";
        const ES_OWNER = <%= esOwner %>;

        let player = null;
        let playerListo = false;
        let invitadoUnido = ES_OWNER;
        let videoActual = 'aqz-KE-bpKQ'; // Video inicial de prueba
        let videoReproduciendo = false;

        // Desplazar chat hasta el último mensaje guardado al cargar la sala
        const listaInicial = document.getElementById('listaMensajes');
        if (listaInicial) {
            listaInicial.scrollTop = listaInicial.scrollHeight;
        }

        // Copiar código de invitación
        function copiarCodigo(codigo) {
            navigator.clipboard.writeText(codigo);
            const span = document.getElementById('textoCodigo');
            span.textContent = "¡Copiado!";
            setTimeout(() => span.textContent = codigo, 1500);
        }

        // Renderizado de mensajes en el chat
        function agregarMensajeChat(autor, texto, esSistema = false) {
            const lista = document.getElementById('listaMensajes');
            const ahora = new Date();
            const hora = ahora.getHours().toString().padStart(2, '0') + ":" +
                         ahora.getMinutes().toString().padStart(2, '0');

            const div = document.createElement('div');
            div.className = esSistema ? 'mensaje-item sistema' : 'mensaje-item';

            if (esSistema) {
                div.textContent = texto;
            } else {
                div.innerHTML =
                    '<div class="mensaje-meta">' +
                        '<span class="mensaje-autor"></span>' +
                        '<span class="mensaje-hora">' + hora + '</span>' +
                    '</div>' +
                    '<div class="mensaje-cuerpo"></div>';
                div.querySelector('.mensaje-autor').textContent = autor;
                div.querySelector('.mensaje-cuerpo').textContent = texto;
            }

            lista.appendChild(div);
            lista.scrollTop = lista.scrollHeight;
        }

        // --- REPRODUCTOR DE YOUTUBE SINCRONIZADO ---
        function onYouTubeIframeAPIReady() {
            player = new YT.Player('player', {
                videoId: videoActual,
                playerVars: { controls: 0, disablekb: 1, rel: 0, modestbranding: 1 },
                events: { onReady: () => { playerListo = true; } }
            });
        }

        function unirseInvitado() {
            invitadoUnido = true;
            const ov = document.getElementById('overlayInicio');
            if (ov) ov.style.display = 'none';
            if (playerListo) player.unMute();
        }

        function alternarAudio() {
            if (!playerListo) return;
            if (player.isMuted()) player.unMute(); else player.mute();
        }

        function enviarControlVideo(accion, vid, tiempo) {
            if (socketSala && socketSala.readyState === WebSocket.OPEN) {
                socketSala.send("VIDEO|" + accion + "|" + vid + "|" + tiempo.toFixed(2));
            }
        }

        function adminPlay() {
            if (!playerListo) return;
            const t = player.getCurrentTime() || 0;
            player.playVideo();
            videoReproduciendo = true;
            enviarControlVideo('PLAY', videoActual, t);
        }

        function adminPause() {
            if (!playerListo) return;
            const t = player.getCurrentTime() || 0;
            player.pauseVideo();
            videoReproduciendo = false;
            enviarControlVideo('PAUSE', videoActual, t);
        }

        function adminSaltar(seg) {
            if (!playerListo) return;
            const nuevo = Math.max(0, (player.getCurrentTime() || 0) + seg);
            player.seekTo(nuevo, true);
            enviarControlVideo('SEEK', videoActual, nuevo);
        }

        function adminSeek(valor) {
            if (!playerListo) return;
            const nuevo = parseFloat(valor);
            player.seekTo(nuevo, true);
            enviarControlVideo('SEEK', videoActual, nuevo);
        }

        function extraerIdYouTube(url) {
            if (/^[a-zA-Z0-9_-]{11}$/.test(url)) return url;
            const match = url.match(/(?:v=|youtu\.be\/|embed\/)([a-zA-Z0-9_-]{11})/);
            return match ? match[1] : null;
        }

        function cambiarVideoSala() {
            const entrada = document.getElementById('inputUrlVideo').value.trim();
            const id = extraerIdYouTube(entrada);
            if (!id) {
                alert('Pega un enlace válido de YouTube o un ID de 11 caracteres.');
                return;
            }
            videoActual = id;
            videoReproduciendo = false;
            if (playerListo) player.cueVideoById(id, 0);
            enviarControlVideo('CAMBIAR', id, 0);
            document.getElementById('inputUrlVideo').value = '';
            agregarMensajeChat("SISTEMA", "Se cargó un nuevo video de YouTube en la sala.", true);
        }

        function aplicarEventoVideo(accion, vid, tiempo) {
            if (!playerListo) return;
            if (vid && vid !== videoActual) {
                videoActual = vid;
                player.loadVideoById(vid, tiempo);
                if (accion !== 'PLAY') player.pauseVideo();
            }
            if (!ES_OWNER && invitadoUnido) {
                const txt = document.getElementById('estadoInvitado');
                if (accion === 'PLAY') {
                    player.seekTo(tiempo, true);
                    player.playVideo();
                    videoReproduciendo = true;
                    if (txt) txt.textContent = 'Reproduciendo (sincronizado)';
                } else if (accion === 'PAUSE') {
                    player.pauseVideo();
                    player.seekTo(tiempo, true);
                    videoReproduciendo = false;
                    if (txt) txt.textContent = 'En pausa por el anfitrión';
                } else if (accion === 'SEEK') {
                    player.seekTo(tiempo, true);
                }
            }
        }

        // Actualizar barra de progreso del dueño
        setInterval(() => {
            if (ES_OWNER && playerListo) {
                const dur = player.getDuration() || 0;
                const cur = player.getCurrentTime() || 0;
                const barra = document.getElementById('barraTiempo');
                if (dur > 0 && barra) {
                    barra.max = Math.floor(dur);
                    barra.value = Math.floor(cur);
                }
                const fmt = s => String(Math.floor(s / 60)).padStart(2, '0') + ':' + String(Math.floor(s % 60)).padStart(2, '0');
                const lbl = document.getElementById('tiempoTxt');
                if (lbl) lbl.textContent = fmt(cur) + ' / ' + fmt(dur);
            }
        }, 1000);

        // CONEXIÓN EN VIVO CON MULTICAST, CHAT PERSISTENTE, VIDEO Y UDP
        const protocoloWs = window.location.protocol === "https:" ? "wss://" : "ws://";
        const wsUrl = protocoloWs + window.location.host + "<%= request.getContextPath() %>/ws/sala/" + SALA_ID;
        const socketSala = new WebSocket(wsUrl);

        socketSala.onopen = function() {
            const punto = document.getElementById('indicadorSocket');
            const textoEstado = document.getElementById('textoEstadoSocket');
            if (punto) punto.style.backgroundColor = '#23a55a';
            if (textoEstado) textoEstado.textContent = 'Multicast y UDP Activos (230.0.0.1)';
            socketSala.send("UDP|PING|" + USUARIO_NOMBRE + "|" + SALA_ID);
        };

        socketSala.onmessage = function(event) {
            const datos = event.data.split("|");
            if (datos[0] === "MULTICAST" && datos.length >= 4) {
                const tipo = datos[2];
                const mensaje = datos.slice(3).join("|");
                agregarMensajeChat("MULTICAST", "[MULTICAST - " + tipo + "] " + mensaje, true);
            } else if (datos[0] === "CHAT" && datos.length >= 3) {
                const autor = datos[1];
                const mensaje = datos.slice(2).join("|");
                agregarMensajeChat(autor, mensaje, false);
            } else if (datos[0] === "VIDEO" && datos.length >= 4) {
                aplicarEventoVideo(datos[1], datos[2], parseFloat(datos[3]) || 0);
            }
        };

        socketSala.onclose = function() {
            const punto = document.getElementById('indicadorSocket');
            const textoEstado = document.getElementById('textoEstadoSocket');
            if (punto) punto.style.backgroundColor = '#f0b232';
            if (textoEstado) textoEstado.textContent = 'Socket Desconectado';
        };

        // Heartbeat UDP cada 10 segundos
        setInterval(() => {
            if (socketSala && socketSala.readyState === WebSocket.OPEN) {
                socketSala.send("UDP|PING|" + USUARIO_NOMBRE + "|" + SALA_ID);
            }
        }, 10000);

        function enviarMensajeLocal(e) {
            e.preventDefault();
            const input = document.getElementById('inputMensaje');
            const texto = input.value.trim();
            if (!texto) return;

            if (socketSala && socketSala.readyState === WebSocket.OPEN) {
                socketSala.send("CHAT|" + USUARIO_ID + "|" + USUARIO_NOMBRE + "|" + texto);
            } else {
                agregarMensajeChat(USUARIO_NOMBRE, texto, false);
            }
            input.value = '';
        }

        // MOTOR WEBGL NATIVO
        (function iniciarWebGL() {
            const canvas = document.getElementById('webgl-cinema');
            const gl = canvas.getContext('webgl');
            if (!gl) return;

            const vsSource = `
                attribute vec2 a_position;
                void main() {
                    gl_Position = vec4(a_position, 0.0, 1.0);
                }
            `;

            const fsSource = `
                precision mediump float;
                uniform vec2 u_resolution;
                uniform float u_time;
                uniform vec2 u_mouse;
                uniform float u_playing;

                float hash(vec2 p) {
                    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
                }

                void main() {
                    vec2 uv = gl_FragCoord.xy / u_resolution.xy;
                    vec2 centro = vec2(0.5 + (u_mouse.x - 0.5) * 0.12, 0.5 + (u_mouse.y - 0.5) * 0.12);
                    float dist = distance(uv, centro);

                    float pulso = 0.85 + 0.15 * sin(u_time * (1.2 + u_playing * 2.0));
                    float halo = smoothstep(0.75, 0.05, dist) * (0.28 + u_playing * 0.22) * pulso;

                    vec3 colorBase = vec3(0.08, 0.085, 0.10);
                    vec3 colorLuz = mix(vec3(0.345, 0.396, 0.949), vec3(0.137, 0.647, 0.353), 0.25 * sin(u_time * 0.5) + 0.25);

                    vec2 grid = uv * vec2(32.0, 18.0);
                    vec2 id = floor(grid);
                    vec2 f = fract(grid) - 0.5;
                    float rnd = hash(id);
                    vec2 offset = vec2(sin(u_time * 0.7 + rnd * 6.28), cos(u_time * 0.5 + rnd * 6.28)) * 0.3;
                    float part = smoothstep(0.08, 0.01, length(f - offset)) * step(0.82, rnd) * halo * 1.8;

                    vec3 colorFinal = colorBase + colorLuz * halo + vec3(0.7, 0.75, 1.0) * part;
                    gl_FragColor = vec4(colorFinal, 1.0);
                }
            `;

            function compilarShader(tipo, fuente) {
                const shader = gl.createShader(tipo);
                gl.shaderSource(shader, fuente);
                gl.compileShader(shader);
                return shader;
            }

            const program = gl.createProgram();
            gl.attachShader(program, compilarShader(gl.VERTEX_SHADER, vsSource));
            gl.attachShader(program, compilarShader(gl.FRAGMENT_SHADER, fsSource));
            gl.linkProgram(program);
            gl.useProgram(program);

            const buffer = gl.createBuffer();
            gl.bindBuffer(gl.ARRAY_BUFFER, buffer);
            gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([
                -1, -1,  1, -1, -1,  1,
                -1,  1,  1, -1,  1,  1
            ]), gl.STATIC_DRAW);

            const posLoc = gl.getAttribLocation(program, 'a_position');
            gl.enableVertexAttribArray(posLoc);
            gl.vertexAttribPointer(posLoc, 2, gl.FLOAT, false, 0, 0);

            const resLoc = gl.getUniformLocation(program, 'u_resolution');
            const timeLoc = gl.getUniformLocation(program, 'u_time');
            const mouseLoc = gl.getUniformLocation(program, 'u_mouse');
            const playLoc = gl.getUniformLocation(program, 'u_playing');

            let mouseX = 0.5, mouseY = 0.5;
            window.addEventListener('mousemove', e => {
                mouseX = e.clientX / window.innerWidth;
                mouseY = 1.0 - (e.clientY / window.innerHeight);
            });

            function redimensionar() {
                canvas.width = canvas.clientWidth;
                canvas.height = canvas.clientHeight;
                gl.viewport(0, 0, canvas.width, canvas.height);
            }
            window.addEventListener('resize', redimensionar);
            redimensionar();

            const inicio = performance.now();
            function render(ahora) {
                const segundos = (ahora - inicio) * 0.001;
                gl.uniform2f(resLoc, canvas.width, canvas.height);
                gl.uniform1f(timeLoc, segundos);
                gl.uniform2f(mouseLoc, mouseX, mouseY);
                gl.uniform1f(playLoc, videoReproduciendo ? 1.0 : 0.0);
                gl.drawArrays(gl.TRIANGLES, 0, 6);
                requestAnimationFrame(render);
            }
            requestAnimationFrame(render);
        })();
    </script>
</body>
</html>