/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author luise
 */
public class pelicula{
    private int id;
    private String titulo;
    private String descripcion;
    private String genero;
    private int duracion;
    private String urlVideo;
    private String urlDescarga;
    private double tamanoGb;

    public pelicula(){
    }

    public pelicula(String titulo,String descripcion,String genero,int duracion,String urlVideo,String urlDescarga,double tamanoGb){
        this.titulo=titulo;
        this.descripcion=descripcion;
        this.genero=genero;
        this.duracion=duracion;
        this.urlVideo=urlVideo;
        this.urlDescarga=urlDescarga;
        this.tamanoGb=tamanoGb;
    }

    public pelicula(int id,String titulo,String descripcion,String genero,int duracion,String urlVideo,String urlDescarga,double tamanoGb){
        this.id=id;
        this.titulo=titulo;
        this.descripcion=descripcion;
        this.genero=genero;
        this.duracion=duracion;
        this.urlVideo=urlVideo;
        this.urlDescarga=urlDescarga;
        this.tamanoGb=tamanoGb;
    }

    public int getid(){
        return id;
    }

    public void setid(int id){
        this.id=id;
    }

    public String gettitulo(){
        return titulo;
    }

    public void settitulo(String titulo){
        this.titulo=titulo;
    }

    public String getdescripcion(){
        return descripcion;
    }

    public void setdescripcion(String descripcion){
        this.descripcion=descripcion;
    }

    public String getgenero(){
        return genero;
    }

    public void setgenero(String genero){
        this.genero=genero;
    }

    public int getduracion(){
        return duracion;
    }

    public void setduracion(int duracion){
        this.duracion=duracion;
    }

    public String geturlVideo(){
        return urlVideo;
    }

    public void seturlVideo(String urlVideo){
        this.urlVideo=urlVideo;
    }

    public String geturlDescarga(){
        return urlDescarga;
    }

    public void seturlDescarga(String urlDescarga){
        this.urlDescarga=urlDescarga;
    }

    public double gettamanoGb(){
        return tamanoGb;
    }

    public void settamanoGb(double tamanoGb){
        this.tamanoGb=tamanoGb;
    }
}

