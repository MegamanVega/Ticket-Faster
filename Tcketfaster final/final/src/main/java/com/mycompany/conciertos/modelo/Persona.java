package com.mycompany.conciertos.modelo;

public abstract class Persona {
    protected int id;
    protected String nombre;
    protected String contrasenaHash;

    public Persona(int id, String nombre, String contrasenaHash) {
        this.id = id;
        this.nombre = nombre;
        this.contrasenaHash = contrasenaHash;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
}
