package com.example.proyectotamagochi.datos;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Hash de contrasenas con SHA-256 y sal aleatoria.
 *
 * <p>La contrasena nunca se guarda en claro ni sale del telefono: en la tabla
 * solo quedan la sal y el hash.
 */
public final class Seguridad {

    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final char[] HEX = "0123456789abcdef".toCharArray();
    /** Vueltas de hash: encarece un poco los intentos por fuerza bruta. */
    private static final int VUELTAS = 1000;

    private Seguridad() { }

    public static String nuevaSal() {
        byte[] b = new byte[16];
        ALEATORIO.nextBytes(b);
        return aHex(b);
    }

    public static String hash(String contrasena, String sal) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] datos = (sal + "::" + contrasena).getBytes("UTF-8");
            byte[] h = md.digest(datos);
            for (int i = 1; i < VUELTAS; i++) {
                md.reset();
                h = md.digest(h);
            }
            return aHex(h);
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            // SHA-256 y UTF-8 existen en toda version de Android soportada.
            throw new IllegalStateException("No se pudo calcular el hash", e);
        }
    }

    public static boolean verificar(String contrasena, String sal, String hashGuardado) {
        if (contrasena == null || sal == null || hashGuardado == null) return false;
        return constantes(hash(contrasena, sal), hashGuardado);
    }

    /** Comparacion de tiempo constante. */
    private static boolean constantes(String a, String b) {
        if (a.length() != b.length()) return false;
        int dif = 0;
        for (int i = 0; i < a.length(); i++) {
            dif |= a.charAt(i) ^ b.charAt(i);
        }
        return dif == 0;
    }

    private static String aHex(byte[] bytes) {
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = HEX[v >>> 4];
            out[i * 2 + 1] = HEX[v & 0x0F];
        }
        return new String(out);
    }
}
