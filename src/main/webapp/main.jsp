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

        /* Contenedor apilado de botones verdes en la esquina inferior derecha */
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

        /* Estilos para los Modales */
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

        /* Grilla de Películas */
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

        <!-- Menú Lateral Secundario -->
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

            <!-- Pestaña: Descargas -->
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

            <!-- Botones Verdes Apilados -->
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

        <!-- Panel Lateral Derecho -->
        <aside class="panel-amigos-activos">
            <h3>Amigos Activos</h3>
            <p class="lista-activos-vacia">No hay amigos activos en este momento.</p>
        </aside>

    </div>

    <!-- Modal para Crear Sala -->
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

    <!-- Modal para Unirse a Sala -->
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
    </script>
</body>
</html>