package com.mycompany.conciertos.modelo;

public class Compra {
    private int id, conciertoId, cantidad;
    private String concierto, fechaCompra, tipoBoleto, metodoPago, folio, lugar, fechaEvento;
    private double total, precioUnitario;
    public Compra(int id,int conciertoId,String concierto,int cantidad,double total,String fechaCompra){this(id,conciertoId,concierto,cantidad,total,fechaCompra,"General",cantidad==0?0:total/cantidad);}
    public Compra(int id,int conciertoId,String concierto,int cantidad,double total,String fechaCompra,String tipoBoleto,double precioUnitario){this(id,conciertoId,concierto,cantidad,total,fechaCompra,tipoBoleto,precioUnitario,"No especificado");}
    public Compra(int id,int conciertoId,String concierto,int cantidad,double total,String fechaCompra,String tipoBoleto,double precioUnitario,String metodoPago){this(id,conciertoId,concierto,cantidad,total,fechaCompra,tipoBoleto,precioUnitario,metodoPago,"SC-"+String.format(java.util.Locale.ROOT,"%08d",id),"No especificado","No especificada");}
    public Compra(int id,int conciertoId,String concierto,int cantidad,double total,String fechaCompra,String tipoBoleto,double precioUnitario,String metodoPago,String folio,String lugar,String fechaEvento){
        this.id=id;this.conciertoId=conciertoId;this.concierto=concierto;this.cantidad=cantidad;this.total=total;this.fechaCompra=fechaCompra;this.tipoBoleto=tipoBoleto;this.precioUnitario=precioUnitario;this.metodoPago=metodoPago;this.folio=folio==null?"SC-"+String.format(java.util.Locale.ROOT,"%08d",id):folio;this.lugar=lugar;this.fechaEvento=fechaEvento;
    }
    public int getId(){return id;} public int getConciertoId(){return conciertoId;} public int getCantidad(){return cantidad;}
    public String getConcierto(){return concierto;} public double getTotal(){return total;} public String getFechaCompra(){return fechaCompra;}
    public String getTipoBoleto(){return tipoBoleto;} public double getPrecioUnitario(){return precioUnitario;} public String getMetodoPago(){return metodoPago;}
    public String getFolio(){return folio;} public String getLugar(){return lugar;} public String getFechaEvento(){return fechaEvento;}
    @Override public String toString(){return folio+" | "+concierto+" | "+tipoBoleto+" | "+cantidad+" boleto(s) | $"+String.format(java.util.Locale.US,"%.2f",total);}
}
