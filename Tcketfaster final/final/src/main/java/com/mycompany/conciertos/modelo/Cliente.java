package com.mycompany.conciertos.modelo;

public class Cliente extends Persona {
    private String nombreUsuario;

    public Cliente(int id, String nombre, String nombreUsuario, String contrasenaHash) {
        super(id, nombre, contrasenaHash);
        this.nombreUsuario = nombreUsuario;
    }

    public String getNombreUsuario() { return nombreUsuario; }
}
