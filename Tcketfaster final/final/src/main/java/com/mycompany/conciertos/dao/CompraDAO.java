package com.mycompany.conciertos.dao;

import com.mycompany.conciertos.modelo.Compra;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class CompraDAO {
    public void comprar(int clienteId, int conciertoId, int tipoBoletoId, int cantidad, String metodoPago) throws SQLException {
        if(metodoPago==null || metodoPago.trim().isEmpty()) throw new SQLException("Selecciona un método de pago.");
        if(cantidad<=0) throw new SQLException("La cantidad debe ser mayor que cero.");
        try(Connection c=BaseDatos.conectar()) {
            c.setAutoCommit(false);
            try {
                String nombreTipo; double precio;
                try(PreparedStatement ps=c.prepareStatement("SELECT tb.nombre,tb.precio,tb.disponibles,tb.activo,co.activo AS evento_activo,co.fecha AS fecha_evento FROM tipos_boleto tb JOIN conciertos co ON co.id=tb.concierto_id WHERE tb.id=? AND tb.concierto_id=?")) {
                    ps.setInt(1,tipoBoletoId); ps.setInt(2,conciertoId);
                    try(ResultSet rs=ps.executeQuery()) {
                        if(!rs.next()||rs.getInt("activo")!=1||rs.getInt("evento_activo")!=1) throw new SQLException("El tipo de boleto ya no está disponible.");
                        if(java.time.LocalDate.parse(rs.getString("fecha_evento")).isBefore(java.time.LocalDate.now())) throw new SQLException("Este evento ya pasó y no admite compras.");
                        if(rs.getInt("disponibles")<cantidad) throw new SQLException("No hay suficientes boletos de ese tipo.");
                        nombreTipo=rs.getString("nombre"); precio=rs.getDouble("precio");
                    }
                }
                try(PreparedStatement ps=c.prepareStatement("UPDATE tipos_boleto SET disponibles=disponibles-? WHERE id=? AND disponibles>=? AND activo=1")) {
                    ps.setInt(1,cantidad);ps.setInt(2,tipoBoletoId);ps.setInt(3,cantidad);
                    if(ps.executeUpdate()!=1) throw new SQLException("No se pudo reservar la cantidad solicitada.");
                }
                try(PreparedStatement ps=c.prepareStatement("INSERT INTO compras(cliente_id,concierto_id,cantidad,total,fecha_compra,tipo_boleto_id,tipo_boleto,precio_unitario,metodo_pago) VALUES(?,?,?,?,?,?,?,?,?)")) {
                    ps.setInt(1,clienteId);ps.setInt(2,conciertoId);ps.setInt(3,cantidad);ps.setDouble(4,precio*cantidad);
                    ps.setString(5,LocalDateTime.now().toString());ps.setInt(6,tipoBoletoId);ps.setString(7,nombreTipo);ps.setDouble(8,precio);ps.setString(9,metodoPago);ps.executeUpdate();
                }
                int compraId;
                try(Statement st=c.createStatement(); ResultSet rs=st.executeQuery("SELECT last_insert_rowid()")){ rs.next(); compraId=rs.getInt(1); }
                String folio=String.format(java.util.Locale.ROOT,"SC-%08d",compraId);
                try(PreparedStatement ps=c.prepareStatement("UPDATE compras SET ticket_code=? WHERE id=?")){ps.setString(1,folio);ps.setInt(2,compraId);ps.executeUpdate();}
                c.commit();
            } catch(Exception ex) { c.rollback(); if(ex instanceof SQLException) throw (SQLException)ex; throw new SQLException(ex); }
        }
    }

    // Compatibilidad para llamadas anteriores: utiliza la primera modalidad activa.
    public void comprar(int clienteId, int conciertoId, int tipoBoletoId, int cantidad) throws SQLException {
        comprar(clienteId, conciertoId, tipoBoletoId, cantidad, "Efectivo");
    }

    public void comprar(int clienteId,int conciertoId,int cantidad) throws SQLException {
        List<com.mycompany.conciertos.modelo.TipoBoleto> tipos=new TipoBoletoDAO().listar(conciertoId,true);
        if(tipos.isEmpty()) throw new SQLException("Este evento no tiene tipos de boleto disponibles.");
        comprar(clienteId,conciertoId,tipos.get(0).getId(),cantidad,"Efectivo");
    }

    public List<Compra> listar(int clienteId) throws SQLException {
        List<Compra> lista=new ArrayList<>();
        String sql="SELECT cp.*,co.nombre AS concierto,co.lugar AS lugar_evento,co.fecha AS fecha_evento FROM compras cp JOIN conciertos co ON co.id=cp.concierto_id WHERE cp.cliente_id=? AND cp.estado='ACTIVA' ORDER BY cp.id DESC";
        try(Connection c=BaseDatos.conectar();PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1,clienteId);
            try(ResultSet rs=ps.executeQuery()) {
                while(rs.next()) lista.add(new Compra(rs.getInt("id"),rs.getInt("concierto_id"),rs.getString("concierto"),rs.getInt("cantidad"),rs.getDouble("total"),rs.getString("fecha_compra"),rs.getString("tipo_boleto"),rs.getDouble("precio_unitario"),rs.getString("metodo_pago"),rs.getString("ticket_code"),rs.getString("lugar_evento"),rs.getString("fecha_evento")));
            }
        }
        return lista;
    }

    public void cancelar(int compraId,int clienteId) throws SQLException {
        try(Connection c=BaseDatos.conectar()) {
            c.setAutoCommit(false);
            try {
                int tipoId,cantidad,conciertoId;
                try(PreparedStatement ps=c.prepareStatement("SELECT tipo_boleto_id,concierto_id,cantidad FROM compras WHERE id=? AND cliente_id=? AND estado='ACTIVA'")) {
                    ps.setInt(1,compraId);ps.setInt(2,clienteId);
                    try(ResultSet rs=ps.executeQuery()) {
                        if(!rs.next()) throw new SQLException("No se encontró una compra activa de este cliente.");
                        tipoId=rs.getInt("tipo_boleto_id");conciertoId=rs.getInt("concierto_id");cantidad=rs.getInt("cantidad");
                    }
                }
                try(PreparedStatement ps=c.prepareStatement("UPDATE compras SET estado='CANCELADA' WHERE id=?")){ps.setInt(1,compraId);ps.executeUpdate();}
                if(tipoId>0) {
                    try(PreparedStatement ps=c.prepareStatement("UPDATE tipos_boleto SET disponibles=MIN(limite,disponibles+?) WHERE id=?")){ps.setInt(1,cantidad);ps.setInt(2,tipoId);ps.executeUpdate();}
                } else {
                    // Compra antigua: libera los boletos en la modalidad General migrada.
                    try(PreparedStatement ps=c.prepareStatement("UPDATE tipos_boleto SET disponibles=MIN(limite,disponibles+?) WHERE concierto_id=? AND nombre='General'")){ps.setInt(1,cantidad);ps.setInt(2,conciertoId);ps.executeUpdate();}
                }
                c.commit();
            } catch(Exception ex) { c.rollback(); if(ex instanceof SQLException) throw (SQLException)ex; throw new SQLException(ex); }
        }
    }
}
