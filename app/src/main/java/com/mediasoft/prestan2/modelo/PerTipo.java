package com.mediasoft.prestan2.modelo;

public class PerTipo {

    private int idRemote;
    private String emp;
    private int tipo;
    private int estado;
    private String nombre;
    private int gps;

    public PerTipo() {}

    public PerTipo(int idRemote, String emp, int tipo, int estado) {
        this.idRemote = idRemote;
        this.emp = emp;
        this.tipo = tipo;
        this.estado = estado;
    }

    public int getIdRemote() {
        return idRemote;
    }

    public void setIdRemote(int idRemote) {
        this.idRemote = idRemote;
    }

    public String getEmp() {
        return emp;
    }

    public void setEmp(String emp) {
        this.emp = emp;
    }

    public int getTipo() {
        return tipo;
    }

    public void setTipo(int tipo) {
        this.tipo = tipo;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getGps() {
        return gps;
    }

    public void setGps(int gps) {
        this.gps = gps;
    }
}
