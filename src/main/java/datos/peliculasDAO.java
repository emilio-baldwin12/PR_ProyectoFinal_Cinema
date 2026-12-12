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
import modelo.pelicula;

/**
 *
 * @author luise
 */
public class peliculasDAO {

    private static final String SQL_SELECT_ALL = "SELECT * FROM pelicula ORDER BY id DESC";
    private static final String SQL_SELECT_ID = "SELECT * FROM pelicula WHERE id = ?";
    private static final String SQL_INSERT = "INSERT INTO pelicula (titulo, descripcion, genero, duracion_minutos, url_video, url_descarga, tamano_gb) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_DESCARGA = "INSERT INTO descarga (id_usuario, id_pelicula, estado) VALUES (?, ?, ?)";
    private static final String SQL_HISTORIAL_DESCARGAS = "SELECT d.id, p.titulo, p.genero, p.tamano_gb, d.estado " +
                                                          "FROM descarga d " +
                                                          "JOIN pelicula p ON d.id_pelicula = p.id " +
                                                          "WHERE d.id_usuario = ? ORDER BY d.id DESC";

    public List<pelicula> listarTodas() throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<pelicula> lista = new ArrayList<>();

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_SELECT_ALL);
            rs = ps.executeQuery();

            while (rs.next()) {
                pelicula p = new pelicula(
                    rs.getInt("id"),
                    rs.getString("titulo"),
                    rs.getString("descripcion"),
                    rs.getString("genero"),
                    rs.getInt("duracion_minutos"),
                    rs.getString("url_video"),
                    rs.getString("url_descarga"),
                    rs.getDouble("tamano_gb")
                );
                lista.add(p);
            }
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return lista;
    }

    public pelicula obtenerPorId(int id) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        pelicula p = null;

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_SELECT_ID);
            ps.setInt(1, id);
            rs = ps.executeQuery();

            if (rs.next()) {
                p = new pelicula(
                    rs.getInt("id"),
                    rs.getString("titulo"),
                    rs.getString("descripcion"),
                    rs.getString("genero"),
                    rs.getInt("duracion_minutos"),
                    rs.getString("url_video"),
                    rs.getString("url_descarga"),
                    rs.getDouble("tamano_gb")
                );
            }
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return p;
    }

    public boolean insertar(pelicula p) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_INSERT);
            ps.setString(1, p.gettitulo());
            ps.setString(2, p.getdescripcion());
            ps.setString(3, p.getgenero());
            ps.setInt(4, p.getduracion());
            ps.setString(5, p.geturlVideo());
            ps.setString(6, p.geturlDescarga());
            ps.setDouble(7, p.gettamanoGb());

            rows = ps.executeUpdate();
        } finally {
            conexion.close(ps);
            conexion.close(conn);
        }
        return rows > 0;
    }

    public boolean registrarDescarga(int idUsuario, int idPelicula, String estado) throws SQLException {
        Connection conn = null;
        PreparedStatement psCheck = null;
        PreparedStatement psInsert = null;
        ResultSet rs = null;
        int rows = 0;

        try {
            conn = conexion.getConnection();
            conn.setAutoCommit(false);

            psCheck = conn.prepareStatement(SQL_SELECT_ID);
            psCheck.setInt(1, idPelicula);
            rs = psCheck.executeQuery();

            if (!rs.next()) {
                conn.rollback();
                return false;
            }

            psInsert = conn.prepareStatement(SQL_INSERT_DESCARGA);
            psInsert.setInt(1, idUsuario);
            psInsert.setInt(2, idPelicula);
            psInsert.setString(3, (estado != null && !estado.trim().isEmpty()) ? estado.trim() : "COMPLETADA");
            rows = psInsert.executeUpdate();

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rbEx) {
                    System.err.println("[BDR-TX] Error en rollback de descarga: " + rbEx.getMessage());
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
            conexion.close(psInsert);
            conexion.close(psCheck);
            conexion.close(conn);
        }
        return rows > 0;
    }
    public List<String[]> listarDescargasPorUsuario(int idUsuario) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<String[]> historial = new ArrayList<>();

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_HISTORIAL_DESCARGAS);
            ps.setInt(1, idUsuario);
            rs = ps.executeQuery();

            while (rs.next()) {
                historial.add(new String[]{
                    String.valueOf(rs.getInt("id")),
                    rs.getString("titulo"),
                    rs.getString("genero"),
                    String.valueOf(rs.getDouble("tamano_gb")),
                    rs.getString("estado")
                });
            }
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return historial;
    }
}