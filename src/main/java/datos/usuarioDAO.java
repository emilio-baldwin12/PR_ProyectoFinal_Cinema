/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;

/**
 *
 * @author luise
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.usuario;
public class usuarioDAO{
    private static final String SQL_INSERT="INSERT INTO usuarios (nombre, apellido, correo, password, telefono, tipousuario) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_SELECT_LOGIN="SELECT * FROM usuarios WHERE correo = ? AND password = ?";

    public int registrar(usuario u){
        Connection conn=null;
        PreparedStatement ps=null;
        int rows=0;
        try{
            conn=conexion.getConnection();
            ps=conn.prepareStatement(SQL_INSERT);
            ps.setString(1,u.getnombre());
            ps.setString(2,u.getapellido());
            ps.setString(3,u.getcorreo());
            ps.setString(4,u.getpassword());
            ps.setString(5,u.gettelefono());
            ps.setString(6,u.gettipousuario());
            rows=ps.executeUpdate();
        }catch(SQLException ex){
            ex.printStackTrace(System.out);
        }finally{
            conexion.close(ps);
            conexion.close(conn);
        }
        return rows;
    }

    public usuario validar(String correo,String pass){
        Connection conn=null;
        PreparedStatement ps=null;
        ResultSet rs=null;
        usuario user=null;
        try{
            conn=conexion.getConnection();
            ps=conn.prepareStatement(SQL_SELECT_LOGIN);
            ps.setString(1,correo);
            ps.setString(2,pass);
            rs=ps.executeQuery();
            if(rs.next()){
                user=new usuario(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("correo"),
                    rs.getString("password"),
                    rs.getString("telefono"),
                    rs.getString("tipousuario")
                );
            }
        }catch(SQLException e){
            e.printStackTrace(System.out);
        }finally{
            conexion.close(rs);
            conexion.close(ps);
            conexion.close(conn);
        }
        return user;
    }
}