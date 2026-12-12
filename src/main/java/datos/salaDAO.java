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
import modelo.sala;
/**
 *
 * @author luise
 */
public class salaDAO {
    private static final String SQL_INSERT = "INSERT INTO sala (nombre, descripcion, id_creador, codigo_invitacion) VALUES (?, ?, ?, ?) RETURNING id";
    private static final String SQL_INSERT_MIEMBRO = "INSERT INTO sala_miembro (id_sala, id_usuario, rol_en_sala) VALUES (?, ?, ?) ON CONFLICT (id_sala, id_usuario) DO NOTHING";
    private static final String SQL_INSERT_CANAL_DEFAULT = "INSERT INTO canal (id_sala, nombre, tipo) VALUES (?, ?, ?)";
    private static final String SQL_SELECT_USUARIO = "SELECT s.* FROM sala s INNER JOIN sala_miembro sm ON s.id = sm.id_sala WHERE sm.id_usuario = ? ORDER BY s.id DESC";
    private static final String SQL_SELECT_CODIGO = "SELECT * FROM sala WHERE codigo_invitacion = ?";
    private static final String SQL_SELECT_ID = "SELECT * FROM sala WHERE id = ?";
    private static final String SQL_DELETE ="DELETE FROM sala WHERE id = ? AND id_creador = ?";

    public boolean crearSala(sala s) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        PreparedStatement psMiembro = null;
        PreparedStatement psCanal = null;
        ResultSet rs = null;

        try {
            conn = conexion.getConnection();
            conn.setAutoCommit(false);
            
            ps = conn.prepareStatement(SQL_INSERT);
            ps.setString(1, s.getnombre());
            ps.setString(2, s.getdescripcion());
            ps.setInt(3, s.getidCreador());
            ps.setString(4, s.getcodigoInvitacion());
            rs = ps.executeQuery();
            if (!rs.next()){
                throw new SQLException("No se pudo obtener el ID de la sala creada");
            }
            int idSalaGenerada = rs.getInt("id");
            //Asignar al creador como miembro OWNER
            psMiembro = conn.prepareStatement(SQL_INSERT_MIEMBRO);
            psMiembro.setInt(1, idSalaGenerada);
            psMiembro.setInt(2, s.getidCreador());
            psMiembro.setString(3, "OWNER");
            psMiembro.executeUpdate();

            psCanal = conn.prepareStatement(SQL_INSERT_CANAL_DEFAULT);
            psCanal.setInt(1, idSalaGenerada);
            psCanal.setString(2, "general");
            psCanal.setString(3, "TEXTO");
            psCanal.addBatch();

            psCanal.setInt(1, idSalaGenerada);
            psCanal.setString(2, "sala-de-cine");
            psCanal.setString(3, "CINE");
            psCanal.addBatch();
            psCanal.executeBatch();

            conn.commit();
            System.out.println("[BDR-TX] Sala " + idSalaGenerada + " creada con commit exitoso.");
            return true;

        } catch (SQLException ex) {
            if (conn != null) {
                try{
                    conn.rollback();
                    System.err.println("[BDR-TX] Rollback ejecutado en crearSala: " + ex.getMessage());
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
            conexion.close(rs);
            conexion.close(psCanal);
            conexion.close(psMiembro);
            conexion.close(ps);
            conexion.close(conn);
        }
    }


    public List<sala> listarPorUsuario(int idUsuario) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<sala> lista = new ArrayList<>();

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_SELECT_USUARIO);
            ps.setInt(1, idUsuario);
            rs = ps.executeQuery();

            while (rs.next()) {
                sala s = new sala(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getInt("id_creador"),
                    rs.getString("codigo_invitacion")
                );
                lista.add(s);
            }
        }catch (SQLException ex) {
            System.err.println("[BD-ERROR] listarPorUsuario SQLState=" + ex.getSQLState() + " | " + ex.getMessage());
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return lista;
    }

    public sala obtenerPorCodigo(String codigo) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        sala s = null;

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_SELECT_CODIGO);
            ps.setString(1, codigo);
            rs = ps.executeQuery();

            if (rs.next()) {
                s = new sala(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getInt("id_creador"),
                    rs.getString("codigo_invitacion")
                );
            }
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return s;
    }

    public boolean agregarMiembro(int idSala, int idUsuario, String rol) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_INSERT_MIEMBRO);
            ps.setInt(1, idSala);
            ps.setInt(2, idUsuario);
            ps.setString(3, rol);
            ps.executeUpdate();
            return true;
        } finally {
            conexion.close(ps);
            conexion.close(conn);
        }
    }
    
    public boolean registrarDescarga(int idUsuario, int idPelicula) throws SQLException {
    String sqlCheck = "SELECT id FROM pelicula WHERE id = ?";
    String sqlInsert = "INSERT INTO descarga (id_usuario, id_pelicula, estado) VALUES (?, ?, 'COMPLETADA')";
    Connection conn = null;

    try {
        conn = conexion.getConnection();
        conn.setAutoCommit(false);

        try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
            psCheck.setInt(1, idPelicula);
            try (ResultSet rs = psCheck.executeQuery()) {
                if (!rs.next()) {
                    conn.rollback();
                    return false;
                }
            }
        }

        try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
            psInsert.setInt(1, idUsuario);
            psInsert.setInt(2, idPelicula);
            psInsert.executeUpdate();
        }

        conn.commit(); 
        return true;
    } catch (SQLException e) {
        if (conn != null) {
            try {
                conn.rollback();//Revierte todo si falla el INSERT
            } catch (SQLException exRollback) {
                System.err.println("[BD-ROLLBACK] Error al revertir descarga: " + exRollback.getMessage());
            }
        }
        throw e;//Propaga al Servlet para clasificar SQLState
    } finally {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {}
            conexion.close(conn);
        }
    }
}
    public boolean eliminarSala(int idSala, int idCreador) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_DELETE);
            ps.setInt(1, idSala);
            ps.setInt(2, idCreador);

            return ps.executeUpdate() > 0;
        } finally {
            conexion.close(ps);
            conexion.close(conn);
        }
    }
    
}

