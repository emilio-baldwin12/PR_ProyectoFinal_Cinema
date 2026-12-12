<%-- 
    Document   : main
    Created on : 1 dic 2026, 11:01:10 a.m.
    Author     : luise
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="modelo.usuario" %>
<%@ page import="modelo.pelicula" %>
<%@ page import="modelo.sala" %>
<%@ page import="datos.salaDAO" %>
<%@ page import="datos.peliculasDAO" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.sql.SQLException" %>
<%
    usuario user = (usuario) session.getAttribute("usuarioLogueado");
    boolean esInvitado = (user == null);
    String nombreUsuario = (!esInvitado) ? user.getnombre() : "Invitado";
    List<pelicula> listaPeliculas = (List<pelicula>) request.getAttribute("listaPeliculas");

    List<sala> misSalas = new ArrayList<>();
    List<String[]> historialDescargas = new ArrayList<>();
    if (!esInvitado) {
        try {
            salaDAO sDao = new salaDAO();
            misSalas = sDao.listarPorUsuario(user.getid());

            peliculasDAO pDao = new peliculasDAO();
            historialDescargas = pDao.listarDescargasPorUsuario(user.getid());
        } catch (SQLException e) {
            System.err.println("[BD-ERROR] main.jsp SQLState=" + e.getSQLState() + " | " + e.getMessage());
        }
    }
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

        .contenido-principal {
            flex: 1;
            display: flex;
            flex-direction: column;
            background-color: #313338;
            position: relative;
            overflow: hidden;
        }

        .encabezado-contenido {
            height: 48px;
            border-bottom: 1px solid #1f2023;
            display: flex;
            align-items: center;
            padding: 0 16px;
            box-shadow: 0 1px 2px rgba(0,0,0,0.2);
            position: relative;
            z-index: 2;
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
            padding: 24px 24px 205px 24px;
            flex: 1;
            overflow-y: auto;
            position: relative;
            z-index: 2;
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

        .widget-mascota-3d {
            position: absolute;
            bottom: 12px;
            left: 18px;
            z-index: 9;
            display: flex;
            flex-direction: column;
            align-items: center;
            cursor: pointer;
            user-select: none;
        }

        .globo-saludo {
            background-color: #1e1f22;
            color: #f2f3f5;
            border: 1px solid #5865f2;
            padding: 7px 14px;
            border-radius: 14px;
            font-size: 13px;
            font-weight: 600;
            box-shadow: 0 4px 14px rgba(0, 0, 0, 0.45);
            position: relative;
            margin-bottom: 2px;
            white-space: nowrap;
            animation: flotarGlobo 2.8s ease-in-out infinite;
        }

        .globo-saludo::after {
            content: "";
            position: absolute;
            bottom: -6px;
            left: 50%;
            transform: translateX(-50%) rotate(45deg);
            width: 10px;
            height: 10px;
            background-color: #1e1f22;
            border-right: 1px solid #5865f2;
            border-bottom: 1px solid #5865f2;
        }

        @keyframes flotarGlobo {
            0%, 100% { transform: translateY(0px); }
            50% { transform: translateY(-4px); }
        }

        #webgl-mascota-3d {
            width: 175px;
            height: 185px;
            display: block;
        }

        .contenedor-botones-salas {
            position: absolute;
            bottom: 24px;
            right: 24px;
            display: flex;
            flex-direction: column;
            gap: 10px;
            z-index: 10;
        }

        .boton-crear-sala, .boton-unirse-sala {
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
            justify-content: center;
            gap: 8px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.4);
            transition: transform 0.2s ease, background-color 0.2s ease;
        }

        .boton-crear-sala:hover, .boton-unirse-sala:hover {
            background-color: #1a7f45;
            transform: scale(1.05);
        }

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

        .modal-overlay {
            position: fixed;
            top: 0;
            left: 0;
            width: 100vw;
            height: 100vh;
            background-color: rgba(0, 0, 0, 0.7);
            display: none;
            align-items: center;
            justify-content: center;
            z-index: 1000;
        }

        .modal-overlay.activo {
            display: flex;
        }

        .modal-contenedor {
            background-color: #313338;
            border-radius: 8px;
            width: 440px;
            padding: 24px;
            box-shadow: 0 8px 24px rgba(0, 0, 0, 0.5);
            display: flex;
            flex-direction: column;
            gap: 16px;
        }

        .modal-header h3 {
            color: #f2f3f5;
            font-size: 20px;
        }

        .modal-header p {
            color: #949ba4;
            font-size: 13px;
            margin-top: 4px;
        }

        .campo-grupo {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }

        .campo-grupo label {
            font-size: 12px;
            font-weight: 700;
            color: #b5bac1;
            text-transform: uppercase;
        }

        .campo-grupo input, .campo-grupo textarea {
            background-color: #1e1f22;
            border: none;
            border-radius: 4px;
            padding: 10px;
            color: #dbdee1;
            font-size: 14px;
            outline: none;
        }

        .modal-footer {
            display: flex;
            justify-content: flex-end;
            gap: 12px;
            margin-top: 8px;
        }

        .btn-cancelar {
            background: transparent;
            border: none;
            color: #f2f3f5;
            cursor: pointer;
            font-size: 14px;
            font-weight: 500;
        }

        .btn-confirmar {
            background-color: #23a55a;
            color: #ffffff;
            border: none;
            padding: 8px 18px;
            border-radius: 4px;
            font-weight: 600;
            cursor: pointer;
        }

        .btn-confirmar:hover {
            background-color: #1a7f45;
        }

        .grilla-peliculas {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
            gap: 16px;
            margin-top: 16px;
        }

        .tarjeta-pelicula {
            background-color: #2b2d31;
            border-radius: 8px;
            padding: 14px;
            display: flex;
            flex-direction: column;
            gap: 8px;
            border: 1px solid #1f2023;
        }

        .tarjeta-pelicula h4 {
            color: #f2f3f5;
            font-size: 16px;
        }

        .tarjeta-pelicula .genero {
            font-size: 12px;
            color: #5865f2;
            font-weight: 600;
        }

        .tarjeta-pelicula .duracion {
            font-size: 12px;
            color: #949ba4;
        }

        .pie-pelicula {
            margin-top: auto;
            padding-top: 10px;
            border-top: 1px solid #1f2023;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .btn-descargar-peli {
            background-color: #5865f2;
            color: #ffffff;
            padding: 6px 10px;
            border-radius: 4px;
            text-decoration: none;
            font-size: 12px;
            font-weight: 600;
            display: inline-flex;
            align-items: center;
            gap: 6px;
            transition: background-color 0.2s;
        }

        .btn-descargar-peli:hover {
            background-color: #4752c4;
        }

        .item-descarga {
            background-color: #2b2d31;
            border: 1px solid #1f2023;
            border-radius: 6px;
            padding: 12px 16px;
            margin-top: 10px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .badge-estado {
            background-color: rgba(35, 165, 90, 0.2);
            color: #23a55a;
            padding: 3px 8px;
            border-radius: 4px;
            font-size: 11px;
            font-weight: 700;
        }
    </style>
</head>
<body>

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

    <div class="contenedor-cuerpo">

        <aside class="barra-salas">
            <a href="main.jsp" class="icono-sala activo" title="Inicio" style="text-decoration: none;">
                <i class="fa-solid fa-house"></i>
            </a>
            <div class="separador"></div>

            <% if (misSalas != null && !misSalas.isEmpty()) {
                for (sala s : misSalas) { %>
                    <a href="sala.jsp?id=<%= s.getid() %>"
                       class="icono-sala"
                       title="<%= s.getnombre() %> (Código: <%= s.getcodigoInvitacion() %>)"
                       style="text-decoration: none; font-weight: bold;">
                        <%= s.getnombre().substring(0, 1).toUpperCase() %>
                    </a>
            <%  }
            } %>
        </aside>

        <aside class="menu-lateral">
            <div>
                <div class="barra-busqueda">
                    <input type="text" placeholder="Busca o inicia una conversación">
                </div>

                <div class="lista-opciones">
                    <div id="menu-amigos" class="opcion-menu activa" onclick="cambiarPestana('amigos', this)">
                        <i class="fa-solid fa-user-group"></i>
                        <span>Amigos</span>
                    </div>
                    <div id="menu-peliculas" class="opcion-menu" onclick="cambiarPestana('peliculas', this)">
                        <i class="fa-solid fa-film"></i>
                        <span>Películas</span>
                    </div>
                    <div id="menu-descargas" class="opcion-menu" onclick="cambiarPestana('descargas', this)">
                        <i class="fa-solid fa-download"></i>
                        <span>Descargas</span>
                    </div>
                </div>
            </div>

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

        <main class="contenido-principal">
            <div class="encabezado-contenido">
                <div class="titulo-encabezado" id="titulo-encabezado">
                    <i class="fa-solid fa-user-group"></i>
                    <span>Amigos</span>
                </div>
            </div>

            <section id="pestana-amigos" class="contenido-pestana activa">
                <h2>Lista de Amigos</h2>
                <p class="texto-secundario">No hay amigos en línea en este momento.</p>
            </section>

            <section id="pestana-peliculas" class="contenido-pestana">
                <h2>Catálogo de Películas</h2>
                <p class="texto-secundario">Selecciona una película para descargar o transmitir en sala.</p>

                <div class="grilla-peliculas">
                    <% if (listaPeliculas != null && !listaPeliculas.isEmpty()) { 
                        for (pelicula p : listaPeliculas) { %>
                            <div class="tarjeta-pelicula">
                                <h4><%= p.gettitulo() %></h4>
                                <span class="genero"><%= p.getgenero() %></span>
                                <span class="duracion"><i class="fa-regular fa-clock"></i> <%= p.getduracion() %> min</span>
                                <p class="texto-secundario" style="font-size: 12px;"><%= p.getdescripcion() %></p>

                                <div class="pie-pelicula">
                                    <span class="duracion"><%= p.gettamanoGb() %> GB</span>
                                    <a href="peliculaServlet?accion=descargar&id=<%= p.getid() %>"
                                       target="_blank"
                                       class="btn-descargar-peli">
                                        <i class="fa-solid fa-download"></i> Descargar
                                    </a>
                                </div>
                            </div>
                    <%  } 
                       } else { %>
                        <p class="texto-secundario" style="margin-top: 12px;">Cargando catálogo desde PostgreSQL...</p>
                    <% } %>
                </div>
            </section>

            <section id="pestana-descargas" class="contenido-pestana">
                <h2>Historial de Descargas</h2>
                <% if (esInvitado) { %>
                    <p class="texto-secundario">Inicia sesión para consultar y registrar tus descargas.</p>
                <% } else if (historialDescargas != null && !historialDescargas.isEmpty()) { %>
                    <p class="texto-secundario" style="margin-bottom: 12px;">Descargas registradas en PostgreSQL:</p>
                    <% for (String[] d : historialDescargas) { %>
                        <div class="item-descarga">
                            <div>
                                <strong style="color: #f2f3f5;"><%= d[1] %></strong>
                                <div class="texto-secundario" style="font-size: 12px;">
                                    <%= d[2] %> • <%= d[3] %> GB
                                </div>
                            </div>
                            <span class="badge-estado"><%= d[4] %></span>
                        </div>
                    <% } %>
                <% } else { %>
                    <p class="texto-secundario">Aún no has descargado películas.</p>
                <% } %>
            </section>

            <div class="widget-mascota-3d" id="widgetMascota3D" title="¡Hola, bienvenido!">
                <div class="globo-saludo">¡Hola, bienvenido!</div>
                <canvas id="webgl-mascota-3d" width="175" height="185"></canvas>
            </div>

            <div class="contenedor-botones-salas">
                <button class="boton-unirse-sala" onclick="abrirModalUnirseSala()" title="Unirse a una sala existente">
                    <i class="fa-solid fa-right-to-bracket"></i>
                    <span>UNIRSE</span>
                </button>
                <button class="boton-crear-sala" onclick="abrirModalCrearSala()" title="Crear nueva sala">
                    <span>SALA</span>
                    <i class="fa-solid fa-plus"></i>
                </button>
            </div>
        </main>

        <aside class="panel-amigos-activos">
            <h3>Amigos Activos</h3>
            <p class="lista-activos-vacia">No hay amigos activos en este momento.</p>
        </aside>

    </div>

    <div id="modalCrearSala" class="modal-overlay">
        <div class="modal-contenedor">
            <div class="modal-header">
                <h3>Personaliza tu sala</h3>
                <p>Dale a tu nueva sala un nombre y una descripción.</p>
            </div>
            <form action="CrearSalaServlet" method="POST">
                <div class="campo-grupo">
                    <label for="nombreSala">Nombre de la sala</label>
                    <input type="text" id="nombreSala" name="nombreSala" placeholder="Ej. Cine Nocturno" required>
                </div>
                <br>
                <div class="campo-grupo">
                    <label for="descripcionSala">Descripción</label>
                    <textarea id="descripcionSala" name="descripcionSala" rows="3" placeholder="¿Qué tipo de películas verán aquí?"></textarea>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn-cancelar" onclick="cerrarModalCrearSala()">Cancelar</button>
                    <button type="submit" class="btn-confirmar">Crear Sala</button>
                </div>
            </form>
        </div>
    </div>

    <div id="modalUnirseSala" class="modal-overlay">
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
                    <button type="submit" class="btn-confirmar">Unirse a la sala</button>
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
            if (elemento) {
                elemento.classList.add('activa');
            }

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
        <% if (listaPeliculas != null) { %>
            cambiarPestana('peliculas', document.getElementById('menu-peliculas'));
        <% } %>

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

        (function iniciarMascota3D() {
            const canvas = document.getElementById('webgl-mascota-3d');
            const widget = document.getElementById('widgetMascota3D');
            if (!canvas) return;

            const gl = canvas.getContext('webgl', { alpha: true, antialias: true });
            if (!gl) return;

            const dpr = Math.min(window.devicePixelRatio || 1, 2);
            canvas.width = 175 * dpr;
            canvas.height = 185 * dpr;
            gl.viewport(0, 0, canvas.width, canvas.height);

            const vsSource = `
                attribute vec3 a_position;
                attribute vec3 a_normal;
                uniform mat4 u_mvp;
                uniform mat4 u_model;
                varying vec3 v_normal;
                void main() {
                    gl_Position = u_mvp * vec4(a_position, 1.0);
                    v_normal = mat3(u_model) * a_normal;
                }
            `;

            const fsSource = `
                precision mediump float;
                uniform vec3 u_color;
                uniform vec3 u_emissive;
                varying vec3 v_normal;
                void main() {
                    vec3 n = normalize(v_normal);
                    vec3 luzPrincipal = normalize(vec3(0.42, 0.85, 1.0));
                    vec3 luzBorde = normalize(vec3(-0.6, 0.3, -0.4));
                    float diff = max(dot(n, luzPrincipal), 0.0);
                    float rim = max(dot(n, luzBorde), 0.0) * 0.35;
                    vec3 col = u_color * (0.40 + diff * 0.60) + u_color * rim + u_emissive;
                    gl_FragColor = vec4(col, 1.0);
                }
            `;

            function compilar(tipo, src) {
                const s = gl.createShader(tipo);
                gl.shaderSource(s, src);
                gl.compileShader(s);
                return s;
            }

            const prog = gl.createProgram();
            gl.attachShader(prog, compilar(gl.VERTEX_SHADER, vsSource));
            gl.attachShader(prog, compilar(gl.FRAGMENT_SHADER, fsSource));
            gl.linkProgram(prog);
            gl.useProgram(prog);

            const posLoc = gl.getAttribLocation(prog, 'a_position');
            const normLoc = gl.getAttribLocation(prog, 'a_normal');
            const mvpLoc = gl.getUniformLocation(prog, 'u_mvp');
            const modelLoc = gl.getUniformLocation(prog, 'u_model');
            const colorLoc = gl.getUniformLocation(prog, 'u_color');
            const emissiveLoc = gl.getUniformLocation(prog, 'u_emissive');

            function subirMalla(pos, norm, idx) {
                const posBuf = gl.createBuffer();
                gl.bindBuffer(gl.ARRAY_BUFFER, posBuf);
                gl.bufferData(gl.ARRAY_BUFFER, new Float32Array(pos), gl.STATIC_DRAW);

                const normBuf = gl.createBuffer();
                gl.bindBuffer(gl.ARRAY_BUFFER, normBuf);
                gl.bufferData(gl.ARRAY_BUFFER, new Float32Array(norm), gl.STATIC_DRAW);

                const idxBuf = gl.createBuffer();
                gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, idxBuf);
                gl.bufferData(gl.ELEMENT_ARRAY_BUFFER, new Uint16Array(idx), gl.STATIC_DRAW);

                return { posBuf, normBuf, idxBuf, count: idx.length };
            }

            function crearEsfera(rx, ry, rz, segs, rings) {
                const pos = [];
                const norm = [];
                const idx = [];

                for (let y = 0; y <= rings; y++) {
                    const v = y / rings;
                    const phi = v * Math.PI;
                    const sinPhi = Math.sin(phi);
                    const cosPhi = Math.cos(phi);

                    for (let x = 0; x <= segs; x++) {
                        const u = x / segs;
                        const theta = u * Math.PI * 2;
                        const ux = Math.cos(theta) * sinPhi;
                        const uy = cosPhi;
                        const uz = Math.sin(theta) * sinPhi;

                        pos.push(ux * rx, uy * ry, uz * rz);

                        let nx = ux / rx, ny = uy / ry, nz = uz / rz;
                        const len = Math.hypot(nx, ny, nz) || 1;
                        norm.push(nx / len, ny / len, nz / len);
                    }
                }

                for (let y = 0; y < rings; y++) {
                    for (let x = 0; x < segs; x++) {
                        const a = y * (segs + 1) + x;
                        const b = a + segs + 1;
                        const c = b + 1;
                        const d = a + 1;
                        idx.push(a, b, d, b, c, d);
                    }
                }

                return subirMalla(pos, norm, idx);
            }

            function crearCapsula(rx, altoCilindro, rz, segs, halfRings) {
                const pos = [];
                const norm = [];
                const idx = [];
                const totalRings = halfRings * 2 + 1;

                for (let y = 0; y <= totalRings; y++) {
                    let phi, yOffset;
                    if (y <= halfRings) {
                        phi = (y / halfRings) * (Math.PI * 0.5);
                        yOffset = altoCilindro * 0.5;
                    } else {
                        phi = Math.PI * 0.5 + ((y - halfRings - 1) / halfRings) * (Math.PI * 0.5);
                        yOffset = -altoCilindro * 0.5;
                    }

                    const sinPhi = Math.sin(phi);
                    const cosPhi = Math.cos(phi);

                    for (let x = 0; x <= segs; x++) {
                        const theta = (x / segs) * Math.PI * 2;
                        const ux = Math.cos(theta) * sinPhi;
                        const uy = cosPhi;
                        const uz = Math.sin(theta) * sinPhi;

                        pos.push(ux * rx, uy * rx + yOffset, uz * rz);

                        let nx = ux / rx, ny = uy / rx, nz = uz / rz;
                        const len = Math.hypot(nx, ny, nz) || 1;
                        norm.push(nx / len, ny / len, nz / len);
                    }
                }

                for (let y = 0; y < totalRings; y++) {
                    for (let x = 0; x < segs; x++) {
                        const a = y * (segs + 1) + x;
                        const b = a + segs + 1;
                        const c = b + 1;
                        const d = a + 1;
                        idx.push(a, b, d, b, c, d);
                    }
                }

                return subirMalla(pos, norm, idx);
            }

            const mallas = {
                torso: crearEsfera(0.49, 0.55, 0.39, 22, 16),
                placaPecho: crearEsfera(0.27, 0.19, 0.10, 18, 12),
                luzPecho: crearEsfera(0.095, 0.095, 0.06, 14, 10),
                cabeza: crearEsfera(0.56, 0.46, 0.46, 24, 18),
                audifono: crearEsfera(0.125, 0.22, 0.20, 16, 12),
                visor: crearEsfera(0.43, 0.26, 0.16, 20, 14),
                ojo: crearEsfera(0.072, 0.092, 0.05, 14, 10),
                antenaTallo: crearEsfera(0.034, 0.15, 0.034, 10, 8),
                antenaBola: crearEsfera(0.088, 0.088, 0.088, 14, 10),
                hombro: crearEsfera(0.132, 0.132, 0.132, 16, 12),
                brazoSup: crearCapsula(0.108, 0.14, 0.108, 18, 6),
                codo: crearEsfera(0.102, 0.102, 0.102, 16, 12),
                antebrazo: crearCapsula(0.102, 0.14, 0.102, 18, 6),
                aroMuneca: crearCapsula(0.114, 0.024, 0.102, 20, 5),
                esferaMuneca: crearEsfera(0.082, 0.065, 0.076, 16, 12),
                munonMano: crearCapsula(0.132, 0.095, 0.112, 22, 8),
                pulgarMunon: crearCapsula(0.052, 0.036, 0.048, 16, 6),
                padPalma: crearEsfera(0.064, 0.072, 0.024, 16, 12),
                pie: crearEsfera(0.19, 0.11, 0.25, 16, 12)
            };

            function identidad() {
                return new Float32Array([
                    1, 0, 0, 0,
                    0, 1, 0, 0,
                    0, 0, 1, 0,
                    0, 0, 0, 1
                ]);
            }

            function multiplicar(a, b) {
                const out = new Float32Array(16);
                for (let col = 0; col < 4; col++) {
                    for (let row = 0; row < 4; row++) {
                        out[col * 4 + row] =
                            a[0 * 4 + row] * b[col * 4 + 0] +
                            a[1 * 4 + row] * b[col * 4 + 1] +
                            a[2 * 4 + row] * b[col * 4 + 2] +
                            a[3 * 4 + row] * b[col * 4 + 3];
                    }
                }
                return out;
            }

            function perspectiva(fov, aspect, near, far) {
                const f = 1.0 / Math.tan(fov / 2);
                const nf = 1.0 / (near - far);
                return new Float32Array([
                    f / aspect, 0, 0, 0,
                    0, f, 0, 0,
                    0, 0, (far + near) * nf, -1,
                    0, 0, 2 * far * near * nf, 0
                ]);
            }

            function trasladar(m, x, y, z) {
                const t = identidad();
                t[12] = x;
                t[13] = y;
                t[14] = z;
                return multiplicar(m, t);
            }

            function rotarX(m, rad) {
                const c = Math.cos(rad), s = Math.sin(rad);
                const r = new Float32Array([
                    1, 0, 0, 0,
                    0, c, s, 0,
                    0, -s, c, 0,
                    0, 0, 0, 1
                ]);
                return multiplicar(m, r);
            }

            function rotarY(m, rad) {
                const c = Math.cos(rad), s = Math.sin(rad);
                const r = new Float32Array([
                    c, 0, -s, 0,
                    0, 1, 0, 0,
                    s, 0, c, 0,
                    0, 0, 0, 1
                ]);
                return multiplicar(m, r);
            }

            function rotarZ(m, rad) {
                const c = Math.cos(rad), s = Math.sin(rad);
                const r = new Float32Array([
                    c, s, 0, 0,
                    -s, c, 0, 0,
                    0, 0, 1, 0,
                    0, 0, 0, 1
                ]);
                return multiplicar(m, r);
            }

            function escalar(m, sx, sy, sz) {
                const s = identidad();
                s[0] = sx;
                s[5] = sy;
                s[10] = sz;
                return multiplicar(m, s);
            }

            const proj = perspectiva(0.70, canvas.width / canvas.height, 0.1, 20.0);
            const view = trasladar(identidad(), -0.08, -0.02, -4.65);
            const vp = multiplicar(proj, view);

            function dibujarParte(malla, model, color, emissive) {
                const mvp = multiplicar(vp, model);
                gl.uniformMatrix4fv(mvpLoc, false, mvp);
                gl.uniformMatrix4fv(modelLoc, false, model);
                gl.uniform3fv(colorLoc, color);
                gl.uniform3fv(emissiveLoc, emissive || [0, 0, 0]);

                gl.bindBuffer(gl.ARRAY_BUFFER, malla.posBuf);
                gl.enableVertexAttribArray(posLoc);
                gl.vertexAttribPointer(posLoc, 3, gl.FLOAT, false, 0, 0);

                gl.bindBuffer(gl.ARRAY_BUFFER, malla.normBuf);
                gl.enableVertexAttribArray(normLoc);
                gl.vertexAttribPointer(normLoc, 3, gl.FLOAT, false, 0, 0);

                gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, malla.idxBuf);
                gl.drawElements(gl.TRIANGLES, malla.count, gl.UNSIGNED_SHORT, 0);
            }

            const BLURPLE  = [0.345, 0.396, 0.949];
            const BLANCO   = [0.945, 0.955, 0.985];
            const GRIS_ART = [0.740, 0.770, 0.850];
            const OSCURO   = [0.118, 0.122, 0.133];
            const VERDE    = [0.137, 0.647, 0.353];
            const CIAN     = [0.420, 0.860, 1.000];

            function dibujarMunonChibi(munecaBase, lado, t, esSaludo, velSaludo) {
                dibujarParte(mallas.aroMuneca, munecaBase, BLURPLE);
                dibujarParte(mallas.esferaMuneca, trasladar(munecaBase, 0, -0.032, 0), OSCURO);

                let munon = trasladar(munecaBase, 0, -0.055, 0);
                if (esSaludo) {
                    munon = rotarZ(munon, Math.sin(t * velSaludo - 0.4) * 0.22);
                } else {
                    munon = rotarY(munon, -0.35 * lado);
                }

                dibujarParte(mallas.munonMano, trasladar(munon, 0, -0.145, 0), BLANCO);
                dibujarParte(
                    mallas.padPalma,
                    trasladar(munon, 0, -0.150, 0.098),
                    CIAN,
                    [0.14, 0.36, 0.48]
                );

                let pulgar = trasladar(munon, 0.112 * lado, -0.105, 0.030);
                pulgar = rotarZ(pulgar, (esSaludo ? 0.62 : 0.48) * lado);
                pulgar = rotarX(pulgar, 0.22);
                dibujarParte(mallas.pulgarMunon, trasladar(pulgar, 0, -0.042, 0), BLANCO);
            }

            let mouseX = 0, mouseY = 0;
            let impulsoSaludo = 0;

            window.addEventListener('mousemove', e => {
                const rect = canvas.getBoundingClientRect();
                const cx = rect.left + rect.width * 0.5;
                const cy = rect.top + rect.height * 0.5;
                mouseX = Math.max(-1, Math.min(1, (e.clientX - cx) / 380));
                mouseY = Math.max(-1, Math.min(1, (e.clientY - cy) / 380));
            });

            if (widget) {
                widget.addEventListener('click', () => {
                    impulsoSaludo = 1.0;
                });
            }

            gl.enable(gl.DEPTH_TEST);

            const t0 = performance.now();
            function render(ahora) {
                const t = (ahora - t0) * 0.001;
                impulsoSaludo = Math.max(0, impulsoSaludo - 0.018);

                gl.clearColor(0, 0, 0, 0);
                gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT);

                const salto = Math.abs(Math.sin(t * 2.4)) * 0.06 + Math.sin(impulsoSaludo * Math.PI) * 0.20;
                let raiz = trasladar(identidad(), 0, salto, 0);
                raiz = rotarY(raiz, Math.sin(t * 1.1) * 0.07 + mouseX * 0.14);

                dibujarParte(mallas.torso, trasladar(raiz, 0, -0.36, 0), BLURPLE);
                dibujarParte(mallas.placaPecho, trasladar(raiz, 0, -0.33, 0.33), OSCURO);
                dibujarParte(mallas.luzPecho, trasladar(raiz, 0, -0.33, 0.41), VERDE, [0.07, 0.32, 0.16]);

                dibujarParte(mallas.pie, trasladar(raiz, -0.22, -0.94, 0.05), OSCURO);
                dibujarParte(mallas.pie, trasladar(raiz,  0.22, -0.94, 0.05), OSCURO);

                let cabezaGrp = trasladar(raiz, 0, 0.22, 0);
                cabezaGrp = rotarY(cabezaGrp, mouseX * 0.34);
                cabezaGrp = rotarX(cabezaGrp, mouseY * 0.20 + Math.sin(t * 2.4) * 0.05);
                cabezaGrp = rotarZ(cabezaGrp, Math.sin(t * 2.2) * 0.06);

                dibujarParte(mallas.cabeza, trasladar(cabezaGrp, 0, 0.24, 0), BLANCO);
                dibujarParte(mallas.audifono, trasladar(cabezaGrp, -0.55, 0.24, 0), BLURPLE);
                dibujarParte(mallas.audifono, trasladar(cabezaGrp,  0.55, 0.24, 0), BLURPLE);
                dibujarParte(mallas.visor, trasladar(cabezaGrp, 0, 0.23, 0.35), OSCURO);

                const parpadeo = (t % 3.6) < 0.13 ? 0.12 : 1.0;
                const ojoIzq = escalar(trasladar(cabezaGrp, -0.15, 0.25, 0.49), 1, parpadeo, 1);
                const ojoDer = escalar(trasladar(cabezaGrp,  0.15, 0.25, 0.49), 1, parpadeo, 1);
                dibujarParte(mallas.ojo, ojoIzq, CIAN, [0.22, 0.52, 0.68]);
                dibujarParte(mallas.ojo, ojoDer, CIAN, [0.22, 0.52, 0.68]);

                dibujarParte(mallas.antenaTallo, trasladar(cabezaGrp, 0, 0.76, 0), BLANCO);
                dibujarParte(mallas.antenaBola, trasladar(cabezaGrp, 0, 0.94, 0), VERDE, [0.09, 0.40, 0.20]);

                let hombroIzq = trasladar(raiz, -0.54, -0.12, 0.03);
                dibujarParte(mallas.hombro, hombroIzq, BLURPLE);
                let brazoSupIzq = rotarZ(hombroIzq, -0.34 - Math.sin(t * 2.4) * 0.05);
                brazoSupIzq = rotarX(brazoSupIzq, -0.14);
                dibujarParte(mallas.brazoSup, trasladar(brazoSupIzq, 0, -0.14, 0), BLANCO);

                let codoIzq = trasladar(brazoSupIzq, 0, -0.28, 0);
                dibujarParte(mallas.codo, codoIzq, GRIS_ART);
                let antebrazoIzq = rotarZ(codoIzq, 0.08);
                antebrazoIzq = rotarX(antebrazoIzq, -0.20);
                dibujarParte(mallas.antebrazo, trasladar(antebrazoIzq, 0, -0.14, 0), BLANCO);

                const munecaIzq = trasladar(antebrazoIzq, 0, -0.28, 0);
                dibujarMunonChibi(munecaIzq, -1, t, false, 0);

                const velSaludo = 6.2 + impulsoSaludo * 6.5;
                const ondaSaludo = Math.sin(t * velSaludo);

                let hombroDer = trasladar(raiz, 0.54, -0.09, 0.06);
                dibujarParte(mallas.hombro, hombroDer, BLURPLE);
                let brazoSupDer = rotarZ(hombroDer, 1.48 + ondaSaludo * 0.12);
                brazoSupDer = rotarX(brazoSupDer, -0.22);
                dibujarParte(mallas.brazoSup, trasladar(brazoSupDer, 0, -0.14, 0), BLANCO);

                let codoDer = trasladar(brazoSupDer, 0, -0.28, 0);
                dibujarParte(mallas.codo, codoDer, GRIS_ART);
                let antebrazoDer = rotarZ(codoDer, 0.85 + ondaSaludo * 0.30);
                antebrazoDer = rotarX(antebrazoDer, -0.12);
                dibujarParte(mallas.antebrazo, trasladar(antebrazoDer, 0, -0.14, 0), BLANCO);

                const munecaDer = trasladar(antebrazoDer, 0, -0.28, 0);
                dibujarMunonChibi(munecaDer, 1, t, true, velSaludo);

                requestAnimationFrame(render);
            }
            requestAnimationFrame(render);
        })();
    </script>
</body>
</html>