package com.mycompany.conciertos.dao;

import com.mycompany.conciertos.modelo.*;
import java.sql.*;

public class UsuarioDAO {
    public boolean registrar(String nombre, String usuario, String contrasena) throws SQLException {
        String sql = "INSERT INTO clientes(nombre,usuario,hash) VALUES(?,?,?)";
        try (Connection c=BaseDatos.conectar(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setString(1,nombre); ps.setString(2,usuario); ps.setString(3,Seguridad.hash(contrasena));
            ps.executeUpdate(); return true;
        }
    }

    public Cliente loginCliente(String usuario, String contrasena) throws SQLException {
        int id = -1;
        String nombre = null;
        String hashActual = null;
        try (Connection c=BaseDatos.conectar();
             PreparedStatement ps=c.prepareStatement("SELECT * FROM clientes WHERE usuario=?")) {
            ps.setString(1,usuario);
            try(ResultSet rs=ps.executeQuery()) {
                if(rs.next()) {
                    id = rs.getInt("id");
                    nombre = rs.getString("nombre");
                    hashActual = rs.getString("hash");
                }
            }
        }
        if (id == -1 || !Seguridad.verificar(contrasena,hashActual)) return null;
        String nuevoHash = Seguridad.hash(contrasena);
        if (Seguridad.esHashAnterior(hashActual)) actualizarHashCliente(id,nuevoHash);
        return new Cliente(id,nombre,usuario,nuevoHash);
    }

    public Administrador loginAdmin(String numero, String contrasena) throws SQLException {
        int id = -1;
        String nombre = null;
        String hashActual = null;
        try(Connection c=BaseDatos.conectar();
            PreparedStatement ps=c.prepareStatement("SELECT * FROM administradores WHERE numero_trabajador=?")) {
            ps.setString(1,numero);
            try(ResultSet rs=ps.executeQuery()) {
                if(rs.next()) {
                    id = rs.getInt("id");
                    nombre = rs.getString("nombre");
                    hashActual = rs.getString("hash");
                }
            }
        }
        if (id == -1 || !Seguridad.verificar(contrasena,hashActual)) return null;
        String nuevoHash = Seguridad.hash(contrasena);
        if (Seguridad.esHashAnterior(hashActual)) actualizarHashAdministrador(id,nuevoHash);
        return new Administrador(id,nombre,numero,nuevoHash);
    }

    private void actualizarHashCliente(int id, String nuevoHash) throws SQLException {
        try (Connection c=BaseDatos.conectar(); PreparedStatement ps=c.prepareStatement("UPDATE clientes SET hash=? WHERE id=?")) {
            ps.setString(1,nuevoHash); ps.setInt(2,id); ps.executeUpdate();
        }
    }

    private void actualizarHashAdministrador(int id, String nuevoHash) throws SQLException {
        try (Connection c=BaseDatos.conectar(); PreparedStatement ps=c.prepareStatement("UPDATE administradores SET hash=? WHERE id=?")) {
            ps.setString(1,nuevoHash); ps.setInt(2,id); ps.executeUpdate();
        }
    }
}
