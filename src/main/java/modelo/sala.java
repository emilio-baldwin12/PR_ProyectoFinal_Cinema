/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author luise
 */
public class sala {
    private int id;
    private String nombre;
    private String descripcion;
    private int idCreador;
    private String codigoInvitacion;

    public sala(){
    }

    public sala(String nombre,String descripcion,int idCreador,String codigoInvitacion){
        this.nombre=nombre;
        this.descripcion=descripcion;
        this.idCreador=idCreador;
        this.codigoInvitacion=codigoInvitacion;
    }

    public sala(int id,String nombre,String descripcion,int idCreador,String codigoInvitacion){
        this.id=id;
        this.nombre=nombre;
        this.descripcion=descripcion;
        this.idCreador=idCreador;
        this.codigoInvitacion=codigoInvitacion;
    }
    public int getid(){
        return id;
    }

    public void setid(int id){
        this.id=id;
    }

    public String getnombre(){
        return nombre;
    }

    public void setnombre(String nombre){
        this.nombre=nombre;
    }

    public String getdescripcion(){
        return descripcion;
    }

    public void setdescripcion(String descripcion){
        this.descripcion=descripcion;
    }

    public int getidCreador(){
        return idCreador;
    }

    public void setidCreador(int idCreador){
        this.idCreador=idCreador;
    }

    public String getcodigoInvitacion(){
        return codigoInvitacion;
    }

    public void setcodigoInvitacion(String codigoInvitacion){
        this.codigoInvitacion=codigoInvitacion;
    }
}