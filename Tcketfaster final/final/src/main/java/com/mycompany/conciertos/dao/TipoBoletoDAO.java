package com.mycompany.conciertos.dao;

import com.mycompany.conciertos.modelo.TipoBoleto;
import java.sql.*;
import java.util.*;

public class TipoBoletoDAO {
    public List<TipoBoleto> listar(int conciertoId, boolean soloActivos) throws SQLException {
        List<TipoBoleto> lista = new ArrayList<>();
        String sql="SELECT * FROM tipos_boleto WHERE concierto_id=? " + (soloActivos?"AND activo=1 ":"") + "ORDER BY precio DESC";
        try(Connection c=BaseDatos.conectar(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1,conciertoId);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()) lista.add(new TipoBoleto(rs.getInt("id"),rs.getInt("concierto_id"),rs.getString("nombre"),rs.getDouble("precio"),rs.getInt("limite"),rs.getInt("disponibles"),rs.getInt("activo")==1));
            }
        }
        return lista;
    }
    public void agregar(int conciertoId,String nombre,double precio,int limite) throws SQLException {
        if(nombre==null||nombre.isBlank()||precio<0||limite<=0) throw new SQLException("Revisa el nombre, precio y cantidad de boletos.");
        try(Connection c=BaseDatos.conectar();PreparedStatement ps=c.prepareStatement("INSERT INTO tipos_boleto(concierto_id,nombre,precio,limite,disponibles) VALUES(?,?,?,?,?)")){
            ps.setInt(1,conciertoId);ps.setString(2,nombre.trim());ps.setDouble(3,precio);ps.setInt(4,limite);ps.setInt(5,limite);ps.executeUpdate();
        }
    }
    public void eliminar(int id) throws SQLException {
        try(Connection c=BaseDatos.conectar();PreparedStatement ps=c.prepareStatement("UPDATE tipos_boleto SET activo=0 WHERE id=?")){ps.setInt(1,id);ps.executeUpdate();}
    }
}
