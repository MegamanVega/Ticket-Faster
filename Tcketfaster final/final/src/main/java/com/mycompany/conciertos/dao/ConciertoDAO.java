package com.mycompany.conciertos.dao;

import com.mycompany.conciertos.modelo.Concierto;
import java.sql.*;
import java.util.*;

public class ConciertoDAO {
    public List<Concierto> listar(boolean soloActivos, String categoria) throws SQLException {
        List<Concierto> lista = new ArrayList<>();
        String sql = "SELECT * FROM conciertos WHERE categoria=? "
                   + (soloActivos ? "AND activo=1 AND fecha>=date('now','localtime') " : "")
                   + "ORDER BY fecha";
        try (Connection c = BaseDatos.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, categoria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Concierto(
                        rs.getInt("id"), rs.getString("categoria"), rs.getString("nombre"),
                        rs.getString("artista"), rs.getString("lugar"), rs.getString("fecha"),
                        rs.getDouble("precio"), rs.getInt("limite"), rs.getInt("disponibles"),
                        rs.getInt("activo") == 1, rs.getString("imagen")
                    ));
                }
            }
        }
        return lista;
    }

    public void agregar(String categoria, String nombre, String artista, String lugar,
                        String fecha, double precio, int limite) throws SQLException {
        agregar(categoria,nombre,artista,lugar,fecha,precio,limite,null);
    }

    public void agregar(String categoria, String nombre, String artista, String lugar, String fecha, double precio, int limite, String imagen) throws SQLException {
        try {
            java.time.LocalDate fechaEvento = java.time.LocalDate.parse(fecha);
            if (fechaEvento.isBefore(java.time.LocalDate.now())) throw new SQLException("No se permiten eventos con fechas anteriores a hoy.");
        } catch (java.time.format.DateTimeParseException ex) {
            throw new SQLException("La fecha debe tener formato AAAA-MM-DD.", ex);
        }
        String sql = "INSERT INTO conciertos(categoria,nombre,artista,lugar,fecha,precio,limite,disponibles,imagen) "
                   + "VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection c = BaseDatos.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, categoria);
            ps.setString(2, nombre);
            ps.setString(3, artista);
            ps.setString(4, lugar);
            ps.setString(5, fecha);
            ps.setDouble(6, precio);
            ps.setInt(7, limite);
            ps.setInt(8, limite);
            ps.setString(9, imagen);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection c = BaseDatos.conectar();
             PreparedStatement ps = c.prepareStatement("UPDATE conciertos SET activo=0 WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}