/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author luise
 */
public class descarga{
    private int id;
    private int idUsuario;
    private int idPelicula;
    private String estado;

    public descarga(){
    }

    public descarga(int idUsuario,int idPelicula,String estado) {
        this.idUsuario=idUsuario;
        this.idPelicula=idPelicula;
        this.estado=estado;
    }

    public descarga(int id,int idUsuario,int idPelicula,String estado) {
        this.id =id;
        this.idUsuario=idUsuario;
        this.idPelicula=idPelicula;
        this.estado=estado;
    }

    public int getid(){
        return id;
    }

    public void setid(int id){
        this.id=id;
    }

    public int getidUsuario(){
        return idUsuario;
    }

    public void setidUsuario(int idUsuario){
        this.idUsuario=idUsuario;
    }

    public int getidPelicula(){
        return idPelicula;
    }

    public void setidPelicula(int idPelicula){
        this.idPelicula=idPelicula;
    }

    public String getestado(){
        return estado;
    }

    public void setestado(String estado){
        this.estado=estado;
    }
}
