<%-- 
    Document   : login
    Created on : 5 dic 2026, 10:09:30 a.m.
    Author     : luise
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="modelo.usuario" %>
<%
    // Si el usuario ya está logueado, redirigir directamente al main.jsp
    usuario user = (usuario) session.getAttribute("usuarioLogueado");
    if (user != null) {
        response.sendRedirect("main.jsp");
        return;
    }
    // Capturar posibles mensajes de error o estado desde los Servlets
    String error = request.getParameter("error");
    String registro = request.getParameter("registro");
    String logout = request.getParameter("logout");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cinema - Iniciar Sesión</title>
    <!--FontAwesome-->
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
            align-items: center;
            justify-content: center;
            min-height: 100vh;
            background-image: radial-gradient(circle at center, #2b2d31 0%, #1e1f22 100%);
        }

        .contenedor-login {
            width: 100%;
            max-width: 480px;
            background-color: #2b2d31;
            padding: 32px;
            border-radius: 8px;
            box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);
        }

        .encabezado-login {
            text-align: center;
            margin-bottom: 24px;
        }

        .encabezado-login h1 {
            color: #f2f3f5;
            font-size: 24px;
            font-weight: 700;
            margin-bottom: 8px;
        }

        .encabezado-login p {
            color: #949ba4;
            font-size: 14px;
        }

        .alerta {
            padding: 10px 14px;
            border-radius: 4px;
            font-size: 13px;
            font-weight: 500;
            margin-bottom: 20px;
            text-align: center;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
        }

        .alerta-error {
            background-color: #da373c;
            color: #ffffff;
        }

        .alerta-exito {
            background-color: #23a55a;
            color: #ffffff;
        }

        .grupo-campo {
            margin-bottom: 20px;
        }

        .grupo-campo label {
            display: block;
            color: #b5bac1;
            font-size: 12px;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            margin-bottom: 8px;
        }

        .grupo-campo input {
            width: 100%;
            padding: 10px 12px;
            background-color: #1e1f22;
            border: 1px solid #1e1f22;
            border-radius: 4px;
            color: #dbdee1;
            font-size: 15px;
            outline: none;
            transition: border-color 0.2s;
        }

        .grupo-campo input:focus {
            border-color: #5865f2;
        }

        .boton-submit {
            width: 100%;
            padding: 12px;
            background-color: #5865f2;
            color: #ffffff;
            border: none;
            border-radius: 4px;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            transition: background-color 0.2s ease;
            margin-top: 8px;
        }

        .boton-submit:hover {
            background-color: #4752c4;
        }

        .pie-login {
            margin-top: 20px;
            font-size: 14px;
            color: #949ba4;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .pie-login a {
            color: #00a8fc;
            text-decoration: none;
        }

        .pie-login a:hover {
            text-decoration: underline;
        }

        .badge-tls {
            font-size: 12px;
            color: #23a55a;
            display: inline-flex;
            align-items: center;
            gap: 5px;
        }
    </style>
</head>
<body>

    <div class="contenedor-login">
        <div class="encabezado-login">
            <h1>¡Hola de nuevo!</h1>
            <p>Estamos muy entusiasmados de verte otra vez</p>
        </div>

        <% if ("credenciales".equals(error)) { %>
            <div class="alerta alerta-error">
                <i class="fa-solid fa-circle-exclamation"></i>
                <span>Correo o contraseña incorrectos. Por favor intenta de nuevo.</span>
            </div>
        <% } else if ("no_session".equals(error)) { %>
            <div class="alerta alerta-error">
                <i class="fa-solid fa-lock"></i>
                <span>Debes iniciar sesión para acceder a esta página.</span>
            </div>
        <% } else if ("ssl_error".equals(error)) { %>
            <div class="alerta alerta-error">
                <i class="fa-solid fa-shield-halved"></i>
                <span>No se pudo establecer el túnel seguro SSL/TLS con el servidor de autenticación.</span>
            </div>
        <% } else if ("bd_caida".equals(error)) { %>
            <div class="alerta alerta-error">
                <i class="fa-solid fa-triangle-exclamation"></i>
                <span>No se pudo conectar con la base de datos. Inténtalo más tarde.</span>
            </div>
        <% } else if ("true".equals(logout)) { %>
            <div class="alerta alerta-exito">
                <i class="fa-solid fa-circle-check"></i>
                <span>Has cerrado sesión correctamente.</span>
            </div>
        <% } %>
        
        

        <!-- Formulario apuntando a LoginServlet (autenticación cifrada por SSLSocket) -->
        <form action="LoginServlet" method="POST">
            <div class="grupo-campo">
                <label for="correo">Correo Electrónico</label>
                <input type="email" id="correo" name="correo" required autocomplete="email">
            </div>

            <div class="grupo-campo">
                <label for="password">Contraseña</label>
                <input type="password" id="password" name="password" required autocomplete="current-password">
            </div>

            <button type="submit" class="boton-submit">Iniciar Sesión</button>
        </form>

        <div class="pie-login">
            <span>¿Necesitas una cuenta? <a href="registro.jsp">Registrarse</a></span>
            <span class="badge-tls" title="Credenciales cifradas mediante TLSv1.3 en puerto 8443">
                <i class="fa-solid fa-shield-halved"></i> SSL/TLS
            </span>
        </div>
    </div>

</body>
</html>