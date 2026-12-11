package com.mycompany.conciertos.modelo;

public class TipoBoleto {
    private final int id, conciertoId, limite, disponibles;
    private final String nombre;
    private final double precio;
    private final boolean activo;

    public TipoBoleto(int id, int conciertoId, String nombre, double precio, int limite, int disponibles, boolean activo) {
        this.id=id; this.conciertoId=conciertoId; this.nombre=nombre; this.precio=precio;
        this.limite=limite; this.disponibles=disponibles; this.activo=activo;
    }
    public int getId(){return id;}
    public int getConciertoId(){return conciertoId;}
    public String getNombre(){return nombre;}
    public double getPrecio(){return precio;}
    public int getLimite(){return limite;}
    public int getDisponibles(){return disponibles;}
    public boolean isActivo(){return activo;}
    @Override public String toString(){return nombre + " | $" + String.format(java.util.Locale.US,"%.2f",precio) + " | Disponibles: " + disponibles;}
}
