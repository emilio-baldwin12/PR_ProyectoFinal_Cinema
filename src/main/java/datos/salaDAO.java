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
    private static final String SQL_INSERT="INSERT INTO sala (nombre, descripcion, id_creador, codigo_invitacion) VALUES (?, ?, ?, ?) RETURNING id";
    private static final String SQL_INSERT_MIEMBRO="INSERT INTO sala_miembro (id_sala, id_usuario, rol_en_sala) VALUES (?, ?, ?)";
    private static final String SQL_SELECT_BY_USUARIO="SELECT s.* FROM sala s INNER JOIN sala_miembro sm ON s.id = sm.id_sala WHERE sm.id_usuario = ?";
    private static final String SQL_SELECT_BY_CODIGO="SELECT * FROM sala WHERE codigo_invitacion = ?";

    public boolean crearSala(sala s) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_INSERT);
            ps.setString(1, s.getnombre());
            ps.setString(2, s.getdescripcion());
            ps.setInt(3, s.getidCreador());
            ps.setString(4, s.getcodigoInvitacion());

            rs = ps.executeQuery();
            if (rs.next()) {
                int idSalaGenerada = rs.getInt("id");

                // Asignar al creador como miembro OWNER
                PreparedStatement psMiembro = conn.prepareStatement(SQL_INSERT_MIEMBRO);
                psMiembro.setInt(1, idSalaGenerada);
                psMiembro.setInt(2, s.getidCreador());
                psMiembro.setString(3, "OWNER");
                psMiembro.executeUpdate();
                conexion.close(psMiembro);
                return true;
            }
        } catch (SQLException ex) {
            ex.printStackTrace(System.out);
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return false;
    }


    public List<sala> listarPorUsuario(int idUsuario) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<sala> lista = new ArrayList<>();

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_SELECT_BY_USUARIO);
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
        } catch (SQLException ex) {
            ex.printStackTrace(System.out);
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return lista;
    }

    public sala obtenerPorCodigo(String codigo) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        sala s = null;

        try {
            conn = conexion.getConnection();
            ps = conn.prepareStatement(SQL_SELECT_BY_CODIGO);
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
        } catch (SQLException ex) {
            ex.printStackTrace(System.out);
        } finally {
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return s;
    }
}

