<%-- 
    Document   : main
    Created on : 1 dic 2026, 11:01:10 a.m.
    Author     : luise
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="modelo.usuario" %>
<%
    usuario user = (usuario) session.getAttribute("usuarioLogueado");
    boolean esInvitado = (user == null);
    String nombreUsuario = (!esInvitado) ? user.getnombre() : "Invitado";
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cinema - Dashboard</title>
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

        /* 1. Barra Superior Global */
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
            font-size: 20px;
            font-weight: 700;
            color: #f2f3f5;
            letter-spacing: 0.5px;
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
            cursor: pointer;
            transition: background-color 0.2s;
        }

        .btn-login {
            background-color: transparent;
            color: #f2f3f5;
            border: 1px solid #4e5058;
        }

        .btn-login:hover {
            background-color: #35373c;
        }

        .btn-registro {
            background-color: #5865f2;
            color: #ffffff;
            border: none;
        }

        .btn-registro:hover {
            background-color: #4752c4;
        }

        /* 2. Estructura Principal */
        .contenedor-cuerpo {
            display: flex;
            flex: 1;
            height: calc(100vh - 48px);
        }

        /* Barra Lateral de Iconos (Salas) */
        .barra-salas {
            width: 72px;
            background-color: #1e1f22;
            border-right: 1px solid #1f2023;
            display: flex;
            flex-direction: column;
            align-items: center;
            padding: 12px 0;
            gap: 8px;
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
            cursor: pointer;
            transition: all 0.2s ease;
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
        }

        /* Menú Lateral Secundario (Búsqueda + Pestañas) */
        .menu-lateral {
            width: 240px;
            background-color: #2b2d31;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
        }

        .barra-busqueda {
            padding: 12px;
            border-bottom: 1px solid #1f2023;
        }

        .barra-busqueda input {
            width: 100%;
            padding: 6px 8px;
            background-color: #1e1f22;
            border: none;
            border-radius: 4px;
            color: #dbdee1;
            font-size: 13px;
        }

        .lista-opciones {
            padding: 10px 8px;
            flex: 1;
        }

        .opcion-menu {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 10px 12px;
            border-radius: 4px;
            cursor: pointer;
            color: #949ba4;
            margin-bottom: 2px;
            font-size: 15px;
            font-weight: 500;
        }

        .opcion-menu:hover {
            background-color: #35373c;
            color: #dbdee1;
        }

        .opcion-menu.activa {
            background-color: #404249;
            color: #ffffff;
        }

        /* Panel de Usuario Inferior */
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

        .controles-usuario button {
            background: none;
            border: none;
            color: #b5bac1;
            cursor: pointer;
            padding: 4px;
        }

        .controles-usuario button:hover {
            color: #dbdee1;
        }

        /* 3. Área Central (Contenido Principal) */
        .contenido-principal {
            flex: 1;
            display: flex;
            flex-direction: column;
            background-color: #313338;
            position: relative;
        }

        .encabezado-contenido {
            height: 48px;
            border-bottom: 1px solid #1f2023;
            display: flex;
            align-items: center;
            padding: 0 16px;
            box-shadow: 0 1px 2px rgba(0,0,0,0.2);
        }

        .titulo-encabezado {
            display: flex;
            align-items: center;
            gap: 8px;
            font-weight: 600;
            color: #f2f3f5;
        }

        .contenido-pestana {
            display: none;
            padding: 24px;
            flex: 1;
            overflow-y: auto;
        }

        .contenido-pestana.activa {
            display: block;
        }

        .contenido-pestana h2 {
            font-size: 20px;
            color: #f2f3f5;
            margin-bottom: 8px;
        }

        .texto-secundario {
            color: #949ba4;
            font-size: 14px;
        }

        /* Botón Flotante SALA + */
        .boton-crear-sala {
            position: absolute;
            bottom: 24px;
            right: 24px;
            padding: 12px 20px;
            border-radius: 8px;
            background-color: #23a55a;
            color: #ffffff;
            border: none;
            cursor: pointer;
            font-weight: 700;
            font-size: 14px;
            display: flex;
            align-items: center;
            gap: 8px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.4);
            transition: transform 0.2s ease, background-color 0.2s ease;
            z-index: 10;
        }

        .boton-crear-sala:hover {
            background-color: #1a7f45;
            transform: scale(1.05);
        }

        /* 4. Panel Lateral Derecho: Amigos Activos */
        .panel-amigos-activos {
            width: 260px;
            background-color: #2b2d31;
            border-left: 1px solid #1f2023;
            padding: 16px;
        }

        .panel-amigos-activos h3 {
            font-size: 15px;
            color: #f2f3f5;
            margin-bottom: 14px;
            font-weight: 600;
        }

        .lista-activos-vacia {
            color: #949ba4;
            font-size: 13px;
        }
    </style>
