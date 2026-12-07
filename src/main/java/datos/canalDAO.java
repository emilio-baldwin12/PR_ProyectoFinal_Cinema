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
    private static final String DELETE = "DELETE FROM canal WHERE id = ?";
    
    public boolean insertar(canal c) {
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
        } catch (SQLException ex) {
            ex.printStackTrace(System.out);
        } finally {
            conexion.close(ps);
            conexion.close(conn);
        }
        return rows > 0;
    }


    public List<canal> listarPorSala(int idSala) {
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
        } catch (SQLException ex) {
            ex.printStackTrace(System.out);
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return lista;
    }
    
    public canal obtenerPorId(int id) {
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
        } catch (SQLException ex) {
            ex.printStackTrace(System.out);
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return c;
    }
    
    public boolean eliminar(int id) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(DELETE);
            ps.setInt(1, id);
            rows = ps.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace(System.out);
        } finally {
            conexion.close(ps);
            conexion.close(conn);
        }
        return rows > 0;
    }
}
