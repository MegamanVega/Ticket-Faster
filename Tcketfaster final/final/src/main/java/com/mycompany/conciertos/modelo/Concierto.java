package com.mycompany.conciertos.modelo;

public class Concierto {
    private int id;
    private String categoria, nombre, artista, lugar, fecha;
    private double precio;
    private int limiteBoletos, disponibles;
    private boolean activo;
    private String imagen;

    public Concierto(int id, String categoria, String nombre, String artista, String lugar, String fecha,
                     double precio, int limiteBoletos, int disponibles) {
        this(id, categoria, nombre, artista, lugar, fecha, precio, limiteBoletos, disponibles, true, null);
    }

    public Concierto(int id, String categoria, String nombre, String artista, String lugar, String fecha,
                     double precio, int limiteBoletos, int disponibles, boolean activo) {
        this(id, categoria, nombre, artista, lugar, fecha, precio, limiteBoletos, disponibles, activo, null);
    }

    public Concierto(int id, String categoria, String nombre, String artista, String lugar, String fecha, double precio, int limiteBoletos, int disponibles, boolean activo, String imagen) {
        this.id = id;
        this.categoria = categoria;
        this.nombre = nombre;
        this.artista = artista;
        this.lugar = lugar;
        this.fecha = fecha;
        this.precio = precio;
        this.limiteBoletos = limiteBoletos;
        this.disponibles = disponibles;
        this.activo = activo;
        this.imagen = imagen;
    }

    public int getId() { return id; }
    public String getCategoria() { return categoria; }
    public String getNombre() { return nombre; }
    public String getArtista() { return artista; }
    public String getLugar() { return lugar; }
    public String getFecha() { return fecha; }
    public double getPrecio() { return precio; }
    public int getLimiteBoletos() { return limiteBoletos; }
    public int getDisponibles() { return disponibles; }
    public boolean isActivo() { return activo; }
    public String getImagen() { return imagen; }

    @Override
    public String toString() {
        String base = nombre + " | " + artista + " | " + fecha + " | $" + precio
                + " | Disponibles: " + disponibles;
        return activo ? base : base + " | [INACTIVO]";
    }
}