</head>
<body>

    <!-- 1. Barra Superior -->
    <header class="barra-superior">
        <div class="marca-app">Cinema</div>

        <div class="contenedor-auth">
            <% if (esInvitado) { %>
                <a href="login.jsp" class="btn-auth btn-login">Iniciar Sesión</a>
                <a href="registro.jsp" class="btn-auth btn-registro">Registrarse</a>
            <% } else { %>
                <span class="texto-secundario" style="margin-right: 10px;"><%= nombreUsuario %></span>
                <a href="LogoutServlet" class="btn-auth btn-login" title="Cerrar Sesión">
                    <i class="fa-solid fa-right-from-bracket"></i>
                </a>
            <% } %>
        </div>
    </header>

    <!-- 2. Cuerpo Principal -->
    <div class="contenedor-cuerpo">

        <!-- Barra Lateral de Iconos (Salas) -->
        <aside class="barra-salas">
            <div class="icono-sala activo" title="Inicio">
                <i class="fa-solid fa-house"></i>
            </div>
            <div class="separador"></div>
            
            <div class="icono-sala" title="Sala General">
                <i class="fa-solid fa-film"></i>
            </div>
        </aside>

        <!-- Menú Lateral Secundario -->
        <aside class="menu-lateral">
            <div>
                <div class="barra-busqueda">
                    <input type="text" placeholder="Busca o inicia una conversación">
                </div>

                <div class="lista-opciones">
                    <div class="opcion-menu activa" onclick="cambiarPestana('amigos', this)">
                        <i class="fa-solid fa-user-group"></i>
                        <span>Amigos</span>
                    </div>
                    <div class="opcion-menu" onclick="cambiarPestana('peliculas', this)">
                        <i class="fa-solid fa-film"></i>
                        <span>Películas</span>
                    </div>
                    <div class="opcion-menu" onclick="cambiarPestana('descargas', this)">
                        <i class="fa-solid fa-download"></i>
                        <span>Descargas</span>
                    </div>
                </div>
            </div>

            <!-- Panel de Usuario Inferior -->
            <div class="panel-usuario">
                <div class="info-usuario">
                    <div class="avatar-usuario">
                        <%= nombreUsuario.substring(0, 1).toUpperCase() %>
                        <div class="estado-enlinea"></div>
                    </div>
                    <div class="detalles-usuario">
                        <div class="nombre-usuario"><%= nombreUsuario %></div>
                        <div class="texto-estado"><%= esInvitado ? "Sin sesión" : "En línea" %></div>
                    </div>
                </div>
                <% if (!esInvitado) { %>
                <div class="controles-usuario">
                    <button title="Ajustes"><i class="fa-solid fa-gear"></i></button>
                    <a href="LogoutServlet" style="color: inherit;">
                        <button title="Cerrar Sesión"><i class="fa-solid fa-right-from-bracket"></i></button>
                    </a>
                </div>
                <% } %>
            </div>
        </aside>

        <!-- Contenido Central -->
        <main class="contenido-principal">
            <div class="encabezado-contenido">
                <div class="titulo-encabezado" id="titulo-encabezado">
                    <i class="fa-solid fa-user-group"></i>
                    <span>Amigos</span>
                </div>
            </div>

            <!-- Pestaña: Amigos -->
            <section id="pestana-amigos" class="contenido-pestana activa">
                <h2>Lista de Amigos</h2>
                <p class="texto-secundario">No hay amigos en línea en este momento.</p>
            </section>

            <!-- Pestaña: Películas -->
            <section id="pestana-peliculas" class="contenido-pestana">
                <h2>Catálogo de Películas</h2>
                <p class="texto-secundario">Selecciona una película para ver en sala o transmitir.</p>
            </section>

            <!-- Pestaña: Descargas -->
            <section id="pestana-descargas" class="contenido-pestana">
                <h2>Historial de Descargas</h2>
                <p class="texto-secundario">Aquí aparecerán tus archivos descargados.</p>
            </section>

            <!-- Botón Flotante SALA + -->
            <button class="boton-crear-sala" onclick="abrirModalCrearSala()" title="Crear nueva sala">
                <span>SALA</span>
                <i class="fa-solid fa-plus"></i>
            </button>
        </main>

        <!-- Panel Lateral Derecho -->
        <aside class="panel-amigos-activos">
            <h3>Amigos Activos</h3>
            <p class="lista-activos-vacia">No hay amigos activos en este momento.</p>
        </aside>

    </div>
