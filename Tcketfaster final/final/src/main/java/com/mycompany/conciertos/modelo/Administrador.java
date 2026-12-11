package com.mycompany.conciertos.modelo;

public class Administrador extends Persona {
    private String numeroTrabajador;

    public Administrador(int id, String nombre, String numeroTrabajador, String contrasenaHash) {
        super(id, nombre, contrasenaHash);
        this.numeroTrabajador = numeroTrabajador;
    }

    public String getNumeroTrabajador() { return numeroTrabajador; }
}
