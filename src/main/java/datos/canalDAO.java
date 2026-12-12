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
import modelo.canal;

/**
 *
 * @author luise
 */
public class canalDAO {

    private static final String INSERT = "INSERT INTO canal (id_sala, nombre, tipo) VALUES (?, ?, ?)";
    private static final String SELECT_SALA = "SELECT * FROM canal WHERE id_sala = ? ORDER BY id ASC";
    private static final String SELECT_ID = "SELECT * FROM canal WHERE id = ?";
    private static final String DELETE_MENSAJES = "DELETE FROM mensaje WHERE id_canal = ?";
    private static final String DELETE_LLAMADAS = "DELETE FROM llamada WHERE id_canal = ?";
    private static final String DELETE = "DELETE FROM canal WHERE id = ?";

    public boolean insertar(canal c) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(INSERT);
            ps.setInt(1, c.getidSala());
            ps.setString(2, c.getnombre());
            ps.setString(3, c.gettipo());

            rows = ps.executeUpdate();
        } finally {
            conexion.close(ps);
            conexion.close(conn);
        }
        return rows > 0;
    }

    public List<canal> listarPorSala(int idSala) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<canal> lista = new ArrayList<>();

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SELECT_SALA);
            ps.setInt(1, idSala);
            rs = ps.executeQuery();

            while (rs.next()) {
                canal c = new canal(
                    rs.getInt("id"),
                    rs.getInt("id_sala"),
                    rs.getString("nombre"),
                    rs.getString("tipo")
                );
                lista.add(c);
            }
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return lista;
    }

    public canal obtenerPorId(int id) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        canal c = null;

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SELECT_ID);
            ps.setInt(1, id);
            rs = ps.executeQuery();

            if (rs.next()) {
                c = new canal(
                    rs.getInt("id"),
                    rs.getInt("id_sala"),
                    rs.getString("nombre"),
                    rs.getString("tipo")
                );
            }
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return c;
    }

    public boolean eliminar(int id) throws SQLException {
        Connection conn = null;
        PreparedStatement psMsg = null;
        PreparedStatement psLlamada = null;
        PreparedStatement psCanal = null;
        int rows = 0;

        try {
            conn = conexion.getConnection();
            conn.setAutoCommit(false); // Inicia transacción ACID

            psMsg = conn.prepareStatement(DELETE_MENSAJES);
            psMsg.setInt(1, id);
            psMsg.executeUpdate();

            psLlamada = conn.prepareStatement(DELETE_LLAMADAS);
            psLlamada.setInt(1, id);
            psLlamada.executeUpdate();

            psCanal = conn.prepareStatement(DELETE);
            psCanal.setInt(1, id);
            rows = psCanal.executeUpdate();

            conn.commit(); // Confirma borrado de mensajes, llamadas y canal
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("[BDR-TX] Rollback al eliminar canal " + id + ": " + ex.getMessage());
                } catch (SQLException rbEx) {
                    System.err.println("[BDR-TX] Error en rollback: " + rbEx.getMessage());
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {}
            }
            conexion.close(psCanal);
            conexion.close(psLlamada);
            conexion.close(psMsg);
            conexion.close(conn);
        }
        return rows > 0;
    }
}