div id="modalUnirseSala" class="modal-overlay">
        <div class="modal-contenedor">
            <div class="modal-header">
                <h3>Unirse a una sala</h3>
                <p>Introduce un código de invitación a continuación para unirte a una sala existente.</p>
            </div>
            <form action="UnirseSalaServlet" method="POST">
                <div class="campo-grupo">
                    <label for="codigoInvitacion">Código de invitación</label>
                    <input type="text" id="codigoInvitacion" name="codigoInvitacion" placeholder="Ej. A1B2C3D4" maxlength="20" required style="text-transform: uppercase;">
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn-cancelar" onclick="cerrarModalUnirseSala()">Cancelar</button>
                    <button type="submit" class="btn-crear" style="background-color: #5865f2;">Unirse a la sala</button>
                </div>
            </form>
        </div>
    </div>

    <script>
        function cambiarPestana(nombrePestana, elemento) {
            document.querySelectorAll('.contenido-pestana').forEach(pestana => {
                pestana.classList.remove('activa');
            });

            document.querySelectorAll('.opcion-menu').forEach(opcion => {
                opcion.classList.remove('activa');
            });

            document.getElementById('pestana-' + nombrePestana).classList.add('activa');
            elemento.classList.add('activa');

            const tituloEncabezado = document.getElementById('titulo-encabezado');
            if (nombrePestana === 'amigos') {
                tituloEncabezado.innerHTML = '<i class="fa-solid fa-user-group"></i> <span>Amigos</span>';
            } else if (nombrePestana === 'peliculas') {
                tituloEncabezado.innerHTML = '<i class="fa-solid fa-film"></i> <span>Películas</span>';
                <% if (request.getAttribute("listaPeliculas") == null) { %>
                    window.location.href = "peliculaServlet";
                <% } %>
            } else if (nombrePestana === 'descargas') {
                tituloEncabezado.innerHTML = '<i class="fa-solid fa-download"></i> <span>Descargas</span>';
            }
        }

        function abrirModalCrearSala() {
            <% if (esInvitado) { %>
                alert("Debes iniciar sesión para crear una sala.");
                window.location.href = "login.jsp";
            <% } else { %>
                document.getElementById('modalCrearSala').classList.add('activo');
            <% } %>
        }

        function cerrarModalCrearSala() {
            document.getElementById('modalCrearSala').classList.remove('activo');
        }

        function abrirModalUnirseSala() {
            <% if (esInvitado) { %>
                alert("Debes iniciar sesión para unirte a una sala.");
                window.location.href = "login.jsp";
            <% } else { %>
                document.getElementById('modalUnirseSala').classList.add('activo');
            <% } %>
        }

        function cerrarModalUnirseSala() {
            document.getElementById('modalUnirseSala').classList.remove('activo');
        }
    </script>
</body>
</html>