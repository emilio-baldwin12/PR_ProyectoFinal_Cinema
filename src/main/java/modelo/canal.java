/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author luise
 */
public class canal {
    private int id;
    private int idSala;
    private String nombre;
    private String tipo;

    public canal(){
    }

    public canal(int idSala,String nombre,String tipo){
        this.idSala=idSala;
        this.nombre=nombre;
        this.tipo=tipo;
    }

    public canal(int id,int idSala,String nombre,String tipo){
        this.id=id;
        this.idSala=idSala;
        this.nombre=nombre;
        this.tipo=tipo;
    }

    public int getid(){
        return id;
    }

    public void setid(int id){
        this.id=id;
    }

    public int getidSala(){
        return idSala;
    }

    public void setidSala(int idSala){
        this.idSala=idSala;
    }

    public String getnombre(){
        return nombre;
    }

    public void setnombre(String nombre){
        this.nombre=nombre;
    }
    public String gettipo(){
        return tipo;
    }

    public void settipo(String tipo){
        this.tipo=tipo;
    }
}
