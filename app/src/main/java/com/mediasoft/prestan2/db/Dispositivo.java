package com.mediasoft.prestan2.db;

/**
 * Created by Ezequiel on 12/15/2014.
 */
public class Dispositivo {

    private String id;
    private String nombre;
    private String direccion;

    public Dispositivo(String nombre, String direccion){

        this.nombre = nombre;
        this.direccion = direccion;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
}
