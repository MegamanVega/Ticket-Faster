package com.mycompany.conciertos.dao;

import java.sql.*;

public class BaseDatos {
    private static final String URL = "jdbc:sqlite:conciertos.db";

    public static Connection conectar() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    public static void inicializar() throws SQLException {
        try (Connection c = conectar(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS clientes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL, usuario TEXT UNIQUE NOT NULL, hash TEXT NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS administradores (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL, numero_trabajador TEXT UNIQUE NOT NULL, hash TEXT NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS conciertos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, categoria TEXT NOT NULL DEFAULT 'Conciertos'," +
                "nombre TEXT NOT NULL, artista TEXT NOT NULL, lugar TEXT NOT NULL," +
                " fecha TEXT NOT NULL, precio REAL NOT NULL CHECK(precio >= 0), limite INTEGER NOT NULL CHECK(limite > 0)," +
                " disponibles INTEGER NOT NULL CHECK(disponibles >= 0 AND disponibles <= limite), activo INTEGER NOT NULL DEFAULT 1)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS tipos_boleto (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, concierto_id INTEGER NOT NULL, nombre TEXT NOT NULL," +
                " precio REAL NOT NULL CHECK(precio >= 0), limite INTEGER NOT NULL CHECK(limite > 0)," +
                " disponibles INTEGER NOT NULL CHECK(disponibles >= 0 AND disponibles <= limite), activo INTEGER NOT NULL DEFAULT 1," +
                " UNIQUE(concierto_id,nombre), FOREIGN KEY(concierto_id) REFERENCES conciertos(id))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS compras (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, cliente_id INTEGER NOT NULL, concierto_id INTEGER NOT NULL," +
                " cantidad INTEGER NOT NULL CHECK(cantidad > 0), total REAL NOT NULL, fecha_compra TEXT NOT NULL," +
                " estado TEXT NOT NULL DEFAULT 'ACTIVA', tipo_boleto_id INTEGER, tipo_boleto TEXT NOT NULL DEFAULT 'General', precio_unitario REAL NOT NULL DEFAULT 0, metodo_pago TEXT NOT NULL DEFAULT 'Efectivo'," +
                " ticket_code TEXT, FOREIGN KEY(cliente_id) REFERENCES clientes(id), FOREIGN KEY(concierto_id) REFERENCES conciertos(id)," +
                " FOREIGN KEY(tipo_boleto_id) REFERENCES tipos_boleto(id))");

            // Migraciones compatibles con las compras y eventos existentes.
            agregarColumnaSiNoExiste(c, "conciertos", "imagen", "TEXT");
            agregarColumnaSiNoExiste(c, "compras", "ticket_code", "TEXT");
            agregarColumnaSiNoExiste(c, "compras", "tipo_boleto_id", "INTEGER");
            agregarColumnaSiNoExiste(c, "compras", "tipo_boleto", "TEXT NOT NULL DEFAULT 'General'");
            agregarColumnaSiNoExiste(c, "compras", "precio_unitario", "REAL NOT NULL DEFAULT 0");
            agregarColumnaSiNoExiste(c, "compras", "metodo_pago", "TEXT NOT NULL DEFAULT 'Efectivo'");

            // Los eventos anteriores conservan su precio y límite como una zona General.
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO tipos_boleto(concierto_id,nombre,precio,limite,disponibles) " +
                    "SELECT co.id,'General',co.precio,co.limite,co.disponibles FROM conciertos co " +
                    "WHERE NOT EXISTS (SELECT 1 FROM tipos_boleto tb WHERE tb.concierto_id=co.id)")) {
                ps.executeUpdate();
            }
            st.executeUpdate("UPDATE compras SET precio_unitario=CASE WHEN precio_unitario=0 AND cantidad>0 THEN total/cantidad ELSE precio_unitario END");
            st.executeUpdate("UPDATE compras SET ticket_code='SC-' || printf('%08d', id) WHERE ticket_code IS NULL OR ticket_code=''");

            // Migración: agrega categoria a bases de datos creadas con versiones anteriores.
            boolean tieneCategoria = false;
            try (ResultSet rs = st.executeQuery("PRAGMA table_info(conciertos)")) {
                while (rs.next()) {
                    if ("categoria".equalsIgnoreCase(rs.getString("name"))) {
                        tieneCategoria = true;
                        break;
                    }
                }
            }
            if (!tieneCategoria) {
                st.executeUpdate("ALTER TABLE conciertos ADD COLUMN categoria TEXT NOT NULL DEFAULT 'Conciertos'");
            }

            // CUENTAS HARDCODEADAS DE DEMOSTRACIÓN.
            // Administrador: ADM001 / Admin123*
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT OR IGNORE INTO administradores(nombre,numero_trabajador,hash) VALUES(?,?,?)")) {
                ps.setString(1, "Administrador Demo");
                ps.setString(2, "ADM001");
                ps.setString(3, Seguridad.hash("Admin123*"));
                ps.executeUpdate();
            }
            // Cliente: cliente1 / Cliente123*
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT OR IGNORE INTO clientes(nombre,usuario,hash) VALUES(?,?,?)")) {
                ps.setString(1, "Cliente Demo");
                ps.setString(2, "cliente1");
                ps.setString(3, Seguridad.hash("Cliente123*"));
                ps.executeUpdate();
            }
        }
    }

    private static void agregarColumnaSiNoExiste(Connection c, String tabla, String columna, String definicion) throws SQLException {
        boolean existe = false;
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("PRAGMA table_info(" + tabla + ")")) {
            while (rs.next()) if (columna.equalsIgnoreCase(rs.getString("name"))) existe = true;
        }
        if (!existe) try (Statement st = c.createStatement()) {
            st.executeUpdate("ALTER TABLE " + tabla + " ADD COLUMN " + columna + " " + definicion);
        }
    }

}
