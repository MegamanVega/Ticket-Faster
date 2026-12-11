package com.mycompany.conciertos.dao;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.mindrot.jbcrypt.BCrypt;

public class Seguridad {
    // MD5 se utiliza aquí por requisito del proyecto académico.
    public static String hash(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] resumen = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("No se pudo generar el MD5", ex);
        }
    }

    public static boolean verificar(String texto, String hashGuardado) {
        if (hashGuardado == null) return false;
        // Compatibilidad temporal con contraseñas BCrypt de la versión anterior.
        if (hashGuardado.startsWith("$2a$") || hashGuardado.startsWith("$2b$") || hashGuardado.startsWith("$2y$")) {
            try { return BCrypt.checkpw(texto, hashGuardado); }
            catch (IllegalArgumentException ex) { return false; }
        }
        return MessageDigest.isEqual(
            hash(texto).getBytes(StandardCharsets.UTF_8),
            hashGuardado.toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }

    public static boolean esHashAnterior(String hashGuardado) {
        return hashGuardado != null && (hashGuardado.startsWith("$2a$") || hashGuardado.startsWith("$2b$") || hashGuardado.startsWith("$2y$"));
    }
}
