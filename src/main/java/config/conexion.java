/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.apache.commons.dbcp2.BasicDataSource;
/**
 *
 * @author luise
 */
public class conexion {
    private static final String user="postgres";
    private static final String pswd="1234";
    private static final String bd="Cinema"; 
    private static final String server="jdbc:postgresql://localhost:5432/" + bd;
    private static final String driver="org.postgresql.Driver";

    private static BasicDataSource ds;

    public static DataSource getDataSource() {
        if (ds == null || ds.isClosed()) {
            ds = new BasicDataSource();
            ds.setUrl(red.ConfiguracionRed.get("db.url", "jdbc:postgresql://localhost:5432/Cinema"));
            ds.setUsername(red.ConfiguracionRed.get("db.usuario", "postgres"));
            ds.setPassword(red.ConfiguracionRed.get("db.password", ""));
            ds.setDriverClassName(driver);
            
            ds.setInitialSize(5);      
            ds.setMaxTotal(50);       
            ds.setMaxIdle(10);        
            ds.setMinIdle(2);         
        }
        return ds;
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    public static void close(ResultSet rs) {
        try {
            if (rs != null) rs.close();
        } catch (SQLException ex) {
            ex.printStackTrace(System.out);
        }
    }

    public static void close(PreparedStatement ps) {
        try {
            if (ps != null) ps.close();
        } catch (SQLException ex) {
            ex.printStackTrace(System.out);
        }
    }

    public static void close(Connection conn) {
        try {
            if (conn != null) conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace(System.out);
        }
    }
}