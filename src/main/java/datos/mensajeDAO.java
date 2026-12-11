/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;
import config.conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.mensaje;
/**
 *
 * @author luise
 */
public class mensajeDAO {
    private static final String SQL_CANAL_TEXTO ="SELECT id FROM canal WHERE id_sala = ? ORDER BY CASE WHEN tipo = 'TEXTO' THEN 0 ELSE 1 END, id ASC LIMIT 1";
    private static final String SQL_INSERT ="INSERT INTO mensaje (id_canal, id_usuario, contenido) VALUES (?, ?, ?)";
    private static final String SQL_HISTORIAL_SALA ="SELECT u.nombre, m.contenido " +
                                                    "FROM mensaje m " +
                                                    "INNER JOIN canal c ON m.id_canal = c.id " +
                                                    "INNER JOIN usuario u ON m.id_usuario = u.id " +
                                                    "WHERE c.id_sala = ? ORDER BY m.id ASC LIMIT 100";

    public int obtenerIdCanalTexto(int idSala) throws SQLException {
        try (Connection conn = conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_CANAL_TEXTO)) {
            ps.setInt(1, idSala);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        return -1;
    }

    public boolean guardarMensaje(mensaje m) throws SQLException {
        return guardarMensaje(m.getidCanal(), m.getidUsuario(), m.getcontenido());
    }

    public boolean guardarMensaje(int idCanal, int idUsuario, String contenido) throws SQLException {
        try (Connection conn = conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setInt(1, idCanal);
            ps.setInt(2, idUsuario);
            ps.setString(3, contenido);
            return ps.executeUpdate() > 0;
        }
    }

    public List<String[]> listarPorSala(int idSala) {
        List<String[]> historial = new ArrayList<>();
        try (Connection conn = conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_HISTORIAL_SALA)) {
            ps.setInt(1, idSala);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    historial.add(new String[]{
                        rs.getString("nombre"),
                        rs.getString("contenido")
                    });
                }
            }
        } catch (SQLException ex) {
            System.err.println("[BD-ERROR] listarPorSala mensajeDAO SQLState=" + ex.getSQLState() + " | " + ex.getMessage());
        }
        return historial;
    }
}