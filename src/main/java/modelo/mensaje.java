/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author luise
 */
public class mensaje {
    private int id;
    private int idCanal;
    private int idUsuario;
    private String contenido;

    public mensaje() {
    }

    public mensaje(int idCanal, int idUsuario, String contenido) {
        this.idCanal = idCanal;
        this.idUsuario = idUsuario;
        this.contenido = contenido;
    }

    public mensaje(int id, int idCanal, int idUsuario, String contenido) {
        this.id = id;
        this.idCanal = idCanal;
        this.idUsuario = idUsuario;
        this.contenido = contenido;
    }

    public int getid() {
        return id;
    }

    public void setid(int id) {
        this.id = id;
    }

    public int getidCanal() {
        return idCanal;
    }

    public void setidCanal(int idCanal) {
        this.idCanal = idCanal;
    }

    public int getidUsuario() {
        return idUsuario;
    }

    public void setidUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getcontenido() {
        return contenido;
    }

    public void setcontenido(String contenido) {
        this.contenido = contenido;
    }
}
}
