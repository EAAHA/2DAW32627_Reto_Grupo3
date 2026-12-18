package com.grupo3.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilidad para generar y verificar resúmenes SHA-256 de contraseñas.
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    /**
     * Calcula el hash SHA-256 en formato hexadecimal minúsculas.
     */
    public static String hashSha256(String textoPlano) {
        if (textoPlano == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(textoPlano.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible", e);
        }
    }

    /**
     * Verifica una contraseña en texto plano frente al hash almacenado.
     */
    public static boolean verificar(String textoPlano, String hashAlmacenado) {
        if (textoPlano == null || hashAlmacenado == null) {
            return false;
        }
        byte[] calculado = hashSha256(textoPlano).getBytes(StandardCharsets.UTF_8);
        byte[] esperado = hashAlmacenado.trim().toLowerCase().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(calculado, esperado);
    }
}
