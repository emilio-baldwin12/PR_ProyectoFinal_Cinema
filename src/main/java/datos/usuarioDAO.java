/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;

/**
 *
 * @author luise
 */
import config.conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.usuario;
import org.mindrot.jbcrypt.BCrypt;
public class usuarioDAO{
    private static final String SQL_INSERT = "INSERT INTO usuario (nombre, apellido, correo, password, telefono, tipo_usuario) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_SELECT_BY_EMAIL = "SELECT * FROM usuario WHERE correo = ?";

    public int registrar(usuario u) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;
        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_INSERT);
            String passwordHasheada = BCrypt.hashpw(u.getpassword(), BCrypt.gensalt());

            ps.setString(1, u.getnombre());
            ps.setString(2, u.getapellido());
            ps.setString(3, u.getcorreo());
            ps.setString(4, passwordHasheada);
            ps.setString(5, u.gettelefono());
            ps.setString(6, u.gettipousuario());

            rows = ps.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace(System.out);
        } finally {
            conexion.close(ps);
            conexion.close(conn);
        }
        return rows;
    }
    public usuario validar(String correo, String pass) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        usuario user = null;

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_SELECT_BY_EMAIL);
            ps.setString(1, correo);
            rs = ps.executeQuery();

            if (rs.next()) {
                String passwordHashBD = rs.getString("password");

                if (passwordHashBD != null && passwordHashBD.startsWith("$2")) {
                    if (BCrypt.checkpw(pass, passwordHashBD)) {
                        user = new usuario(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getString("correo"),
                            passwordHashBD,
                            rs.getString("telefono"),
                            rs.getString("tipo_usuario")
                        );
                    }
                } else {
                    System.err.println("Advertencia: El usuario tiene una contraseña sin formato BCrypt válido.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace(System.out);
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return user;
    }
}
