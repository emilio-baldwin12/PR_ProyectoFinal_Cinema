<%-- 
    Document   : registro
    Created on : 5 dic 2026, 5:22:03 p.m.
    Author     : luise
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="modelo.usuario" %>
<%
    // Si el usuario ya inició sesión, redirigir al panel principal
    usuario user = (usuario) session.getAttribute("usuarioLogueado");
    if (user != null) {
        response.sendRedirect("main.jsp");
        return;
    }

    // Capturar mensaje de error si el registro falla
    String error = request.getParameter("error");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cinema - Crear una cuenta</title>
    <!-- FontAwesome para íconos -->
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
            padding: 20px;
        }

        .contenedor-registro {
            width: 100%;
            max-width: 480px;
            background-color: #2b2d31;
            padding: 32px;
            border-radius: 8px;
            box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);
        }

        .encabezado-registro {
            text-align: center;
            margin-bottom: 20px;
        }

        .encabezado-registro h1 {
            color: #f2f3f5;
            font-size: 24px;
            font-weight: 700;
            margin-bottom: 8px;
        }

        .alerta-error {
            background-color: #da373c;
            color: #ffffff;
            padding: 10px 14px;
            border-radius: 4px;
            font-size: 13px;
            font-weight: 500;
            margin-bottom: 20px;
            text-align: center;
        }

        .fila-doble {
            display: flex;
            gap: 12px;
        }

        .grupo-campo {
            margin-bottom: 16px;
            flex: 1;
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
            font-size: 14px;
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

        .pie-registro {
            margin-top: 20px;
            font-size: 14px;
            color: #949ba4;
        }

        .pie-registro a {
            color: #00a8fc;
            text-decoration: none;
        }

        .pie-registro a:hover {
            text-decoration: underline;
        }
    </style>
</head>
<body>

    <div class="contenedor-registro">
        <div class="encabezado-registro">
            <h1>Crear una cuenta</h1>
        </div>

        <% if ("correo_duplicado".equals(error)) { %>
            <div class="alerta-error">
                <i class="fa-solid fa-circle-exclamation"></i>
                <span>Ese correo electrónico ya está registrado. Intenta iniciar sesión o usa otro.</span>
            </div>
        <% } else if ("texto_largo".equals(error)) { %>
            <div class="alerta-error">
                <i class="fa-solid fa-circle-exclamation"></i>
                <span>Uno de los datos ingresados excede la longitud máxima permitida.</span>
            </div>
        <% } else if ("campos_vacios".equals(error)) { %>
            <div class="alerta-error">
                <i class="fa-solid fa-circle-exclamation"></i>
                <span>Por favor completa todos los campos obligatorios.</span>
            </div>
        <% } else if ("bd_caida".equals(error)) { %>
            <div class="alerta-error">
                <i class="fa-solid fa-triangle-exclamation"></i>
                <span>No se pudo conectar con la base de datos. Inténtalo más tarde.</span>
            </div>
        <% } else if ("registro".equals(error)) { %>
            <div class="alerta-error">
                <i class="fa-solid fa-circle-exclamation"></i>
                <span>Ocurrió un error al registrar la cuenta. Inténtalo de nuevo.</span>
            </div>
        <% } %>

        <!-- Coneccion con elServlet Registro -->
        <form action="RegistroServlet" method="POST">
            
            <div class="fila-doble">
                <div class="grupo-campo">
                    <label for="nombre">Nombre</label>
                    <input type="text" id="nombre" name="nombre" required autocomplete="given-name">
                </div>

                <div class="grupo-campo">
                    <label for="apellido">Apellido</label>
                    <input type="text" id="apellido" name="apellido" required autocomplete="family-name">
                </div>
            </div>

            <div class="grupo-campo">
                <label for="correo">Correo Electrónico</label>
                <input type="email" id="correo" name="correo" required autocomplete="email">
            </div>

            <div class="grupo-campo">
                <label for="password">Contraseña</label>
                <input type="password" id="password" name="password" required autocomplete="new-password">
            </div>

            <div class="grupo-campo">
                <label for="telefono">Teléfono</label>
                <input type="tel" id="telefono" name="telefono" placeholder="Opcional" autocomplete="tel">
            </div>

            <!-- Campo oculto para tipo_usuario por defecto -->
            <input type="hidden" name="tipoUsuario" value="cliente">

            <button type="submit" class="boton-submit">Continuar</button>
        </form>

        <div class="pie-registro">
            <a href="login.jsp">¿Ya tienes una cuenta?</a>
        </div>
    </div>

</body>
</html>
